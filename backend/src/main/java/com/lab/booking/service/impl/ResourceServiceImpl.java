package com.lab.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.booking.common.BizException;
import com.lab.booking.common.ErrorCode;
import com.lab.booking.dto.resource.EquipmentSetUpsertRequest;
import com.lab.booking.dto.resource.EquipmentSetView;
import com.lab.booking.dto.resource.LabAvailabilityView;
import com.lab.booking.entity.Equipment;
import com.lab.booking.entity.EquipmentSet;
import com.lab.booking.entity.EquipmentSetItem;
import com.lab.booking.entity.Lab;
import com.lab.booking.entity.Reservation;
import com.lab.booking.entity.User;
import com.lab.booking.entity.UserProfile;
import com.lab.booking.enums.ReservationStatus;
import com.lab.booking.mapper.EquipmentMapper;
import com.lab.booking.mapper.EquipmentSetItemMapper;
import com.lab.booking.mapper.EquipmentSetMapper;
import com.lab.booking.mapper.LabMapper;
import com.lab.booking.mapper.ReservationMapper;
import com.lab.booking.mapper.UserMapper;
import com.lab.booking.mapper.UserProfileMapper;
import com.lab.booking.security.LoginUser;
import com.lab.booking.security.SecurityUtils;
import com.lab.booking.service.ResourceService;
import java.time.LocalDate;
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
public class ResourceServiceImpl implements ResourceService {

    private final LabMapper labMapper;
    private final EquipmentMapper equipmentMapper;
    private final EquipmentSetMapper equipmentSetMapper;
    private final EquipmentSetItemMapper equipmentSetItemMapper;
    private final ReservationMapper reservationMapper;
    private final UserMapper userMapper;
    private final UserProfileMapper userProfileMapper;

    @Override
    public List<Lab> listLabs() {
        LoginUser current = SecurityUtils.currentUser();
        LambdaQueryWrapper<Lab> wrapper = new LambdaQueryWrapper<Lab>().orderByAsc(Lab::getId);
        if ("TEACHER".equals(current.getRole())) {
            wrapper.eq(Lab::getOwnerTeacherId, current.getId());
        }
        return labMapper.selectList(wrapper);
    }

