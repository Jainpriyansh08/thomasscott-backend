package com.thomasscott.catalogue.security.service.impl;

import com.thomasscott.catalogue.security.dtos.UserDTO;
import com.thomasscott.catalogue.security.dtos.request.LoginRequest;
import com.thomasscott.catalogue.security.dtos.request.SignUpRequest;
import com.thomasscott.catalogue.security.dtos.response.UserResponseDTO;
import com.thomasscott.catalogue.security.entities.Role;
import com.thomasscott.catalogue.security.entities.Tenant;
import com.thomasscott.catalogue.security.entities.User;
import com.thomasscott.catalogue.security.entities.User.InviteStatus;
import com.thomasscott.catalogue.security.mappers.UserMapper;
import com.thomasscott.catalogue.security.repository.UserRepository;
import com.thomasscott.catalogue.security.service.RoleService;
import com.thomasscott.catalogue.security.service.TenantService;
import com.thomasscott.catalogue.security.service.UserService;
import com.thomasscott.catalogue.security.SecurityUtils;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final RoleService roleService;
    private final TenantService tenantService;
    private final SecurityUtils securityUtils;

    @Override
    public UserDTO signup(SignUpRequest signUpRequest) {
        if (userRepository.findByEmail(signUpRequest.getEmail()).isPresent()) {
            throw new RuntimeException("User already exists with email: " + signUpRequest.getEmail());
        }

        Tenant tenant = tenantService.findTenantById(signUpRequest.getTenantId());

        Set<Role> roles = roleService.findRolesByNamesAndTenantId(
            signUpRequest.getRoles(),
            signUpRequest.getTenantId()
        );

        User user = User.builder()
                .userId(UUID.randomUUID().toString())
                .email(signUpRequest.getEmail())
                .passwordHash(passwordEncoder.encode(signUpRequest.getPassword()))
                .inviteStatus(InviteStatus.ACCEPTED)
                .name(signUpRequest.getName())
                .roles(roles)
                .tenant(tenant)
                .build();

        userRepository.save(user);
        return userMapper.toDto(user);
    }

    public UserDTO login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
            
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return userMapper.toDto(user);
    }

    public List<UserResponseDTO> getAllUsers() {
        String currentTenantId = securityUtils.getCurrentTenantId();
        List<User> users = userRepository.findAllByTenantId(Long.parseLong(currentTenantId));
        return users.stream().map(userMapper::toUserResponseDTO).collect(Collectors.toList());
    }
}

