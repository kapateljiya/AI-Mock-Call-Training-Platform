package com.mockcall.backend.service;

import com.mockcall.backend.dto.Dtos.RubricDto;
import com.mockcall.backend.dto.Dtos.ScenarioRequest;
import com.mockcall.backend.dto.Dtos.ScenarioResponse;
import com.mockcall.backend.entity.Industry;
import com.mockcall.backend.entity.Role;
import com.mockcall.backend.entity.RubricCriterion;
import com.mockcall.backend.entity.Scenario;
import com.mockcall.backend.entity.ScenarioType;
import com.mockcall.backend.entity.User;
import com.mockcall.backend.exception.ApiException;
import com.mockcall.backend.repository.ScenarioRepository;
import com.mockcall.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ScenarioService {

    private final ScenarioRepository scenarioRepository;
    private final UserRepository userRepository;

    public ScenarioService(ScenarioRepository scenarioRepository, UserRepository userRepository) {
        this.scenarioRepository = scenarioRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<ScenarioResponse> list(String email) {
        User me = currentUser(email);
        List<Scenario> scenarios;
        if (me.getRole() == Role.ADMIN) {
            scenarios = scenarioRepository.findAllByOrderByCreatedAtDesc();
        } else if (me.getOrganization() != null) {
            scenarios = scenarioRepository.findForTrainer(me.getId(), me.getOrganization().getIndustry());
        } else {
            scenarios = scenarioRepository.findByCreatedByIdOrderByCreatedAtDesc(me.getId());
        }
        return scenarios.stream().map(s -> toResponse(s, me)).toList();
    }

    @Transactional(readOnly = true)
    public ScenarioResponse get(Long id, String email) {
        User me = currentUser(email);
        Scenario scenario = find(id);
        if (!canView(scenario, me)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot view this scenario");
        }
        return toResponse(scenario, me);
    }

    public ScenarioResponse create(ScenarioRequest request, String email) {
        User me = currentUser(email);
        if (me.getRole() == Role.TRAINER && me.getOrganization() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "You are not assigned to an organization yet. Please ask your admin.");
        }
        Scenario scenario = new Scenario();
        scenario.setCreatedBy(me);
        scenario.setType(ScenarioType.ASSIGNED);
        scenario.setIndustry(resolveIndustry(me, request.industry()));
        apply(scenario, request);
        return toResponse(scenarioRepository.save(scenario), me);
    }

    public ScenarioResponse update(Long id, ScenarioRequest request, String email) {
        User me = currentUser(email);
        Scenario scenario = find(id);
        if (!canEdit(scenario, me)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the owner can edit this scenario");
        }
        apply(scenario, request); // the industry of an existing scenario never changes
        return toResponse(scenario, me);
    }

    public void delete(Long id, String email) {
        User me = currentUser(email);
        Scenario scenario = find(id);
        if (!canEdit(scenario, me)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the owner can delete this scenario");
        }
        scenarioRepository.delete(scenario);
    }

    /** Copies a scenario you can see (for example a template) into your own library. */
    public ScenarioResponse copy(Long id, String email) {
        User me = currentUser(email);
        Scenario source = find(id);
        if (!canView(source, me)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot view this scenario");
        }
        Scenario copy = new Scenario();
        copy.setCreatedBy(me);
        copy.setType(ScenarioType.ASSIGNED);
        copy.setIndustry(source.getIndustry());
        copy.setTitle(source.getTitle() + " (copy)");
        copy.setCandidateName(source.getCandidateName());
        copy.setCandidateBackground(source.getCandidateBackground());
        copy.setCandidateSituation(source.getCandidateSituation());
        copy.setJobFacts(source.getJobFacts());
        copy.setHiddenPrompt(source.getHiddenPrompt());
        copy.setLanguage(source.getLanguage());
        copy.setDifficulty(source.getDifficulty());
        copy.setTemplate(false);
        for (RubricCriterion c : source.getRubric()) {
            RubricCriterion criterion = new RubricCriterion();
            criterion.setCriterion(c.getCriterion());
            criterion.setDescription(c.getDescription());
            copy.addCriterion(criterion);
        }
        return toResponse(scenarioRepository.save(copy), me);
    }

    // ---------- helpers ----------

    private void apply(Scenario scenario, ScenarioRequest r) {
        scenario.setTitle(r.title().trim());
        scenario.setCandidateName(r.candidateName().trim());
        scenario.setCandidateBackground(r.candidateBackground());
        scenario.setCandidateSituation(r.candidateSituation());
        scenario.setJobFacts(r.jobFacts());
        scenario.setHiddenPrompt(r.hiddenPrompt());
        scenario.setLanguage(r.language());
        scenario.setDifficulty(r.difficulty());
        scenario.setTemplate(r.template());
        scenario.getRubric().clear();
        for (RubricDto dto : r.rubric()) {
            RubricCriterion criterion = new RubricCriterion();
            criterion.setCriterion(dto.criterion().trim());
            criterion.setDescription(dto.description());
            scenario.addCriterion(criterion);
        }
    }

    /** Trainers always use their organization's industry. Admins without an organization must choose one. */
    private Industry resolveIndustry(User user, Industry requested) {
        if (user.getOrganization() != null) {
            return user.getOrganization().getIndustry();
        }
        if (requested != null) {
            return requested;
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Please choose an industry");
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private Scenario find(Long id) {
        return scenarioRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Scenario not found"));
    }

    private boolean canView(Scenario scenario, User user) {
        if (user.getRole() == Role.ADMIN) return true;
        if (scenario.getCreatedBy().getId().equals(user.getId())) return true;
        return scenario.isTemplate()
                && user.getOrganization() != null
                && user.getOrganization().getIndustry() == scenario.getIndustry();
    }

    private boolean canEdit(Scenario scenario, User user) {
        return user.getRole() == Role.ADMIN || scenario.getCreatedBy().getId().equals(user.getId());
    }

    private ScenarioResponse toResponse(Scenario s, User viewer) {
        List<RubricDto> rubric = s.getRubric().stream()
                .map(c -> new RubricDto(c.getCriterion(), c.getDescription()))
                .toList();
        return new ScenarioResponse(
                s.getId(), s.getTitle(), s.getIndustry(), s.getCandidateName(),
                s.getCandidateBackground(), s.getCandidateSituation(), s.getJobFacts(), s.getHiddenPrompt(),
                s.getLanguage(), s.getDifficulty(), s.isTemplate(), s.isReviewed(),
                s.getCreatedBy().getId(), s.getCreatedBy().getName(), canEdit(s, viewer),
                rubric, s.getCreatedAt());
    }
}