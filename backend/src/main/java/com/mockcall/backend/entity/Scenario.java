package com.mockcall.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "scenarios")
public class Scenario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Industry industry;

    @ManyToOne(optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ScenarioType type = ScenarioType.ASSIGNED;

    @Column(name = "is_template", nullable = false)
    private boolean template = false;

    @Column(nullable = false)
    private boolean reviewed = false;

    @Column(name = "candidate_name", nullable = false, length = 100)
    private String candidateName;

    @Column(name = "candidate_background", columnDefinition = "TEXT")
    private String candidateBackground;

    @Column(name = "candidate_situation", columnDefinition = "TEXT")
    private String candidateSituation;

    @Column(name = "job_facts", columnDefinition = "TEXT")
    private String jobFacts;

    @Column(name = "hidden_prompt", columnDefinition = "TEXT")
    private String hiddenPrompt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Language language = Language.ENGLISH;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty = Difficulty.NEUTRAL;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "scenario", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<RubricCriterion> rubric = new ArrayList<>();

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void addCriterion(RubricCriterion criterion) {
        criterion.setScenario(this);
        rubric.add(criterion);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Industry getIndustry() { return industry; }
    public void setIndustry(Industry industry) { this.industry = industry; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public ScenarioType getType() { return type; }
    public void setType(ScenarioType type) { this.type = type; }
    public boolean isTemplate() { return template; }
    public void setTemplate(boolean template) { this.template = template; }
    public boolean isReviewed() { return reviewed; }
    public void setReviewed(boolean reviewed) { this.reviewed = reviewed; }
    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }
    public String getCandidateBackground() { return candidateBackground; }
    public void setCandidateBackground(String candidateBackground) { this.candidateBackground = candidateBackground; }
    public String getCandidateSituation() { return candidateSituation; }
    public void setCandidateSituation(String candidateSituation) { this.candidateSituation = candidateSituation; }
    public String getJobFacts() { return jobFacts; }
    public void setJobFacts(String jobFacts) { this.jobFacts = jobFacts; }
    public String getHiddenPrompt() { return hiddenPrompt; }
    public void setHiddenPrompt(String hiddenPrompt) { this.hiddenPrompt = hiddenPrompt; }
    public Language getLanguage() { return language; }
    public void setLanguage(Language language) { this.language = language; }
    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<RubricCriterion> getRubric() { return rubric; }
}