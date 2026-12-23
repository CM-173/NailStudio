package com.example.nailstudio.service;

import com.example.nailstudio.entity.Order;
import com.example.nailstudio.entity.Staff;
import com.example.nailstudio.exception.BusinessException;
import com.example.nailstudio.mapper.OrderMapper;
import com.example.nailstudio.mapper.StaffMapper;
import com.example.nailstudio.vo.MyStatsVO;
import com.example.nailstudio.vo.OrderStatsVO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    public static final int STATUS_UNFINISHED = 0;
    public static final int STATUS_FINISHED = 1;
    public static final int STATUS_CANCELLED = -1;

    private final StaffMapper staffMapper;
    private final OrderMapper orderMapper;

    public OrderService(StaffMapper staffMapper, OrderMapper orderMapper) {
        this.staffMapper = staffMapper;
        this.orderMapper = orderMapper;
    }

    /**
     * 新增订单（Controller 上 @RequireRole("boss") 控制只有老板能调）
     */
    public Integer add(Order order) {
        if (order.getStaffId() == null) throw new BusinessException("必须选择美甲师");
        Staff staff = staffMapper.findById(order.getStaffId());
        if (staff == null) throw new BusinessException("美甲师不存在");
        if (staff.getStatus() == null || staff.getStatus() != 1) throw new BusinessException("该员工已停用，不能接单");
        order.setStatus(STATUS_UNFINISHED);
        // 没填金额（或填 0）时，数据库里统一存 0；前端显示成「暂未告知单价」
        if (order.getAmount() == null || order.getAmount().compareTo(java.math.BigDecimal.ZERO) == 0) {
            order.setAmount(java.math.BigDecimal.ZERO);
        }
        if (order.getCustomerName() == null || order.getCustomerName().trim().isEmpty()) {
            order.setCustomerName("匿名用户");
        }
        if (order.getStartTime() == null || order.getEndTime() == null) {
            throw new BusinessException("必须填写开始和结束时间");
        }
        if (!order.getStartTime().isBefore(order.getEndTime())) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        List<Order> conflicts = orderMapper.findConflicts(
                order.getStaffId(), order.getStartTime(), order.getEndTime(), null);
        if (!conflicts.isEmpty()) {
            throw new BusinessException("该美甲师在这个时间段已有订单", HttpStatus.CONFLICT);
        }
        int rows = orderMapper.insert(order);
        if (rows != 1) throw new IllegalStateException("insert 影响行数异常：" + rows);
        return order.getId();
    }

    public Order findById(Integer id) {
        Order order = orderMapper.findById(id);
        if (order == null) throw new BusinessException("订单不存在", HttpStatus.NOT_FOUND);
        return order;
    }

    /**
     * status、staffId、customerKeyword 为 null 时表示不按该条件筛选
     */
    public List<Order> findAll(Integer status, Integer staffId, LocalDate startDate, LocalDate endDate, String customerKeyword) {
        LocalDateTime start = (startDate == null) ? null : startDate.atStartOfDay();
        LocalDateTime end = (endDate == null) ? null : endDate.plusDays(1).atStartOfDay();
        return orderMapper.findAll(status, staffId, start, end, customerKeyword);
    }

    public void update(Integer id, Integer operatorId, String operatorRole, Order order) {
        Order existing = orderMapper.findById(id);
        if (existing == null) throw new BusinessException("订单不存在", HttpStatus.NOT_FOUND);
        checkCanOperate(existing, operatorId, operatorRole);

        // 通过通用 update 修改状态：只允许把已完成订单改回未完成
        // （完成走 complete 接口、取消走 cancel 接口）
        if (order.getStatus() != null) {
            boolean isResetToUnfinished = Integer.valueOf(STATUS_FINISHED).equals(existing.getStatus())
                    && Integer.valueOf(STATUS_UNFINISHED).equals(order.getStatus());
            if (!isResetToUnfinished) {
                throw new BusinessException("不能通过此接口修改订单状态");
            }
        }

        // 金额不能为负数
        if (order.getAmount() != null && order.getAmount().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new BusinessException("金额不能为负数");
        }

        // 合并：前端没传的字段，用数据库里原来的值
        LocalDateTime newStart = order.getStartTime() != null ? order.getStartTime() : existing.getStartTime();
        LocalDateTime newEnd = order.getEndTime() != null ? order.getEndTime() : existing.getEndTime();
        Integer newStaffId = order.getStaffId() != null ? order.getStaffId() : existing.getStaffId();

        if (newStart == null || newEnd == null) {
            throw new BusinessException("必须填写开始和结束时间");
        }
        if (!newStart.isBefore(newEnd)) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }

        // 改派了美甲师：新技师必须存在且在职
        if (!newStaffId.equals(existing.getStaffId())) {
            Staff staff = staffMapper.findById(newStaffId);
            if (staff == null) throw new BusinessException("美甲师不存在");
            if (staff.getStatus() == null || staff.getStatus() != 1) {
                throw new BusinessException("该员工已停用，不能接单");
            }
        }

        // 冲突检查：排除自己（excludeId = id）
        List<Order> conflicts = orderMapper.findConflicts(newStaffId, newStart, newEnd, id);
        if (!conflicts.isEmpty()) {
            throw new BusinessException("该美甲师在这个时间段已有订单", HttpStatus.CONFLICT);
        }

        order.setId(id);
        // 修改时清空金额也按 0 存
        if (order.getAmount() != null && order.getAmount().compareTo(java.math.BigDecimal.ZERO) == 0) {
            order.setAmount(java.math.BigDecimal.ZERO);
        }
        int rows = orderMapper.update(order);
        if (rows != 1) throw new IllegalStateException("update 影响行数异常：" + rows);
    }

    /**
     * 把订单标记为完成
     */
    public void complete(Integer id, Integer operatorId, String operatorRole) {
        Order existing = orderMapper.findById(id);
        if (existing == null) throw new BusinessException("订单不存在", HttpStatus.NOT_FOUND);
        checkCanOperate(existing, operatorId, operatorRole);
        // 完成订单前必须已填写金额
        if (existing.getAmount() == null || existing.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new BusinessException("请补充订单金额");
        }
        Order update = new Order();
        update.setId(id);
        update.setStatus(STATUS_FINISHED);
        int rows = orderMapper.update(update);
        if (rows != 1) throw new IllegalStateException("update 影响行数异常：" + rows);
    }

    /**
     * 取消订单（软删：status = -1，不物理删除，历史数据仍可查）
     */
    public void cancel(Integer id, Integer operatorId, String operatorRole) {
        Order existing = orderMapper.findById(id);
        if (existing == null) throw new BusinessException("订单不存在", HttpStatus.NOT_FOUND);
        checkCanOperate(existing, operatorId, operatorRole);
        // 已完成订单不能再取消，只有未完成订单才能取消
        if (Integer.valueOf(STATUS_FINISHED).equals(existing.getStatus())) {
            throw new BusinessException("已完成订单不能取消");
        }
        if (Integer.valueOf(STATUS_CANCELLED).equals(existing.getStatus())) {
            throw new BusinessException("订单已经取消过了");
        }
        Order update = new Order();
        update.setId(id);
        update.setStatus(STATUS_CANCELLED);
        int rows = orderMapper.update(update);
        if (rows != 1) throw new IllegalStateException("update 影响行数异常：" + rows);
    }

    /**
     * 订单统计报表：date 为空时统计今天
     */
    /**
     * 老板统计报表（可查日期范围）
     * 日期规则：都不传 → 今天；只传 startDate → 从 startDate 查到今天；
     * 只传 endDate → 从最早查到 endDate；都传 → 按范围。
     */
    public OrderStatsVO stats(LocalDate startDate, LocalDate endDate) {
        if (startDate == null && endDate == null) {
            startDate = LocalDate.now();
            endDate = LocalDate.now();
        }
        LocalDate today = LocalDate.now();
        LocalDate rangeEnd = (startDate != null && endDate == null) ? today : endDate;

        if (startDate != null && rangeEnd != null && startDate.isAfter(rangeEnd)) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }

        LocalDateTime start = (startDate == null) ? null : startDate.atStartOfDay();
        LocalDateTime end = (rangeEnd == null) ? null : rangeEnd.plusDays(1).atStartOfDay();   // 次日 0 点，配合 < 包含当天 23:59:59

        OrderStatsVO vo = orderMapper.findStats(start, end);
        vo.setStartDate(startDate);
        vo.setEndDate(rangeEnd);
        vo.setStaffStats(orderMapper.findStaffStats(start, end));
        return vo;
    }
    /**
     * 个人业绩统计（员工只能查自己的，staffId 来自 token）
     * 日期规则：都不传 → 本月 1 日 ~ 今天；只传 startDate → 从 startDate 起不限结束；
     * 只传 endDate → 截止 endDate；都传 → 按范围。end 用次日 0 点配合 <
     */
    public MyStatsVO myStats(Integer operatorId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null && endDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
            endDate = LocalDate.now();
        }
        LocalDate today = LocalDate.now();
        LocalDate rangeEnd = (startDate != null && endDate == null) ? today : endDate;

        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }

        LocalDateTime start = (startDate == null) ? null : startDate.atStartOfDay();
        LocalDateTime end = (rangeEnd == null) ? null : rangeEnd.plusDays(1).atStartOfDay();
        MyStatsVO vo = orderMapper.findMyStats(operatorId, start, end);
        vo.setStartDate(startDate);
        vo.setEndDate(rangeEnd);
        return vo;
    }

    /**
     * boss 可操作全部订单；员工只能操作自己名下的订单
     */
    private void checkCanOperate(Order order, Integer operatorId, String operatorRole) {
        if ("boss".equals(operatorRole)) {
            return;
        }
        if (order.getStaffId() == null || !order.getStaffId().equals(operatorId)) {
            throw new BusinessException("无权操作此订单", HttpStatus.FORBIDDEN);
        }
    }
}
