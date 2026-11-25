package com.jerokysys.personas.repo;

import java.util.List;

import com.jerokysys.commons.domain.entity.Student;
import com.jerokysys.commons.repository.BaseRepository;

public interface StudentRepo extends BaseRepository<Student, Long> {

    List<Student> findByGuardian_Id(Long guardianId);

    List<Student> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrRucContainingIgnoreCase(
            String firstName, String lastName, String ruc);
}
