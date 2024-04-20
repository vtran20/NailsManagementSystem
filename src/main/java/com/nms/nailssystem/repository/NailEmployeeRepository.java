package com.nms.nailssystem.repository;

import com.nms.nailssystem.domain.NailEmployee;
import com.nms.nailssystem.domain.NailService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NailEmployeeRepository extends JpaRepository<NailEmployee, Long> {
    public List<NailEmployee> findByStoreId(Long id);
}
