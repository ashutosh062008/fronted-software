package com.pmp.dto.company;

import com.pmp.entity.RoundResultStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoundResultRequest {

    @NotNull(message = "Round ID is required")
    private Long roundId;

    @NotNull(message = "Round result is required (PASSED, FAILED, PENDING)")
    private RoundResultStatus result;
}

