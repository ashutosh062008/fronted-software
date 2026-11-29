package com.pmp.dto.drive;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriveCreateRequest {

    @NotBlank(message = "Job role is required")
    private String jobRole;

    @NotBlank(message = "Package range is required (e.g. 8-12 LPA)")
    private String packageRange;

    @NotBlank(message = "Location is required")
    private String location;

    @NotNull(message = "Drive date is required")
    private LocalDate driveDate;

    @NotNull(message = "Application deadline is required")
    @Future(message = "Application deadline must be in the future")
    private LocalDateTime deadline;

    @NotNull(message = "Eligibility criteria must be defined")
    @Valid
    private EligibilityCriteriaDto eligibilityCriteria;

    @NotEmpty(message = "At least one selection round must be defined")
    @Valid
    private List<RoundDto> rounds;
}

