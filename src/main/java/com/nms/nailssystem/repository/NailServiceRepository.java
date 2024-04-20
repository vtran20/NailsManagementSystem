package com.nms.nailssystem.repository;

import com.nms.nailssystem.domain.NailService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NailServiceRepository extends JpaRepository<NailService, Long> {
    List<NailService> findByStoreId(Long id);

    @Query("SELECT e FROM NailService e WHERE e.group is null and e.store.id  = :storeId order by e.sequence asc")
    List<NailService> findByGroupIsNullAndStoreId(Long storeId);

    @Query("SELECT e FROM NailService e WHERE e.group.id = :groupId order by e.sequence asc")
    List<NailService> findByGroupId(Long groupId);

}
