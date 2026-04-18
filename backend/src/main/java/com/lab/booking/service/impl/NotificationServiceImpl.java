package com.lab.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.booking.dto.notification.NotificationView;
import com.lab.booking.entity.Notification;
import com.lab.booking.enums.NotificationType;
import com.lab.booking.mapper.NotificationMapper;
import com.lab.booking.security.SecurityUtils;
import com.lab.booking.service.NotificationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    @Override
    public void create(Long userId, NotificationType type, String title, String content) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type.name());
        notification.setTitle(title);
        notification.setContent(content);
        notification.setReadFlag(false);
        notificationMapper.insert(notification);
    }

    @Override
    public List<NotificationView> listMine() {
        return notificationMapper.selectList(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, SecurityUtils.currentUserId())
                .orderByDesc(Notification::getCreatedAt))
            .stream()
            .map(item -> {
                NotificationView view = new NotificationView();
                BeanUtils.copyProperties(item, view);
                return view;
            })
            .toList();
    }

    @Override
    public void read(Long id) {
        Notification notification = notificationMapper.selectById(id);
        if (notification == null || !notification.getUserId().equals(SecurityUtils.currentUserId())) {
            return;
        }
        notification.setReadFlag(true);
        notificationMapper.updateById(notification);
    }
}
