package com.jerokysys.personas.mappers;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.jerokysys.commons.domain.entity.Student;
import com.jerokysys.dto.StudentDTO;

@Mapper(componentModel = "spring")
public interface StudentMapper {

    @Mapping(target = "guardianId", source = "guardian.id")
    StudentDTO toDto(Student entity);

    List<StudentDTO> toDtoList(List<Student> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "guardian", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Student toEntity(StudentDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "guardian", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    void updateEntity(StudentDTO dto, @MappingTarget Student entity);
}
