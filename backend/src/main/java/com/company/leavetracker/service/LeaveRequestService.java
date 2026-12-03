package com.company.leavetracker.service;

import com.company.leavetracker.dto.response.LeaveRequestResponseDto;
import com.company.leavetracker.model.LeaveRequest;
import com.company.leavetracker.model.LeaveStatus;
import com.company.leavetracker.repository.LeaveRequestRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LeaveRequestService {

    private final LeaveRequestRepository repository;

    public LeaveRequestService(LeaveRequestRepository repository) {
        this.repository = repository;
    }

    // Sample 1 of 5: List leave requests (with optional status filter & pagination)
    public Page<LeaveRequestResponseDto> getAll(LeaveStatus status, Pageable pageable) {
        Page<LeaveRequest> page = (status != null)
                ? repository.findByStatus(status, pageable)
                : repository.findAll(pageable);
        return page.map(LeaveRequestResponseDto::from);
    }

    // TODO (2 of 5): getById(Long id)

    // TODO (3 of 5): create(CreateLeaveRequestDto dto)

    // TODO (4 of 5): approve(Long id)

    // TODO (5 of 5): reject(Long id)
}
