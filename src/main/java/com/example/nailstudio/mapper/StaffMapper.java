package com.example.nailstudio.mapper;

import com.example.nailstudio.entity.Staff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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
}