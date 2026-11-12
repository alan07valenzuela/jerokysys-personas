package com.jerokysys.personas.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jerokysys.commons.common.PageResult;
import com.jerokysys.commons.common.PagedFilter;
import com.jerokysys.commons.domain.entity.Instructor;
import com.jerokysys.commons.exception.BusinessException;
import com.jerokysys.commons.service.AbstractBaseService;
import com.jerokysys.dto.InstructorDTO;
import com.jerokysys.personas.config.DomainCache;
import com.jerokysys.personas.config.RedisCacheConfig;
import com.jerokysys.personas.dto.InstructorPatchRequest;
import com.jerokysys.personas.mappers.InstructorMapper;
import com.jerokysys.personas.repo.InstructorRepo;

@Service
@Transactional(readOnly = true)
public class InstructorService extends AbstractBaseService<Instructor, InstructorDTO, PagedFilter> {

    private final InstructorRepo instructorRepo;
    private final InstructorMapper mapper;
    private final DomainCache domainCache;

    public InstructorService(InstructorRepo instructorRepo, InstructorMapper mapper, DomainCache domainCache) {
        super(instructorRepo);
        this.instructorRepo = instructorRepo;
        this.mapper = mapper;
        this.domainCache = domainCache;
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_INSTRUCTOR, allEntries = true)
    public InstructorDTO create(InstructorDTO dto) {
        return toDto(instructorRepo.save(toEntity(dto)));
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_INSTRUCTOR, allEntries = true)
    public InstructorDTO update(Long id, InstructorDTO dto) {
        Instructor instructor = instructorRepo.findById(id)
                .orElseThrow(() -> new BusinessException("ENTITY_NOT_FOUND", "Instructor not found with id: " + id));
        mapper.updateEntity(dto, instructor);
        return toDto(instructorRepo.save(instructor));
    }

    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_INSTRUCTOR, allEntries = true)
    public InstructorDTO patch(Long id, InstructorPatchRequest patch) {
        PersonPatchApplier.requireChanges(patch.hasPersonChanges());
        Instructor instructor = instructorRepo.findById(id)
                .orElseThrow(() -> new BusinessException("ENTITY_NOT_FOUND", "Instructor not found with id: " + id));

        PersonPatchApplier.apply(patch, instructor);
        return toDto(instructorRepo.save(instructor));
    }

    @Override
    public List<InstructorDTO> getAll() {
        List<InstructorDTO> list = super.getAll();
        domainCache.putAll(RedisCacheConfig.CACHE_INSTRUCTOR, list, InstructorDTO::getId);
        return list;
    }

    @Override
    @Cacheable(value = RedisCacheConfig.CACHE_INSTRUCTOR, key = "#id")
    public InstructorDTO getById(Long id) {
        return super.getById(id);
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_INSTRUCTOR, allEntries = true)
    public void delete(Long id) {
        super.delete(id);
    }

    @Override
    public PageResult<InstructorDTO> search(PagedFilter filter) {
        Pageable pageable = buildPageable(filter);
        Page<Instructor> page = instructorRepo.findAll(pageable);
        return toPageResult(toPageDto(page));
    }

    @Override
    public InstructorDTO toDto(Instructor entity) {
        return mapper.toDto(entity);
    }

    @Override
    public Instructor toEntity(InstructorDTO dto) {
        return mapper.toEntity(dto);
    }
}
