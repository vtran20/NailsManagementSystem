package com.nms.nailssystem.repository;

import com.nms.nailssystem.domain.Site;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SiteRepository extends JpaRepository<Site, Long> {
    Optional<Site> findByDomain(@Param("domain") String domain);
    Optional<Site> findBySubDomain(@Param("subDomain") String subDomain);

}
