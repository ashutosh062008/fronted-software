package com.pmp.service;

import com.pmp.entity.EligibilityCriteria;
import com.pmp.entity.Student;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class EligibilityService {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EligibilityResult {
        private boolean eligible;
        @Builder.Default
        private List<String> reasons = new ArrayList<>();
    }

    public EligibilityResult evaluate(Student student, EligibilityCriteria criteria) {
        if (student == null || criteria == null) {
            List<String> fail = new ArrayList<>();
            fail.add("Missing student profile or eligibility criteria.");
            return new EligibilityResult(false, fail);
        }

        List<String> reasons = new ArrayList<>();

        // 1. Branch Check
        if (criteria.getAllowedBranches() != null && !criteria.getAllowedBranches().isBlank()) {
            String allowedStr = criteria.getAllowedBranches().trim();
            if (!allowedStr.equalsIgnoreCase("ALL")) {
                List<String> allowedList = Arrays.stream(allowedStr.split(","))
                        .map(String::trim)
                        .map(String::toUpperCase)
                        .toList();
                String studentBranch = student.getBranch() != null ? student.getBranch().trim().toUpperCase() : "";
                if (!allowedList.contains(studentBranch)) {
                    reasons.add(String.format("Branch '%s' is not in the allowed branches [%s].",
                            student.getBranch(), criteria.getAllowedBranches()));
                }
            }
        }

        // 2. CGPA Check
        if (criteria.getMinCgpa() != null && student.getCgpa() != null) {
            if (student.getCgpa() < criteria.getMinCgpa()) {
                reasons.add(String.format("CGPA %.2f is below the minimum required %.2f.",
                        student.getCgpa(), criteria.getMinCgpa()));
            }
        }

        // 3. Backlogs Check
        if (criteria.getMaxBacklogs() != null && student.getActiveBacklogs() != null) {
            if (student.getActiveBacklogs() > criteria.getMaxBacklogs()) {
                reasons.add(String.format("Active backlogs count %d exceeds maximum allowed %d.",
                        student.getActiveBacklogs(), criteria.getMaxBacklogs()));
            }
        }

        // 4. Graduation Year Check
        if (criteria.getGradYear() != null && student.getGradYear() != null) {
            if (!student.getGradYear().equals(criteria.getGradYear())) {
                reasons.add(String.format("Graduation year %d does not match required batch %d.",
                        student.getGradYear(), criteria.getGradYear()));
            }
        }

        return EligibilityResult.builder()
                .eligible(reasons.isEmpty())
                .reasons(reasons)
                .build();
    }
}

