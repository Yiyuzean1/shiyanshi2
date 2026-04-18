package com.lab.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.booking.dto.maintenance.CreateMaintenanceRequest;
import com.lab.booking.dto.maintenance.MaintenanceView;
import com.lab.booking.entity.Equipment;
import com.lab.booking.entity.MaintenanceRecord;
import com.lab.booking.entity.User;
import com.lab.booking.mapper.EquipmentMapper;
import com.lab.booking.mapper.MaintenanceRecordMapper;
import com.lab.booking.mapper.UserMapper;
import com.lab.booking.security.SecurityUtils;
import com.lab.booking.service.MaintenanceService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MaintenanceServiceImpl implements MaintenanceService {

    private final MaintenanceRecordMapper maintenanceRecordMapper;
    private final EquipmentMapper equipmentMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MaintenanceView create(CreateMaintenanceRequest request) {
        MaintenanceRecord record = new MaintenanceRecord();
        record.setEquipmentId(request.getEquipmentId());
        record.setMaintainerId(SecurityUtils.currentUserId());
        record.setMaintenanceDate(request.getMaintenanceDate());
        record.setNextMaintenanceDate(request.getNextMaintenanceDate());
        record.setContent(request.getContent());
        record.setStatus(request.getStatus() == null || request.getStatus().isBlank() ? "PENDING" : request.getStatus());
        maintenanceRecordMapper.insert(record);
        return toView(record);
    }

    @Override
    public List<MaintenanceView> list(Long equipmentId, String status) {
        LambdaQueryWrapper<MaintenanceRecord> wrapper = new LambdaQueryWrapper<MaintenanceRecord>()
            .orderByDesc(MaintenanceRecord::getMaintenanceDate);
        if (equipmentId != null) {
            wrapper.eq(MaintenanceRecord::getEquipmentId, equipmentId);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(MaintenanceRecord::getStatus, status);
        }
        return maintenanceRecordMapper.selectList(wrapper).stream().map(this::toView).toList();
    }

    @Override
    public void updateStatus(Long id, String status) {
        MaintenanceRecord record = maintenanceRecordMapper.selectById(id);
        if (record == null) {
            return;
        }
        record.setStatus(status);
        maintenanceRecordMapper.updateById(record);
    }

    private MaintenanceView toView(MaintenanceRecord record) {
        MaintenanceView view = new MaintenanceView();
        view.setId(record.getId());
        view.setEquipmentId(record.getEquipmentId());
        Equipment equipment = equipmentMapper.selectById(record.getEquipmentId());
        view.setEquipmentName(equipment == null ? "" : equipment.getName());
        view.setMaintainerId(record.getMaintainerId());
        User maintainer = userMapper.selectById(record.getMaintainerId());
        view.setMaintainerName(maintainer == null ? "" : maintainer.getUsername());
        view.setMaintenanceDate(record.getMaintenanceDate());
        view.setNextMaintenanceDate(record.getNextMaintenanceDate());
        view.setContent(record.getContent());
        view.setStatus(record.getStatus());
        view.setCreatedAt(record.getCreatedAt());
        return view;
    }
}
