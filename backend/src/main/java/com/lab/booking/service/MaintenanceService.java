package com.lab.booking.service;

import com.lab.booking.dto.maintenance.CreateMaintenanceRequest;
import com.lab.booking.dto.maintenance.MaintenanceView;
import java.util.List;

public interface MaintenanceService {
    MaintenanceView create(CreateMaintenanceRequest request);
    List<MaintenanceView> list(Long equipmentId, String status);
    void updateStatus(Long id, String status);
}
