package com.example.nailstudio.service;

import com.example.nailstudio.constant.StaffConstants;
import com.example.nailstudio.dto.StaffUpdateDTO;
import com.example.nailstudio.entity.Staff;
import com.example.nailstudio.exception.BusinessException;
import com.example.nailstudio.mapper.StaffMapper;
import com.example.nailstudio.vo.StaffVO;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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
            throw new BusinessException("该手机号已存在", HttpStatus.CONFLICT);
        }
        staff.setPassword(passwordEncoder.encode(StaffConstants.INITIAL_PASSWORD));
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
            throw new BusinessException("该手机号未注册", HttpStatus.NOT_FOUND);
        }
        return toVO(staff);
    }

    /**
     * 查询员工列表
     */
    public List<StaffVO> findAll() {
        List<Staff> staffList = staffMapper.findAll();
        List<StaffVO> staffVOList = new ArrayList<>();
        for (Staff staff : staffList) {
            StaffVO staffVO = toVO(staff);
            staffVOList.add(staffVO);
        }
        return staffVOList;
    }

    /**
     * 根据ID查询
     */
    public StaffVO findById(Integer id) {
        Staff staff = staffMapper.findById(id);
        if (staff == null) {
            throw new BusinessException("该员工不存在", HttpStatus.NOT_FOUND);
        }
        return toVO(staff);
    }

    /**
     * 修改员工信息，返回受影响行数
     */
    public void update(Integer id, Integer operatorId, String operatorRole, StaffUpdateDTO dto) {
        boolean isBoss = "boss".equals(operatorRole);
        boolean isSelf = operatorId.equals(id);

        // 权限判断
        if (!isBoss && !isSelf) {
            throw new BusinessException("无权修改其他员工的信息", HttpStatus.FORBIDDEN);
        }
        if (!isBoss && dto.getRole() != null) {
            throw new BusinessException("无权修改角色", HttpStatus.FORBIDDEN);
        }
        if (!isBoss && dto.getStatus() != null) {
            throw new BusinessException("无权修改账号状态", HttpStatus.FORBIDDEN);
        }
        if (isSelf && dto.getStatus() != null && dto.getStatus() == 0) {
            throw new BusinessException("不能停用自己的账号");
        }
        if (isSelf && dto.getRole() != null) {
            throw new BusinessException("不能修改自己的角色");
        }

        if (dto.getName() == null && dto.getPhone() == null && dto.getRole() == null && dto.getStatus() == null) {
            throw new BusinessException("没有需要修改的字段");
        }
        Staff staff = staffMapper.findById(id);
        if (staff == null) {
            throw new BusinessException("该员工不存在", HttpStatus.NOT_FOUND);
        }
        String oldRole = staff.getRole();
        Integer oldStatus = staff.getStatus();
        if (dto.getPhone() != null) {
            Staff exist = staffMapper.findByPhone(dto.getPhone());
            if (exist != null && !exist.getId().equals(id)) {
                throw new BusinessException("该手机号已被其他员工使用", HttpStatus.CONFLICT);
            }
        }
        staff.setName(dto.getName());
        staff.setPhone(dto.getPhone());
        staff.setRole(dto.getRole());
        staff.setStatus(dto.getStatus());

        String newRole = dto.getRole() != null ? dto.getRole() : oldRole;
        Integer newStatus = dto.getStatus() != null ? dto.getStatus() : oldStatus;
        boolean wasActiveBoss = "boss".equals(oldRole) && Integer.valueOf(1).equals(oldStatus);
        boolean isActiveBossAfter = "boss".equals(newRole) && Integer.valueOf(1).equals(newStatus);

        synchronized (this) {
            if (wasActiveBoss && !isActiveBossAfter) {
                int count = staffMapper.countActiveBoss();
                if (count == 1) {
                    throw new BusinessException("不能停用或降级最后一个老板");
                }
            }
            int rows = staffMapper.update(staff);
            if (rows != 1) {
                throw new IllegalStateException("update 影响行数异常：" + rows);
            }
        }
    }

    /**
     * 停用 / 启用员工（只有 boss 能调，Controller 上 @RequireRole("boss")）
     * 规则：不能停用自己；不能停用最后一个在职老板；状态只能是 0 或 1
     */
    public void updateStatus(Integer id, Integer status, Integer operatorId) {
        Staff staff = staffMapper.findById(id);
        if (staff == null) {
            throw new BusinessException("该员工不存在", HttpStatus.NOT_FOUND);
        }
        if (status == 0) {
            if (id.equals(operatorId)) {
                throw new BusinessException("不能停用自己的账号");
            }
            // 要停用的如果是在职老板，检查停完还剩几个老板
            boolean targetIsActiveBoss = "boss".equals(staff.getRole())
                    && Integer.valueOf(1).equals(staff.getStatus());
            if (targetIsActiveBoss) {
                synchronized (this) {
                    if (staffMapper.countActiveBoss() <= 1) {
                        throw new BusinessException("不能停用最后一个在职老板");
                    }
                    Staff update = new Staff();
                    update.setId(id);
                    update.setStatus(0);
                    int rows = staffMapper.update(update);
                    if (rows != 1) {
                        throw new IllegalStateException("update 影响行数异常：" + rows);
                    }
                }
                return;
            }
        }
        Staff update = new Staff();
        update.setId(id);
        update.setStatus(status);
        int rows = staffMapper.update(update);
        if (rows != 1) {
            throw new IllegalStateException("update 影响行数异常：" + rows);
        }
    }
}
