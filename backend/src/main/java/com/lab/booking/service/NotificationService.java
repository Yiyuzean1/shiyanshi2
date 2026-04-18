package com.lab.booking.service;

import com.lab.booking.dto.notification.NotificationView;
import com.lab.booking.enums.NotificationType;
import java.util.List;

public interface NotificationService {
    void create(Long userId, NotificationType type, String title, String content);
    List<NotificationView> listMine();
    void read(Long id);
}
