package com.company.leavetracker.service;

import com.company.leavetracker.dto.response.LeaveRequestResponseDto;
import com.company.leavetracker.model.LeaveRequest;
import com.company.leavetracker.model.LeaveStatus;
import com.company.leavetracker.repository.LeaveRequestRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.company.leavetracker.exception.ResourceNotFoundException;
import com.company.leavetracker.exception.InvalidDateRangeException;
import com.company.leavetracker.exception.InvalidStatusTransitionException;
import com.company.leavetracker.dto.request.CreateLeaveRequestDto;

@Service
@Transactional(readOnly = true)
public class LeaveRequestService {

    private final LeaveRequestRepository repository;

    public LeaveRequestService(LeaveRequestRepository repository) {
        this.repository = repository;
    }
// because of the @Transactional(readOnly = true) at the class level, we need to override it for methods that modify data (create, approve, reject). So we will add @Transactional on those methods.

    // Sample 1 of 5: List leave requests (with optional status filter & pagination)
    @Transactional
    public Page<LeaveRequestResponseDto> getAll(LeaveStatus status, Pageable pageable) {
        Page<LeaveRequest> page = (status != null)
                ? repository.findByStatus(status, pageable)
                : repository.findAll(pageable);
        return page.map(LeaveRequestResponseDto::from);
    }

    // TODO (2 of 5): getById(Long id)
    @Transactional
    public LeaveRequestResponseDto getById(Long id) {
        LeaveRequest leaveRequest = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
        return LeaveRequestResponseDto.from(leaveRequest);
    }

    // TODO (3 of 5): create(CreateLeaveRequestDto dto)
    @Transactional
    public LeaveRequestResponseDto create(CreateLeaveRequestDto dto) {
        if (dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new InvalidDateRangeException("Start date cannot be after end date.");
        }
        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setEmployeeName(dto.getEmployeeName());
        leaveRequest.setLeaveType(dto.getLeaveType());
        leaveRequest.setStartDate(dto.getStartDate());
        leaveRequest.setEndDate(dto.getEndDate());
        leaveRequest.setReason(dto.getReason());
        leaveRequest.setStatus(LeaveStatus.PENDING);
        LeaveRequest saved = repository.save(leaveRequest);
        return LeaveRequestResponseDto.from(saved);
    }

    // TODO (4 of 5): approve(Long id)
    @Transactional
    public LeaveRequestResponseDto approve(Long id) {
        LeaveRequest leaveRequest = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new InvalidStatusTransitionException("Only pending leave requests can be approved.");
        }
        leaveRequest.setStatus(LeaveStatus.APPROVED);
        repository.save(leaveRequest);
        return LeaveRequestResponseDto.from(leaveRequest);
    }

    // TODO (5 of 5): reject(Long id)
    @Transactional
    public LeaveRequestResponseDto reject(Long id) {
        LeaveRequest leaveRequest = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new InvalidStatusTransitionException("Only pending leave requests can be rejected.");
        }
        leaveRequest.setStatus(LeaveStatus.REJECTED);
        repository.save(leaveRequest);
        return LeaveRequestResponseDto.from(leaveRequest);
    }



    // Day 6: list with optional status filter + employeeName search
    public Page<LeaveRequestResponseDto> search(LeaveStatus status, String employeeName, Pageable pageable) {
        boolean hasName = employeeName != null && !employeeName.isBlank();
        Page<LeaveRequest> page;
        if (status != null && hasName) {
            page = repository.findByStatusAndEmployeeNameContainingIgnoreCase(status, employeeName.trim(), pageable);
        } else if (status != null) {
            page = repository.findByStatus(status, pageable);
        } else if (hasName) {
            page = repository.findByEmployeeNameContainingIgnoreCase(employeeName.trim(), pageable);
        } else {
            page = repository.findAll(pageable);
        }
        return page.map(LeaveRequestResponseDto::from);
    }
}