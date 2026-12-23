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
    private final LoginAttemptService loginAttemptService;

    public AuthService(StaffMapper staffMapper, PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil, LoginAttemptService loginAttemptService) {
        this.staffMapper = staffMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.loginAttemptService = loginAttemptService;
    }

    public LoginVO login(String phone, String password) {
        // 连续失败 5 次锁定 15 分钟，防止暴力猜密码
        long locked = loginAttemptService.lockedSeconds(phone);
        if (locked > 0) {
            long minutes = (locked + 59) / 60;
            throw new BusinessException("密码错误次数过多，请 " + minutes + " 分钟后再试", HttpStatus.TOO_MANY_REQUESTS);
        }

        Staff staff = staffMapper.findByPhone(phone);
        if (staff == null || !passwordEncoder.matches(password, staff.getPassword())) {
            // 手机号不存在也按失败计数，避免被用来探测哪些手机号注册过
            loginAttemptService.recordFailure(phone);
            throw new BusinessException("手机号或密码错误", HttpStatus.UNAUTHORIZED);
        }
        boolean disabled = Integer.valueOf(0).equals(staff.getStatus());
        if (disabled) {
            throw new BusinessException("账号已被停用，请联系管理员", HttpStatus.FORBIDDEN);
        }
        loginAttemptService.reset(phone);

        String token = jwtUtil.generateToken(staff.getId(), staff.getRole());

        Boolean needChange = staff.getNeedChangePassword() != null && staff.getNeedChangePassword() == 1;
        return new LoginVO(staff.getId(), staff.getName(), staff.getRole(), token, needChange);
    }

    /**
     * 新密码强度要求：8～20 位，必须同时包含字母和数字，且不能是两个相同字符以上重复的简单密码。
     */
    private void checkPasswordStrength(String newPassword) {
        if (newPassword == null || newPassword.length() < 8 || newPassword.length() > 20) {
            throw new BusinessException("新密码长度必须在 8～20 位之间");
        }
        boolean hasLetter = newPassword.chars().anyMatch(Character::isLetter);
        boolean hasDigit = newPassword.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw new BusinessException("新密码必须同时包含字母和数字");
        }
        if (newPassword.matches("(\\d)\\1{2,}.*") || newPassword.matches(".*(.)\\1{3,}.*")) {
            throw new BusinessException("新密码不能连续重复太多个相同字符");
        }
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
        checkPasswordStrength(newPassword);
        String encoded = passwordEncoder.encode(newPassword);
        int rows = staffMapper.updatePassword(staffId, encoded);
        if (rows != 1) {
            throw new IllegalStateException("更新密码失败，影响行数：" + rows);
        }
    }
}
