package com.pmp.service;

import com.pmp.common.exception.ResourceNotFoundException;
import com.pmp.dto.student.StudentProfileDto;
import com.pmp.dto.student.StudentProfileUpdateRequest;
import com.pmp.entity.Student;
import com.pmp.mapper.StudentMapper;
import com.pmp.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final com.pmp.repository.SelectionRepository selectionRepository;
    private final StudentMapper studentMapper;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public Student getStudentByEmail(String email) {
        return studentRepository.findAll().stream()
                .filter(s -> s.getUser() != null && s.getUser().getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for email: " + email));
    }

    @Transactional(readOnly = true)
    public StudentProfileDto getProfile(String email) {
        Student student = getStudentByEmail(email);
        int offers = selectionRepository.countConfirmedOffersByStudentId(student.getStudentId());
        return studentMapper.toDto(student, offers);
    }

    @Transactional
    public StudentProfileDto updateProfile(String email, StudentProfileUpdateRequest request) {
        Student student = getStudentByEmail(email);
        student.setName(request.getName().trim());
        Student updated = studentRepository.save(student);
        int offers = selectionRepository.countConfirmedOffersByStudentId(student.getStudentId());
        return studentMapper.toDto(updated, offers);
    }

    @Transactional
    public StudentProfileDto uploadResume(String email, MultipartFile file) {
        Student student = getStudentByEmail(email);
        String filePath = fileStorageService.storeResume(file, student.getRollNo());
        student.setResumePath(filePath);
        Student updated = studentRepository.save(student);
        int offers = selectionRepository.countConfirmedOffersByStudentId(student.getStudentId());
        return studentMapper.toDto(updated, offers);
    }
}
