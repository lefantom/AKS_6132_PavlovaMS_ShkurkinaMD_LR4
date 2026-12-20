package com.example.travelspring.service;

import com.example.travelspring.entity.User;
import com.example.travelspring.repository.UserRepository;
import com.example.travelspring.jms.EntityChangeTracker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final EntityChangeTracker tracker;

    public UserService(
            UserRepository userRepository,
            EntityChangeTracker tracker
    ) {
        this.userRepository = userRepository;
        this.tracker = tracker;
    }

    // Получение всех пользователей
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Поиск пользователя по ID
    public Optional<User> getUserById(Integer id) {
        return userRepository.findById(id);
    }

    // Добавление или редактирование пользователя
    @Transactional
    public User saveUser(User user) {

        String oldValues = tracker.snapshot(
                "User", user.getId());

        String operation = oldValues == null
                ? "INSERT" : "UPDATE";

        User savedUser = userRepository.saveAndFlush(user);

        String newValues = tracker.snapshot(
                "User", savedUser.getId());

        tracker.publish(
                operation,
                "User",
                savedUser.getId(),
                oldValues,
                newValues
        );

        return savedUser;
    }

    // Удаление пользователя
    @Transactional
    public void deleteUser(Integer id) {

        String oldValues = tracker.snapshot("User", id);

        if (oldValues == null) {
            return;
        }

        userRepository.deleteById(id);
        userRepository.flush();

        tracker.publish(
                "DELETE",
                "User",
                id,
                oldValues,
                null
        );
    }
}