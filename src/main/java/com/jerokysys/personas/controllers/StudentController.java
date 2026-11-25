package com.jerokysys.personas.controllers;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jerokysys.commons.common.PagedFilter;
import com.jerokysys.commons.common.Response;
import com.jerokysys.commons.controller.BaseController;
import com.jerokysys.commons.domain.entity.Student;
import com.jerokysys.dto.StudentDTO;
import jakarta.validation.Valid;
import com.jerokysys.personas.dto.StudentPatchRequest;
import com.jerokysys.personas.services.StudentService;

@RestController
@RequestMapping("/students")
@PreAuthorize("hasAnyRole('ADMIN','SECRETARY')")
public class StudentController extends BaseController<Student, StudentDTO, PagedFilter, StudentService> {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        super(studentService);
        this.studentService = studentService;
    }

    @GetMapping("/by-guardian/{guardianId}")
    public Response<List<StudentDTO>> getByGuardian(@PathVariable Long guardianId) {
        return Response.success(studentService.getByGuardian(guardianId));
    }

    @GetMapping("/search")
    public Response<List<StudentDTO>> search(@RequestParam String q) {
        return Response.success(studentService.search(q));
    }

    @PatchMapping("/{id}")
    public Response<StudentDTO> patch(@PathVariable Long id, @Valid @RequestBody StudentPatchRequest patch) {
        return Response.success(studentService.patch(id, patch));
    }
}
