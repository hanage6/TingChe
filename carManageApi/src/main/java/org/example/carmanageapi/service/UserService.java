package org.example.carmanageapi.service;

import org.example.carmanageapi.entity.User;
import java.util.List;
import java.util.Optional;

/**
 * 用户服务接口
 */
public interface UserService {
    List<User> findAll();
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    User save(User user);
    User update(Long id, User user);
    void deleteById(Long id);
    boolean existsByUsername(String username);
    List<User> findByStatus(Integer status);
}
