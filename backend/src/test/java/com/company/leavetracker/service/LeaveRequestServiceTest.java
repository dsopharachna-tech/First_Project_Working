package com.company.leavetracker.service;

import com.company.leavetracker.dto.request.CreateLeaveRequestDto;
import com.company.leavetracker.dto.response.LeaveRequestResponseDto;
import com.company.leavetracker.exception.InvalidDateRangeException;
import com.company.leavetracker.exception.InvalidStatusTransitionException;
import com.company.leavetracker.exception.ResourceNotFoundException;
import com.company.leavetracker.model.LeaveRequest;
import com.company.leavetracker.model.LeaveStatus;
import com.company.leavetracker.model.LeaveType;
import com.company.leavetracker.repository.LeaveRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceTest {

    @Mock
    LeaveRequestRepository leaveRequestRepository;

    @InjectMocks
    LeaveRequestService leaveRequestService;

    // LeaveRequest has no setId() (the database generates the id),
    // so tests set it directly on the field.
    private static void setId(LeaveRequest entity, Long id) {
        ReflectionTestUtils.setField(entity, "id", id);
    }

    @Test
    void create_validRequest_savesAsPending() {
        CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
        dto.setEmployeeName("John Doe");
        dto.setLeaveType(LeaveType.ANNUAL);
        dto.setStartDate(LocalDate.of(2024, 6, 1));
        dto.setEndDate(LocalDate.of(2024, 6, 5));
        dto.setReason("Vacation");

        LeaveRequest savedLeaveRequest = new LeaveRequest();
        setId(savedLeaveRequest, 1L);
        savedLeaveRequest.setEmployeeName(dto.getEmployeeName());
        savedLeaveRequest.setLeaveType(dto.getLeaveType());
        savedLeaveRequest.setStartDate(dto.getStartDate());
        savedLeaveRequest.setEndDate(dto.getEndDate());
        savedLeaveRequest.setReason(dto.getReason());
        savedLeaveRequest.setStatus(LeaveStatus.PENDING);

        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(savedLeaveRequest);

        LeaveRequestResponseDto responseDto = leaveRequestService.create(dto);

        assertNotNull(responseDto);
        assertEquals(1L, responseDto.getId());
        assertEquals(LeaveStatus.PENDING, responseDto.getStatus());

        verify(leaveRequestRepository, times(1)).save(any(LeaveRequest.class));
    }

    @Test
    void create_endDateBeforeStartDate_throwsInvalidDateRangeException() {
        CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
        dto.setEmployeeName("John Doe");
        dto.setLeaveType(LeaveType.ANNUAL);
        dto.setStartDate(LocalDate.of(2024, 6, 5));
        dto.setEndDate(LocalDate.of(2024, 6, 1));
        dto.setReason("Vacation");

        assertThrows(InvalidDateRangeException.class, () -> leaveRequestService.create(dto));

        verify(leaveRequestRepository, never()).save(any(LeaveRequest.class));
    }

    @Test
    void getById_notFound_throwsResourceNotFoundException() {
        Long leaveRequestId = 1L;
        when(leaveRequestRepository.findById(leaveRequestId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> leaveRequestService.getById(leaveRequestId));

        verify(leaveRequestRepository, times(1)).findById(leaveRequestId);
    }

    @Test
    void approve_pendingRequest_setsApprovedStatus() {
        Long leaveRequestId = 1L;
        LeaveRequest leaveRequest = new LeaveRequest();
        setId(leaveRequest, leaveRequestId);
        leaveRequest.setStatus(LeaveStatus.PENDING);

        when(leaveRequestRepository.findById(leaveRequestId)).thenReturn(Optional.of(leaveRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(leaveRequest);

        LeaveRequestResponseDto responseDto = leaveRequestService.approve(leaveRequestId);

        assertNotNull(responseDto);
        assertEquals(LeaveStatus.APPROVED, responseDto.getStatus());

        verify(leaveRequestRepository, times(1)).findById(leaveRequestId);
        verify(leaveRequestRepository, times(1)).save(any(LeaveRequest.class));
    }

    @Test
    void approve_alreadyRejected_throwsInvalidStatusTransitionException() {
        Long leaveRequestId = 1L;
        LeaveRequest leaveRequest = new LeaveRequest();
        setId(leaveRequest, leaveRequestId);
        leaveRequest.setStatus(LeaveStatus.REJECTED);

        when(leaveRequestRepository.findById(leaveRequestId)).thenReturn(Optional.of(leaveRequest));

        assertThrows(InvalidStatusTransitionException.class, () -> leaveRequestService.approve(leaveRequestId));

        verify(leaveRequestRepository, times(1)).findById(leaveRequestId);
        verify(leaveRequestRepository, never()).save(any(LeaveRequest.class));
    }

    @Test
    void reject_alreadyApproved_throwsInvalidStatusTransitionException() {
        Long leaveRequestId = 1L;
        LeaveRequest leaveRequest = new LeaveRequest();
        setId(leaveRequest, leaveRequestId);
        leaveRequest.setStatus(LeaveStatus.APPROVED);

        when(leaveRequestRepository.findById(leaveRequestId)).thenReturn(Optional.of(leaveRequest));

        assertThrows(InvalidStatusTransitionException.class, () -> leaveRequestService.reject(leaveRequestId));

        verify(leaveRequestRepository, times(1)).findById(leaveRequestId);
        verify(leaveRequestRepository, never()).save(any(LeaveRequest.class));
    }
}
