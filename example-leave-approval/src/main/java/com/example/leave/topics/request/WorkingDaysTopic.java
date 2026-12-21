package com.example.leave.topics.request;

import com.atchurey.tools.talkativebot.core.channel.SelectedAnswer;
import com.atchurey.tools.talkativebot.core.conversation.Facts;
import com.atchurey.tools.talkativebot.core.questions.Question;
import com.atchurey.tools.talkativebot.core.topic.interfaces.Topic;
import com.example.leave.conversations.LeaveRequestConversation;
import com.example.leave.models.Participant;
import com.example.leave.topics.LeaveTopic;

@Topic(key = "working_days", conversation = LeaveRequestConversation.class, order = 2)
public class WorkingDaysTopic extends LeaveTopic {

    @Override
    protected void doPlay(Facts facts) {
        Participant employee = facts.get("employee");
        int availableDays = leaveRequestService().availableDays(employee);
        String feedback = facts.get("duration_feedback");
        String prompt = "How many working days? Enter a number from 1 to " + availableDays + ".";

        if (feedback != null) {
            prompt = feedback + " " + prompt;
        }

        ask(Question.text(prompt));
    }

    @Override
    public void onInput(SelectedAnswer answer) {
        int workingDays;
        try {
            workingDays = Integer.parseInt(answer.getRawInput());
        } catch (NumberFormatException invalidNumber) {
            fact("duration_feedback", "Use a whole number of days.");
            return;
        }

        Participant employee = fact("employee");
        if (workingDays < 1) {
            fact("duration_feedback", "Request at least one working day.");
            return;
        }

        if (workingDays > leaveRequestService().availableDays(employee)) {
            fact("duration_feedback", "That exceeds your available leave balance.");
            return;
        }

        fact("working_days", workingDays);
        super.onInput(answer);
    }
}
