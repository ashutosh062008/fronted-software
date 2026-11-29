package com.pmp.service;

import com.pmp.common.exception.ResourceNotFoundException;
import com.pmp.dto.company.CompanyProfileDto;
import com.pmp.dto.company.CompanyProfileUpdateRequest;
import com.pmp.entity.Company;
import com.pmp.mapper.CompanyMapper;
import com.pmp.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;

    @Transactional(readOnly = true)
    public Company getCompanyByEmail(String email) {
        return companyRepository.findAll().stream()
                .filter(c -> c.getUser() != null && c.getUser().getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found for email: " + email));
    }

    @Transactional(readOnly = true)
    public CompanyProfileDto getProfile(String email) {
        Company company = getCompanyByEmail(email);
        return companyMapper.toDto(company);
    }

    @Transactional
    public CompanyProfileDto updateProfile(String email, CompanyProfileUpdateRequest request) {
        Company company = getCompanyByEmail(email);
        company.setCompanyName(request.getCompanyName().trim());
        company.setContactPerson(request.getContactPerson().trim());
        company.setPhone(request.getPhone().trim());
        if (request.getWebsite() != null) {
            company.setWebsite(request.getWebsite().trim());
        }
        company.setIndustry(request.getIndustry().trim());

        Company updated = companyRepository.save(company);
        return companyMapper.toDto(updated);
    }
}

