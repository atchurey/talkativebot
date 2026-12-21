package com.example.leave.conversations;

import com.atchurey.tools.talkativebot.core.bot.TalkativeBot;
import com.atchurey.tools.talkativebot.core.channel.ConversationAddress;
import com.atchurey.tools.talkativebot.core.conversation.AbstractConversation;

/** Started by the application with the ID of the request the manager should review. */
public class LeaveApprovalConversation extends AbstractConversation<Void> {

    public LeaveApprovalConversation(TalkativeBot talkativeBot, ConversationAddress address) {
        super(talkativeBot, address);
    }
}
