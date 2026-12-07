package com.example.nailstudio.controller;

import com.example.nailstudio.common.Result;
import com.example.nailstudio.dto.StaffUpdateDTO;
import com.example.nailstudio.entity.Staff;
import com.example.nailstudio.vo.StaffVO;
import com.example.nailstudio.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/staff")
public class StaffController {
    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    /**
     * 新增员工
     */
    @PostMapping
    public Result<Integer> add(@Valid @RequestBody Staff staff) {
        Integer id = staffService.add(staff);
        return Result.success("新增员工成功", id);
    }

    /**
     * 根据手机号查询员工
     */
    @GetMapping("/phone/{phone}")
    public Result<StaffVO> findByPhone(@PathVariable("phone") String phone) {
        return Result.success(staffService.getByPhone(phone));
    }

    /**
     * 查询所有员工
     */
    @GetMapping
    public Result<List<StaffVO>> findAll() {
        return Result.success(staffService.findAll());
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<StaffVO> findById(@PathVariable("id") Integer id) {
        return Result.success(staffService.findById(id));
    }

    /**
     * 修改员工信息，返回受影响行数
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable("id") Integer id, @Valid @RequestBody StaffUpdateDTO dto) {
        staffService.update(id, dto);
        return Result.success(null);
    }
}
