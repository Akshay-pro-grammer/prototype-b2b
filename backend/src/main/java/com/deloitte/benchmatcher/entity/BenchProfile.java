package com.deloitte.benchmatcher.entity;

import com.deloitte.benchmatcher.config.ObjectMapperHolder;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "bench_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BenchProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", unique = true, nullable = false, length = 50)
    private String employeeId;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email", unique = true, nullable = false, length = 150)
    private String email;

    @Column(name = "self_intro_claim", columnDefinition = "CLOB")
    private String selfIntroClaim;

    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private String status = "BENCH";

    @Column(name = "parsed_skills_json", nullable = false, columnDefinition = "CLOB")
    @Builder.Default
    private String parsedSkillsJson = "[]";

    @Column(name = "parsed_projects_json", nullable = false, columnDefinition = "CLOB")
    @Builder.Default
    private String parsedProjectsJson = "[]";

    @Column(name = "parsed_experience_json", nullable = false, columnDefinition = "CLOB")
    @Builder.Default
    private String parsedExperienceJson = "[]";

    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private Boolean isVerified = false;

    @Column(name = "verified_project_names_json", columnDefinition = "CLOB")
    @Builder.Default
    private String verifiedProjectNamesJson = "[]";

    @Column(name = "skills_embedding_json", columnDefinition = "CLOB")
    private String skillsEmbeddingJson;

    @Column(name = "projects_embedding_json", columnDefinition = "CLOB")
    private String projectsEmbeddingJson;

    @Column(name = "experience_embedding_json", columnDefinition = "CLOB")
    private String experienceEmbeddingJson;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    // Transient helpers for JSON conversion
    @Transient
    public List<String> getParsedSkills() {
        return parseJsonArray(parsedSkillsJson);
    }

    public void setParsedSkills(List<String> skills) {
        this.parsedSkillsJson = toJsonArray(skills);
    }

    @Transient
    public List<ProjectDto> getParsedProjects() {
        return parseJsonArrayProjects(parsedProjectsJson);
    }

    public void setParsedProjects(List<ProjectDto> projects) {
        this.parsedProjectsJson = toJsonArray(projects);
    }

    @Transient
    public List<ExperienceDto> getParsedExperience() {
        return parseJsonArrayExperience(parsedExperienceJson);
    }

    public void setParsedExperience(List<ExperienceDto> experience) {
        this.parsedExperienceJson = toJsonArray(experience);
    }

    @Transient
    public List<String> getVerifiedProjectNames() {
        return parseJsonArray(verifiedProjectNamesJson);
    }

    public void setVerifiedProjectNames(List<String> names) {
        this.verifiedProjectNamesJson = toJsonArray(names);
    }

    @Transient
    public float[] getSkillsEmbedding() {
        return parseFloatArray(skillsEmbeddingJson);
    }

    public void setSkillsEmbedding(float[] embedding) {
        this.skillsEmbeddingJson = toJsonArray(embedding);
    }

    @Transient
    public float[] getProjectsEmbedding() {
        return parseFloatArray(projectsEmbeddingJson);
    }

    public void setProjectsEmbedding(float[] embedding) {
        this.projectsEmbeddingJson = toJsonArray(embedding);
    }

    @Transient
    public float[] getExperienceEmbedding() {
        return parseFloatArray(experienceEmbeddingJson);
    }

    public void setExperienceEmbedding(float[] embedding) {
        this.experienceEmbeddingJson = toJsonArray(embedding);
    }

    private List<String> parseJsonArray(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return ObjectMapperHolder.INSTANCE.readValue(json,
                    ObjectMapperHolder.INSTANCE.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (Exception e) {
            return List.of();
        }
    }

    private List<ProjectDto> parseJsonArrayProjects(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return ObjectMapperHolder.INSTANCE.readValue(json,
                    ObjectMapperHolder.INSTANCE.getTypeFactory().constructCollectionType(List.class, ProjectDto.class));
        } catch (Exception e) {
            return List.of();
        }
    }

    private List<ExperienceDto> parseJsonArrayExperience(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return ObjectMapperHolder.INSTANCE.readValue(json,
                    ObjectMapperHolder.INSTANCE.getTypeFactory().constructCollectionType(List.class, ExperienceDto.class));
        } catch (Exception e) {
            return List.of();
        }
    }

    private float[] parseFloatArray(String json) {
        if (json == null || json.isBlank()) return new float[0];
        try {
            return ObjectMapperHolder.INSTANCE.readValue(json, float[].class);
        } catch (Exception e) {
            return new float[0];
        }
    }

    private String toJsonArray(Object obj) {
        try {
            return ObjectMapperHolder.INSTANCE.writeValueAsString(obj);
        } catch (Exception e) {
            return "[]";
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectDto {
        private String name;
        private String description;
        private List<String> techStack;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExperienceDto {
        private String role;
        private String company;
        private String duration;
        private String summary;
    }
}