package com.jerokysys.personas.services;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jerokysys.commons.domain.entity.Guardian;
import com.jerokysys.commons.domain.entity.Student;
import com.jerokysys.commons.exception.BusinessException;
import com.jerokysys.dto.StudentDTO;
import com.jerokysys.personas.config.DomainCache;
import com.jerokysys.personas.mappers.StudentMapper;
import com.jerokysys.personas.repo.GuardianRepo;
import com.jerokysys.personas.repo.StudentRepo;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepo studentRepo;
    @Mock
    private GuardianRepo guardianRepo;
    @Mock
    private StudentMapper mapper;
    @Mock
    private DomainCache domainCache;

    private StudentService service;

    @BeforeEach
    void setUp() {
        service = new StudentService(studentRepo, guardianRepo, mapper, domainCache);
    }

    @Test
    void createLinksExistingGuardian() {
        Guardian guardian = new Guardian();
        Student student = new Student();
        StudentDTO request = new StudentDTO("Ana", "Gomez", LocalDate.of(2012, 3, 4));
        StudentDTO expected = new StudentDTO("Ana", "Gomez", LocalDate.of(2012, 3, 4));
        request.setGuardianId(17L);

        when(mapper.toEntity(request)).thenReturn(student);
        when(guardianRepo.findById(17L)).thenReturn(Optional.of(guardian));
        when(studentRepo.save(student)).thenReturn(student);
        when(mapper.toDto(student)).thenReturn(expected);

        service.create(request);

        assertSame(guardian, student.getGuardian());
        verify(studentRepo).save(student);
    }

    @Test
    void createRejectsUnknownGuardian() {
        Student student = new Student();
        StudentDTO request = new StudentDTO("Ana", "Gomez", LocalDate.of(2012, 3, 4));
        request.setGuardianId(999L);
        when(mapper.toEntity(request)).thenReturn(student);
        when(guardianRepo.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> service.create(request));

        verify(studentRepo, never()).save(any(Student.class));
    }
}
