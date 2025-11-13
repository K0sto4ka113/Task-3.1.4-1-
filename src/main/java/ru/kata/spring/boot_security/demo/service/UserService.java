package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.entity.User;
import ru.kata.spring.boot_security.demo.dto.CreateUserRequest;
import ru.kata.spring.boot_security.demo.dto.UpdateUserRequest;

import java.util.List;

public interface UserService {

        User createUserWithRoles(User user, List<String> roles);

        void updateUserWithRoles(Long id, String firstName, String lastName, int age,
                                 String email, String password, List<String> roles);

        void updateUserWithRoles(User user, String password, List<String> roles);

        List<User> findAllUsers();

        User findUserById(Long id);

        User findUserByEmail(String email);

        boolean existsUserByEmail(String email);

        void deleteUser(Long id);

        User createUserFromRequest(CreateUserRequest createRequest);

        void updateUserFromRequest(Long id, UpdateUserRequest updateRequest);
}