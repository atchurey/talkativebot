package com.example.leave.conversations;

import com.atchurey.tools.talkativebot.core.bot.TalkativeBot;
import com.atchurey.tools.talkativebot.core.channel.ConversationAddress;
import com.atchurey.tools.talkativebot.core.conversation.AbstractConversation;

/** Collects one employee's answers and ends when they submit or cancel the request. */
public class LeaveRequestConversation extends AbstractConversation<Void> {

    public LeaveRequestConversation(TalkativeBot talkativeBot, ConversationAddress address) {
        super(talkativeBot, address);
    }
}
