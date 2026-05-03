package org.example.carmanageapi.service;

import org.example.carmanageapi.entity.Dispatch;
import java.util.List;
import java.util.Optional;

/**
 * 车辆调度服务接口
 */
public interface DispatchService {
    List<Dispatch> findAll();
    Optional<Dispatch> findById(Long id);
    List<Dispatch> findByCarId(Long carId);
    List<Dispatch> findByApplicantId(Long userId);
    Dispatch save(Dispatch dispatch);
    Dispatch update(Long id, Dispatch dispatch);
    void deleteById(Long id);
}
