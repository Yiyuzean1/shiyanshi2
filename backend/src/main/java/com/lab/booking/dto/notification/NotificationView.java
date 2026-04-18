package com.lab.booking.dto.notification;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class NotificationView {
    private Long id;
    private String type;
    private String title;
    private String content;
    private Boolean readFlag;
    private LocalDateTime createdAt;
}
