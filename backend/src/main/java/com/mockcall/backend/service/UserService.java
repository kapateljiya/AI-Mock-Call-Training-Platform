package com.mockcall.backend.service;

import com.mockcall.backend.dto.Dtos.CreateUserRequest;
import com.mockcall.backend.dto.Dtos.OrganizationDto;
import com.mockcall.backend.dto.Dtos.UserDto;
import com.mockcall.backend.entity.Organization;
import com.mockcall.backend.entity.Role;
import com.mockcall.backend.entity.User;
import com.mockcall.backend.exception.ApiException;
import com.mockcall.backend.repository.OrganizationRepository;
import com.mockcall.backend.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, OrganizationRepository organizationRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserDto> listUsers() {
        return userRepository.findAll(Sort.by("id")).stream().map(UserDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrganizationDto> listOrganizations() {
        return organizationRepository.findAll(Sort.by("id")).stream().map(OrganizationDto::from).toList();
    }

    public UserDto createUser(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        Organization organization = request.organizationId() == null ? null : findOrganization(request.organizationId());
        if (request.role() == Role.TRAINER && organization == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A trainer must belong to an organization");
        }
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setOrganization(organization);
        return UserDto.from(userRepository.save(user));
    }

    public UserDto changeRole(Long id, Role role, String actingEmail) {
        User user = findUser(id);
        if (user.getEmail().equals(actingEmail)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot change your own role");
        }
        if (role == Role.TRAINER && user.getOrganization() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Assign an organization before making this user a trainer");
        }
        user.setRole(role);
        return UserDto.from(user);
    }

    public UserDto changeOrganization(Long id, Long organizationId) {
        User user = findUser(id);
        if (organizationId == null) {
            if (user.getRole() == Role.TRAINER) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "A trainer must belong to an organization");
            }
            user.setOrganization(null);
        } else {
            user.setOrganization(findOrganization(organizationId));
        }
        return UserDto.from(user);
    }

    public UserDto setEnabled(Long id, boolean enabled, String actingEmail) {
        User user = findUser(id);
        if (user.getEmail().equals(actingEmail)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot disable your own account");
        }
        user.setEnabled(enabled);
        return UserDto.from(user);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private Organization findOrganization(Long id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found"));
    }
}