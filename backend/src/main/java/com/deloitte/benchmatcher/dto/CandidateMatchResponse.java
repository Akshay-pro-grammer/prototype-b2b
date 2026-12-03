package com.deloitte.benchmatcher.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateMatchResponse {
    private String employeeId;
    private String fullName;
    private String email;
    private String selfIntroClaim;
    private Boolean isVerified;
    private List<String> verifiedProjectNames;
    private List<String> skills;
    private Double finalScore;
    private ScoreBreakdown breakdown;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ScoreBreakdown {
        private Double skillsScore;
        private Double projectsScore;
        private Double experienceScore;
    }
}