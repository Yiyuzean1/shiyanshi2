package com.lab.booking.service;

import com.lab.booking.dto.resource.EquipmentSetUpsertRequest;
import com.lab.booking.dto.resource.EquipmentSetView;
import com.lab.booking.dto.resource.LabAvailabilityView;
import com.lab.booking.entity.Equipment;
import com.lab.booking.entity.Lab;
import java.time.LocalDate;
import java.util.List;

public interface ResourceService {
    List<Lab> listLabs();
    List<LabAvailabilityView> labAvailability(LocalDate date, Integer startSlot, Integer endSlot);
    List<Equipment> listEquipments(Long labId, String keyword);
    Lab saveLab(Lab lab);
    Equipment saveEquipment(Equipment equipment);
    void updateEquipmentStatus(Long equipmentId, String status);
    List<EquipmentSetView> listEquipmentSets(Long labId);
    EquipmentSetView saveEquipmentSet(EquipmentSetUpsertRequest request);
    void deleteEquipmentSet(Long id);
    void deleteLab(Long id);
    void deleteEquipment(Long id);
}
