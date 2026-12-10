package com.company.leavetracker.controller;

import com.company.leavetracker.dto.response.LeaveRequestResponseDto;
import com.company.leavetracker.model.LeaveStatus;
import com.company.leavetracker.service.LeaveRequestService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import com.company.leavetracker.dto.request.CreateLeaveRequestDto;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {

    private final LeaveRequestService service;

    public LeaveRequestController(LeaveRequestService service) {
        this.service = service;
    }

    @GetMapping
    public Page<LeaveRequestResponseDto> getAll(
            @RequestParam(name = "status", required = false) LeaveStatus status,
            @RequestParam(name = "employeeName", required = false) String employeeName,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return service.search(status, employeeName, pageable);
    }

    @GetMapping("/{id}")
    public LeaveRequestResponseDto getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequestResponseDto create(@Valid @RequestBody CreateLeaveRequestDto dto) {
        return service.create(dto);
    }

    @PatchMapping("/{id}/approve")
    public LeaveRequestResponseDto approve(@PathVariable Long id) {
        return service.approve(id);
    }

    @PatchMapping("/{id}/reject")
    public LeaveRequestResponseDto reject(@PathVariable Long id) {
        return service.reject(id);
    }
}

