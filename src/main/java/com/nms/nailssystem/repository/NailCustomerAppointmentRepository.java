package com.nms.nailssystem.repository;

import com.nms.nailssystem.domain.NailCustomerAppointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NailCustomerAppointmentRepository extends JpaRepository<NailCustomerAppointment, Long> {
    @Query("SELECT e FROM NailCustomerAppointment e WHERE e.startTime between :startDate AND :endDate AND e.store.id = :storeId")
    List<NailCustomerAppointment> findByCustomerAppointmentsByDate(LocalDateTime startDate, LocalDateTime endDate, Long storeId);
}
