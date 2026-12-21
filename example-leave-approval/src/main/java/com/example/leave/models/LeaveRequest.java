package com.example.leave.models;

import lombok.Getter;

import java.time.LocalDate;

/** The request stays in the application after the employee's conversation ends. */
@Getter
public class LeaveRequest {

    public enum Status {
        PENDING_APPROVAL, APPROVED, DECLINED
    }

    private final int requestId;
    private final Participant employee;
    private final String leaveType;
    private final LocalDate startDate;
    private final int workingDays;

    private Status status = Status.PENDING_APPROVAL;
    private String declineReason;

    public LeaveRequest(
            int requestId,
            Participant employee,
            String leaveType,
            LocalDate startDate,
            int workingDays) {

        this.requestId = requestId;
        this.employee = employee;
        this.leaveType = leaveType;
        this.startDate = startDate;
        this.workingDays = workingDays;
    }

    public void approve() {
        status = Status.APPROVED;
    }

    public void decline(String reason) {
        status = Status.DECLINED;
        declineReason = reason;
    }
}
