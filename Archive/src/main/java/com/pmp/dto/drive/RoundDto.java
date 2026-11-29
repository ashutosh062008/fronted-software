package com.pmp.dto.drive;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoundDto {
    private Long roundId;

    @NotNull(message = "Round number is required")
    private Integer roundNo;

    @NotBlank(message = "Round name is required")
    private String roundName;
}

