package org.example.carmanageapi.repository;

import org.example.carmanageapi.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 车辆 Repository
 */
@Repository
public interface CarRepository extends JpaRepository<Car, Long> {

    /**
     * 根据车牌号查询
     */
    Car findByCarNumber(String carNumber);

    /**
     * 检查车牌号是否存在
     */
    boolean existsByCarNumber(String carNumber);

    /**
     * 根据状态查询车辆
     */
    List<Car> findByStatus(Integer status);

    /**
     * 根据品牌查询
     */
    List<Car> findByBrand(String brand);

    /**
     * 根据车辆类型查询
     */
    List<Car> findByCarType(String carType);
}
