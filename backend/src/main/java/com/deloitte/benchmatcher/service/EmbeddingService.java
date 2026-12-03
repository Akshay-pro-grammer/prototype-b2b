package com.deloitte.benchmatcher.service;

import com.deloitte.benchmatcher.dto.ResumeParsedDto;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final boolean useRealModel;
    private static final int EMBEDDING_DIMENSION = 384; // nomic-embed-text dimension

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
        // Test if the real model is available
        this.useRealModel = testModelAvailability();
    }

    private boolean testModelAvailability() {
        try {
            // Quick test to see if Ollama is reachable
            float[] test = embeddingModel.embed("test");
            return test != null && test.length > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public float[] embedSkills(List<String> skills) {
        String text = buildSkillsText(skills);
        return embed(text);
    }

    public float[] embedProjects(List<ResumeParsedDto.ProjectDto> projects) {
        String text = buildProjectsText(projects);
        return embed(text);
    }

    public float[] embedExperience(List<ResumeParsedDto.ExperienceDto> experience) {
        String text = buildExperienceText(experience);
        return embed(text);
    }

    public float[] embedRequirement(String requirementText) {
        return embed(requirementText);
    }

    private float[] embed(String text) {
        if (useRealModel) {
            try {
                return embeddingModel.embed(text);
            } catch (Exception e) {
                // Fall back to deterministic embedding
            }
        }
        return generateDeterministicEmbedding(text);
    }

    private float[] generateDeterministicEmbedding(String text) {
        float[] embedding = new float[EMBEDDING_DIMENSION];
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(text.getBytes());

            // Use hash to generate deterministic pseudo-random values
            for (int i = 0; i < EMBEDDING_DIMENSION; i++) {
                int hashIndex = i % hash.length;
                // Convert byte to float in range [-1, 1]
                embedding[i] = ((hash[hashIndex] & 0xFF) - 128) / 128.0f;
            }

            // Normalize to unit vector
            double norm = 0;
            for (float v : embedding) {
                norm += v * v;
            }
            norm = Math.sqrt(norm);
            if (norm > 0) {
                for (int i = 0; i < embedding.length; i++) {
                    embedding[i] /= norm;
                }
            }
        } catch (NoSuchAlgorithmException e) {
            // Fallback to simple hash-based
            int hash = text.hashCode();
            for (int i = 0; i < EMBEDDING_DIMENSION; i++) {
                embedding[i] = ((hash >>> (i % 32)) & 0xFF) / 255.0f - 0.5f;
            }
        }
        return embedding;
    }

    private String buildSkillsText(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return "Skills: None specified";
        }
        return "Skills: " + String.join(", ", skills);
    }

    private String buildProjectsText(List<ResumeParsedDto.ProjectDto> projects) {
        if (projects == null || projects.isEmpty()) {
            return "Projects: None specified";
        }
        return "Projects: " + projects.stream()
                .map(p -> p.getName() + " - " + p.getDescription() +
                        (p.getTechStack() != null && !p.getTechStack().isEmpty() ?
                                " (Tech: " + String.join(", ", p.getTechStack()) + ")" : ""))
                .collect(Collectors.joining("; "));
    }

    private String buildExperienceText(List<ResumeParsedDto.ExperienceDto> experience) {
        if (experience == null || experience.isEmpty()) {
            return "Experience: None specified";
        }
        return "Experience: " + experience.stream()
                .map(e -> e.getRole() + " at " + e.getCompany() + " (" + e.getDuration() + ") - " + e.getSummary())
                .collect(Collectors.joining("; "));
    }
}