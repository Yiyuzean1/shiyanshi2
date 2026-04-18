package com.lab.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.lab.booking.common.BizException;
import com.lab.booking.common.ErrorCode;
import com.lab.booking.dto.checkin.CheckinTokenResponse;
import com.lab.booking.entity.CheckinRecord;
import com.lab.booking.entity.CheckinToken;
import com.lab.booking.entity.Equipment;
import com.lab.booking.entity.EquipmentSet;
import com.lab.booking.entity.Lab;
import com.lab.booking.entity.Reservation;
import com.lab.booking.entity.ReservationItem;
import com.lab.booking.entity.User;
import com.lab.booking.enums.NotificationType;
import com.lab.booking.enums.ReservationStatus;
import com.lab.booking.mapper.CheckinRecordMapper;
import com.lab.booking.mapper.CheckinTokenMapper;
import com.lab.booking.mapper.EquipmentMapper;
import com.lab.booking.mapper.EquipmentSetMapper;
import com.lab.booking.mapper.LabMapper;
import com.lab.booking.mapper.ReservationMapper;
import com.lab.booking.mapper.ReservationItemMapper;
import com.lab.booking.mapper.UserMapper;
import com.lab.booking.security.LoginUser;
import com.lab.booking.security.SecurityUtils;
import com.lab.booking.service.CheckinService;
import com.lab.booking.service.NotificationService;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class CheckinServiceImpl implements CheckinService {

    private final CheckinTokenMapper checkinTokenMapper;
    private final CheckinRecordMapper checkinRecordMapper;
    private final ReservationMapper reservationMapper;
    private final ReservationItemMapper reservationItemMapper;
    private final EquipmentMapper equipmentMapper;
    private final EquipmentSetMapper equipmentSetMapper;
    private final LabMapper labMapper;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    @Value("${app.checkin.link-prefix:http://localhost:8080/api/checkin/qr/}")
    private String checkinLinkPrefix;
    @Value("${app.checkin.record-view-prefix:http://localhost:8080/api/checkin/record/view/}")
    private String checkinRecordViewPrefix;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinTokenResponse createToken(Long reservationId) {
        Long userId = SecurityUtils.currentUserId();
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null || !reservation.getStudentId().equals(userId)) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "预约不存在");
        }
        if (!ReservationStatus.APPROVED.name().equals(reservation.getStatus())) {
            throw new BizException(ErrorCode.RESERVATION_STATUS_INVALID, "仅已通过预约可签到");
        }
        if (hasCheckedIn(reservationId, userId)) {
            throw new BizException(ErrorCode.RESERVATION_STATUS_INVALID, "该预约已签到，请勿重复签到");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        CheckinToken entity = new CheckinToken();
        entity.setReservationId(reservationId);
        entity.setStudentId(userId);
        entity.setToken(token);
        entity.setUsed(false);
        entity.setExpireAt(LocalDateTime.now().plusMinutes(5));
        checkinTokenMapper.insert(entity);
        String link = buildScanLink(token);
        return CheckinTokenResponse.builder()
            .token(token)
            .expireAt(entity.getExpireAt())
            .qrLink(link)
            .qrBase64(generateQrBase64(link))
            .build();
    }

    @Override
    public Map<String, Object> readToken(String token) {
        CheckinToken entity = checkinTokenMapper.selectOne(new LambdaQueryWrapper<CheckinToken>()
            .eq(CheckinToken::getToken, token));
        Map<String, Object> result = new HashMap<>();
        if (entity == null) {
            result.put("valid", false);
            result.put("message", "签到码不存在");
            return result;
        }
        Reservation reservation = reservationMapper.selectById(entity.getReservationId());
        result.put("token", token);
        result.put("reservationId", entity.getReservationId());
        result.put("studentId", entity.getStudentId());
        result.put("expireAt", entity.getExpireAt());
        result.put("used", Boolean.TRUE.equals(entity.getUsed()));
        if (reservation != null) {
            result.put("reservationDate", reservation.getReservationDate());
            result.put("startSlot", reservation.getStartSlot());
            result.put("endSlot", reservation.getEndSlot());
            result.put("reservationName", buildReservationName(reservation, new HashMap<>(), new HashMap<>(), new HashMap<>()));
        }
        User student = userMapper.selectById(entity.getStudentId());
        if (student != null) {
            result.put("studentName", student.getUsername());
        }
        CheckinRecord latestRecord = getLatestRecord(entity.getReservationId(), entity.getStudentId());
        if (latestRecord != null) {
            result.put("checkinTime", latestRecord.getCheckinTime());
            result.put("checkinMethod", latestRecord.getCheckinMethod());
            result.put("remark", latestRecord.getRemark());
        }
        if (latestRecord != null) {
            result.put("valid", false);
            result.put("message", "已签到");
            return result;
        }
        if (Boolean.TRUE.equals(entity.getUsed())) {
            result.put("valid", false);
            result.put("message", "已签到");
            return result;
        }
        if (entity.getExpireAt().isBefore(LocalDateTime.now())) {
            result.put("valid", false);
            result.put("message", "签到码已过期");
            return result;
        }
        result.put("valid", true);
        result.put("message", "签到码有效");
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(String token) {
        CheckinToken entity = checkinTokenMapper.selectOne(new LambdaQueryWrapper<CheckinToken>()
            .eq(CheckinToken::getToken, token));
        if (entity == null) {
            throw new BizException(ErrorCode.CHECKIN_TOKEN_INVALID);
        }
        if (Boolean.TRUE.equals(entity.getUsed())) {
            throw new BizException(ErrorCode.CHECKIN_TOKEN_INVALID, "签到码已使用");
        }
        if (entity.getExpireAt().isBefore(LocalDateTime.now())) {
            throw new BizException(ErrorCode.CHECKIN_TOKEN_EXPIRED);
        }
        if (hasCheckedIn(entity.getReservationId(), entity.getStudentId())) {
            entity.setUsed(true);
            checkinTokenMapper.updateById(entity);
            throw new BizException(ErrorCode.RESERVATION_STATUS_INVALID, "该预约已签到，请勿重复签到");
        }

        CheckinRecord record = new CheckinRecord();
        record.setReservationId(entity.getReservationId());
        record.setStudentId(entity.getStudentId());
        record.setCheckinMethod("NORMAL");
        record.setRemark("正常签到");
        checkinRecordMapper.insert(record);

        entity.setUsed(true);
        checkinTokenMapper.updateById(entity);

        notificationService.create(entity.getStudentId(), NotificationType.CHECKIN,
            "签到成功", "预约#" + entity.getReservationId() + " 已完成签到");
    }

    @Override
    public List<Map<String, Object>> listRecords(Long reservationId, LocalDateTime startTime, LocalDateTime endTime) {
        LoginUser user = SecurityUtils.currentUser();
        LambdaQueryWrapper<CheckinRecord> wrapper = new LambdaQueryWrapper<>();
        if ("STUDENT".equals(user.getRole())) {
            wrapper.eq(CheckinRecord::getStudentId, user.getId());
        }
        if (reservationId != null) {
            wrapper.eq(CheckinRecord::getReservationId, reservationId);
        }
        if (startTime != null) {
            wrapper.ge(CheckinRecord::getCheckinTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(CheckinRecord::getCheckinTime, endTime);
        }
        Map<Long, Reservation> reservationCache = new HashMap<>();
        Map<Long, User> userCache = new HashMap<>();
        Map<Long, String> labNameCache = new HashMap<>();
        Map<Long, String> setNameCache = new HashMap<>();
        Map<Long, String> equipmentNameCache = new HashMap<>();
        return checkinRecordMapper.selectList(wrapper.orderByDesc(CheckinRecord::getCheckinTime))
            .stream()
            .map(item -> {
                Map<String, Object> map = new HashMap<>();
                Reservation reservation = reservationCache.computeIfAbsent(item.getReservationId(), reservationMapper::selectById);
                User student = userCache.computeIfAbsent(item.getStudentId(), userMapper::selectById);
                map.put("id", item.getId());
                map.put("reservationId", item.getReservationId());
                map.put("reservationName", buildReservationName(reservation, labNameCache, setNameCache, equipmentNameCache));
                map.put("studentId", item.getStudentId());
                map.put("studentName", student == null ? "-" : student.getUsername());
                map.put("checkinTime", item.getCheckinTime());
                map.put("checkinMethod", item.getCheckinMethod());
                map.put("remark", item.getRemark());
                return map;
            })
            .toList();
    }

    @Override
    public Map<String, String> recordInfoQr(Long recordId) {
        CheckinRecord record = checkinRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "签到记录不存在");
        }
        LoginUser user = SecurityUtils.currentUser();
        if ("STUDENT".equals(user.getRole()) && !record.getStudentId().equals(user.getId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "无权查看该签到记录");
        }
        String link = buildRecordViewLink(recordId);
        Map<String, String> map = new HashMap<>();
        map.put("link", link);
        map.put("qrBase64", generateQrBase64(link));
        return map;
    }

    @Override
    public Map<String, Object> recordInfo(Long recordId) {
        CheckinRecord record = checkinRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "签到记录不存在");
        }
        Reservation reservation = reservationMapper.selectById(record.getReservationId());
        User student = userMapper.selectById(record.getStudentId());
        Map<String, Object> map = new HashMap<>();
        map.put("id", record.getId());
        map.put("reservationId", record.getReservationId());
        map.put("reservationName", buildReservationName(reservation, new HashMap<>(), new HashMap<>(), new HashMap<>()));
        map.put("studentId", record.getStudentId());
        map.put("studentName", student == null ? "-" : student.getUsername());
        map.put("checkinTime", record.getCheckinTime());
        map.put("checkinMethod", record.getCheckinMethod());
        map.put("remark", record.getRemark());
        if (reservation != null) {
            map.put("reservationDate", reservation.getReservationDate());
            map.put("startSlot", reservation.getStartSlot());
            map.put("endSlot", reservation.getEndSlot());
        }
        map.put("message", "签到信息");
        map.put("valid", false);
        return map;
    }

    private String generateQrBase64(String content) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, 280, 280);
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", os);
            return Base64.getEncoder().encodeToString(os.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("二维码生成失败", e);
        }
    }

    private String buildScanLink(String token) {
        String base = (checkinLinkPrefix == null || checkinLinkPrefix.isBlank())
            ? "http://localhost:8080/api/checkin/qr/"
            : checkinLinkPrefix;
        String url = base.endsWith("/") ? base + token : base + "/" + token;
        if (url.contains("autoConfirm=")) {
            return url;
        }
        return url + (url.contains("?") ? "&" : "?") + "autoConfirm=true";
    }

    private String buildRecordViewLink(Long recordId) {
        String base = StringUtils.hasText(checkinRecordViewPrefix)
            ? checkinRecordViewPrefix
            : "http://localhost:8080/api/checkin/record/view/";
        return base.endsWith("/") ? base + recordId : base + "/" + recordId;
    }

    private String buildReservationName(Reservation reservation,
                                        Map<Long, String> labNameCache,
                                        Map<Long, String> setNameCache,
                                        Map<Long, String> equipmentNameCache) {
        if (reservation == null) {
            return "-";
        }
        String period = "第" + reservation.getStartSlot() + "-" + reservation.getEndSlot() + "节";
        String date = reservation.getReservationDate() == null ? "-" : reservation.getReservationDate().toString();
        String type = reservation.getReservationType();
        if ("LAB".equals(type)) {
            String labName = getLabName(reservation.getLabId(), labNameCache);
            return "实验室：" + labName + "（" + date + " " + period + "）";
        }
        if ("EQUIPMENT_SET".equals(type)) {
            String setName = getEquipmentSetName(reservation.getEquipmentSetId(), setNameCache);
            return "套组：" + setName + "（" + date + " " + period + "）";
        }
        List<String> equipmentNames = getEquipmentNames(reservation.getId(), equipmentNameCache);
        if (equipmentNames.isEmpty()) {
            return "设备预约（" + date + " " + period + "）";
        }
        String nameText = equipmentNames.size() > 3
            ? String.join("、", equipmentNames.subList(0, 3)) + " 等" + equipmentNames.size() + "台"
            : String.join("、", equipmentNames);
        return "设备：" + nameText + "（" + date + " " + period + "）";
    }

    private String getLabName(Long labId, Map<Long, String> cache) {
        if (labId == null) {
            return "未指定实验室";
        }
        return cache.computeIfAbsent(labId, id -> {
            Lab lab = labMapper.selectById(id);
            return lab == null ? "实验室#" + id : lab.getName();
        });
    }

    private String getEquipmentSetName(Long setId, Map<Long, String> cache) {
        if (setId == null) {
            return "未指定套组";
        }
        return cache.computeIfAbsent(setId, id -> {
            EquipmentSet set = equipmentSetMapper.selectById(id);
            return set == null ? "套组#" + id : set.getName();
        });
    }

    private List<String> getEquipmentNames(Long reservationId, Map<Long, String> equipmentNameCache) {
        if (reservationId == null) {
            return List.of();
        }
        List<ReservationItem> items = reservationItemMapper.selectList(new LambdaQueryWrapper<ReservationItem>()
            .eq(ReservationItem::getReservationId, reservationId));
        if (items.isEmpty()) {
            return List.of();
        }
        List<String> names = new ArrayList<>();
        for (ReservationItem item : items) {
            Long equipmentId = item.getEquipmentId();
            if (equipmentId == null) {
                continue;
            }
            String name = equipmentNameCache.computeIfAbsent(equipmentId, id -> {
                Equipment equipment = equipmentMapper.selectById(id);
                return equipment == null ? "设备#" + id : equipment.getName();
            });
            names.add(name);
        }
        return names;
    }

    private boolean hasCheckedIn(Long reservationId, Long studentId) {
        return getLatestRecord(reservationId, studentId) != null;
    }

    private CheckinRecord getLatestRecord(Long reservationId, Long studentId) {
        return checkinRecordMapper.selectOne(new LambdaQueryWrapper<CheckinRecord>()
            .eq(CheckinRecord::getReservationId, reservationId)
            .eq(CheckinRecord::getStudentId, studentId)
            .orderByDesc(CheckinRecord::getCheckinTime)
            .last("limit 1"));
    }
}
