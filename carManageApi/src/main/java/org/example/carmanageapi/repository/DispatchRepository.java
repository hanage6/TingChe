package org.example.carmanageapi.repository;

import org.example.carmanageapi.entity.Dispatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 车辆调度 Repository
 */
@Repository
public interface DispatchRepository extends JpaRepository<Dispatch, Long> {

    /**
     * 根据车辆 ID 查询调度记录
     */
    List<Dispatch> findByCarCarId(Long carId);

    /**
     * 根据申请人 ID 查询
     */
    List<Dispatch> findByApplicantUserId(Long userId);

    /**
     * 根据审批状态查询
     */
    List<Dispatch> findByApprovalStatus(Integer status);

    /**
     * 根据调度状态查询
     */
    List<Dispatch> findByStatus(Integer status);

    /**
     * 根据日期范围查询
     */
    List<Dispatch> findByDepartureTimeBetween(LocalDateTime start, LocalDateTime end);
}
