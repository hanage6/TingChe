package org.example.carmanageapi.repository;

import org.example.carmanageapi.entity.MaintenanceApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceApplyRepository extends JpaRepository<MaintenanceApply, Long> {
    List<MaintenanceApply> findByApplyUserId(Long applyUserId);
}
