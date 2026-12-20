package com.example.nailstudio.vo;

import java.math.BigDecimal;

/**
 * 单个美甲师的统计行：某时间段内完成的订单数和营收
 */
public class StaffStatVO {
    private Integer staffId;
    private String staffName;
    private Integer orderCount;
    private BigDecimal revenue;

    public StaffStatVO() {
    }

    public StaffStatVO(Integer staffId, String staffName, Integer orderCount, BigDecimal revenue) {
        this.staffId = staffId;
        this.staffName = staffName;
        this.orderCount = orderCount;
        this.revenue = revenue;
    }

    public Integer getStaffId() {
        return staffId;
    }

    public void setStaffId(Integer staffId) {
        this.staffId = staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public Integer getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }
}
