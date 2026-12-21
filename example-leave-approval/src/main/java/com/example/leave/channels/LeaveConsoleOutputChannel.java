package com.example.leave.channels;

import com.atchurey.tools.talkativebot.core.channel.ConversationAddress;
import com.atchurey.tools.talkativebot.core.channel.OutgoingMessage;
import com.atchurey.tools.talkativebot.core.channel.OutputChannel;
import com.atchurey.tools.talkativebot.core.questions.Option;
import com.atchurey.tools.talkativebot.core.questions.Question;
import com.example.leave.models.Participant;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/** Labels each output so the reader knows whose turn it is in the shared terminal. */
@Component
public class LeaveConsoleOutputChannel implements OutputChannel {

    @Override
    public String name() {
        return "leave";
    }

    @Override
    public boolean supports(ConversationAddress address) {
        return name().equals(address.getChannel());
    }

    @Override
    public CompletableFuture<Void> send(OutgoingMessage message) {
        Participant recipient = Participant.valueOf(message.getAddress().getUserId());
        String role = recipient == Participant.EMPLOYEE ? "Employee" : "Manager";
        System.out.printf("%n[Bot → %s · %s]%n", role, recipient.getFullName());

        if (message.isQuestion()) {
            Question question = message.getQuestion();
            System.out.println(question.getText());
            printOptions(question);
        } else {
            System.out.println(message.getText());
        }

        return CompletableFuture.completedFuture(null);
    }

    static void printOptions(Question question) {
        for (Option option : question.getOptions()) {
            System.out.printf("  %d. %s%n", option.getValue(), option.getText());
        }
    }
}
