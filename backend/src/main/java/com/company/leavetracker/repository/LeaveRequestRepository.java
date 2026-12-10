package com.company.leavetracker.repository;

import com.company.leavetracker.model.LeaveRequest;
import com.company.leavetracker.model.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    Page<LeaveRequest> findByStatus(LeaveStatus status, Pageable pageable);

    Page<LeaveRequest> findByEmployeeNameContainingIgnoreCase(String employeeName, Pageable pageable);

    Page<LeaveRequest> findByStatusAndEmployeeNameContainingIgnoreCase(LeaveStatus status, String employeeName, Pageable pageable);
}
