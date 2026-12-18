package com.example.nailstudio.service;

import com.example.nailstudio.entity.Staff;
import com.example.nailstudio.exception.BusinessException;
import com.example.nailstudio.mapper.StaffMapper;
import com.example.nailstudio.util.JwtUtil;
import com.example.nailstudio.vo.LoginVO;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final StaffMapper staffMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(StaffMapper staffMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.staffMapper = staffMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginVO login(String phone, String password) {
        Staff staff = staffMapper.findByPhone(phone);

        if (staff == null) {
            throw new BusinessException("手机号或密码错误", HttpStatus.UNAUTHORIZED);
        }
        if (!passwordEncoder.matches(password, staff.getPassword())) {
            throw new BusinessException("手机号或密码错误", HttpStatus.UNAUTHORIZED);
        }
        boolean disabled = Integer.valueOf(0).equals(staff.getStatus());
        if (disabled) {
            throw new BusinessException("账号已被停用，请联系管理员", HttpStatus.FORBIDDEN);
        }

        String token = jwtUtil.generateToken(staff.getId(), staff.getRole());

        Boolean needChange = staff.getNeedChangePassword() != null && staff.getNeedChangePassword() == 1;
        return new LoginVO(staff.getId(), staff.getName(), staff.getRole(), token, needChange);
    }

    public void updatePassword(Integer staffId, String oldPassword, String newPassword) {
        Staff staff = staffMapper.findById(staffId);
        if (staff == null) {
            throw new BusinessException("该员工不存在", HttpStatus.NOT_FOUND);
        }
        if (!passwordEncoder.matches(oldPassword, staff.getPassword())) {
            throw new BusinessException("旧密码不正确");
        }
        if (oldPassword.equals(newPassword)) {
            throw new BusinessException("新密码不能与旧密码相同");
        }
        String encoded = passwordEncoder.encode(newPassword);
        int rows = staffMapper.updatePassword(staffId, encoded);
        if (rows != 1) {
            throw new IllegalStateException("更新密码失败，影响行数：" + rows);
        }
    }
}
