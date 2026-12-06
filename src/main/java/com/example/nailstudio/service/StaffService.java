package com.example.nailstudio.service;

import com.example.nailstudio.entity.Staff;
import com.example.nailstudio.exception.BusinessException;
import com.example.nailstudio.mapper.StaffMapper;
import com.example.nailstudio.vo.StaffVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class StaffService {
    private final StaffMapper staffMapper;
    private final PasswordEncoder passwordEncoder;

    public StaffService(StaffMapper staffMapper, PasswordEncoder passwordEncoder) {
        this.staffMapper = staffMapper;
        this.passwordEncoder = passwordEncoder;
    }

    private StaffVO toVO(Staff staff) {
        StaffVO vo = new StaffVO();
        vo.setId(staff.getId());
        vo.setName(staff.getName());
        vo.setPhone(staff.getPhone());
        vo.setRole(staff.getRole());
        vo.setStatus(staff.getStatus());
        vo.setCreateTime(staff.getCreateTime());
        return vo;
    }

    public Integer add(Staff staff) {
        if (staffMapper.findByPhone(staff.getPhone()) != null) {
            throw new BusinessException("该手机号已存在！");
        }
        staff.setPassword(passwordEncoder.encode(staff.getPassword()));
        int rows = staffMapper.insert(staff);
        if (rows != 1) {
            throw new IllegalStateException("insert 影响行数异常：" + rows);
        }
        return staff.getId();
    }

    /**
     * 管理员查询员工，不存在则抛异常
     */
    public StaffVO getByPhone(String phone) {
        Staff staff = staffMapper.findByPhone(phone);
        if (staff == null) {
            throw new BusinessException("该手机号未注册");
        }
        return toVO(staff);
    }
}
