package com.example.nailstudio.mapper;

import com.example.nailstudio.entity.Order;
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
     * 查询订单列表，可按状态筛选（status 为 null 则查全部）
     */
    List<Order> findAll(@Param("status") Integer status,
                        @Param("staffId") Integer staffId,
                        @Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end);

    /**
     * 修改订单，返回受影响行数
     */
    int update(Order order);
}