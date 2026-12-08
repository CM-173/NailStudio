package com.example.nailstudio.vo;

/**
 * 登录成功后返回给前端的信息，不含密码
 */
public class LoginVO {
    private Integer id;
    private String name;
    private String role;
    private String token;
    private Boolean needChangePassword;

    public LoginVO() {
    }

    public LoginVO(Integer id, String name, String role, String token, Boolean needChangePassword) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.token = token;
        this.needChangePassword = needChangePassword;
    }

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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Boolean getNeedChangePassword() {
        return needChangePassword;
    }

    public void setNeedChangePassword(Boolean needChangePassword) {
        this.needChangePassword = needChangePassword;
    }
}
