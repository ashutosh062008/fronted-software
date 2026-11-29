package com.pmp.dto.admin;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentAcademicUpdateRequest {

    @NotBlank(message = "Branch is required")
    private String branch;

    @NotNull(message = "CGPA is required")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "10.0")
    private Float cgpa;

    @NotNull(message = "Active backlogs is required")
    @Min(0)
    private Integer activeBacklogs;

    @NotNull(message = "Graduation year is required")
    @Min(2020)
    private Integer gradYear;
}

