package com.example.nailstudio.controller;

import com.example.nailstudio.common.Result;
import com.example.nailstudio.dto.LoginDTO;
import com.example.nailstudio.dto.PasswordDTO;
import com.example.nailstudio.service.AuthService;
import com.example.nailstudio.vo.LoginVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO loginVO = authService.login(dto.getPhone(), dto.getPassword());
        return Result.success(loginVO);
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestAttribute("staffId") Integer staffId,
                                       @Valid @RequestBody PasswordDTO dto) {
        authService.updatePassword(staffId, dto.getOldPassword(), dto.getNewPassword());
        return Result.success();
    }
}