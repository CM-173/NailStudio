package com.example.nailstudio.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 员工实体
 */
public class Staff {
    private Integer id;

    @NotBlank(message = "员工姓名不能为空")
    private String name;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Size(min = 6, max = 20, message = "密码长度必须是6-20位")
    private String password;

    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "^(boss|employee)$", message = "角色只能是boss或employee")
    private String role;

    /**
     * 状态：1 = 正常，0 = 停用。
     * 停用的员工不可登录、不参与排班，但保留历史数据。
     */
    private Integer status;

    private LocalDateTime createTime;

    /**
     * 是否需要修改密码：1 = 需要（仍在使用初始密码），0 = 已修改
     */
    private Integer needChangePassword;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public Integer getNeedChangePassword() {
        return needChangePassword;
    }

    public void setNeedChangePassword(Integer needChangePassword) {
        this.needChangePassword = needChangePassword;
    }
}
