package org.example.carmanageapi.service;

import org.example.carmanageapi.entity.Car;
import java.util.List;
import java.util.Optional;

/**
 * 车辆服务接口
 */
public interface CarService {
    List<Car> findAll();
    Optional<Car> findById(Long id);
    Car findByCarNumber(String carNumber);
    Car save(Car car);
    Car update(Long id, Car car);
    void deleteById(Long id);
    boolean existsByCarNumber(String carNumber);
    List<Car> findByStatus(Integer status);
}
