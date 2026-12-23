package com.example.nailstudio.controller;

import com.example.nailstudio.annotation.RequireRole;
import com.example.nailstudio.common.Result;
import com.example.nailstudio.entity.Order;
import com.example.nailstudio.exception.BusinessException;
import org.springframework.http.HttpStatus;
import com.example.nailstudio.service.OrderService;
import com.example.nailstudio.vo.MyStatsVO;
import com.example.nailstudio.vo.OrderStatsVO;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @RequireRole("boss")               // 只有老板能新增
    public Result<Integer> add(@Valid @RequestBody Order order) {
        Integer orderId = orderService.add(order);
        return Result.success("新增订单成功",orderId);
    }

    @GetMapping
    @RequireRole({"boss", "employee"})
    public Result<List<Order>> findAll(
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "staffId", required = false) Integer staffId,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "customerKeyword", required = false) String customerKeyword,
            @RequestAttribute("staffId") Integer operatorId,
            @RequestAttribute("role") String operatorRole) {
        List<Order> list = orderService.findAll(status, staffId, startDate, endDate, customerKeyword);
        // 员工只能看自己的金额和客户手机号，别人的订单脱敏
        if (!"boss".equals(operatorRole)) {
            for (Order o : list) {
                boolean mine = o.getStaffId() != null && o.getStaffId().equals(operatorId);
                if (!mine) {
                    o.setAmount(null);
                }
                // 客户手机号属于敏感信息，员工（即便看自己的订单）也只返回打码后的手机号
                String phone = o.getCustomerPhone();
                if (phone != null && phone.length() >= 7) {
                    o.setCustomerPhone(phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4));
                }
            }
        }
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @RequireRole({"boss", "employee"})
    public Result<Order> findById(@PathVariable("id") Integer id,
                                  @RequestAttribute("staffId") Integer operatorId,
                                  @RequestAttribute("role") String operatorRole) {
        Order order = orderService.findById(id);
        // 员工能看自己的订单；也能看别人的日程，但别人的订单不返回金额和客户手机号
        if (!"boss".equals(operatorRole)) {
            boolean mine = order.getStaffId() != null && order.getStaffId().equals(operatorId);
            if (!mine) {
                order.setAmount(null);
            }
            String phone = order.getCustomerPhone();
            if (phone != null && phone.length() >= 7) {
                order.setCustomerPhone(phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4));
            }
        }
        return Result.success(order);
    }

    @PutMapping("/{id}")
    @RequireRole({"boss", "employee"})
    public Result<Void> update(@PathVariable("id") Integer id,
                               @RequestAttribute("staffId") Integer operatorId,
                               @RequestAttribute("role") String operatorRole,
                               @RequestBody Order order) {
        orderService.update(id, operatorId, operatorRole, order);
        return Result.success(null);
    }

    @PutMapping("/{id}/complete")
    @RequireRole({"boss", "employee"})
    public Result<Void> complete(@PathVariable("id") Integer id,
                                 @RequestAttribute("staffId") Integer operatorId,
                                 @RequestAttribute("role") String operatorRole) {
        orderService.complete(id, operatorId, operatorRole);
        return Result.success(null);
    }

    /**
     * 订单统计报表（只有老板能看），date 不传默认今天
     */
    @GetMapping("/stats")
    @RequireRole("boss")
    public Result<OrderStatsVO> stats(
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(orderService.stats(startDate, endDate));
    }

    /**
     * 个人业绩统计（员工/老板都能查自己的），日期可都不传
     */
    @GetMapping("/my-stats")
    @RequireRole({"boss", "employee"})
    public Result<MyStatsVO> myStats(
            @RequestAttribute("staffId") Integer operatorId,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(orderService.myStats(operatorId, startDate, endDate));
    }

    /**
     * 取消订单（软删：status 置为 -1）
     */
    @PutMapping("/{id}/cancel")
    @RequireRole({"boss", "employee"})
    public Result<Void> cancel(@PathVariable("id") Integer id,
                               @RequestAttribute("staffId") Integer operatorId,
                               @RequestAttribute("role") String operatorRole) {
        orderService.cancel(id, operatorId, operatorRole);
        return Result.success("订单已取消", null);
    }
}
