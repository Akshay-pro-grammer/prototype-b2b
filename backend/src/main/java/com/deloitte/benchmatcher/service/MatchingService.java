package com.deloitte.benchmatcher.service;

import com.deloitte.benchmatcher.dto.CandidateMatchResponse;
import com.deloitte.benchmatcher.dto.PmMatchRequest;
import com.deloitte.benchmatcher.entity.BenchProfile;
import com.deloitte.benchmatcher.entity.ProjectRequirement;
import com.deloitte.benchmatcher.repository.BenchProfileRepository;
import com.deloitte.benchmatcher.repository.ProjectRequirementRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class MatchingService {

    private final BenchProfileRepository benchProfileRepository;
    private final ProjectRequirementRepository requirementRepository;
    private final EmbeddingService embeddingService;

    @Value("${app.matching.weights.skills:0.50}")
    private double skillsWeight;

    @Value("${app.matching.weights.projects:0.35}")
    private double projectsWeight;

    @Value("${app.matching.weights.experience:0.15}")
    private double experienceWeight;

    @Value("${app.matching.verification-boost:0.08}")
    private double verificationBoost;

    @Value("${app.matching.max-results:20}")
    private int maxResults;

    public MatchingService(BenchProfileRepository benchProfileRepository,
                           ProjectRequirementRepository requirementRepository,
                           EmbeddingService embeddingService) {
        this.benchProfileRepository = benchProfileRepository;
        this.requirementRepository = requirementRepository;
        this.embeddingService = embeddingService;
    }

    @Transactional
    public List<CandidateMatchResponse> matchCandidates(PmMatchRequest request) {
        // 1. Vectorize the requirement
        float[] queryVec = embeddingService.embedRequirement(request.getRequirementText());

        // 2. Fetch candidates based on filters
        List<BenchProfile> candidates;
        if (Boolean.TRUE.equals(request.getVerifiedOnly())) {
            candidates = benchProfileRepository.findByStatusAndIsVerifiedTrue("BENCH");
        } else {
            candidates = benchProfileRepository.findByStatus("BENCH");
        }

        // 3. Save the requirement for logging
        ProjectRequirement requirement = new ProjectRequirement();
        requirement.setPmName(request.getPmName());
        requirement.setTitle(request.getTitle());
        requirement.setRequirementText(request.getRequirementText());
        requirement.setRequirementEmbedding(queryVec);
        requirement.setCreatedAt(OffsetDateTime.now());
        requirementRepository.save(requirement);

        // 4. Compute scores for each candidate
        List<CandidateMatchResponse> results = new ArrayList<>();

        for (BenchProfile profile : candidates) {
            CandidateMatchResponse response = computeMatch(profile, queryVec);
            if (response != null) {
                results.add(response);
            }
        }

        // 5. Sort based on sortBy parameter
        sortResults(results, request.getSortBy());

        // 6. Return top N results
        return results.stream().limit(maxResults).toList();
    }

    private CandidateMatchResponse computeMatch(BenchProfile profile, float[] queryVec) {
        float[] skillsVec = profile.getSkillsEmbedding();
        float[] projectsVec = profile.getProjectsEmbedding();
        float[] experienceVec = profile.getExperienceEmbedding();

        // Skip if any embedding is missing
        if (skillsVec.length == 0 || projectsVec.length == 0 || experienceVec.length == 0) {
            return null;
        }

        double skillsSim = VectorMathUtil.cosineSimilarityClamped(skillsVec, queryVec);
        double projectsSim = VectorMathUtil.cosineSimilarityClamped(projectsVec, queryVec);
        double experienceSim = VectorMathUtil.cosineSimilarityClamped(experienceVec, queryVec);

        double baseScore = (skillsWeight * skillsSim) +
                (projectsWeight * projectsSim) +
                (experienceWeight * experienceSim);

        double verificationBonus = Boolean.TRUE.equals(profile.getIsVerified()) ? verificationBoost : 0.0;
        double finalScore = Math.min(1.0, baseScore + verificationBonus);

        return CandidateMatchResponse.builder()
                .employeeId(profile.getEmployeeId())
                .fullName(profile.getFullName())
                .email(profile.getEmail())
                .selfIntroClaim(profile.getSelfIntroClaim())
                .isVerified(profile.getIsVerified())
                .verifiedProjectNames(profile.getVerifiedProjectNames())
                .skills(profile.getParsedSkills())
                .finalScore(finalScore)
                .breakdown(CandidateMatchResponse.ScoreBreakdown.builder()
                        .skillsScore(skillsSim)
                        .projectsScore(projectsSim)
                        .experienceScore(experienceSim)
                        .build())
                .build();
    }

    private void sortResults(List<CandidateMatchResponse> results, String sortBy) {
        if ("VERIFIED_FIRST".equalsIgnoreCase(sortBy)) {
            results.sort(Comparator
                    .comparing((CandidateMatchResponse r) -> r.getIsVerified() ? 0 : 1)
                    .thenComparing(CandidateMatchResponse::getFinalScore, Comparator.reverseOrder()));
        } else {
            // BEST_MATCH (default)
            results.sort(Comparator.comparing(CandidateMatchResponse::getFinalScore, Comparator.reverseOrder()));
        }
    }

    @Transactional
    public BenchProfile updateCandidateStatus(String employeeId, String status) {
        System.out.println("DEBUG MatchingService: updateCandidateStatus called with employeeId=" + employeeId + ", status=" + status);
        BenchProfile profile = benchProfileRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + employeeId));

        System.out.println("DEBUG MatchingService: Found profile, current status=" + profile.getStatus());
        profile.setStatus(status);
        profile.setUpdatedAt(OffsetDateTime.now());
        BenchProfile saved = benchProfileRepository.save(profile);
        System.out.println("DEBUG MatchingService: Saved profile, new status=" + saved.getStatus());
        return saved;
    }
}