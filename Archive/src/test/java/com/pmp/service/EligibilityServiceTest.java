package com.pmp.service;

import com.pmp.entity.EligibilityCriteria;
import com.pmp.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EligibilityServiceTest {

    private EligibilityService eligibilityService;
    private EligibilityCriteria criteria;

    @BeforeEach
    void setUp() {
        eligibilityService = new EligibilityService();
        criteria = EligibilityCriteria.builder()
                .allowedBranches("CSE,ECE,IT")
                .minCgpa(7.5f)
                .maxBacklogs(0)
                .gradYear(2026)
                .build();
    }

    @Test
    @DisplayName("Should pass eligibility when student meets all criteria")
    void testEligibleStudentPassesAllCriteria() {
        Student student = Student.builder()
                .name("John Doe")
                .rollNo("CS001")
                .branch("CSE")
                .cgpa(8.2f)
                .activeBacklogs(0)
                .gradYear(2026)
                .build();

        EligibilityService.EligibilityResult result = eligibilityService.evaluate(student, criteria);

        assertTrue(result.isEligible());
        assertTrue(result.getReasons().isEmpty());
    }

    @Test
    @DisplayName("Should fail eligibility when student branch is not in allowed branches")
    void testIneligibleStudentBranchMismatch() {
        Student student = Student.builder()
                .name("Bob Wilson")
                .rollNo("ME003")
                .branch("ME")
                .cgpa(8.5f)
                .activeBacklogs(0)
                .gradYear(2026)
                .build();

        EligibilityService.EligibilityResult result = eligibilityService.evaluate(student, criteria);

        assertFalse(result.isEligible());
        assertEquals(1, result.getReasons().size());
        assertTrue(result.getReasons().get(0).contains("Branch 'ME' is not in the allowed branches"));
    }

    @Test
    @DisplayName("Should fail eligibility when student CGPA is below minimum required")
    void testIneligibleStudentCgpaBelowThreshold() {
        Student student = Student.builder()
                .name("Alice Brown")
                .rollNo("IT004")
                .branch("IT")
                .cgpa(7.2f) // Below 7.5
                .activeBacklogs(0)
                .gradYear(2026)
                .build();

        EligibilityService.EligibilityResult result = eligibilityService.evaluate(student, criteria);

        assertFalse(result.isEligible());
        assertEquals(1, result.getReasons().size());
        assertTrue(result.getReasons().get(0).contains("CGPA 7.20 is below the minimum required 7.50"));
    }

    @Test
    @DisplayName("Should fail eligibility when student active backlogs exceed maximum allowed")
    void testIneligibleStudentBacklogsExceeded() {
        Student student = Student.builder()
                .name("Charlie Davis")
                .rollNo("EC005")
                .branch("ECE")
                .cgpa(8.0f)
                .activeBacklogs(2) // Max allowed is 0
                .gradYear(2026)
                .build();

        EligibilityService.EligibilityResult result = eligibilityService.evaluate(student, criteria);

        assertFalse(result.isEligible());
        assertEquals(1, result.getReasons().size());
        assertTrue(result.getReasons().get(0).contains("Active backlogs count 2 exceeds maximum allowed 0"));
    }

    @Test
    @DisplayName("Should fail eligibility when student graduation year does not match")
    void testIneligibleStudentGradYearMismatch() {
        Student student = Student.builder()
                .name("Diana Prince")
                .rollNo("CS006")
                .branch("CSE")
                .cgpa(9.0f)
                .activeBacklogs(0)
                .gradYear(2025) // Expected 2026
                .build();

        EligibilityService.EligibilityResult result = eligibilityService.evaluate(student, criteria);

        assertFalse(result.isEligible());
        assertEquals(1, result.getReasons().size());
        assertTrue(result.getReasons().get(0).contains("Graduation year 2025 does not match required batch 2026"));
    }

    @Test
    @DisplayName("Should accumulate all failure reasons when multiple criteria fail")
    void testMultipleCriteriaFailuresAccumulated() {
        Student student = Student.builder()
                .name("Eve Adams")
                .rollNo("CE007")
                .branch("CIVIL") // Fail branch
                .cgpa(6.4f)     // Fail CGPA
                .activeBacklogs(1) // Fail backlogs
                .gradYear(2027) // Fail year
                .build();

        EligibilityService.EligibilityResult result = eligibilityService.evaluate(student, criteria);

        assertFalse(result.isEligible());
        assertEquals(4, result.getReasons().size());
    }

    @Test
    @DisplayName("Should allow all branches when allowed_branches is 'ALL'")
    void testAllBranchesAllowed() {
        criteria.setAllowedBranches("ALL");
        Student student = Student.builder()
                .name("Frank Castle")
                .rollNo("ME008")
                .branch("ME")
                .cgpa(8.0f)
                .activeBacklogs(0)
                .gradYear(2026)
                .build();

        EligibilityService.EligibilityResult result = eligibilityService.evaluate(student, criteria);

        assertTrue(result.isEligible());
    }
}

