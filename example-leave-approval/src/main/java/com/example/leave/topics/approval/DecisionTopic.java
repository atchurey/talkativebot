package com.example.leave.topics.approval;

import com.atchurey.tools.talkativebot.core.channel.SelectedAnswer;
import com.atchurey.tools.talkativebot.core.conversation.Facts;
import com.atchurey.tools.talkativebot.core.questions.Option;
import com.atchurey.tools.talkativebot.core.questions.Question;
import com.atchurey.tools.talkativebot.core.topic.interfaces.Topic;
import com.example.leave.conversations.LeaveApprovalConversation;
import com.example.leave.models.LeaveRequest;
import com.example.leave.topics.LeaveTopic;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Topic(key = "decision", conversation = LeaveApprovalConversation.class, order = 0)
public class DecisionTopic extends LeaveTopic {

    private static final DateTimeFormatter DISPLAY_DATE =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);

    @Override
    protected void doPlay(Facts facts) {
        int requestId = facts.get("request_id");
        LeaveRequest request = leaveRequestService().currentRequest(requestId);

        String review = String.format(
                "%s has requested leave.%n%n"
                        + "Request number   #%d%n"
                        + "Leave type       %s%n"
                        + "Start date       %s%n"
                        + "Duration         %d working %s%n",
                request.getEmployee().getFullName(),
                requestId,
                request.getLeaveType(),
                request.getStartDate().format(DISPLAY_DATE),
                request.getWorkingDays(),
                request.getWorkingDays() == 1 ? "day" : "days"
        );

        Option[] decisions = {
                new Option(1, "Approve"),
                new Option(2, "Decline")
        };

        ask(Question.choice(review, decisions));
    }

    @Override
    public void onInput(SelectedAnswer answer) {
        if (answer.getValue() == 1) {
            int requestId = fact("request_id");
            leaveRequestService().approve(requestId);
            conclude("Request #" + requestId + " approved.");
            return;
        }

        fact("needs_decline_reason", true);
        super.onInput(answer);
    }
}
