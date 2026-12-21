package com.example.leave.runtime;

import com.atchurey.tools.talkativebot.core.conversation.Conversation;
import com.atchurey.tools.talkativebot.core.conversation.ConversationRuntime;
import com.atchurey.tools.talkativebot.core.conversation.ConversationRuntimeInitializer;
import com.atchurey.tools.talkativebot.core.conversation.DefaultConversationRuntime;
import com.example.leave.conversations.LeaveApprovalConversation;
import com.example.leave.conversations.LeaveRequestConversation;
import com.example.leave.services.LeaveRequestService;
import org.springframework.stereotype.Component;

/** Both conversations use the same service to work with the same leave requests. */
@Component
public class LeaveRuntimeInitializer implements ConversationRuntimeInitializer {

    private final LeaveRequestService leaveRequestService;

    public LeaveRuntimeInitializer(LeaveRequestService leaveRequestService) {
        this.leaveRequestService = leaveRequestService;
    }

    @Override
    public boolean supports(Class<? extends Conversation<?>> conversationType) {
        return LeaveRequestConversation.class.equals(conversationType)
                || LeaveApprovalConversation.class.equals(conversationType);
    }

    @Override
    public ConversationRuntime initialize(Class<? extends Conversation<?>> conversationType) {
        return DefaultConversationRuntime.builder()
                .put("leaveRequestService", leaveRequestService)
                .build();
    }
}