    @Override
    public List<LabAvailabilityView> labAvailability(LocalDate date, Integer startSlot, Integer endSlot) {
        List<Lab> labs = listLabs();
        Set<String> activeStatus = Set.of(ReservationStatus.PENDING_L1.name(), ReservationStatus.PENDING_L2.name(), ReservationStatus.APPROVED.name());
        List<Reservation> reservations = reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
            .eq(Reservation::getReservationDate, date)
            .in(Reservation::getStatus, activeStatus)
            .eq(Reservation::getReservationType, "LAB")
            .lt(Reservation::getStartSlot, endSlot)
            .gt(Reservation::getEndSlot, startSlot));
        Map<Long, Reservation> occupiedMap = reservations.stream()
            .filter(item -> item.getLabId() != null)
            .collect(Collectors.toMap(Reservation::getLabId, item -> item, (a, b) -> a));
        return labs.stream().map(lab -> {
            Reservation reservation = occupiedMap.get(lab.getId());
            String reserver = "";
            if (reservation != null) {
                User user = userMapper.selectById(reservation.getStudentId());
                reserver = user == null ? "" : user.getUsername();
            }
            return LabAvailabilityView.builder()
                .labId(lab.getId())
                .labName(lab.getName())
                .location(lab.getLocation())
                .subject(lab.getSubject())
                .occupied(reservation != null)
                .reservationId(reservation == null ? null : reservation.getId())
                .reserverName(reserver)
                .build();
        }).toList();
    }

    @Override
    public List<Equipment> listEquipments(Long labId, String keyword) {
        LoginUser current = SecurityUtils.currentUser();
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Equipment::getId);
        if (labId != null) {
            wrapper.eq(Equipment::getLabId, labId);
        }
        if ("TEACHER".equals(current.getRole())) {
            wrapper.eq(Equipment::getOwnerTeacherId, current.getId());
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Equipment::getName, keyword).or().like(Equipment::getCode, keyword));
        }
        return equipmentMapper.selectList(wrapper);
    }

    @Override
    public Lab saveLab(Lab lab) {
        LoginUser current = SecurityUtils.currentUser();
        if ("TEACHER".equals(current.getRole()) && lab.getId() != null) {
            Lab exists = labMapper.selectById(lab.getId());
            if (exists != null && !Objects.equals(exists.getOwnerTeacherId(), current.getId())) {
                throw new BizException(ErrorCode.FORBIDDEN, "仅可维护自己名下实验室");
            }
        }
        bindTeacherOwnership(lab);
        if (lab.getId() == null) {
            labMapper.insert(lab);
        } else {
            labMapper.updateById(lab);
        }
        return lab;
    }

    @Override
    public Equipment saveEquipment(Equipment equipment) {
        LoginUser current = SecurityUtils.currentUser();
        if ("TEACHER".equals(current.getRole()) && equipment.getId() != null) {
            Equipment exists = equipmentMapper.selectById(equipment.getId());
            if (exists != null && !Objects.equals(exists.getOwnerTeacherId(), current.getId())) {
                throw new BizException(ErrorCode.FORBIDDEN, "仅可维护自己名下设备");
            }
        }
        bindTeacherOwnership(equipment);
        if (equipment.getId() == null) {
            equipmentMapper.insert(equipment);
        } else {
            equipmentMapper.updateById(equipment);
        }
        return equipment;
    }

    @Override
    public void updateEquipmentStatus(Long equipmentId, String status) {
        LoginUser current = SecurityUtils.currentUser();
        Equipment equipment = equipmentMapper.selectById(equipmentId);
        if (equipment == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设备不存在");
        }
        if ("TEACHER".equals(current.getRole()) && !Objects.equals(equipment.getOwnerTeacherId(), current.getId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "仅可维护自己名下设备");
        }
        equipment.setStatus(status);
        equipmentMapper.updateById(equipment);
    }

    @Override
    public List<EquipmentSetView> listEquipmentSets(Long labId) {
        LoginUser current = SecurityUtils.currentUser();
        LambdaQueryWrapper<EquipmentSet> wrapper = new LambdaQueryWrapper<EquipmentSet>().orderByAsc(EquipmentSet::getId);
        if (labId != null) {
            wrapper.eq(EquipmentSet::getLabId, labId);
        }
        if ("TEACHER".equals(current.getRole())) {
            wrapper.eq(EquipmentSet::getOwnerTeacherId, current.getId());
        }
        return equipmentSetMapper.selectList(wrapper)
            .stream().map(this::toSetView).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EquipmentSetView saveEquipmentSet(EquipmentSetUpsertRequest request) {
        LoginUser current = SecurityUtils.currentUser();
        if ("TEACHER".equals(current.getRole()) && request.getId() != null) {
            EquipmentSet exists = equipmentSetMapper.selectById(request.getId());
            if (exists != null && !Objects.equals(exists.getOwnerTeacherId(), current.getId())) {
                throw new BizException(ErrorCode.FORBIDDEN, "仅可维护自己名下设备套组");
            }
        }
        EquipmentSet set = new EquipmentSet();
        set.setId(request.getId());
        set.setName(request.getName());
        set.setLabId(request.getLabId());
        bindTeacherOwnership(set);
        set.setStatus(request.getStatus() == null || request.getStatus().isBlank() ? "AVAILABLE" : request.getStatus());
        set.setDescription(request.getDescription());
        if (set.getId() == null) {
            equipmentSetMapper.insert(set);
        } else {
            equipmentSetMapper.updateById(set);
            equipmentSetItemMapper.delete(new LambdaQueryWrapper<EquipmentSetItem>().eq(EquipmentSetItem::getSetId, set.getId()));
        }
        if (request.getEquipmentIds() != null) {
            for (Long equipmentId : request.getEquipmentIds()) {
                EquipmentSetItem item = new EquipmentSetItem();
                item.setSetId(set.getId());
                item.setEquipmentId(equipmentId);
                equipmentSetItemMapper.insert(item);
            }
        }
        return toSetView(set);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEquipmentSet(Long id) {
        equipmentSetItemMapper.delete(new LambdaQueryWrapper<EquipmentSetItem>().eq(EquipmentSetItem::getSetId, id));
        equipmentSetMapper.deleteById(id);
    }

    @Override
    public void deleteLab(Long id) {
        labMapper.deleteById(id);
    }

    @Override
    public void deleteEquipment(Long id) {
        equipmentMapper.deleteById(id);
    }

    private EquipmentSetView toSetView(EquipmentSet set) {
        EquipmentSetView view = new EquipmentSetView();
        view.setId(set.getId());
        view.setName(set.getName());
        view.setOwnerTeacherId(set.getOwnerTeacherId());
        view.setSubject(set.getSubject());
        view.setLabId(set.getLabId());
        view.setStatus(set.getStatus());
        view.setDescription(set.getDescription());
        List<Long> equipmentIds = equipmentSetItemMapper.selectList(new LambdaQueryWrapper<EquipmentSetItem>()
                .eq(EquipmentSetItem::getSetId, set.getId()))
            .stream().map(EquipmentSetItem::getEquipmentId).toList();
        view.setEquipmentIds(equipmentIds);
        return view;
    }

    private void bindTeacherOwnership(Lab lab) {
        LoginUser current = SecurityUtils.currentUser();
        if (!"TEACHER".equals(current.getRole())) {
            return;
        }
        lab.setOwnerTeacherId(current.getId());
        UserProfile profile = userProfileMapper.selectById(current.getId());
        if (profile != null) {
            lab.setSubject(profile.getSubject());
        }
    }

    private void bindTeacherOwnership(Equipment equipment) {
        LoginUser current = SecurityUtils.currentUser();
        if (!"TEACHER".equals(current.getRole())) {
            return;
        }
        equipment.setOwnerTeacherId(current.getId());
        UserProfile profile = userProfileMapper.selectById(current.getId());
        if (profile != null) {
            equipment.setSubject(profile.getSubject());
        }
    }

    private void bindTeacherOwnership(EquipmentSet set) {
        LoginUser current = SecurityUtils.currentUser();
        if (!"TEACHER".equals(current.getRole())) {
            return;
        }
        set.setOwnerTeacherId(current.getId());
        UserProfile profile = userProfileMapper.selectById(current.getId());
        if (profile != null) {
            set.setSubject(profile.getSubject());
        }
    }
}
