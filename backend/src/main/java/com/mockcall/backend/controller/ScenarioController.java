package com.mockcall.backend.controller;

import com.mockcall.backend.dto.Dtos.ScenarioRequest;
import com.mockcall.backend.dto.Dtos.ScenarioResponse;
import com.mockcall.backend.service.ScenarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/scenarios")
public class ScenarioController {

    private final ScenarioService scenarioService;

    public ScenarioController(ScenarioService scenarioService) {
        this.scenarioService = scenarioService;
    }

    @GetMapping
    public List<ScenarioResponse> list(Authentication authentication) {
        return scenarioService.list(authentication.getName());
    }

    @GetMapping("/{id}")
    public ScenarioResponse get(@PathVariable Long id, Authentication authentication) {
        return scenarioService.get(id, authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScenarioResponse create(@Valid @RequestBody ScenarioRequest request, Authentication authentication) {
        return scenarioService.create(request, authentication.getName());
    }

    @PutMapping("/{id}")
    public ScenarioResponse update(@PathVariable Long id, @Valid @RequestBody ScenarioRequest request,
                                   Authentication authentication) {
        return scenarioService.update(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        scenarioService.delete(id, authentication.getName());
    }

    @PostMapping("/{id}/copy")
    @ResponseStatus(HttpStatus.CREATED)
    public ScenarioResponse copy(@PathVariable Long id, Authentication authentication) {
        return scenarioService.copy(id, authentication.getName());
    }
}