package com.lab.booking.service;

import com.lab.booking.dto.reservation.ApproveReservationRequest;
import com.lab.booking.dto.reservation.ConflictCheckResult;
import com.lab.booking.dto.reservation.CreateReservationRequest;
import com.lab.booking.dto.reservation.ReservationView;
import java.util.List;
import java.util.Map;

public interface ReservationService {
    ReservationView create(CreateReservationRequest request);
    List<ReservationView> listMine();
    List<ReservationView> listPendingL1();
    List<ReservationView> listPendingL2();
    List<ReservationView> listAll();
    void cancel(Long reservationId);
    void approveL1(Long reservationId, ApproveReservationRequest request);
    void approveL2(Long reservationId, ApproveReservationRequest request);
    Map<String, List<ReservationView>> kanban();
    ConflictCheckResult checkConflict(CreateReservationRequest request);
}
