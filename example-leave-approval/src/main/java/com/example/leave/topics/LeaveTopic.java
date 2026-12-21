package com.example.leave.topics;

import com.atchurey.tools.talkativebot.core.conversation.RuntimeAwareConversation;
import com.atchurey.tools.talkativebot.springbootstarter.topic.AbstractTopic;
import com.example.leave.services.LeaveRequestService;

/** Looks up the application service after TalkativeBot restores the conversation runtime. */
public abstract class LeaveTopic extends AbstractTopic {

    protected LeaveRequestService leaveRequestService() {
        RuntimeAwareConversation leaveConversation = (RuntimeAwareConversation) conversation;

        return leaveConversation.getRuntime()
                .get("leaveRequestService", LeaveRequestService.class);
    }
}
