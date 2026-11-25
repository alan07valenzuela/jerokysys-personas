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
import com.jerokysys.commons.domain.entity.Guardian;
import com.jerokysys.commons.exception.BusinessException;
import com.jerokysys.commons.service.AbstractBaseService;
import com.jerokysys.dto.GuardianDTO;
import com.jerokysys.personas.config.DomainCache;
import com.jerokysys.personas.config.RedisCacheConfig;
import com.jerokysys.personas.dto.GuardianPatchRequest;
import com.jerokysys.personas.mappers.GuardianMapper;
import com.jerokysys.personas.repo.GuardianRepo;

@Service
@Transactional(readOnly = true)
public class GuardianService extends AbstractBaseService<Guardian, GuardianDTO, PagedFilter> {

    private final GuardianRepo guardianRepo;
    private final GuardianMapper mapper;
    private final DomainCache domainCache;

    public GuardianService(GuardianRepo guardianRepo, GuardianMapper mapper, DomainCache domainCache) {
        super(guardianRepo);
        this.guardianRepo = guardianRepo;
        this.mapper = mapper;
        this.domainCache = domainCache;
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_GUARDIAN, allEntries = true)
    public GuardianDTO create(GuardianDTO dto) {
        return toDto(guardianRepo.save(toEntity(dto)));
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_GUARDIAN, allEntries = true)
    public GuardianDTO update(Long id, GuardianDTO dto) {
        Guardian guardian = guardianRepo.findById(id)
                .orElseThrow(() -> new BusinessException("ENTITY_NOT_FOUND", "Guardian not found with id: " + id));
        mapper.updateEntity(dto, guardian);
        return toDto(guardianRepo.save(guardian));
    }

    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_GUARDIAN, allEntries = true)
    public GuardianDTO patch(Long id, GuardianPatchRequest patch) {
        PersonPatchApplier.requireChanges(patch.hasChanges());
        Guardian guardian = guardianRepo.findById(id)
                .orElseThrow(() -> new BusinessException("ENTITY_NOT_FOUND", "Guardian not found with id: " + id));

        PersonPatchApplier.apply(patch, guardian);
        if (patch.isRelationshipPresent()) {
            guardian.setRelationship(patch.getRelationship());
        }
        return toDto(guardianRepo.save(guardian));
    }

    @Override
    public List<GuardianDTO> getAll() {
        List<GuardianDTO> list = super.getAll();
        domainCache.putAll(RedisCacheConfig.CACHE_GUARDIAN, list, GuardianDTO::getId);
        return list;
    }

    public List<GuardianDTO> search(String query) {
        String value = query == null ? "" : query.trim();
        return mapper.toDtoList(guardianRepo
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrRucContainingIgnoreCase(
                        value, value, value));
    }

    @Override
    @Cacheable(value = RedisCacheConfig.CACHE_GUARDIAN, key = "#id")
    public GuardianDTO getById(Long id) {
        return super.getById(id);
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.CACHE_GUARDIAN, allEntries = true)
    public void delete(Long id) {
        super.delete(id);
    }

    @Override
    public PageResult<GuardianDTO> search(PagedFilter filter) {
        Pageable pageable = buildPageable(filter);
        Page<Guardian> page = guardianRepo.findAll(pageable);
        return toPageResult(toPageDto(page));
    }

    @Override
    public GuardianDTO toDto(Guardian entity) {
        return mapper.toDto(entity);
    }

    @Override
    public Guardian toEntity(GuardianDTO dto) {
        return mapper.toEntity(dto);
    }
}
