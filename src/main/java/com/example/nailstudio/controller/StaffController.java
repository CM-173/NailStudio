package com.example.nailstudio.controller;

import com.example.nailstudio.common.Result;
import com.example.nailstudio.entity.Staff;
import com.example.nailstudio.exception.BusinessException;
import com.example.nailstudio.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/staff")
public class StaffController {
    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    /** 新增员工 */
    @PostMapping
    public Result<Integer> add(@Valid @RequestBody Staff staff) {
        Integer id = staffService.add(staff);
        return Result.success("新增员工成功", id);
    }

    /** 根据手机号查询员工 */
    @GetMapping("/phone/{phone}")
    public Result<Staff> findByPhone(@PathVariable("phone") String phone) {
        return Result.success(staffService.getByPhone(phone));
    }
}
