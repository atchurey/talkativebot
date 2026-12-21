# Starting conversations automatically

So far you’ve restarted the application every time you wanted to try checkout again. Let’s leave the console running and let the customer start a new checkout by typing `/checkout`.

## Recognise the checkout command

When a message arrives, TalkativeBot uses the message’s **address** (`ConversationAddress`) to check whether a question is waiting for an answer in that chat. If there’s no question waiting, TalkativeBot asks a **start resolver** whether the message should start a conversation.

We’ll use a start resolver to recognise `/checkout` and tell TalkativeBot to start `CheckoutConversation`.

Remove the `startCheckout` bean from `CheckoutApplication`. Leave the main method and console configuration in place. Add this class in the same package.

```java
package example.checkout;

import com.atchurey.tools.talkativebot.core.channel.ConversationStartRequest;
import com.atchurey.tools.talkativebot.core.channel.ConversationStartResolver;
import com.atchurey.tools.talkativebot.core.channel.IncomingMessage;
import java.util.Collections;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class CheckoutStartResolver implements ConversationStartResolver {

    @Override
    public Optional<ConversationStartRequest> resolve(IncomingMessage message) {
        if (!"/checkout".equalsIgnoreCase(message.getText().trim())) {
            return Optional.empty();
        }

        ConversationStartRequest request = new ConversationStartRequest(
                message.getAddress(),
                CheckoutConversation.class.getName(),
                "/checkout",
                Collections.emptyMap()
        );

        return Optional.of(request);
    }
}
```

## Try the command

Restart the application. This time the console waits for you. Type `/checkout` and press Enter. You should see “Would you like to check out?” Answer `Not yet`, then type `/checkout` again. The same question appears because the first checkout ended and you’ve started a new one.

If the message doesn’t match `/checkout`, the resolver returns `Optional.empty()` so another resolver can try. When it matches, the request tells TalkativeBot where to reply (`ConversationAddress`), which conversation to start and which command started it. The last argument supplies the initial facts. We use an empty map here. If your application needs to supply initial facts for the conversation, you can pass them in that map.

## What if checkout is already in progress?

Try typing `/checkout` while the bot is asking how you’d like to receive your order. By default, TalkativeBot checks for a pending question before it calls a start resolver. It treats the command as your answer, so you’ll get an invalid choice error. You can still answer `Pickup` or `Delivery`.

Later, we’ll use [scopes](multiple-conversations.md) to handle a command such as `/status` without answering the checkout question.

Next, [connect a messaging channel](messaging-channels.md).
