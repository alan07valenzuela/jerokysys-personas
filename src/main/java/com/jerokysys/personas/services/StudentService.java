package com.jerokysys.personas.services;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jerokysys.commons.common.PageResult;
import com.jerokysys.commons.common.PagedFilter;
import com.jerokysys.commons.domain.entity.Guardian;
import com.jerokysys.commons.domain.entity.Student;
import com.jerokysys.commons.exception.BusinessException;
import com.jerokysys.commons.service.AbstractBaseService;
import com.jerokysys.dto.StudentDTO;
import com.jerokysys.personas.config.DomainCache;
import com.jerokysys.personas.config.RedisCacheConfig;
import com.jerokysys.personas.dto.StudentPatchRequest;
import com.jerokysys.personas.mappers.StudentMapper;
import com.jerokysys.personas.repo.GuardianRepo;
import com.jerokysys.personas.repo.StudentRepo;

@Service
@Transactional(readOnly = true)
public class StudentService extends AbstractBaseService<Student, StudentDTO, PagedFilter> {

    private final StudentRepo studentRepo;
    private final GuardianRepo guardianRepo;
    private final StudentMapper mapper;
    private final DomainCache domainCache;

    public StudentService(StudentRepo studentRepo, GuardianRepo guardianRepo,
            StudentMapper mapper, DomainCache domainCache) {
        super(studentRepo);
        this.studentRepo = studentRepo;
        this.guardianRepo = guardianRepo;
        this.mapper = mapper;
        this.domainCache = domainCache;
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_STUDENT, allEntries = true)
    public StudentDTO create(StudentDTO dto) {
        Student student = mapper.toEntity(dto);
        student.setGuardian(resolveGuardian(dto.getGuardianId()));
        return toDto(studentRepo.save(student));
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_STUDENT, allEntries = true)
    public StudentDTO update(Long id, StudentDTO dto) {
        Student student = studentRepo.findById(id)
                .orElseThrow(() -> new BusinessException("ENTITY_NOT_FOUND", "Student not found with id: " + id));

        mapper.updateEntity(dto, student);
        // Un guardianId nulo deja al estudiante sin tutor; los IDs informados se validan.
        student.setGuardian(resolveGuardian(dto.getGuardianId()));
        return toDto(studentRepo.save(student));
    }

    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_STUDENT, allEntries = true)
    public StudentDTO patch(Long id, StudentPatchRequest patch) {
        PersonPatchApplier.requireChanges(patch.hasChanges());
        Student student = studentRepo.findById(id)
                .orElseThrow(() -> new BusinessException("ENTITY_NOT_FOUND", "Student not found with id: " + id));

        PersonPatchApplier.apply(patch, student);
        if (patch.isBirthDatePresent()) {
            if (patch.getBirthDate() == null) {
                throw new BusinessException("VALIDATION_ERROR", "birthDate cannot be null");
            }
            student.setBirthDate(patch.getBirthDate());
        }
        if (patch.isGuardianIdPresent()) {
            student.setGuardian(resolveGuardian(patch.getGuardianId()));
        }
        return toDto(studentRepo.save(student));
    }

    public List<StudentDTO> getByGuardian(Long guardianId) {
        guardianRepo.findById(guardianId)
                .orElseThrow(() -> new BusinessException("GUARDIAN_NOT_FOUND",
                        "Guardian not found with id: " + guardianId));
        return mapper.toDtoList(studentRepo.findByGuardian_Id(guardianId));
    }

    public List<StudentDTO> search(String query) {
        String value = query == null ? "" : query.trim();
        return mapper.toDtoList(studentRepo
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrRucContainingIgnoreCase(
                        value, value, value));
    }

    @Override
    public List<StudentDTO> getAll() {
        List<StudentDTO> list = super.getAll();
        domainCache.putAll(RedisCacheConfig.CACHE_STUDENT, list, StudentDTO::getId);
        return list;
    }

    @Override
    @Cacheable(value = RedisCacheConfig.CACHE_STUDENT, key = "#id")
    public StudentDTO getById(Long id) {
        return super.getById(id);
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_STUDENT, allEntries = true)
    public void delete(Long id) {
        super.delete(id);
    }

    @Override
    public PageResult<StudentDTO> search(PagedFilter filter) {
        Pageable pageable = buildPageable(filter);
        Page<Student> page = studentRepo.findAll(pageable);
        return toPageResult(toPageDto(page));
    }

    @Override
    public StudentDTO toDto(Student entity) {
        return mapper.toDto(entity);
    }

    @Override
    public Student toEntity(StudentDTO dto) {
        Student student = mapper.toEntity(dto);
        student.setGuardian(resolveGuardian(dto.getGuardianId()));
        return student;
    }

    private Guardian resolveGuardian(Long guardianId) {
        if (guardianId == null) {
            return null;
        }
        return guardianRepo.findById(guardianId)
                .orElseThrow(() -> new BusinessException("GUARDIAN_NOT_FOUND",
                        "Guardian not found with id: " + guardianId));
    }
}
