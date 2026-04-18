package com.lab.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.booking.common.BizException;
import com.lab.booking.common.ErrorCode;
import com.lab.booking.dto.reservation.ApproveReservationRequest;
import com.lab.booking.dto.reservation.ConflictCheckResult;
import com.lab.booking.dto.reservation.CreateReservationRequest;
import com.lab.booking.dto.reservation.ReservationView;
import com.lab.booking.entity.ApprovalRecord;
import com.lab.booking.entity.EquipmentSetItem;
import com.lab.booking.entity.Lab;
import com.lab.booking.entity.Reservation;
import com.lab.booking.entity.ReservationItem;
import com.lab.booking.entity.User;
import com.lab.booking.enums.NotificationType;
import com.lab.booking.enums.ReservationStatus;
import com.lab.booking.enums.ReservationType;
import com.lab.booking.mapper.ApprovalRecordMapper;
import com.lab.booking.mapper.EquipmentSetItemMapper;
import com.lab.booking.mapper.LabMapper;
import com.lab.booking.mapper.ReservationItemMapper;
import com.lab.booking.mapper.ReservationMapper;
import com.lab.booking.mapper.UserMapper;
import com.lab.booking.security.LoginUser;
import com.lab.booking.security.SecurityUtils;
import com.lab.booking.service.NotificationService;
import com.lab.booking.service.ReservationService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {
    private static final Map<Integer, String> PERIOD_TIMES = Map.ofEntries(
        Map.entry(1, "08:00-08:45"),
        Map.entry(2, "08:55-09:40"),
        Map.entry(3, "10:05-10:50"),
        Map.entry(4, "11:00-11:45"),
        Map.entry(5, "13:20-14:05"),
        Map.entry(6, "14:10-14:55"),
        Map.entry(7, "15:15-16:00"),
        Map.entry(8, "16:05-16:50"),
        Map.entry(9, "18:00-18:45"),
        Map.entry(10, "18:55-19:40"),
        Map.entry(11, "19:50-20:35"),
        Map.entry(12, "20:40-21:25")
    );

    private final ReservationMapper reservationMapper;
    private final ReservationItemMapper reservationItemMapper;
    private final ApprovalRecordMapper approvalRecordMapper;
    private final LabMapper labMapper;
    private final EquipmentSetItemMapper equipmentSetItemMapper;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReservationView create(CreateReservationRequest request) {
        LoginUser current = SecurityUtils.currentUser();
        ReservationType type = ReservationType.valueOf(request.getReservationType());
        if (request.getStartSlot() >= request.getEndSlot()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "结束时段必须大于开始时段");
        }
        if ("STUDENT".equals(current.getRole()) && type == ReservationType.LAB) {
            throw new BizException(ErrorCode.FORBIDDEN, "学生仅允许预约实验设备");
        }
        validateRequestByType(type, request);
        List<Long> resolvedEquipmentIds = resolveEquipmentIds(type, request);
        validateConflict(type, request, resolvedEquipmentIds);

        Reservation reservation = new Reservation();
        reservation.setStudentId(SecurityUtils.currentUserId());
        reservation.setReservationType(type.name());
        reservation.setLabId(request.getLabId());
        reservation.setEquipmentSetId(request.getEquipmentSetId());
        reservation.setReservationDate(request.getReservationDate());
        reservation.setStartSlot(request.getStartSlot());
        reservation.setEndSlot(request.getEndSlot());
        reservation.setStatus(determineInitialStatus(current.getRole(), type));
        reservation.setReason(request.getReason());
        reservationMapper.insert(reservation);

        if (resolvedEquipmentIds != null) {
            for (Long equipmentId : resolvedEquipmentIds) {
                ReservationItem item = new ReservationItem();
                item.setReservationId(reservation.getId());
                item.setEquipmentId(equipmentId);
                reservationItemMapper.insert(item);
            }
        }
        if (ReservationStatus.PENDING_L2.name().equals(reservation.getStatus())) {
            notifyAdmins("有新的预约待终审", "预约#" + reservation.getId() + " 已提交，请及时处理");
        }
        return toView(reservation);
    }

    @Override
    public List<ReservationView> listMine() {
        return reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStudentId, SecurityUtils.currentUserId())
                .orderByDesc(Reservation::getCreatedAt))
            .stream().map(this::toView).toList();
    }

    @Override
    public List<ReservationView> listPendingL1() {
        return reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, ReservationStatus.PENDING_L1.name())
                .orderByAsc(Reservation::getReservationDate)
                .orderByAsc(Reservation::getStartSlot))
            .stream().map(this::toView).toList();
    }

    @Override
    public List<ReservationView> listPendingL2() {
        return reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, ReservationStatus.PENDING_L2.name())
                .orderByAsc(Reservation::getReservationDate)
                .orderByAsc(Reservation::getStartSlot))
            .stream().map(this::toView).toList();
    }

    @Override
    public List<ReservationView> listAll() {
        return reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .orderByDesc(Reservation::getCreatedAt))
            .stream().map(this::toView).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long reservationId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "预约不存在");
        }
        if (!Objects.equals(reservation.getStudentId(), SecurityUtils.currentUserId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        if (!(ReservationStatus.PENDING_L1.name().equals(reservation.getStatus())
            || ReservationStatus.PENDING_L2.name().equals(reservation.getStatus())
            || ReservationStatus.APPROVED.name().equals(reservation.getStatus()))) {
            throw new BizException(ErrorCode.RESERVATION_STATUS_INVALID);
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = reservation.getReservationDate().atStartOfDay().plusMinutes((reservation.getStartSlot() - 1L) * 60);
        if (!startTime.isAfter(now)) {
            throw new BizException(ErrorCode.RESERVATION_STATUS_INVALID, "已开始的预约不允许取消");
        }
        reservation.setStatus(ReservationStatus.CANCELLED.name());
        reservationMapper.updateById(reservation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveL1(Long reservationId, ApproveReservationRequest request) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        if (!ReservationStatus.PENDING_L1.name().equals(reservation.getStatus())) {
            throw new BizException(ErrorCode.RESERVATION_STATUS_INVALID);
        }
        reservation.setStatus(request.getApproved() ? ReservationStatus.PENDING_L2.name() : ReservationStatus.REJECTED.name());
        reservationMapper.updateById(reservation);

        saveApprovalRecord(reservationId, 1, request.getApproved() ? "APPROVED" : "REJECTED", request.getComment());
        if (request.getApproved()) {
            notifyAdmins("有新的预约待终审", "预约#" + reservation.getId() + " 已通过教师初审，请及时处理");
        } else {
            notificationService.create(reservation.getStudentId(), NotificationType.RESERVATION_REJECT,
                "预约已被教师驳回", "预约#" + reservation.getId() + " 被驳回，原因：" + safeComment(request.getComment()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveL2(Long reservationId, ApproveReservationRequest request) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        if (!ReservationStatus.PENDING_L2.name().equals(reservation.getStatus())) {
            throw new BizException(ErrorCode.RESERVATION_STATUS_INVALID);
        }
        reservation.setStatus(request.getApproved() ? ReservationStatus.APPROVED.name() : ReservationStatus.REJECTED.name());
        reservationMapper.updateById(reservation);
        saveApprovalRecord(reservationId, 2, request.getApproved() ? "APPROVED" : "REJECTED", request.getComment());
        if (request.getApproved()) {
            notificationService.create(reservation.getStudentId(), NotificationType.RESERVATION_APPROVAL,
                "预约终审通过", "预约#" + reservation.getId() + " 已通过终审");
        } else {
            notificationService.create(reservation.getStudentId(), NotificationType.RESERVATION_REJECT,
                "预约终审驳回", "预约#" + reservation.getId() + " 被驳回，原因：" + safeComment(request.getComment()));
        }
    }

    @Override
    public Map<String, List<ReservationView>> kanban() {
        Map<String, List<ReservationView>> board = new HashMap<>();
        board.put("pendingL1", listPendingL1());
        board.put("pendingL2", listPendingL2());
        board.put("done", reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .in(Reservation::getStatus, ReservationStatus.APPROVED.name(), ReservationStatus.REJECTED.name(),
                    ReservationStatus.CANCELLED.name())
                .orderByDesc(Reservation::getUpdatedAt)
                .last("limit 30"))
            .stream().map(this::toView).toList());
        return board;
    }

    @Override
    public ConflictCheckResult checkConflict(CreateReservationRequest request) {
        LoginUser current = SecurityUtils.currentUser();
        ReservationType type = ReservationType.valueOf(request.getReservationType());
        if ("STUDENT".equals(current.getRole()) && type == ReservationType.LAB) {
            return ConflictCheckResult.builder().conflict(true).message("学生仅允许预约实验设备").build();
        }
        validateRequestByType(type, request);
        List<Long> resolvedEquipmentIds = resolveEquipmentIds(type, request);
        try {
            validateConflict(type, request, resolvedEquipmentIds);
            return ConflictCheckResult.builder().conflict(false).message("当前时段可预约").build();
        } catch (BizException ex) {
            if (ex.getCode() == ErrorCode.RESERVATION_CONFLICT.getCode()) {
                return ConflictCheckResult.builder().conflict(true).message(ex.getMessage()).build();
            }
            throw ex;
        }
    }

    private ReservationView toView(Reservation reservation) {
        ReservationView view = new ReservationView();
        view.setId(reservation.getId());
        view.setStudentId(reservation.getStudentId());
        User student = userMapper.selectById(reservation.getStudentId());
        view.setStudentName(student == null ? "" : student.getUsername());
        view.setReservationType(reservation.getReservationType());
        view.setLabId(reservation.getLabId());
        view.setEquipmentSetId(reservation.getEquipmentSetId());
        if (reservation.getLabId() != null) {
            Lab lab = labMapper.selectById(reservation.getLabId());
            view.setLabName(lab == null ? "" : lab.getName());
        }
        view.setReservationDate(reservation.getReservationDate());
        view.setStartSlot(reservation.getStartSlot());
        view.setEndSlot(reservation.getEndSlot());
        view.setStatus(reservation.getStatus());
        view.setReason(reservation.getReason());
        view.setCreatedAt(reservation.getCreatedAt());
        List<Long> equipmentIds = reservationItemMapper.selectList(new LambdaQueryWrapper<ReservationItem>()
                .eq(ReservationItem::getReservationId, reservation.getId()))
            .stream().map(ReservationItem::getEquipmentId).toList();
        view.setEquipmentIds(equipmentIds);
        return view;
    }

    private void validateConflict(ReservationType type, CreateReservationRequest request, List<Long> resolvedEquipmentIds) {
        Set<String> activeStatus = Set.of(ReservationStatus.PENDING_L1.name(), ReservationStatus.PENDING_L2.name(),
            ReservationStatus.APPROVED.name());
        List<Reservation> sameDateReservations = reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
            .eq(Reservation::getReservationDate, request.getReservationDate())
            .in(Reservation::getStatus, activeStatus)
            .and(w -> w.lt(Reservation::getStartSlot, request.getEndSlot())
                .gt(Reservation::getEndSlot, request.getStartSlot())));

        if (type == ReservationType.LAB) {
            boolean labConflict = sameDateReservations.stream()
                .anyMatch(r -> Objects.equals(r.getLabId(), request.getLabId()));
            if (labConflict) {
                throw new BizException(ErrorCode.RESERVATION_CONFLICT,
                    "实验室在 " + request.getReservationDate() + " 第" + request.getStartSlot() + "-" + request.getEndSlot()
                        + "课时(" + periodLabel(request.getStartSlot(), request.getEndSlot()) + ") 已被占用");
            }
            return;
        }

        List<Long> toReserveEquipmentIds = resolvedEquipmentIds == null ? List.of() : resolvedEquipmentIds;
        if (toReserveEquipmentIds.isEmpty()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "设备预约至少选择一台设备");
        }
        List<Long> reservationIds = sameDateReservations.stream().map(Reservation::getId).toList();
        if (reservationIds.isEmpty()) {
            return;
        }
        List<ReservationItem> itemList = reservationItemMapper.selectList(new LambdaQueryWrapper<ReservationItem>()
            .in(ReservationItem::getReservationId, reservationIds));
        Set<Long> occupiedEquipmentIds = itemList.stream().map(ReservationItem::getEquipmentId).collect(Collectors.toSet());
        List<Long> conflicts = new ArrayList<>();
        for (Long equipmentId : toReserveEquipmentIds) {
            if (occupiedEquipmentIds.contains(equipmentId)) {
                conflicts.add(equipmentId);
            }
        }
        if (!conflicts.isEmpty()) {
            throw new BizException(ErrorCode.RESERVATION_CONFLICT, "设备预约冲突，冲突设备ID: " + conflicts);
        }
    }

    private List<Long> resolveEquipmentIds(ReservationType type, CreateReservationRequest request) {
        if (type == ReservationType.LAB) {
            return List.of();
        }
        if (type == ReservationType.EQUIPMENT) {
            return request.getEquipmentIds() == null ? List.of() : request.getEquipmentIds();
        }
        if (request.getEquipmentSetId() == null) {
            return request.getEquipmentIds() == null ? List.of() : request.getEquipmentIds();
        }
        return equipmentSetItemMapper.selectList(new LambdaQueryWrapper<EquipmentSetItem>()
                .eq(EquipmentSetItem::getSetId, request.getEquipmentSetId()))
            .stream().map(EquipmentSetItem::getEquipmentId).toList();
    }

    private void saveApprovalRecord(Long reservationId, int level, String action, String comment) {
        ApprovalRecord record = new ApprovalRecord();
        record.setReservationId(reservationId);
        record.setLevel(level);
        record.setApproverId(SecurityUtils.currentUserId());
        record.setAction(action);
        record.setComment(comment);
        approvalRecordMapper.insert(record);
    }

    private void notifyAdmins(String title, String content) {
        List<User> admins = userMapper.selectList(new LambdaQueryWrapper<User>().eq(User::getRole, "ADMIN"));
        for (User admin : admins) {
            notificationService.create(admin.getId(), NotificationType.RESERVATION_STATUS_CHANGE, title, content);
        }
    }

    private String safeComment(String comment) {
        return (comment == null || comment.isBlank()) ? "无" : comment;
    }

    private String determineInitialStatus(String role, ReservationType type) {
        if ("TEACHER".equals(role)) {
            if (type == ReservationType.LAB) {
                return ReservationStatus.APPROVED.name();
            }
            return ReservationStatus.PENDING_L2.name();
        }
        if ("ADMIN".equals(role)) {
            return ReservationStatus.APPROVED.name();
        }
        return ReservationStatus.PENDING_L1.name();
    }

    private String periodLabel(int startSlot, int endSlot) {
        String start = PERIOD_TIMES.getOrDefault(startSlot, "");
        String end = PERIOD_TIMES.getOrDefault(endSlot - 1, "");
        return start + " ~ " + end;
    }

    private void validateRequestByType(ReservationType type, CreateReservationRequest request) {
        if (type == ReservationType.LAB && request.getLabId() == null) {
            throw new BizException(ErrorCode.PARAM_INVALID, "实验室预约必须选择实验室");
        }
        if (type == ReservationType.EQUIPMENT && (request.getEquipmentIds() == null || request.getEquipmentIds().isEmpty())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "设备预约至少选择一台设备");
        }
        if (type == ReservationType.EQUIPMENT_SET && request.getEquipmentSetId() == null
            && (request.getEquipmentIds() == null || request.getEquipmentIds().isEmpty())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "设备套组预约必须选择套组或套组设备");
        }
    }
}
