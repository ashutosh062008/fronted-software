package com.pmp.dto.company;

import com.pmp.entity.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyProfileDto {
    private Long companyId;
    private Long userId;
    private String email;
    private String companyName;
    private String contactPerson;
    private String phone;
    private String website;
    private String industry;
    private UserStatus status;
}

