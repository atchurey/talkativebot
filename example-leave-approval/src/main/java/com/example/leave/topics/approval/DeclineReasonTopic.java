package com.example.leave.topics.approval;

import com.atchurey.tools.talkativebot.core.channel.SelectedAnswer;
import com.atchurey.tools.talkativebot.core.conversation.Facts;
import com.atchurey.tools.talkativebot.core.questions.Question;
import com.atchurey.tools.talkativebot.core.topic.interfaces.Topic;
import com.example.leave.conversations.LeaveApprovalConversation;
import com.example.leave.topics.LeaveTopic;

@Topic(key = "decline_reason", conversation = LeaveApprovalConversation.class, order = 1)
public class DeclineReasonTopic extends LeaveTopic {

    @Override
    protected boolean canPlayWithFacts(Facts facts) {
        return Boolean.TRUE.equals(facts.get("needs_decline_reason"));
    }

    @Override
    protected void doPlay(Facts facts) {
        ask(Question.text("Why are you declining this request?"));
    }

    @Override
    public void onInput(SelectedAnswer answer) {
        String reason = answer.getRawInput().trim();
        if (reason.isEmpty()) {
            return;
        }

        int requestId = fact("request_id");
        leaveRequestService().decline(requestId, reason);
        conclude("Request #" + requestId + " declined.");
    }
}
