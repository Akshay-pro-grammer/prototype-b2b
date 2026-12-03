package com.deloitte.benchmatcher.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatusUpdateRequest {
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "BENCH|SHORTLISTED|ALLOCATED", message = "Status must be BENCH, SHORTLISTED, or ALLOCATED")
    private String status;
}