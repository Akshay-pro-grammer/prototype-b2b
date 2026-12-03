package com.deloitte.benchmatcher.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PmMatchRequest {
    @NotBlank(message = "PM name is required")
    @Size(max = 150)
    private String pmName;

    @NotBlank(message = "Job title is required")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Requirement text is required")
    @Size(max = 5000)
    private String requirementText;

    private String sortBy = "BEST_MATCH"; // BEST_MATCH, VERIFIED_FIRST

    private Boolean verifiedOnly = false;
}