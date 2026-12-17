package com.example.nailstudio.controller;

import com.example.nailstudio.annotation.RequireRole;
import com.example.nailstudio.common.Result;
import com.example.nailstudio.entity.Order;
import com.example.nailstudio.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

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
    @RequireRole({"boss", "employee"}) // 所有登录用户都能看
    public Result<List<Order>> findAll(
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "staffId", required = false) Integer staffId) {
        return Result.success(orderService.findAll(status, staffId));
    }

    @GetMapping("/{id}")
    @RequireRole({"boss", "employee"})
    public Result<Order> findById(@PathVariable("id") Integer id) {
        return Result.success(orderService.findById(id));
    }

    @PutMapping("/{id}")
    @RequireRole({"boss", "employee"})
    public Result<Void> update(@PathVariable("id") Integer id,
                               @RequestAttribute("staffId") Integer operatorId,
                               @RequestAttribute("role") String operatorRole,
                               @Valid @RequestBody Order order) {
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
}