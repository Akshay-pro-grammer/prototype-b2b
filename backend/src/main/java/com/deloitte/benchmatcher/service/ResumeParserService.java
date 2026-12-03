package com.deloitte.benchmatcher.service;

import com.deloitte.benchmatcher.dto.ResumeParsedDto;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ResumeParserService {

    private final ChatClient chatClient;
    private final boolean useRealModel;

    public ResumeParserService(ChatClient chatClient) {
        this.chatClient = chatClient;
        // Disable real model for now since Ollama is not running
        // In production, this would test Ollama availability
        this.useRealModel = false;
    }

    public ResumeParsedDto parseResume(String resumeText) {
        // Always use fallback parser since Ollama is not configured
        return parseResumeFallback(resumeText);
    }

    private ResumeParsedDto parseResumeFallback(String resumeText) {
        ResumeParsedDto result = new ResumeParsedDto();
        result.setSkills(extractSkills(resumeText));
        result.setProjects(extractProjects(resumeText));
        result.setExperience(extractExperience(resumeText));
        return result;
    }

    private List<String> extractSkills(String text) {
        List<String> skills = new ArrayList<>();
        // Common tech skills to look for
        String[] skillKeywords = {
            "Java", "Spring", "Spring Boot", "Python", "JavaScript", "TypeScript",
            "React", "Angular", "Vue", "Node.js", "Express", "Django", "Flask",
            "PostgreSQL", "MySQL", "MongoDB", "Redis", "Elasticsearch",
            "Docker", "Kubernetes", "AWS", "Azure", "GCP", "Terraform",
            "Kafka", "RabbitMQ", "Microservices", "REST", "GraphQL", "gRPC",
            "Git", "Jenkins", "CI/CD", "Maven", "Gradle", "JUnit", "TestNG",
            "SAP", "ABAP", "Fiori", "S/4HANA", "Oracle", "SQL Server",
            "Machine Learning", "TensorFlow", "PyTorch", "Scikit-learn",
            "Data Science", "Pandas", "NumPy", "Spark", "Hadoop", "Airflow"
        };

        String lowerText = text.toLowerCase();
        for (String skill : skillKeywords) {
            if (lowerText.contains(skill.toLowerCase())) {
                skills.add(skill);
            }
        }
        return skills.isEmpty() ? List.of("General Programming") : skills;
    }

    private List<ResumeParsedDto.ProjectDto> extractProjects(String text) {
        List<ResumeParsedDto.ProjectDto> projects = new ArrayList<>();
        // Simple heuristic: look for lines containing "project" or "Project"
        String[] lines = text.split("\n");
        for (String line : lines) {
            String lower = line.toLowerCase();
            if (lower.contains("project") && line.length() > 20) {
                ResumeParsedDto.ProjectDto project = new ResumeParsedDto.ProjectDto();
                project.setName(cleanProjectName(line));
                project.setDescription(line.trim());
                project.setTechStack(extractSkills(line));
                projects.add(project);
            }
        }
        // If no projects found, create a generic one
        if (projects.isEmpty()) {
            ResumeParsedDto.ProjectDto project = new ResumeParsedDto.ProjectDto();
            project.setName("Professional Experience");
            project.setDescription("Extracted from resume: " + text.substring(0, Math.min(200, text.length())) + "...");
            project.setTechStack(extractSkills(text));
            projects.add(project);
        }
        return projects;
    }

    private String cleanProjectName(String line) {
        String cleaned = line.trim();
        // Remove leading bullet points, dashes, etc.
        cleaned = cleaned.replaceAll("^[-•*\\s]+", "");
        // Take first 80 chars
        if (cleaned.length() > 80) {
            cleaned = cleaned.substring(0, 80) + "...";
        }
        return cleaned;
    }

    private List<ResumeParsedDto.ExperienceDto> extractExperience(String text) {
        List<ResumeParsedDto.ExperienceDto> experience = new ArrayList<>();
        String[] lines = text.split("\n");
        for (String line : lines) {
            String lower = line.toLowerCase();
            // Look for job titles and company patterns
            if ((lower.contains("engineer") || lower.contains("developer") || lower.contains("analyst")
                    || lower.contains("manager") || lower.contains("lead") || lower.contains("architect")
                    || lower.contains("consultant") || lower.contains("specialist"))
                    && line.length() > 15) {
                ResumeParsedDto.ExperienceDto exp = new ResumeParsedDto.ExperienceDto();
                exp.setRole(extractRole(line));
                exp.setCompany(extractCompany(line));
                exp.setDuration("N/A");
                exp.setSummary(line.trim());
                experience.add(exp);
            }
        }
        // If no experience found, create a generic one
        if (experience.isEmpty()) {
            ResumeParsedDto.ExperienceDto exp = new ResumeParsedDto.ExperienceDto();
            exp.setRole("Professional");
            exp.setCompany("Organization");
            exp.setDuration("N/A");
            exp.setSummary(text.substring(0, Math.min(300, text.length())) + "...");
            experience.add(exp);
        }
        return experience;
    }

    private String extractRole(String line) {
        String[] roles = {"Software Engineer", "Senior Engineer", "Lead Engineer", "Principal Engineer",
                "Developer", "Senior Developer", "Full Stack Developer", "Backend Developer",
                "Frontend Developer", "DevOps Engineer", "Data Engineer", "ML Engineer",
                "Analyst", "Senior Analyst", "Business Analyst", "Systems Analyst",
                "Manager", "Engineering Manager", "Technical Lead", "Architect",
                "Consultant", "Senior Consultant", "Specialist"};
        String lower = line.toLowerCase();
        for (String role : roles) {
            if (lower.contains(role.toLowerCase())) {
                return role;
            }
        }
        return "Professional";
    }

    private String extractCompany(String line) {
        // Simple heuristic: look for capitalized words that might be company names
        Pattern pattern = Pattern.compile("\\b[A-Z][a-z]+(?:\\s+[A-Z][a-z]+)*\\b");
        Matcher matcher = pattern.matcher(line);
        while (matcher.find()) {
            String candidate = matcher.group();
            if (!candidate.equalsIgnoreCase("Java") && !candidate.equalsIgnoreCase("Spring")
                    && !candidate.equalsIgnoreCase("Python") && candidate.length() > 2) {
                return candidate;
            }
        }
        return "Organization";
    }

    private String buildParsingPrompt(String resumeText) {
        return """
                You are an expert resume parser for Deloitte consulting. Extract structured information from the resume text below.

                Return ONLY valid JSON matching this exact structure:
                {
                  "skills": ["skill1", "skill2", ...],
                  "projects": [
                    {
                      "name": "Project Name",
                      "description": "Brief description of the project",
                      "techStack": ["tech1", "tech2", ...]
                    }
                  ],
                  "experience": [
                    {
                      "role": "Job Title",
                      "company": "Company Name",
                      "duration": "Duration (e.g., 2 years, Jan 2020 - Dec 2021)",
                      "summary": "Brief summary of responsibilities and achievements"
                    }
                  ]
                }

                Rules:
                - Extract ALL technical skills mentioned (languages, frameworks, tools, platforms, databases, cloud, methodologies)
                - Extract ALL projects with their names, descriptions, and technology stacks
                - Extract ALL work experience entries with role, company, duration, and summary
                - If a field is not found, return an empty array []
                - Do not include any explanatory text, only the JSON
                - Ensure valid JSON syntax

                Resume Text:
                """ + resumeText;
    }
}