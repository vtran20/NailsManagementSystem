package com.nms.nailssystem.repository;

import com.nms.nailssystem.domain.NailCustomerPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NailCustomerPaymentRepository extends JpaRepository<NailCustomerPayment, Long> {
    @Query("SELECT e FROM NailCustomerPayment e WHERE e.createdDate between :startDate AND :endDate AND e.store.id = :storeId")
    List<NailCustomerPayment> findByStartDateAndEndDateAndStoreId(LocalDateTime startDate, LocalDateTime endDate, Long storeId);
}
