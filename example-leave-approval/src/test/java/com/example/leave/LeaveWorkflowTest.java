package com.example.leave;

import com.atchurey.tools.talkativebot.core.channel.ConversationAddress;
import com.atchurey.tools.talkativebot.core.channel.PendingInteractionStore;
import com.example.leave.channels.LeaveConsole;
import com.example.leave.models.LeaveRequest;
import com.example.leave.models.Participant;
import com.example.leave.services.LeaveRequestService;
import com.example.leave.workflow.LeaveWorkflow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;
import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class LeaveWorkflowTest {

    @Autowired
    private LeaveConsole leaveConsole;

    @Autowired
    private LeaveRequestService leaveRequestService;

    @Autowired
    private PendingInteractionStore pendingInteractionStore;

    private final LocalDate startDate = LocalDate.now().plusDays(10);

    @Test
    void showsTheManagerWhoRequestedLeaveAndNotifiesTheRequester(CapturedOutput output) {
        submitRequest("Annual", startDate, 1);
        LeaveRequest request = leaveRequestService.currentRequest(1);

        assertThat(request.getEmployee()).isEqualTo(Participant.EMPLOYEE);
        assertThat(request.getEmployee().getManager()).isEqualTo(Participant.MANAGER);

        send("manager approve");

        assertThat(output.getOut()).containsSubsequence(
                "[Bot → Manager · Ama Mensah]",
                "Albert Atchurey has requested leave.",
                "Duration         1 working day",
                "Request #1 approved.",
                "[Bot → Employee · Albert Atchurey]",
                "Leave request #1 was approved."
        );
        assertThat(output.getOut()).doesNotContain("1 working days", "Why are you declining");
        assertThat(request.getStatus()).isEqualTo(LeaveRequest.Status.APPROVED);
    }

    @Test
    void waitsForTheDeclineReasonBeforeShowingTheNextRequest(CapturedOutput output) {
        submitRequest("Annual", startDate, 5);
        LeaveRequest firstRequest = leaveRequestService.currentRequest(1);

        send("manager decline");
        submitRequest("Personal", startDate.plusMonths(1), 2);

        assertThat(firstRequest.getStatus()).isEqualTo(LeaveRequest.Status.PENDING_APPROVAL);
        assertThat(leaveRequestService.availableDays(Participant.EMPLOYEE)).isEqualTo(5);
        assertThat(output.getOut())
                .containsOnlyOnce("Request number   #1")
                .contains("Why are you declining this request?")
                .doesNotContain("Request number   #2");

        send("manager We need coverage");
        LeaveRequest secondRequest = leaveRequestService.currentRequest(2);

        assertThat(firstRequest.getStatus()).isEqualTo(LeaveRequest.Status.DECLINED);
        assertThat(firstRequest.getDeclineReason()).isEqualTo("We need coverage");
        assertThat(leaveRequestService.availableDays(Participant.EMPLOYEE)).isEqualTo(10);
        assertThat(output.getOut()).containsSubsequence(
                "[Bot → Employee · Albert Atchurey]",
                "Leave request #1 was declined. Reason: We need coverage",
                "[Bot → Manager · Ama Mensah]",
                "Request number   #2",
                "Leave type       Personal"
        );

        send("manager approve");

        assertThat(secondRequest.getStatus()).isEqualTo(LeaveRequest.Status.APPROVED);
        assertThat(leaveRequestService.nextForReview()).isEmpty();
        assertThat(leaveRequestService.availableDays(Participant.EMPLOYEE)).isEqualTo(10);

        ConversationAddress managerAddress = LeaveWorkflow.addressFor(Participant.MANAGER);
        assertThat(pendingInteractionStore.findByAddress(managerAddress)).isEmpty();
    }

    @Test
    void approvingTheFirstRequestStartsTheNextReview(CapturedOutput output) {
        submitRequest("Annual", startDate, 7);
        submitRequest("Personal", startDate.plusMonths(1), 5);

        assertThat(output.getOut()).doesNotContain("Request number   #2");

        send("manager 1", "manager 1", "employee /leave");

        assertThat(output.getOut()).containsSubsequence(
                "Leave request #1 was approved.",
                "Request number   #2",
                "Leave request #2 was approved.",
                "You have no leave days available."
        );
        assertThat(leaveRequestService.availableDays(Participant.EMPLOYEE)).isZero();

        ConversationAddress employeeAddress = LeaveWorkflow.addressFor(Participant.EMPLOYEE);
        assertThat(pendingInteractionStore.findByAddress(employeeAddress)).isEmpty();
    }

    @Test
    void aNotificationLeavesTheEmployeesNextConversationIntact(CapturedOutput output) {
        submitRequest("Annual", startDate, 4);

        send("employee /leave", "employee Personal", "manager approve");
        send("employee " + startDate.plusMonths(1), "employee 3", "employee Cancel");

        assertThat(output.getOut()).containsSubsequence(
                "When should your leave start?",
                "Leave request #1 was approved.",
                "Personal leave starting",
                "Request cancelled."
        );
        assertThat(leaveRequestService.availableDays(Participant.EMPLOYEE)).isEqualTo(8);
        assertThat(leaveRequestService.nextForReview()).isEmpty();
    }

    @Test
    void invalidRepliesDoNotAdvanceTheRequestOrSpendLeave(CapturedOutput output) {
        send("manager /leave", "unknown approve", "employee /leave", "employee invalid");
        send("employee 1", "employee invalid", "employee 2000-01-01", "employee " + startDate);
        send("employee zero", "employee 0", "employee 13", "employee 2", "employee Submit");

        LeaveRequest request = leaveRequestService.currentRequest(1);
        assertThat(request.getWorkingDays()).isEqualTo(2);
        assertThat(request.getStartDate()).isEqualTo(startDate);
        assertThat(output.getOut())
                .containsOnlyOnce("What type of leave")
                .contains("Choose employee or manager.")
                .contains("No requests are waiting for review")
                .contains("Enter a valid calendar date")
                .contains("That date has passed")
                .contains("Use a whole number")
                .contains("Request at least one working day")
                .contains("That exceeds your available leave balance")
                .contains("Please enter one of the listed numbers or labels.");

        send("employee approve", "manager invalid");
        assertThat(request.getStatus()).isEqualTo(LeaveRequest.Status.PENDING_APPROVAL);
        assertThat(output.getOut()).containsSubsequence(
                "Please enter one of the listed numbers or labels.",
                "1. Approve",
                "2. Decline"
        );

        send("manager approve");
        assertThat(request.getStatus()).isEqualTo(LeaveRequest.Status.APPROVED);
    }

    private void submitRequest(String leaveType, LocalDate requestedDate, int workingDays) {
        send(
                "employee /leave",
                "employee " + leaveType,
                "employee " + requestedDate,
                "employee " + workingDays,
                "employee Submit"
        );
    }

    private void send(String... messages) {
        String input = String.join(System.lineSeparator(), messages);

        try (Scanner console = new Scanner(input)) {
            leaveConsole.run(console);
        }
    }
}
