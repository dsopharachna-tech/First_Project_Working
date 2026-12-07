package com.company.leavetracker.controller;

import com.company.leavetracker.dto.response.LeaveRequestResponseDto;
import com.company.leavetracker.model.LeaveStatus;
import com.company.leavetracker.service.LeaveRequestService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

// use this import org.springframework.web.bind.annotation.RestController; to define the class as a REST controller and handle HTTP requests.
import org.springframework.http.HttpStatus;
import com.company.leavetracker.dto.request.CreateLeaveRequestDto;
import jakarta.validation.Valid;
// use the import jakarta.validation.Valid; to validate the incoming request body for creating a leave request.


@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {

    private final LeaveRequestService service;

    public LeaveRequestController(LeaveRequestService service) {
        this.service = service;
    }

    // Sample 1 of 5: GET /api/leave-requests?status=PENDING&page=0&size=10
    @GetMapping
    public Page<LeaveRequestResponseDto> getAll(
            @RequestParam(required = false) LeaveStatus status,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return service.getAll(status, pageable);
    }

    // THIS IS DAY3 TASKS
    // TODO (2 of 5): GET /api/leave-requests/{id}
    @GetMapping("/{id}")
    public LeaveRequestResponseDto getById(@PathVariable Long id) {
        return service.getById(id);
    }
    // TODO (3 of 5): POST /api/leave-requests
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequestResponseDto create(@Valid @RequestBody CreateLeaveRequestDto dto) {
        return service.create(dto);
    }

    // TODO (4 of 5): PATCH /api/leave-requests/{id}/approve
    @PatchMapping("/{id}/approve")
    public LeaveRequestResponseDto approve(@PathVariable Long id) {
        return service.approve(id);
    }

    // TODO (5 of 5): PATCH /api/leave-requests/{id}/reject
    @PatchMapping("/{id}/reject")
    public LeaveRequestResponseDto reject(@PathVariable Long id) {
        return service.reject(id);
    }   
}

@GetMapping
    public Page<LeaveRequestResponseDto> search(
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(required = false) String employeeName,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return service.search(status, employeeName, pageable);
    }

