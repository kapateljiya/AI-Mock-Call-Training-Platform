package com.mockcall.backend.controller;

import com.mockcall.backend.dto.Dtos.CreateUserRequest;
import com.mockcall.backend.dto.Dtos.EnabledRequest;
import com.mockcall.backend.dto.Dtos.OrganizationChangeRequest;
import com.mockcall.backend.dto.Dtos.OrganizationDto;
import com.mockcall.backend.dto.Dtos.RoleRequest;
import com.mockcall.backend.dto.Dtos.UserDto;
import com.mockcall.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public List<UserDto> users() {
        return userService.listUsers();
    }

    @GetMapping("/organizations")
    public List<OrganizationDto> organizations() {
        return userService.listOrganizations();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @PutMapping("/users/{id}/role")
    public UserDto changeRole(@PathVariable Long id, @Valid @RequestBody RoleRequest request,
                              Authentication authentication) {
        return userService.changeRole(id, request.role(), authentication.getName());
    }

    @PutMapping("/users/{id}/organization")
    public UserDto changeOrganization(@PathVariable Long id, @RequestBody OrganizationChangeRequest request) {
        return userService.changeOrganization(id, request.organizationId());
    }

    @PutMapping("/users/{id}/enabled")
    public UserDto setEnabled(@PathVariable Long id, @RequestBody EnabledRequest request,
                              Authentication authentication) {
        return userService.setEnabled(id, request.enabled(), authentication.getName());
    }
}