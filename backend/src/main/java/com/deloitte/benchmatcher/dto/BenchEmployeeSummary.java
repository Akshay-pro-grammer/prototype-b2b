package com.deloitte.benchmatcher.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BenchEmployeeSummary {
    private String employeeId;
    private String fullName;
    private String email;
    private String selfIntroClaim;
    private String status;
    private Boolean isVerified;
    private List<String> verifiedProjectNames;
    private List<String> skills;
}