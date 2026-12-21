package com.example.leave.workflow;

import com.atchurey.tools.talkativebot.core.bot.TalkativeBot;
import com.atchurey.tools.talkativebot.core.channel.ConversationAddress;
import com.atchurey.tools.talkativebot.core.channel.IncomingMessage;
import com.atchurey.tools.talkativebot.core.channel.OutgoingMessage;
import com.atchurey.tools.talkativebot.core.channel.OutputChannelRegistry;
import com.atchurey.tools.talkativebot.core.channel.PendingInteractionStore;
import com.example.leave.conversations.LeaveApprovalConversation;
import com.example.leave.models.LeaveRequest;
import com.example.leave.models.Participant;
import com.example.leave.services.LeaveRequestService;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Coordinates the two conversations in this single-threaded example.
 * The manager can finish one review while the employee is already requesting more leave.
 */
@Component
public class LeaveWorkflow {

    private final TalkativeBot talkativeBot;
    private final PendingInteractionStore pendingInteractionStore;
    private final LeaveRequestService leaveRequestService;
    private final OutputChannelRegistry outputChannelRegistry;

    public LeaveWorkflow(
            TalkativeBot talkativeBot,
            PendingInteractionStore pendingInteractionStore,
            LeaveRequestService leaveRequestService,
            OutputChannelRegistry outputChannelRegistry) {

        this.talkativeBot = talkativeBot;
        this.pendingInteractionStore = pendingInteractionStore;
        this.leaveRequestService = leaveRequestService;
        this.outputChannelRegistry = outputChannelRegistry;
    }

    public void handle(IncomingMessage message) {
        Optional<LeaveRequest> currentReview = leaveRequestService.nextForReview();

        talkativeBot.handle(message).join();

        // A decline is still pending until the manager supplies a reason.
        currentReview.filter(request -> request.getStatus() != LeaveRequest.Status.PENDING_APPROVAL)
                .ifPresent(this::notifyEmployee);

        // Starting another review inside onInput would let reply cleanup erase its question.
        leaveRequestService.nextForReview().ifPresent(this::startApprovalIfIdle);
    }

    private void startApprovalIfIdle(LeaveRequest request) {
        Participant manager = request.getEmployee().getManager();
        ConversationAddress managerAddress = addressFor(manager);

        if (pendingInteractionStore.findByAddress(managerAddress).isPresent()) {
            return;
        }

        LeaveApprovalConversation approval =
                new LeaveApprovalConversation(talkativeBot, managerAddress);

        approval.getFacts().put("request_id", request.getRequestId());
        talkativeBot.play(approval).join();
    }

    private void notifyEmployee(LeaveRequest request) {
        String decision = "approved.";
        if (request.getStatus() == LeaveRequest.Status.DECLINED) {
            decision = "declined. Reason: " + request.getDeclineReason();
        }

        ConversationAddress employeeAddress = addressFor(request.getEmployee());
        String text = "Leave request #" + request.getRequestId() + " was " + decision;

        // A notification leaves any unanswered employee question in place.
        OutgoingMessage notification = OutgoingMessage.text(employeeAddress, text);
        outputChannelRegistry.send(notification).join();
    }

    public static ConversationAddress addressFor(Participant participant) {
        return new ConversationAddress("leave", participant.name(), null);
    }
}
