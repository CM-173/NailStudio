package com.example.nailstudio.mapper;

import com.example.nailstudio.entity.Order;
import com.example.nailstudio.vo.MyStatsVO;
import com.example.nailstudio.vo.OrderStatsVO;
import com.example.nailstudio.vo.StaffStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {

    /**
     * 新增订单，返回受影响行数
     */
    int insert(Order order);

    /**
     * 根据 ID 查询
     */
    Order findById(@Param("id") Integer id);

    /**
     * 查询订单列表，可按状态、美甲师、日期、顾客关键字筛选（参数为 null 表示不限）
     */
    List<Order> findAll(@Param("status") Integer status,
                        @Param("staffId") Integer staffId,
                        @Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end,
                        @Param("customerKeyword") String customerKeyword);

    /**
     * 修改订单，返回受影响行数
     */
    int update(Order order);

    /**
     * 查冲突订单：同一 staff、start_time < 新单 end_time、end_time > 新单 start_time、排除自己
     */
    List<Order> findConflicts(@Param("staffId") Integer staffId,
                              @Param("start") LocalDateTime start,
                              @Param("end") LocalDateTime end,
                              @Param("excludeId") Integer excludeId);

    /**
     * 时间段汇总：订单总数、已完成数、已取消数、已完成营收（无订单时 SUM 为 NULL，用 COALESCE 变 0）
     */
    OrderStatsVO findStats(@Param("start") LocalDateTime start,
                           @Param("end") LocalDateTime end);

    /**
     * 按美甲师分组：时间段内已完成订单的数量和营收
     */
    List<StaffStatVO> findStaffStats(@Param("start") LocalDateTime start,
                                     @Param("end") LocalDateTime end);

    /**
     * 个人业绩统计：只查指定 staffId 的订单，start / end 为 null 表示不限
     */
    MyStatsVO findMyStats(@Param("staffId") Integer staffId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);
}