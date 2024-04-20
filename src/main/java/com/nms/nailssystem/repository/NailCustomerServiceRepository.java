package com.nms.nailssystem.repository;

import com.nms.nailssystem.domain.NailCustomerService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NailCustomerServiceRepository extends JpaRepository<NailCustomerService, Long> {

    @Query("SELECT e FROM NailCustomerService e WHERE e.serviceDate between :startDate AND :endDate AND e.nailCustomer.store.id = :storeId")
    List<NailCustomerService> findByCustomerServicesByDate(LocalDateTime startDate, LocalDateTime endDate, Long storeId);
    @Query("SELECT e FROM NailCustomerService e WHERE e.id = :csId and e.nailCustomer.id = :cid")
    NailCustomerService findCustomerService(long cid, long csId);

    List<NailCustomerService> findByNailCustomerId(long id);

    @Query("SELECT e FROM NailCustomerService e WHERE e.serviceDate between :startDate AND :endDate AND e.nailCustomer.id = :customerId AND e.nailCustomer.store.id = :storeId")
    List<NailCustomerService> findByCustomerServicesByDateByCustomer(LocalDateTime startDate, LocalDateTime endDate, Long customerId, Long storeId);
}
