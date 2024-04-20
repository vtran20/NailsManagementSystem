package com.nms.nailssystem.repository;

import com.nms.nailssystem.domain.NailEmployeeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NailEmployeeServiceRepository extends JpaRepository<NailEmployeeService, Long> {
    @Query("SELECT e FROM NailEmployeeService e WHERE e.nailCustomerService.serviceDate between :startDate AND :endDate AND e.nailCustomerService.nailCustomer.store.id = :storeId")
    List<NailEmployeeService> findByEmployeeServicesByDate(LocalDateTime startDate, LocalDateTime endDate, Long storeId);

    @Query("SELECT e FROM NailEmployeeService e WHERE e.nailEmployee.id = :employeeId")
    List<NailEmployeeService> findByEmployeeId(long employeeId);
}
