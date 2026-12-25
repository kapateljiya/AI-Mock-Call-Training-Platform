package com.mockcall.backend.dto;

import com.mockcall.backend.entity.Difficulty;
import com.mockcall.backend.entity.Industry;
import com.mockcall.backend.entity.Language;
import com.mockcall.backend.entity.Organization;
import com.mockcall.backend.entity.Role;
import com.mockcall.backend.entity.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public final class Dtos {

    private Dtos() {}

    // ---------- auth ----------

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

    // ---------- admin ----------

    public record CreateUserRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 6, max = 100) String password,
            @NotNull Role role,
            Long organizationId) {}

    public record RoleRequest(@NotNull Role role) {}

    public record OrganizationChangeRequest(Long organizationId) {}

    public record EnabledRequest(boolean enabled) {}

    // ---------- scenarios ----------

    public record RubricDto(
            @NotBlank @Size(max = 150) String criterion,
            String description) {}

    public record ScenarioRequest(
            @NotBlank @Size(max = 200) String title,
            Industry industry,
            @NotBlank @Size(max = 100) String candidateName,
            String candidateBackground,
            String candidateSituation,
            String jobFacts,
            String hiddenPrompt,
            @NotNull Language language,
            @NotNull Difficulty difficulty,
            boolean template,
            @Valid @NotEmpty(message = "Add at least one rubric criterion") List<RubricDto> rubric) {}

    public record ScenarioResponse(
            Long id,
            String title,
            Industry industry,
            String candidateName,
            String candidateBackground,
            String candidateSituation,
            String jobFacts,
            String hiddenPrompt,
            Language language,
            Difficulty difficulty,
            boolean template,
            boolean reviewed,
            Long createdById,
            String createdByName,
            boolean editable,
            List<RubricDto> rubric,
            LocalDateTime createdAt) {}
}