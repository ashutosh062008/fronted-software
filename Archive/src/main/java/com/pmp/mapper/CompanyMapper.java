package com.pmp.mapper;

import com.pmp.dto.company.CompanyProfileDto;
import com.pmp.entity.Company;
import org.springframework.stereotype.Component;

@Component
public class CompanyMapper {

    public CompanyProfileDto toDto(Company company) {
        if (company == null) {
            return null;
        }

        return CompanyProfileDto.builder()
                .companyId(company.getCompanyId())
                .userId(company.getUser() != null ? company.getUser().getUserId() : null)
                .email(company.getUser() != null ? company.getUser().getEmail() : null)
                .companyName(company.getCompanyName())
                .contactPerson(company.getContactPerson())
                .phone(company.getPhone())
                .website(company.getWebsite())
                .industry(company.getIndustry())
                .status(company.getUser() != null ? company.getUser().getStatus() : null)
                .build();
    }
}

