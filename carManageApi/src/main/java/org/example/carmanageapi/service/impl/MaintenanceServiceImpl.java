package org.example.carmanageapi.service.impl;

import jakarta.persistence.criteria.Predicate;
import org.example.carmanageapi.entity.Car;
import org.example.carmanageapi.entity.Maintenance;
import org.example.carmanageapi.repository.CarRepository;
import org.example.carmanageapi.repository.MaintenanceRepository;
import org.example.carmanageapi.service.MaintenanceService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MaintenanceServiceImpl implements MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final CarRepository carRepository;

    public MaintenanceServiceImpl(MaintenanceRepository maintenanceRepository, CarRepository carRepository) {
        this.maintenanceRepository = maintenanceRepository;
        this.carRepository = carRepository;
    }

    @Override
    public List<Maintenance> findAll() {
        List<Maintenance> list = maintenanceRepository.findAll();
        return loadCarInfo(list);
    }

    @Override
    public Optional<Maintenance> findById(Long id) {
        Optional<Maintenance> maintenance = maintenanceRepository.findById(id);
        maintenance.ifPresent(m -> {
            if (m.getCarId() != null) {
                Optional<Car> car = carRepository.findById(m.getCarId());
                car.ifPresent(m::setCar);
            }
        });
        return maintenance;
    }

    @Override
    public List<Maintenance> findByCarId(Long carId) {
        List<Maintenance> list = maintenanceRepository.findByCarId(carId);
        Optional<Car> car = carRepository.findById(carId);
        car.ifPresent(c -> list.forEach(m -> m.setCar(c)));
        return list;
    }

    @Override
    public List<Maintenance> findByConditions(Long carId, String maintenanceType, String startDate, String endDate) {
        Specification<Maintenance> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 车辆ID条件
            if (carId != null) {
                predicates.add(cb.equal(root.get("carId"), carId));
            }

            // 保养类型条件
            if (maintenanceType != null && !maintenanceType.isEmpty()) {
                predicates.add(cb.equal(root.get("maintenanceType"), maintenanceType));
            }

            // 日期范围条件
            if (startDate != null && !startDate.isEmpty()) {
                LocalDate start = LocalDate.parse(startDate, DateTimeFormatter.ISO_LOCAL_DATE);
                predicates.add(cb.greaterThanOrEqualTo(root.get("maintenanceDate"), start));
            }
            if (endDate != null && !endDate.isEmpty()) {
                LocalDate end = LocalDate.parse(endDate, DateTimeFormatter.ISO_LOCAL_DATE);
                predicates.add(cb.lessThanOrEqualTo(root.get("maintenanceDate"), end));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        List<Maintenance> list = maintenanceRepository.findAll(spec);
        return loadCarInfo(list);
    }

    /**
     * 批量加载车辆信息
     */
    private List<Maintenance> loadCarInfo(List<Maintenance> list) {
        // 收集所有需要查询的车辆ID
        List<Long> carIds = list.stream()
                .map(Maintenance::getCarId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        if (!carIds.isEmpty()) {
            // 批量查询车辆
            Map<Long, Car> carMap = carRepository.findAllById(carIds).stream()
                    .collect(Collectors.toMap(Car::getCarId, car -> car));

            // 设置车辆信息
            for (Maintenance m : list) {
                if (m.getCarId() != null && carMap.containsKey(m.getCarId())) {
                    m.setCar(carMap.get(m.getCarId()));
                }
            }
        }

        return list;
    }

    @Override
    @Transactional
    public Maintenance save(Maintenance maintenance) {
        return maintenanceRepository.save(maintenance);
    }

    @Override
    @Transactional
    public Maintenance update(Long id, Maintenance maintenance) {
        maintenance.setMaintenanceId(id);
        return maintenanceRepository.save(maintenance);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        maintenanceRepository.deleteById(id);
    }
}
