package ru.kata.spring.boot_security.demo.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.dto.CreateUserRequest;
import ru.kata.spring.boot_security.demo.dto.UpdateUserRequest;
import ru.kata.spring.boot_security.demo.entity.Role;
import ru.kata.spring.boot_security.demo.entity.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.repository.UserRepository;

import javax.persistence.EntityNotFoundException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserDetailsService, UserService {

    private static final String ROLE_PREFIX = "ROLE_";
    private static final String DEFAULT_ROLE = "ROLE_USER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }

    @Override
    @Transactional
    public User createUserWithRoles(User user, List<String> roles) {
        validateUserCreation(user);

        Set<Role> userRoles = resolveRoles(roles);

        user.setRoles(userRoles);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void updateUserWithRoles(Long id, String firstName, String lastName, int age,
                                    String email, String password, List<String> roles) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));

        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email " + email + " is already taken");
        }

        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setAge(age);
        user.setEmail(email);

        if (password != null && !password.trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(password.trim()));
        }

        Set<Role> newRoles = resolveRoles(roles);
        user.setRoles(newRoles);

        userRepository.save(user);
    }

    @Override
    @Transactional
    public void updateUserWithRoles(User user, String password, List<String> roles) {
        updateUserWithRoles(user.getId(), user.getFirstName(), user.getLastName(),
                user.getAge(), user.getEmail(), password, roles);
    }

    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
    }

    @Override
    public User findUserByEmail(String email) {
        return userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found with email: " + email));
    }

    @Override
    public boolean existsUserByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public User createUserFromRequest(CreateUserRequest createRequest) {
        User user = new User();
        user.setFirstName(createRequest.getFirstName());
        user.setLastName(createRequest.getLastName());
        user.setAge(createRequest.getAge());
        user.setEmail(createRequest.getEmail());
        user.setPassword(createRequest.getPassword());

        return createUserWithRoles(user, createRequest.getRoles());
    }

    @Override
    @Transactional
    public void updateUserFromRequest(Long id, UpdateUserRequest updateRequest) {
        updateUserWithRoles(id,
                updateRequest.getFirstName(),
                updateRequest.getLastName(),
                updateRequest.getAge(),
                updateRequest.getEmail(),
                updateRequest.getPassword(),
                updateRequest.getRoles());
    }

    private void validateUserCreation(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("User with email " + user.getEmail() + " already exists");
        }

        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
    }

    private Set<Role> resolveRoles(List<String> roles) {
        Set<Role> userRoles = new HashSet<>();

        if (roles != null && !roles.isEmpty()) {
            for (String roleName : roles) {
                String fullRoleName = roleName.startsWith(ROLE_PREFIX) ? roleName : ROLE_PREFIX + roleName;
                Role role = roleRepository.findByName(fullRoleName)
                        .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleName));
                userRoles.add(role);
            }
        } else {
            Role userRole = roleRepository.findByName(DEFAULT_ROLE)
                    .orElseThrow(() -> new IllegalStateException("Default role " + DEFAULT_ROLE + " not found"));
            userRoles.add(userRole);
        }

        return userRoles;
    }
}