package com.example.leave.topics.request;

import com.atchurey.tools.talkativebot.core.channel.SelectedAnswer;
import com.atchurey.tools.talkativebot.core.conversation.Facts;
import com.atchurey.tools.talkativebot.core.questions.Question;
import com.atchurey.tools.talkativebot.core.topic.interfaces.Topic;
import com.example.leave.conversations.LeaveRequestConversation;
import com.example.leave.topics.LeaveTopic;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Topic(key = "start_date", conversation = LeaveRequestConversation.class, order = 1)
public class StartDateTopic extends LeaveTopic {

    @Override
    protected void doPlay(Facts facts) {
        String prompt = facts.get("date_prompt");
        if (prompt == null) {
            prompt = "When should your leave start? Enter today or a later date (YYYY-MM-DD).";
        }

        ask(Question.text(prompt));
    }

    @Override
    public void onInput(SelectedAnswer answer) {
        LocalDate startDate;
        try {
            startDate = LocalDate.parse(answer.getRawInput());
        } catch (DateTimeParseException invalidDate) {
            // Leave this topic open so TalkativeBot plays it again with the new prompt.
            fact("date_prompt", "Enter a valid calendar date in YYYY-MM-DD format.");
            return;
        }

        if (startDate.isBefore(LocalDate.now())) {
            fact("date_prompt", "That date has passed. Enter today or a later date (YYYY-MM-DD).");
            return;
        }

        fact("start_date", startDate);
        super.onInput(answer);
    }
}
