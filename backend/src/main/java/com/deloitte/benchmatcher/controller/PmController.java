package com.deloitte.benchmatcher.controller;

import com.deloitte.benchmatcher.dto.CandidateMatchResponse;
import com.deloitte.benchmatcher.dto.PmMatchRequest;
import com.deloitte.benchmatcher.dto.StatusUpdateRequest;
import com.deloitte.benchmatcher.entity.BenchProfile;
import com.deloitte.benchmatcher.service.MatchingService;
import com.deloitte.benchmatcher.repository.BenchProfileRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pm")
public class PmController {

    private final MatchingService matchingService;
    private final BenchProfileRepository benchProfileRepository;

    public PmController(MatchingService matchingService, BenchProfileRepository benchProfileRepository) {
        this.matchingService = matchingService;
        this.benchProfileRepository = benchProfileRepository;
    }

    @PostMapping("/match")
    public ResponseEntity<List<CandidateMatchResponse>> matchCandidates(@Valid @RequestBody PmMatchRequest request) {
        List<CandidateMatchResponse> matches = matchingService.matchCandidates(request);
        return ResponseEntity.ok(matches);
    }

    @PatchMapping("/candidates/{employeeId}/status")
    public ResponseEntity<String> updateCandidateStatus(
            @PathVariable String employeeId,
            @RequestBody StatusUpdateRequest request) {

        System.out.println("DEBUG: PATCH /pm/candidates/" + employeeId + "/status");
        System.out.println("DEBUG: Request status = " + request.getStatus());

        try {
            BenchProfile profile = matchingService.updateCandidateStatus(employeeId, request.getStatus());
            System.out.println("DEBUG: Updated profile status to = " + profile.getStatus());
            return ResponseEntity.ok(profile.getStatus());
        } catch (Exception e) {
            System.out.println("DEBUG: Exception = " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}