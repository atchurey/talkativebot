package com.example.leave.topics.request;

import com.atchurey.tools.talkativebot.core.channel.SelectedAnswer;
import com.atchurey.tools.talkativebot.core.conversation.Facts;
import com.atchurey.tools.talkativebot.core.questions.Option;
import com.atchurey.tools.talkativebot.core.questions.Question;
import com.atchurey.tools.talkativebot.core.topic.interfaces.Topic;
import com.example.leave.conversations.LeaveRequestConversation;
import com.example.leave.models.Participant;
import com.example.leave.topics.LeaveTopic;

@Topic(key = "leave_type", conversation = LeaveRequestConversation.class, order = 0)
public class LeaveTypeTopic extends LeaveTopic {

    @Override
    protected void doPlay(Facts facts) {
        Participant employee = facts.get("employee");
        if (leaveRequestService().availableDays(employee) == 0) {
            conclude("You have no leave days available.");
            return;
        }

        Option[] leaveTypes = {
                new Option(1, "Annual"),
                new Option(2, "Personal")
        };

        ask(Question.choice("What type of leave would you like to request?", leaveTypes));
    }

    @Override
    public void onInput(SelectedAnswer answer) {
        fact("leave_type", answer.getText());
        super.onInput(answer);
    }
}
