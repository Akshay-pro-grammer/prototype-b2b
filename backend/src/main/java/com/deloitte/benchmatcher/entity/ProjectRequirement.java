package com.deloitte.benchmatcher.entity;

import com.deloitte.benchmatcher.config.ObjectMapperHolder;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "project_requirements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pm_name", nullable = false, length = 150)
    private String pmName;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "requirement_text", nullable = false, columnDefinition = "CLOB")
    private String requirementText;

    @Column(name = "requirement_embedding_json", columnDefinition = "CLOB")
    private String requirementEmbeddingJson;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Transient
    public float[] getRequirementEmbedding() {
        if (requirementEmbeddingJson == null || requirementEmbeddingJson.isBlank()) {
            return new float[0];
        }
        try {
            return ObjectMapperHolder.INSTANCE.readValue(requirementEmbeddingJson, float[].class);
        } catch (Exception e) {
            return new float[0];
        }
    }

    public void setRequirementEmbedding(float[] embedding) {
        try {
            this.requirementEmbeddingJson = ObjectMapperHolder.INSTANCE.writeValueAsString(embedding);
        } catch (Exception e) {
            this.requirementEmbeddingJson = "[]";
        }
    }
}