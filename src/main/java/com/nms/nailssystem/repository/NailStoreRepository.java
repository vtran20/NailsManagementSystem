package com.nms.nailssystem.repository;

import com.nms.nailssystem.domain.NailStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NailStoreRepository extends JpaRepository<NailStore, Long> {
    List<NailStore> findBySiteId(Long siteId);

}
