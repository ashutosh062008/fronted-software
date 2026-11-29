package com.pmp.dto.company;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinalSelectionSubmissionRequest {

    @Builder.Default
    private List<CandidateSelectionItem> selections = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CandidateSelectionItem {
        private Long applicationId;
        private String role;
        private String packageOffered;
    }
}

