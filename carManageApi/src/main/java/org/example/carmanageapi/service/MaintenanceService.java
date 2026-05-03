package org.example.carmanageapi.service;

import org.example.carmanageapi.entity.Maintenance;
import java.util.List;
import java.util.Optional;

/**
 * 维修保养服务接口
 */
public interface MaintenanceService {
    List<Maintenance> findAll();
    Optional<Maintenance> findById(Long id);
    List<Maintenance> findByCarId(Long carId);
    List<Maintenance> findByConditions(Long carId, String maintenanceType, String startDate, String endDate);
    Maintenance save(Maintenance maintenance);
    Maintenance update(Long id, Maintenance maintenance);
    void deleteById(Long id);
}
