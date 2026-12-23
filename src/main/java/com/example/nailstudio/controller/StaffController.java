package com.example.nailstudio.controller;

import com.example.nailstudio.annotation.RequireRole;
import com.example.nailstudio.common.Result;
import com.example.nailstudio.dto.StaffStatusDTO;
import com.example.nailstudio.dto.StaffUpdateDTO;
import com.example.nailstudio.entity.Staff;
import com.example.nailstudio.vo.StaffVO;
import com.example.nailstudio.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequireRole("boss")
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
     * 查询所有员工（老板）
     */
    @GetMapping
    public Result<List<StaffVO>> findAll() {
        return Result.success(staffService.findAll());
    }

    /**
     * 所有登录用户（含员工）都能调：只返回 id、name、role、status，用于显示/选择美甲师名字
     */
    @RequireRole({"boss", "employee"})
    @GetMapping("/list")
    public Result<List<StaffVO>> listForAll() {
        List<StaffVO> safe = new java.util.ArrayList<>();
        for (StaffVO s : staffService.findAll()) {
            StaffVO v = new StaffVO();
            v.setId(s.getId());
            v.setName(s.getName());
            v.setRole(s.getRole());
            v.setStatus(s.getStatus());
            safe.add(v);
        }
        return Result.success(safe);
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
    @RequireRole({"boss", "employee"})
    public Result<Void> update(@PathVariable("id") Integer id,
                               @RequestAttribute("staffId") Integer operatorId,
                               @RequestAttribute("role") String operatorRole,
                               @Valid @RequestBody StaffUpdateDTO dto) {
        staffService.update(id, operatorId, operatorRole, dto);
        return Result.success(null);
    }

    /**
     * 停用 / 启用员工（status: 0 停用，1 启用），只有老板能调
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable("id") Integer id,
                                     @RequestAttribute("staffId") Integer operatorId,
                                     @Valid @RequestBody StaffStatusDTO dto) {
        staffService.updateStatus(id, dto.getStatus(), operatorId);
        return Result.success(null);
    }
}
