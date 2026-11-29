package com.pmp.dto.student;

import com.pmp.entity.OfferStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfferResponseRequest {

    @NotNull(message = "Offer status response is required (ACCEPTED or DECLINED)")
    private OfferStatus offerStatus;

    private String remarks;
}

