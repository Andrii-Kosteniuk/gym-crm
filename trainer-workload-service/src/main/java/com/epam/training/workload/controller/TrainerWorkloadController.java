package com.epam.training.workload.controller;

import com.epam.training.workload.dto.TrainerMonthlyWorkloadResponse;
import com.epam.training.workload.dto.TrainerWorkloadRequest;
import com.epam.training.workload.dto.TrainerWorkloadSummaryResponse;
import com.epam.training.workload.facade.TrainerWorkloadFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/trainer-workloads")
@RequiredArgsConstructor
@Tag(
        name = "Trainer Workloads",
        description = "Trainer workload processing and reporting"
)
public class TrainerWorkloadController {

    private final TrainerWorkloadFacade workloadFacade;

    @Operation(
            summary = "Process trainer workload",
            description = "Adds or subtracts training duration from the trainer's monthly workload"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workload processed"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Training not found"),
            @ApiResponse(responseCode = "409", description = "Concurrent modification")
    })
    @PostMapping
    public ResponseEntity<Void> processWorkload(@Valid @RequestBody TrainerWorkloadRequest request) {
        workloadFacade.processWorkload(request);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Retrieve yearly and monthly workload summary")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Summary retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Trainer not found")
    })
    @GetMapping("/{username}")
    public ResponseEntity<TrainerWorkloadSummaryResponse> getTrainerWorkload(@PathVariable String username) {
        TrainerWorkloadSummaryResponse summary = workloadFacade.getSummary(username);
        return ResponseEntity.ok().body(summary);
    }

    @Operation(summary = "Retrieve trainer workload for a specific month")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Monthly summary retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid year or month"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Trainer not found")
    })
    @GetMapping("/{username}/monthly-summary")
    public ResponseEntity<TrainerMonthlyWorkloadResponse> getMonthlyWorkload(@PathVariable String username,
                                                                             @RequestParam int year,
                                                                             @RequestParam int month) {
        return ResponseEntity.ok(workloadFacade.getMonthlySummary(username, year, month));
    }
}
