package com.example.nailstudio.vo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 订单统计报表：某段日期内的订单汇总 + 每个美甲师的完成情况
 */
public class OrderStatsVO {
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalOrders;
    private Integer completedOrders;
    private Integer cancelledOrders;
    private BigDecimal totalRevenue;
    private List<StaffStatVO> staffStats;

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Integer getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Integer totalOrders) {
        this.totalOrders = totalOrders;
    }

    public Integer getCompletedOrders() {
        return completedOrders;
    }

    public void setCompletedOrders(Integer completedOrders) {
        this.completedOrders = completedOrders;
    }

    public Integer getCancelledOrders() {
        return cancelledOrders;
    }

    public void setCancelledOrders(Integer cancelledOrders) {
        this.cancelledOrders = cancelledOrders;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public List<StaffStatVO> getStaffStats() {
        return staffStats;
    }

    public void setStaffStats(List<StaffStatVO> staffStats) {
        this.staffStats = staffStats;
    }
}
