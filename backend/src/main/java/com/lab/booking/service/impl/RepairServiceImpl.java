package com.lab.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.booking.common.BizException;
import com.lab.booking.common.ErrorCode;
import com.lab.booking.dto.repair.CreateRepairRequest;
import com.lab.booking.dto.repair.ProcessRepairRequest;
import com.lab.booking.entity.RepairOrder;
import com.lab.booking.entity.User;
import com.lab.booking.enums.NotificationType;
import com.lab.booking.enums.RepairStatus;
import com.lab.booking.mapper.RepairOrderMapper;
import com.lab.booking.mapper.UserMapper;
import com.lab.booking.security.SecurityUtils;
import com.lab.booking.service.NotificationService;
import com.lab.booking.service.RepairService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RepairServiceImpl implements RepairService {

    private final RepairOrderMapper repairOrderMapper;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RepairOrder create(CreateRepairRequest request) {
        RepairOrder order = new RepairOrder();
        order.setReporterId(SecurityUtils.currentUserId());
        order.setEquipmentId(request.getEquipmentId());
        order.setDescription(request.getDescription());
        order.setImageUrl(request.getImageUrl());
        order.setStatus(RepairStatus.REPORTED.name());
        repairOrderMapper.insert(order);
        notifyByRole("TEACHER", "新的报修单", "报修单#" + order.getId() + " 待处理");
        notifyByRole("ADMIN", "新的报修单", "报修单#" + order.getId() + " 待处理");
        return order;
    }

    @Override
    public List<RepairOrder> listAll(String status) {
        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isBlank()) {
            wrapper.eq(RepairOrder::getStatus, status);
        }
        return repairOrderMapper.selectList(wrapper.orderByDesc(RepairOrder::getCreatedAt));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void process(Long id, ProcessRepairRequest request) {
        RepairOrder order = repairOrderMapper.selectById(id);
        if (order == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "报修单不存在");
        }
        RepairStatus status = RepairStatus.valueOf(request.getStatus());
        if (order.getStatus().equals(RepairStatus.CLOSED.name())) {
            throw new BizException(ErrorCode.REPAIR_STATUS_INVALID, "已关闭报修单不允许变更");
        }
        order.setStatus(status.name());
        order.setProcessNote(request.getProcessNote());
        order.setProcessorId(SecurityUtils.currentUserId());
        repairOrderMapper.updateById(order);
        notificationService.create(order.getReporterId(), NotificationType.REPAIR,
            "报修单状态更新", "报修单#" + order.getId() + " 状态已更新为 " + status.name());
    }

    private void notifyByRole(String role, String title, String content) {
        List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>().eq(User::getRole, role));
        for (User user : users) {
            notificationService.create(user.getId(), NotificationType.REPAIR, title, content);
        }
    }
}
