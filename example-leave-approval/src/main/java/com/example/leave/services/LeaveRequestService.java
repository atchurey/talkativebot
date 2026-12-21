package com.example.leave.services;

import com.example.leave.models.LeaveRequest;
import com.example.leave.models.Participant;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Keeps requests in submission order. Pending requests reserve days immediately.
 * Declining a request makes those days available again.
 */
@Service
public class LeaveRequestService {

    private static final int LEAVE_ALLOWANCE = 12;

    private final List<LeaveRequest> requestHistory = new ArrayList<>();

    public int availableDays(Participant employee) {
        int availableDays = LEAVE_ALLOWANCE;

        for (LeaveRequest request : requestHistory) {
            if (request.getEmployee() == employee
                    && request.getStatus() != LeaveRequest.Status.DECLINED) {
                availableDays -= request.getWorkingDays();
            }
        }

        return availableDays;
    }

    public LeaveRequest submit(
            Participant employee,
            String leaveType,
            LocalDate startDate,
            int workingDays) {

        if (workingDays < 1 || workingDays > availableDays(employee)) {
            throw new IllegalArgumentException("Choose a duration within the available balance.");
        }

        int requestId = requestHistory.size() + 1;
        LeaveRequest request = new LeaveRequest(
                requestId, employee, leaveType, startDate, workingDays
        );
        requestHistory.add(request);

        return request;
    }

    // The oldest undecided request stays first until the manager finishes reviewing it.
    public Optional<LeaveRequest> nextForReview() {
        return requestHistory.stream()
                .filter(request -> request.getStatus() == LeaveRequest.Status.PENDING_APPROVAL)
                .findFirst();
    }

    public LeaveRequest currentRequest(int requestId) {
        LeaveRequest request = nextForReview().orElseThrow();
        if (request.getRequestId() != requestId) {
            throw new IllegalStateException("Another request is under review.");
        }

        return request;
    }

    public void approve(int requestId) {
        LeaveRequest request = currentRequest(requestId);
        request.approve();
    }

    public void decline(int requestId, String reason) {
        LeaveRequest request = currentRequest(requestId);
        request.decline(reason);
    }
}
