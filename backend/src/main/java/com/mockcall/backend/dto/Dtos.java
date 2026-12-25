package com.mockcall.backend.dto;

import com.mockcall.backend.entity.Industry;
import com.mockcall.backend.entity.Organization;
import com.mockcall.backend.entity.Role;
import com.mockcall.backend.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class Dtos {

    private Dtos() {}

    public record SignupRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 6, max = 100) String password) {}

    public record LoginRequest(
            @NotBlank String email,
            @NotBlank String password) {}

    public record OrganizationDto(Long id, String name, Industry industry) {
        public static OrganizationDto from(Organization o) {
            return o == null ? null : new OrganizationDto(o.getId(), o.getName(), o.getIndustry());
        }
    }

    public record UserDto(Long id, String name, String email, Role role,
                          boolean enabled, OrganizationDto organization) {
        public static UserDto from(User u) {
            return new UserDto(u.getId(), u.getName(), u.getEmail(), u.getRole(),
                    u.isEnabled(), OrganizationDto.from(u.getOrganization()));
        }
    }

    public record AuthResponse(String token, UserDto user) {}
}