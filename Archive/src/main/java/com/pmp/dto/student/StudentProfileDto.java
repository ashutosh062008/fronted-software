package com.pmp.dto.student;

import com.pmp.entity.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileDto {
    private Long studentId;
    private Long userId;
    private String email;
    private String rollNo;
    private String name;
    private String branch;
    private Integer gradYear;
    private Float cgpa;
    private Integer activeBacklogs;
    private String resumePath;
    private int completenessPercentage;
    private UserStatus verificationStatus;
    private boolean isVerified;
    private boolean isPlaced;
    private int confirmedOffersCount;
}

