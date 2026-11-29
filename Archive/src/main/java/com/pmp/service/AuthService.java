package com.pmp.service;

import com.pmp.config.JwtTokenProvider;
import com.pmp.common.exception.DuplicateResourceException;
import com.pmp.common.exception.UnauthorizedOperationException;
import com.pmp.dto.auth.CompanyRegisterRequest;
import com.pmp.dto.auth.LoginRequest;
import com.pmp.dto.auth.LoginResponse;
import com.pmp.dto.auth.StudentRegisterRequest;
import com.pmp.entity.*;
import com.pmp.repository.CompanyRepository;
import com.pmp.repository.StudentRepository;
import com.pmp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Transactional
    public LoginResponse registerStudent(StudentRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail().trim().toLowerCase())) {
            throw new DuplicateResourceException("An account with email " + request.getEmail() + " already exists.");
        }
        if (studentRepository.existsByRollNo(request.getRollNo().trim().toUpperCase())) {
            throw new DuplicateResourceException("A student with roll number " + request.getRollNo() + " already exists.");
        }

        User user = User.builder()
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.STUDENT)
                .status(UserStatus.PENDING_VERIFICATION)
                .build();
        User savedUser = userRepository.save(user);

        Student student = Student.builder()
                .user(savedUser)
                .rollNo(request.getRollNo().trim().toUpperCase())
                .name(request.getName().trim())
                .branch(request.getBranch().trim().toUpperCase())
                .gradYear(request.getGradYear())
                .cgpa(request.getCgpa())
                .activeBacklogs(request.getActiveBacklogs())
                .build();
        Student savedStudent = studentRepository.save(student);

        String token = tokenProvider.generateToken(savedUser);
        return LoginResponse.builder()
                .token(token)
                .userId(savedUser.getUserId())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .status(savedUser.getStatus())
                .profileId(savedStudent.getStudentId())
                .displayName(savedStudent.getName())
                .build();
    }

    @Transactional
    public LoginResponse registerCompany(CompanyRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail().trim().toLowerCase())) {
            throw new DuplicateResourceException("An account with email " + request.getEmail() + " already exists.");
        }

        User user = User.builder()
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.COMPANY)
                .status(UserStatus.PENDING_APPROVAL)
                .build();
        User savedUser = userRepository.save(user);

        Company company = Company.builder()
                .user(savedUser)
                .companyName(request.getCompanyName().trim())
                .contactPerson(request.getContactPerson().trim())
                .phone(request.getPhone().trim())
                .website(request.getWebsite() != null ? request.getWebsite().trim() : null)
                .industry(request.getIndustry().trim())
                .build();
        Company savedCompany = companyRepository.save(company);

        String token = tokenProvider.generateToken(savedUser);
        return LoginResponse.builder()
                .token(token)
                .userId(savedUser.getUserId())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .status(savedUser.getStatus())
                .profileId(savedCompany.getCompanyId())
                .displayName(savedCompany.getCompanyName())
                .build();
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String identifier = request.getUsername().trim();
        User user = null;

        // Try email first
        var userOpt = userRepository.findByEmail(identifier.toLowerCase());
        if (userOpt.isPresent()) {
            user = userOpt.get();
        } else {
            // Try roll number for student
            var studentOpt = studentRepository.findByRollNo(identifier.toUpperCase());
            if (studentOpt.isPresent()) {
                user = studentOpt.get().getUser();
            }
        }

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email/roll number or password");
        }

        if (user.getStatus() == UserStatus.REJECTED) {
            throw new UnauthorizedOperationException("Account has been rejected by the administrator.");
        }

        Long profileId = null;
        String displayName = user.getEmail();

        if (user.getRole() == Role.STUDENT) {
            var studentOpt = studentRepository.findByUser(user);
            if (studentOpt.isPresent()) {
                profileId = studentOpt.get().getStudentId();
                displayName = studentOpt.get().getName();
            }
        } else if (user.getRole() == Role.COMPANY) {
            var compOpt = companyRepository.findByUser(user);
            if (compOpt.isPresent()) {
                profileId = compOpt.get().getCompanyId();
                displayName = compOpt.get().getCompanyName();
            }
        } else if (user.getRole() == Role.ADMIN) {
            displayName = "TPO Admin";
        }

        String token = tokenProvider.generateToken(user);

        return LoginResponse.builder()
                .token(token)
                .userId(user.getUserId())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .profileId(profileId)
                .displayName(displayName)
                .build();
    }
}

