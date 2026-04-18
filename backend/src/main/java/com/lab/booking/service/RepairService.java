package com.lab.booking.service;

import com.lab.booking.dto.repair.CreateRepairRequest;
import com.lab.booking.dto.repair.ProcessRepairRequest;
import com.lab.booking.entity.RepairOrder;
import java.util.List;

public interface RepairService {
    RepairOrder create(CreateRepairRequest request);
    List<RepairOrder> listAll(String status);
    void process(Long id, ProcessRepairRequest request);
}
