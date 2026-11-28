package com.loopin.identity_service.service;

import com.loopin.identity_service.constants.AccountStatusConstants;
import com.loopin.identity_service.dto.request.RegistrationRequest;
import com.loopin.identity_service.dto.response.RegistrationResponse;
import com.loopin.identity_service.entity.AccountStatus;
import com.loopin.identity_service.entity.Role;
import com.loopin.identity_service.entity.User;
import com.loopin.identity_service.repository.AccountStatusRepository;
import com.loopin.identity_service.repository.RoleRepository;
import com.loopin.identity_service.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.loopin.identity_service.constants.AccountStatusConstants.ACTIVE;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final AccountStatusRepository accountStatusRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor-based dependency injection.
     */
    public RegistrationService(
            UserRepository userRepository,
            AccountStatusRepository accountStatusRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.accountStatusRepository = accountStatusRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegistrationResponse register(RegistrationRequest registrationRequest){
        System.out.println("Inside the registration request");

        String username=registrationRequest.username().trim().toLowerCase();
        String email = registrationRequest.email().trim().toLowerCase();

        System.out.println("username is "+username);

        if (userRepository.existsByUsername(username)){
            throw new IllegalArgumentException("Username is already taken");
        }

        if (userRepository.existsByEmail(email)){
            throw new IllegalArgumentException("Email is already taken");
        }

        Role defaultRole = roleRepository.findByRoleCode("USER")
                .orElseThrow(() -> new IllegalArgumentException("Roles are not configured"));


        AccountStatus initialStatus = accountStatusRepository.findByStatusCode(ACTIVE)
                .orElseThrow(()->new IllegalArgumentException("Account Status details are not configured"));

        String encodedPassword =
                passwordEncoder.encode(registrationRequest.password());

        User user = new User();
        user.setEmail(email);
        user.setUsername(username);
        user.setAccountStatus(initialStatus);
        user.setPasswordHash(encodedPassword);
        user.setRole(defaultRole);
        user.setDisplayName(registrationRequest.displayName()==null || registrationRequest.displayName().isBlank()
                        ?username:registrationRequest.displayName());

        User savedUser = userRepository.save(user);

        return new RegistrationResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getDisplayName(),
                savedUser.getRole().getRoleCode(),
                savedUser.getAccountStatus().getStatusCode()
        );

    }
}
