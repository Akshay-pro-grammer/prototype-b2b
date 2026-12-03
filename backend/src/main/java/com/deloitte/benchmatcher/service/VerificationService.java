package com.deloitte.benchmatcher.service;

import com.deloitte.benchmatcher.dto.ResumeParsedDto;
import com.deloitte.benchmatcher.entity.InternalProject;
import com.deloitte.benchmatcher.repository.InternalProjectRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VerificationService {

    private final InternalProjectRepository internalProjectRepository;

    public VerificationService(InternalProjectRepository internalProjectRepository) {
        this.internalProjectRepository = internalProjectRepository;
    }

    public VerificationResult verifyProjects(ResumeParsedDto parsedDto) {
        List<InternalProject> internalProjects = internalProjectRepository.findAll();
        List<String> matchedProjectNames = new ArrayList<>();

        if (parsedDto.getProjects() != null) {
            for (ResumeParsedDto.ProjectDto candidateProject : parsedDto.getProjects()) {
                String candidateName = candidateProject.getName();
                String candidateDescription = candidateProject.getDescription();

                if (candidateName == null || candidateName.isBlank()) {
                    continue;
                }

                for (InternalProject internalProject : internalProjects) {
                    boolean nameMatch = matches(candidateName, internalProject.getProjectName());
                    boolean keywordMatch = internalProject.getKeywords().stream()
                            .anyMatch(keyword -> matches(candidateName, keyword) ||
                                    (candidateDescription != null && matches(candidateDescription, keyword)));

                    if (nameMatch || keywordMatch) {
                        matchedProjectNames.add(internalProject.getProjectName());
                        break; // Move to next candidate project once matched
                    }
                }
            }
        }

        // Remove duplicates
        List<String> uniqueMatches = matchedProjectNames.stream().distinct().collect(Collectors.toList());
        boolean isVerified = !uniqueMatches.isEmpty();

        return new VerificationResult(isVerified, uniqueMatches);
    }

    private boolean matches(String text, String pattern) {
        if (text == null || pattern == null) return false;
        return text.toLowerCase().contains(pattern.toLowerCase());
    }

    public record VerificationResult(boolean isVerified, List<String> verifiedProjectNames) {}
}