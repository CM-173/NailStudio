package com.example.nailstudio.mapper;

import com.example.nailstudio.entity.Staff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StaffMapper {

    /**
     * 根据手机号查询员工
     */
    Staff findByPhone(@Param("phone") String phone);

    /**
     * 新增员工，返回受影响行数
     */
    int insert(Staff staff);

    /**
     * 查询员工列表
     */
    List<Staff> findAll();

    /**
     * 根据ID查询
     */
    Staff findById(@Param("id") Integer id);

    /**
     * 查询有效 boss 数量（角色 boss 且状态在职）
     */
    int countActiveBoss();

    /**
     * 修改员工信息，返回受影响行数
     */
    int update(Staff staff);

    /**
     * 初始密码修改，返回受影响行数
     */
    int updatePassword(@Param("id") Integer id, @Param("password") String password);
}