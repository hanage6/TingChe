package org.example.carmanageapi.service.impl;

import org.example.carmanageapi.entity.Car;
import org.example.carmanageapi.repository.CarRepository;
import org.example.carmanageapi.service.CarService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    public CarServiceImpl(CarRepository carRepository) { this.carRepository = carRepository; }

    @Override
    public List<Car> findAll() {
        return carRepository.findAll();
    }

    @Override
    public Optional<Car> findById(Long id) {
        return carRepository.findById(id);
    }

    @Override
    public Car findByCarNumber(String carNumber) {
        return carRepository.findByCarNumber(carNumber);
    }

    @Override
    @Transactional
    public Car save(Car car) {
        return carRepository.save(car);
    }

    @Override
    @Transactional
    public Car update(Long id, Car car) {
        car.setCarId(id);
        return carRepository.save(car);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        carRepository.deleteById(id);
    }

    @Override
    public boolean existsByCarNumber(String carNumber) {
        return carRepository.existsByCarNumber(carNumber);
    }

    @Override
    public List<Car> findByStatus(Integer status) {
        return carRepository.findByStatus(status);
    }
}
