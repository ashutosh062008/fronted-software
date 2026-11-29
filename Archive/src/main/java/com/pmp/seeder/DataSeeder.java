package com.pmp.seeder;

import com.pmp.entity.*;
import com.pmp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final DriveRepository driveRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${pmp.upload.dir:./uploads/resumes/}")
    private String uploadDir;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already contains user records. Skipping initial seeding.");
            return;
        }

        log.info("Starting initial seed data generation...");
        ensureResumeDirectory();

        // 1. Admin
        User admin = User.builder()
                .email("admin@pmp.edu")
                .passwordHash(passwordEncoder.encode("Admin@123"))
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();
        userRepository.save(admin);
        log.info("Seeded Admin: admin@pmp.edu / Admin@123");

        // 2. Approved Company (TechCorp)
        User compUser1 = User.builder()
                .email("techcorp@pmp.edu")
                .passwordHash(passwordEncoder.encode("Company@123"))
                .role(Role.COMPANY)
                .status(UserStatus.ACTIVE)
                .build();
        User savedCompUser1 = userRepository.save(compUser1);

        Company comp1 = Company.builder()
                .user(savedCompUser1)
                .companyName("TechCorp Solutions")
                .contactPerson("Alice Johnson")
                .phone("+91-9876543210")
                .website("https://techcorp.example.com")
                .industry("Software & IT Services")
                .build();
        Company savedComp1 = companyRepository.save(comp1);
        log.info("Seeded Approved Company: techcorp@pmp.edu / Company@123");

        // 3. Pending Company (Innovate Labs)
        User compUser2 = User.builder()
                .email("innovate@pmp.edu")
                .passwordHash(passwordEncoder.encode("Company@123"))
                .role(Role.COMPANY)
                .status(UserStatus.PENDING_APPROVAL)
                .build();
        User savedCompUser2 = userRepository.save(compUser2);

        Company comp2 = Company.builder()
                .user(savedCompUser2)
                .companyName("Innovate Labs")
                .contactPerson("Mark Sterling")
                .phone("+91-9876543211")
                .website("https://innovatelabs.example.com")
                .industry("Artificial Intelligence")
                .build();
        companyRepository.save(comp2);
        log.info("Seeded Pending Company: innovate@pmp.edu / Company@123");

        // 4. Three Verified Students
        String resume1 = createMockPdf("CS001_John_Doe_Resume.pdf");
        String resume2 = createMockPdf("EC002_Jane_Smith_Resume.pdf");
        String resume3 = createMockPdf("ME003_Bob_Wilson_Resume.pdf");

        // Student 1: John Doe (CSE, CGPA 8.5, 0 Backlogs, 2026) -> Fully eligible for TechCorp drive
        User stuUser1 = User.builder()
                .email("john.cse@pmp.edu")
                .passwordHash(passwordEncoder.encode("Student@123"))
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();
        User savedStu1 = userRepository.save(stuUser1);

        Student stu1 = Student.builder()
                .user(savedStu1)
                .rollNo("CS001")
                .name("John Doe")
                .branch("CSE")
                .gradYear(2026)
                .cgpa(8.5f)
                .activeBacklogs(0)
                .resumePath(resume1)
                .build();
        studentRepository.save(stu1);

        // Student 2: Jane Smith (ECE, CGPA 7.8, 0 Backlogs, 2026) -> Eligible for TechCorp drive
        User stuUser2 = User.builder()
                .email("jane.ece@pmp.edu")
                .passwordHash(passwordEncoder.encode("Student@123"))
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();
        User savedStu2 = userRepository.save(stuUser2);

        Student stu2 = Student.builder()
                .user(savedStu2)
                .rollNo("EC002")
                .name("Jane Smith")
                .branch("ECE")
                .gradYear(2026)
                .cgpa(7.8f)
                .activeBacklogs(0)
                .resumePath(resume2)
                .build();
        studentRepository.save(stu2);

        // Student 3: Bob Wilson (ME, CGPA 6.2, 1 Backlog, 2026) -> Ineligible for TechCorp drive (Branch ME, CGPA < 7, Backlogs > 0)
        User stuUser3 = User.builder()
                .email("bob.me@pmp.edu")
                .passwordHash(passwordEncoder.encode("Student@123"))
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();
        User savedStu3 = userRepository.save(stuUser3);

        Student stu3 = Student.builder()
                .user(savedStu3)
                .rollNo("ME003")
                .name("Bob Wilson")
                .branch("ME")
                .gradYear(2026)
                .cgpa(6.2f)
                .activeBacklogs(1)
                .resumePath(resume3)
                .build();
        studentRepository.save(stu3);
        log.info("Seeded 3 Verified Students: CS001 (John), EC002 (Jane), ME003 (Bob)");

        // 5. One Approved Drive for TechCorp with Eligibility Criteria & 2 Rounds
        Drive drive = Drive.builder()
                .company(savedComp1)
                .jobRole("Software Development Engineer")
                .packageRange("10-14 LPA")
                .location("Bangalore")
                .driveDate(LocalDate.now().plusDays(14))
                .deadline(LocalDateTime.now().plusDays(7))
                .approvalStatus(DriveApprovalStatus.APPROVED)
                .build();

        EligibilityCriteria criteria = EligibilityCriteria.builder()
                .drive(drive)
                .allowedBranches("CSE,ECE,IT")
                .minCgpa(7.0f)
                .maxBacklogs(0)
                .gradYear(2026)
                .build();
        drive.setEligibilityCriteria(criteria);

        Round round1 = Round.builder()
                .drive(drive)
                .roundNo(1)
                .roundName("Online Coding & Aptitude Assessment")
                .build();

        Round round2 = Round.builder()
                .drive(drive)
                .roundNo(2)
                .roundName("Technical & HR Interview")
                .build();

        drive.setRounds(List.of(round1, round2));

        Drive savedDrive = driveRepository.save(drive);
        log.info("Seeded Approved Drive #{} for TechCorp Solutions with 2 rounds and criteria.", savedDrive.getDriveId());
    }

    private void ensureResumeDirectory() {
        try {
            Path path = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(path);
        } catch (IOException e) {
            log.error("Could not create upload directory: {}", uploadDir, e);
        }
    }

    private String createMockPdf(String fileName) {
        try {
            Path target = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(fileName);
            if (!Files.exists(target)) {
                String mockPdfContent = "%PDF-1.4\n1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n3 0 obj<</Type/Page/MediaBox[0 0 612 792]/Parent 2 0 R/Resources<<>>>>endobj\nxref\n0 4\n0000000000 65535 f\n0000000009 00000 n\n0000000052 00000 n\n0000000101 00000 n\ntrailer<</Size 4/Root 1 0 R>>\nstartxref\n178\n%%EOF\n";
                Files.write(target, mockPdfContent.getBytes(StandardCharsets.UTF_8));
            }
            return target.toString();
        } catch (IOException e) {
            log.warn("Could not write mock PDF: {}", fileName, e);
            return Paths.get(uploadDir, fileName).toString();
        }
    }
}

