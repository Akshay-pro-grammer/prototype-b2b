package com.deloitte.benchmatcher.controller;

import com.deloitte.benchmatcher.dto.BenchEmployeeSummary;
import com.deloitte.benchmatcher.dto.EmployeeRegisterRequest;
import com.deloitte.benchmatcher.dto.EmployeeRegisterResponse;
import com.deloitte.benchmatcher.entity.BenchProfile;
import com.deloitte.benchmatcher.service.EmbeddingService;
import com.deloitte.benchmatcher.service.MatchingService;
import com.deloitte.benchmatcher.service.PdfExtractionService;
import com.deloitte.benchmatcher.service.ResumeParserService;
import com.deloitte.benchmatcher.service.VerificationService;
import com.deloitte.benchmatcher.repository.BenchProfileRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final BenchProfileRepository benchProfileRepository;
    private final PdfExtractionService pdfExtractionService;
    private final ResumeParserService resumeParserService;
    private final VerificationService verificationService;
    private final EmbeddingService embeddingService;
    private final MatchingService matchingService;

    public EmployeeController(BenchProfileRepository benchProfileRepository,
                              PdfExtractionService pdfExtractionService,
                              ResumeParserService resumeParserService,
                              VerificationService verificationService,
                              EmbeddingService embeddingService,
                              MatchingService matchingService) {
        this.benchProfileRepository = benchProfileRepository;
        this.pdfExtractionService = pdfExtractionService;
        this.resumeParserService = resumeParserService;
        this.verificationService = verificationService;
        this.embeddingService = embeddingService;
        this.matchingService = matchingService;
    }

    @PostMapping("/register")
    public ResponseEntity<EmployeeRegisterResponse> registerEmployee(
            @RequestPart("employeeId") String employeeId,
            @RequestPart("fullName") String fullName,
            @RequestPart("email") String email,
            @RequestPart(value = "selfIntroClaim", required = false) String selfIntroClaim,
            @RequestPart("resume") MultipartFile resume) {

        // Check if employee already exists
        if (benchProfileRepository.findByEmployeeId(employeeId).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(EmployeeRegisterResponse.builder()
                            .employeeId(employeeId)
                            .message("Employee ID already exists")
                            .build());
        }

        if (benchProfileRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(EmployeeRegisterResponse.builder()
                            .employeeId(employeeId)
                            .message("Email already registered")
                            .build());
        }

        try {
            // 1. Extract text from PDF
            System.out.println("DEBUG: Step 1 - Extracting text from PDF");
            String resumeText = pdfExtractionService.extractText(resume);
            System.out.println("DEBUG: Step 1 complete, text length: " + resumeText.length());

            // 2. Parse resume into structured JSON
            System.out.println("DEBUG: Step 2 - Parsing resume");
            var parsedDto = resumeParserService.parseResume(resumeText);
            System.out.println("DEBUG: Step 2 complete, skills: " + parsedDto.getSkills());

            // 3. Verify against internal projects
            System.out.println("DEBUG: Step 3 - Verifying projects");
            var verificationResult = verificationService.verifyProjects(parsedDto);
            System.out.println("DEBUG: Step 3 complete, verified: " + verificationResult.isVerified());

            // 4. Generate embeddings for each section
            System.out.println("DEBUG: Step 4 - Generating embeddings");
            float[] skillsEmbedding = embeddingService.embedSkills(parsedDto.getSkills());
            System.out.println("DEBUG: Step 4a - Skills embedding done");
            float[] projectsEmbedding = embeddingService.embedProjects(parsedDto.getProjects());
            System.out.println("DEBUG: Step 4b - Projects embedding done");
            float[] experienceEmbedding = embeddingService.embedExperience(parsedDto.getExperience());
            System.out.println("DEBUG: Step 4c - Experience embedding done");

            // 5. Save profile - convert DTOs to entity DTOs
            BenchProfile profile = new BenchProfile();
            profile.setEmployeeId(employeeId);
            profile.setFullName(fullName);
            profile.setEmail(email);
            profile.setSelfIntroClaim(selfIntroClaim);
            profile.setStatus("BENCH");
            profile.setParsedSkills(parsedDto.getSkills());
            profile.setParsedProjects(convertProjects(parsedDto.getProjects()));
            profile.setParsedExperience(convertExperience(parsedDto.getExperience()));
            profile.setIsVerified(verificationResult.isVerified());
            profile.setVerifiedProjectNames(verificationResult.verifiedProjectNames());
            profile.setSkillsEmbedding(skillsEmbedding);
            profile.setProjectsEmbedding(projectsEmbedding);
            profile.setExperienceEmbedding(experienceEmbedding);
            profile.setCreatedAt(OffsetDateTime.now());
            profile.setUpdatedAt(OffsetDateTime.now());

            benchProfileRepository.save(profile);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(EmployeeRegisterResponse.builder()
                            .employeeId(profile.getEmployeeId())
                            .fullName(profile.getFullName())
                            .email(profile.getEmail())
                            .selfIntroClaim(profile.getSelfIntroClaim())
                            .status(profile.getStatus())
                            .isVerified(profile.getIsVerified())
                            .verifiedProjectNames(profile.getVerifiedProjectNames())
                            .skills(profile.getParsedSkills())
                            .message("Profile created successfully")
                            .build());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(EmployeeRegisterResponse.builder()
                            .employeeId(employeeId)
                            .message("Error processing resume: " + e.getMessage())
                            .build());
        }
    }

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Test endpoint works");
    }

    @GetMapping("/bench")
    public ResponseEntity<List<BenchEmployeeSummary>> getBenchEmployees() {
        List<BenchProfile> profiles = benchProfileRepository.findByStatus("BENCH");

        List<BenchEmployeeSummary> summaries = profiles.stream()
                .map(p -> BenchEmployeeSummary.builder()
                        .employeeId(p.getEmployeeId())
                        .fullName(p.getFullName())
                        .email(p.getEmail())
                        .selfIntroClaim(p.getSelfIntroClaim())
                        .status(p.getStatus())
                        .isVerified(p.getIsVerified())
                        .verifiedProjectNames(p.getVerifiedProjectNames())
                        .skills(p.getParsedSkills())
                        .build())
                .toList();

        return ResponseEntity.ok(summaries);
    }

    private List<BenchProfile.ProjectDto> convertProjects(List<com.deloitte.benchmatcher.dto.ResumeParsedDto.ProjectDto> dtos) {
        if (dtos == null) return List.of();
        return dtos.stream()
                .map(d -> {
                    BenchProfile.ProjectDto p = new BenchProfile.ProjectDto();
                    p.setName(d.getName());
                    p.setDescription(d.getDescription());
                    p.setTechStack(d.getTechStack());
                    return p;
                })
                .toList();
    }

    private List<BenchProfile.ExperienceDto> convertExperience(List<com.deloitte.benchmatcher.dto.ResumeParsedDto.ExperienceDto> dtos) {
        if (dtos == null) return List.of();
        return dtos.stream()
                .map(d -> {
                    BenchProfile.ExperienceDto e = new BenchProfile.ExperienceDto();
                    e.setRole(d.getRole());
                    e.setCompany(d.getCompany());
                    e.setDuration(d.getDuration());
                    e.setSummary(d.getSummary());
                    return e;
                })
                .toList();
    }
}