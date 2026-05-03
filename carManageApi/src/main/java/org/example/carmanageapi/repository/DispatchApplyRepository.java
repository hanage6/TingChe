package org.example.carmanageapi.repository;

import org.example.carmanageapi.entity.DispatchApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DispatchApplyRepository extends JpaRepository<DispatchApply, Long> {
    List<DispatchApply> findByApplyUserId(Long applyUserId);
    List<DispatchApply> findByStatus(String status);
}
