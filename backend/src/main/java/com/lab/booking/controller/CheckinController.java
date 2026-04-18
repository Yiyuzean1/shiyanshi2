package com.lab.booking.controller;

import com.lab.booking.common.ApiResponse;
import com.lab.booking.common.BizException;
import com.lab.booking.dto.checkin.CheckinTokenResponse;
import com.lab.booking.dto.checkin.ConfirmCheckinRequest;
import com.lab.booking.dto.checkin.CreateCheckinTokenRequest;
import com.lab.booking.service.CheckinService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/checkin")
@RequiredArgsConstructor
public class CheckinController {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CheckinService checkinService;

    @PostMapping("/token")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<CheckinTokenResponse> createToken(@Valid @RequestBody CreateCheckinTokenRequest request) {
        return ApiResponse.ok(checkinService.createToken(request.getReservationId()));
    }

    @GetMapping(value = "/qr/{token}", produces = MediaType.TEXT_HTML_VALUE)
    public String scanPage(@PathVariable String token, @RequestParam(defaultValue = "false") boolean autoConfirm) {
        Map<String, Object> data = checkinService.readToken(token);
        String status;
        if (Boolean.TRUE.equals(data.get("valid")) && autoConfirm) {
            try {
                checkinService.confirm(token);
                status = "签到成功";
            } catch (BizException ex) {
                status = ex.getMessage();
            }
            data = checkinService.readToken(token);
        } else {
            status = String.valueOf(data.get("message"));
        }
        return """
            <html><head><meta charset="UTF-8"><title>签到信息</title></head>
            <body style="font-family:Arial,sans-serif;padding:24px;background:#f8f9fb;color:#24303f;">
            <div style="max-width:560px;margin:20px auto;background:#fff;border:1px solid #e4ebf2;border-radius:14px;padding:20px;box-shadow:0 10px 24px rgba(46,72,97,.08);">
            <h2 style="margin:0 0 16px;">高校实验室签到信息</h2>
            <p><strong>签到码：</strong>%s</p>
            <p><strong>状态：</strong>%s</p>
            <p><strong>预约ID：</strong>%s</p>
            <p><strong>预约名称：</strong>%s</p>
            <p><strong>学生ID：</strong>%s</p>
            <p><strong>学生姓名：</strong>%s</p>
            <p><strong>预约日期：</strong>%s</p>
            <p><strong>课时：</strong>第%s节 至 第%s节</p>
            <p><strong>签到时间：</strong>%s</p>
            <p><strong>签到方式：</strong>%s</p>
            <p><strong>备注：</strong>%s</p>
            </div>
            </body></html>
            """.formatted(
            token,
            status,
            toText(data.get("reservationId")),
            toText(data.get("reservationName")),
            toText(data.get("studentId")),
            toText(data.get("studentName")),
            formatDate(data.get("reservationDate")),
            toText(data.get("startSlot")),
            toText(data.get("endSlot")),
            formatDateTime(data.get("checkinTime")),
            formatCheckinMethod(data.get("checkinMethod")),
            toText(data.get("remark"))
        );
    }

    @GetMapping("/record/{id}/qr")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<Map<String, String>> recordQr(@PathVariable Long id) {
        return ApiResponse.ok(checkinService.recordInfoQr(id));
    }

    @GetMapping(value = "/record/view/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String recordViewPage(@PathVariable Long id) {
        Map<String, Object> data;
        try {
            data = checkinService.recordInfo(id);
        } catch (BizException ex) {
            return """
                <html><head><meta charset="UTF-8"><title>签到信息</title></head>
                <body style="font-family:Arial,sans-serif;padding:24px;background:#f8f9fb;color:#24303f;">
                <div style="max-width:560px;margin:20px auto;background:#fff;border:1px solid #e4ebf2;border-radius:14px;padding:20px;">
                <h2 style="margin:0 0 12px;">签到信息</h2>
                <p><strong>状态：</strong>%s</p>
                </div></body></html>
                """.formatted(ex.getMessage());
        }
        return """
            <html><head><meta charset="UTF-8"><title>签到信息</title></head>
            <body style="font-family:Arial,sans-serif;padding:24px;background:#f8f9fb;color:#24303f;">
            <div style="max-width:560px;margin:20px auto;background:#fff;border:1px solid #e4ebf2;border-radius:14px;padding:20px;box-shadow:0 10px 24px rgba(46,72,97,.08);">
            <h2 style="margin:0 0 16px;">高校实验室签到信息</h2>
            <p><strong>记录ID：</strong>%s</p>
            <p><strong>预约名称：</strong>%s</p>
            <p><strong>学生姓名：</strong>%s</p>
            <p><strong>签到时间：</strong>%s</p>
            <p><strong>签到方式：</strong>%s</p>
            <p><strong>备注：</strong>%s</p>
            </div></body></html>
            """.formatted(
            toText(data.get("id")),
            toText(data.get("reservationName")),
            toText(data.get("studentName")),
            formatDateTime(data.get("checkinTime")),
            formatCheckinMethod(data.get("checkinMethod")),
            toText(data.get("remark"))
        );
    }

    @PostMapping("/confirm")
    public ApiResponse<Void> confirm(@Valid @RequestBody ConfirmCheckinRequest request) {
        checkinService.confirm(request.getToken());
        return ApiResponse.ok("签到成功", null);
    }

    @GetMapping("/records")
    public ApiResponse<List<Map<String, Object>>> records(@RequestParam(required = false) Long reservationId,
                                                          @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
                                                          @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return ApiResponse.ok(checkinService.listRecords(reservationId, startTime, endTime));
    }

    private String toText(Object value) {
        return value == null ? "-" : String.valueOf(value);
    }

    private String formatDate(Object value) {
        if (value instanceof LocalDate localDate) {
            return localDate.format(DATE_FORMATTER);
        }
        return toText(value);
    }

    private String formatDateTime(Object value) {
        if (value instanceof LocalDateTime localDateTime) {
            return localDateTime.format(DATE_TIME_FORMATTER);
        }
        return toText(value);
    }

    private String formatCheckinMethod(Object value) {
        String text = toText(value);
        if ("NORMAL".equals(text)) {
            return "正常签到";
        }
        if ("QR".equals(text)) {
            return "扫码签到";
        }
        return text;
    }
}
