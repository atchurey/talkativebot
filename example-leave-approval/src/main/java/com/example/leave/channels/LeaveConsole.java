package com.example.leave.channels;

import com.atchurey.tools.talkativebot.core.channel.ConversationAddress;
import com.atchurey.tools.talkativebot.core.channel.IncomingMessage;
import com.atchurey.tools.talkativebot.core.channel.OptionSelector;
import com.atchurey.tools.talkativebot.core.channel.PendingInteraction;
import com.atchurey.tools.talkativebot.core.channel.PendingInteractionStore;
import com.atchurey.tools.talkativebot.core.questions.Question;
import com.example.leave.models.Participant;
import com.example.leave.workflow.LeaveWorkflow;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

/** The role prefix lets one person send messages from two different chat addresses. */
@Component
public class LeaveConsole {

    private final LeaveWorkflow leaveWorkflow;
    private final PendingInteractionStore pendingInteractionStore;
    private final OptionSelector optionSelector;

    public LeaveConsole(
            LeaveWorkflow leaveWorkflow,
            PendingInteractionStore pendingInteractionStore,
            OptionSelector optionSelector) {

        this.leaveWorkflow = leaveWorkflow;
        this.pendingInteractionStore = pendingInteractionStore;
        this.optionSelector = optionSelector;
    }

    public void run(Scanner console) {
        System.out.println("TalkativeBot — Leave request and approval");
        System.out.println();
        System.out.println("Employee    " + Participant.EMPLOYEE.getFullName());
        System.out.println("Manager     " + Participant.MANAGER.getFullName());
        System.out.println();
        System.out.println("Start with: employee /leave");
        System.out.println("Prefix each reply with employee or manager, e.g. manager approve");
        System.out.println("Type exit to quit.");

        while (console.hasNextLine()) {
            String line = console.nextLine().trim();
            if ("exit".equalsIgnoreCase(line)) {
                return;
            }

            String[] roleAndMessage = line.split("\\s+", 2);
            if (roleAndMessage.length != 2) {
                System.out.println("Enter a role and a message, e.g. employee /leave");
                continue;
            }

            Participant sender;
            try {
                sender = Participant.valueOf(roleAndMessage[0].toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException unknownRole) {
                System.out.println("Choose employee or manager.");
                continue;
            }

            ConversationAddress address = LeaveWorkflow.addressFor(sender);
            IncomingMessage message = new IncomingMessage(address, roleAndMessage[1]);

            if (acceptsReply(message)) {
                leaveWorkflow.handle(message);
            }
        }
    }

    private boolean acceptsReply(IncomingMessage message) {
        Optional<PendingInteraction> pending =
                pendingInteractionStore.findByAddress(message.getAddress());

        if (pending.isEmpty()) {
            if (Participant.MANAGER.name().equals(message.getAddress().getUserId())) {
                System.out.println("No requests are waiting for review. Try employee /leave.");
                return false;
            }
            return true;
        }

        Question question = pending.get().getQuestion();
        if (question.isChoice() && optionSelector.select(question, message).isEmpty()) {
            System.out.println("Please enter one of the listed numbers or labels.");
            LeaveConsoleOutputChannel.printOptions(question);
            return false;
        }

        return true;
    }
}
