package com.example.leave.workflow;

import com.atchurey.tools.talkativebot.core.channel.ConversationStartRequest;
import com.atchurey.tools.talkativebot.core.channel.ConversationStartResolver;
import com.atchurey.tools.talkativebot.core.channel.IncomingMessage;
import com.example.leave.conversations.LeaveRequestConversation;
import com.example.leave.models.Participant;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Optional;

/** Only employees start a conversation by command. The workflow starts each manager review. */
@Component
public class LeaveStartResolver implements ConversationStartResolver {

    @Override
    public Optional<ConversationStartRequest> resolve(IncomingMessage message) {
        String sender = message.getAddress().getUserId();
        if (!Participant.EMPLOYEE.name().equalsIgnoreCase(sender)
                || !"/leave".equalsIgnoreCase(message.getText())) {
            return Optional.empty();
        }

        ConversationStartRequest request = new ConversationStartRequest(
                message.getAddress(),
                LeaveRequestConversation.class.getName(),
                "/leave",
                Collections.singletonMap("employee", Participant.EMPLOYEE)
        );

        return Optional.of(request);
    }
}
