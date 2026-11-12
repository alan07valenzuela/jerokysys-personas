package com.jerokysys.personas.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jerokysys.commons.common.PagedFilter;
import com.jerokysys.commons.common.Response;
import com.jerokysys.commons.controller.BaseController;
import com.jerokysys.commons.domain.entity.Instructor;
import com.jerokysys.dto.InstructorDTO;
import jakarta.validation.Valid;
import com.jerokysys.personas.dto.InstructorPatchRequest;
import com.jerokysys.personas.services.InstructorService;

@RestController
@RequestMapping("/instructors")
@PreAuthorize("hasAnyRole('ADMIN','SECRETARY')")
public class InstructorController extends BaseController<Instructor, InstructorDTO, PagedFilter, InstructorService> {

    public InstructorController(InstructorService instructorService) {
        super(instructorService);
    }

    @PatchMapping("/{id}")
    public Response<InstructorDTO> patch(@PathVariable Long id, @Valid @RequestBody InstructorPatchRequest patch) {
        return Response.success(service.patch(id, patch));
    }
}
