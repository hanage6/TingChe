package org.example.carmanageapi.repository;

import org.example.carmanageapi.entity.Maintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 维修保养 Repository
 */
@Repository
public interface MaintenanceRepository extends JpaRepository<Maintenance, Long>, JpaSpecificationExecutor<Maintenance> {

    /**
     * 根据车辆 ID 查询保养记录
     */
    List<Maintenance> findByCarId(Long carId);

    /**
     * 根据类型查询
     */
    List<Maintenance> findByMaintenanceType(String type);

    /**
     * 根据日期范围查询
     */
    List<Maintenance> findByMaintenanceDateBetween(LocalDate start, LocalDate end);
}
