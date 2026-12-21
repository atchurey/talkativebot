package com.example.leave.topics.request;

import com.atchurey.tools.talkativebot.core.channel.SelectedAnswer;
import com.atchurey.tools.talkativebot.core.conversation.Facts;
import com.atchurey.tools.talkativebot.core.questions.Option;
import com.atchurey.tools.talkativebot.core.questions.Question;
import com.atchurey.tools.talkativebot.core.topic.interfaces.Topic;
import com.example.leave.conversations.LeaveRequestConversation;
import com.example.leave.models.LeaveRequest;
import com.example.leave.models.Participant;
import com.example.leave.topics.LeaveTopic;

import java.time.LocalDate;

@Topic(key = "confirmation", conversation = LeaveRequestConversation.class, order = 3)
public class ConfirmRequestTopic extends LeaveTopic {

    @Override
    protected void doPlay(Facts facts) {
        String leaveType = facts.get("leave_type");
        LocalDate startDate = facts.get("start_date");
        int workingDays = facts.get("working_days");
        Participant employee = facts.get("employee");
        int availableDays = leaveRequestService().availableDays(employee);

        String review = String.format(
                "%s leave starting %s%nWorking days requested: %d%nAvailable: %d%nSubmit?",
                leaveType, startDate, workingDays, availableDays
        );

        Option[] choices = {
                new Option(1, "Submit"),
                new Option(2, "Cancel")
        };

        ask(Question.choice(review, choices));
    }

    @Override
    public void onInput(SelectedAnswer answer) {
        if (answer.getValue() == 2) {
            conclude("Request cancelled.");
            return;
        }

        String leaveType = fact("leave_type");
        LocalDate startDate = fact("start_date");
        int workingDays = fact("working_days");

        Participant employee = fact("employee");
        LeaveRequest request = leaveRequestService().submit(
                employee, leaveType, startDate, workingDays
        );

        conclude("Request #" + request.getRequestId() + " submitted for approval.");
    }
}
