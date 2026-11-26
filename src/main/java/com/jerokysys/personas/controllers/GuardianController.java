package com.jerokysys.personas.controllers;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jerokysys.commons.common.PagedFilter;
import com.jerokysys.commons.common.Response;
import com.jerokysys.commons.controller.BaseController;
import com.jerokysys.commons.domain.entity.Guardian;
import com.jerokysys.dto.GuardianDTO;
import jakarta.validation.Valid;
import com.jerokysys.personas.dto.GuardianPatchRequest;
import com.jerokysys.personas.services.GuardianService;

@RestController
@RequestMapping("/guardians")
@PreAuthorize("hasAnyRole('ADMIN','SECRETARY')")
public class GuardianController extends BaseController<Guardian, GuardianDTO, PagedFilter, GuardianService> {

    public GuardianController(GuardianService guardianService) {
        super(guardianService);
    }

    @GetMapping("/search")
    public Response<List<GuardianDTO>> search(@RequestParam String q) {
        return Response.success(service.search(q));
    }

    @PatchMapping("/{id}")
    public Response<GuardianDTO> patch(@PathVariable Long id, @Valid @RequestBody GuardianPatchRequest patch) {
        return Response.success(service.patch(id, patch));
    }
}
