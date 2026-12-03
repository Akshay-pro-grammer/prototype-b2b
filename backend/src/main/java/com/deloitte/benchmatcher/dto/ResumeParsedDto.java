package com.deloitte.benchmatcher.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeParsedDto {
    private List<String> skills;
    private List<ProjectDto> projects;
    private List<ExperienceDto> experience;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProjectDto {
        private String name;
        private String description;
        private List<String> techStack;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExperienceDto {
        private String role;
        private String company;
        private String duration;
        private String summary;
    }
}