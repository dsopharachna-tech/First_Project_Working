package com.company.leavetracker.controller;

import com.company.leavetracker.dto.response.LeaveRequestResponseDto;
import com.company.leavetracker.model.LeaveStatus;
import com.company.leavetracker.service.LeaveRequestService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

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

    // TODO (2 of 5): GET /api/leave-requests/{id}

    // TODO (3 of 5): POST /api/leave-requests

    // TODO (4 of 5): PATCH /api/leave-requests/{id}/approve

    // TODO (5 of 5): PATCH /api/leave-requests/{id}/reject
}
