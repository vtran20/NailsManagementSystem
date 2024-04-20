package com.nms.nailssystem.repository;

import com.nms.nailssystem.domain.NailCustomer;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NailCustomerRepository extends JpaRepository<NailCustomer, Long> {
    @Query("SELECT e FROM NailCustomer e WHERE e.checkIn between :startDate AND :endDate AND e.store.id = :storeId")
    List<NailCustomer> findByCheckedInCustomersByDate(LocalDateTime startDate, LocalDateTime endDate, Long storeId);
    @Query("SELECT e FROM NailCustomer e WHERE e.store.id = :storeId and e.phone like %:phone%")
    List<NailCustomer> findCustomersByPhone (@Param("phone") String phone, Long storeId, Pageable pageable);

    @Query("SELECT e FROM NailCustomer e WHERE e.store.id = :storeId and e.phone like %:phone%")
    List<NailCustomer> findCustomersByPhone (@Param("phone") String phone, Long storeId);
    @Query("SELECT e FROM NailCustomer e WHERE e.store.id = :storeId and e.email like %:email%")
    List<NailCustomer> findCustomersByEmail (@Param("email")  String email, Long storeId, Pageable pageable);
    @Query("SELECT e FROM NailCustomer e WHERE e.store.id = :storeId and e.email like %:email%")
    List<NailCustomer> findCustomersByEmail (@Param("email")  String email, Long storeId);

    List<NailCustomer> findByStoreId(Long id);
}
