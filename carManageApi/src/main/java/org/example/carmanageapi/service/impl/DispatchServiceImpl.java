package org.example.carmanageapi.service.impl;

import org.example.carmanageapi.entity.Dispatch;
import org.example.carmanageapi.repository.DispatchRepository;
import org.example.carmanageapi.service.DispatchService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DispatchServiceImpl implements DispatchService {

    private final DispatchRepository dispatchRepository;
    public DispatchServiceImpl(DispatchRepository dispatchRepository) { this.dispatchRepository = dispatchRepository; }

    @Override
    public List<Dispatch> findAll() {
        return dispatchRepository.findAll();
    }

    @Override
    public Optional<Dispatch> findById(Long id) {
        return dispatchRepository.findById(id);
    }

    @Override
    public List<Dispatch> findByCarId(Long carId) {
        return dispatchRepository.findByCarCarId(carId);
    }

    @Override
    public List<Dispatch> findByApplicantId(Long userId) {
        return dispatchRepository.findByApplicantUserId(userId);
    }

    @Override
    @Transactional
    public Dispatch save(Dispatch dispatch) {
        return dispatchRepository.save(dispatch);
    }

    @Override
    @Transactional
    public Dispatch update(Long id, Dispatch dispatch) {
        dispatch.setDispatchId(id);
        return dispatchRepository.save(dispatch);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        dispatchRepository.deleteById(id);
    }
}
