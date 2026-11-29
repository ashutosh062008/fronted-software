package com.pmp.mapper;

import com.pmp.dto.student.StudentProfileDto;
import com.pmp.entity.Student;
import com.pmp.entity.UserStatus;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public StudentProfileDto toDto(Student student, int confirmedOffersCount) {
        if (student == null) {
            return null;
        }

        int completeness = calculateCompleteness(student);
        UserStatus status = student.getUser() != null ? student.getUser().getStatus() : UserStatus.PENDING_VERIFICATION;
        boolean isVerified = status == UserStatus.ACTIVE;
        boolean isPlaced = confirmedOffersCount > 0;

        return StudentProfileDto.builder()
                .studentId(student.getStudentId())
                .userId(student.getUser() != null ? student.getUser().getUserId() : null)
                .email(student.getUser() != null ? student.getUser().getEmail() : null)
                .rollNo(student.getRollNo())
                .name(student.getName())
                .branch(student.getBranch())
                .gradYear(student.getGradYear())
                .cgpa(student.getCgpa())
                .activeBacklogs(student.getActiveBacklogs())
                .resumePath(student.getResumePath())
                .completenessPercentage(completeness)
                .verificationStatus(status)
                .isVerified(isVerified)
                .isPlaced(isPlaced)
                .confirmedOffersCount(confirmedOffersCount)
                .build();
    }

    public int calculateCompleteness(Student student) {
        int score = 0;
        if (student.getName() != null && !student.getName().isBlank()) score += 15;
        if (student.getRollNo() != null && !student.getRollNo().isBlank()) score += 15;
        if (student.getBranch() != null && !student.getBranch().isBlank()) score += 15;
        if (student.getGradYear() != null) score += 15;
        if (student.getCgpa() != null) score += 15;
        if (student.getResumePath() != null && !student.getResumePath().isBlank()) score += 25;
        return score;
    }
}

