package com.jerokysys.personas.mappers;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.jerokysys.commons.domain.entity.Instructor;
import com.jerokysys.dto.InstructorDTO;

@Mapper(componentModel = "spring")
public interface InstructorMapper {

    InstructorDTO toDto(Instructor entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "classes", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Instructor toEntity(InstructorDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "classes", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    void updateEntity(InstructorDTO dto, @MappingTarget Instructor entity);
}
