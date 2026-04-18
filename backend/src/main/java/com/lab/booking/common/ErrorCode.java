package com.lab.booking.common;

import lombok.Getter;

@Getter
public enum ErrorCode {
    PARAM_INVALID(40001, "参数错误"),
    UNAUTHORIZED(40101, "未登录或登录已失效"),
    FORBIDDEN(40301, "无权限访问"),
    USERNAME_EXISTS(40011, "用户名已存在"),
    USER_NOT_FOUND(40411, "用户不存在"),
    PASSWORD_ERROR(40012, "用户名或密码错误"),
    RESERVATION_CONFLICT(40901, "预约冲突"),
    RESERVATION_STATUS_INVALID(40902, "预约状态不允许当前操作"),
    CHECKIN_TOKEN_EXPIRED(40911, "签到码已失效"),
    CHECKIN_TOKEN_INVALID(40912, "签到码无效"),
    REPAIR_STATUS_INVALID(40921, "报修状态不允许当前操作"),
    RESOURCE_NOT_FOUND(40401, "资源不存在"),
    SYSTEM_ERROR(50000, "系统异常");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
