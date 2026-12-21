# Connecting messaging channels

In the [previous lesson](automatic-start.md), you typed `/checkout` in the terminal and saw “Would you like to check out?” You wrote the checkout question and the code that recognises the command. How did the text you typed reach that code?

When you enabled the console, the Spring Boot starter registered two channels for you. TalkativeBot’s `ConsoleInputChannel` reads each line you type and passes it to `bot.handle`. Its `ConsoleOutputChannel` prints the bot’s questions and replies in the terminal.

**If you’re following along in the console, you already have everything you need.** You can continue to [saving and resuming conversations](saving-conversations.md) without changing your project.

Now suppose you want customers to use the same checkout in your chat app. You can keep your start resolver and all your topics. Your application needs to do two things that the console channels did for you. It needs to pass incoming messages to TalkativeBot and deliver the bot’s replies to the chat.

## How your application receives a message

Suppose your chat provider, such as Facebook Messenger, calls a URL in your application whenever a customer sends a message. The method that receives that request is your **webhook handler**.

The following method is **code you write in your application**. In the Spring component that handles the webhook, inject the starter’s `TalkativeBot` bean as `bot`. Once you’ve verified the request, call this method with the sender ID, session ID and message text you read from the request.

```java
// Example webhook handler in your application for messages from a chat provider.
private CompletableFuture<Void> handleWebhookMessage(
        String senderId, String sessionId, String text) {

    ConversationAddress address = new ConversationAddress("chat", senderId, sessionId);
    IncomingMessage message = new IncomingMessage(address, text);

    return bot.handle(message);
}
```

For example, when a customer types `/checkout`, your webhook handler might call `handleWebhookMessage("customer-42", "session-7", "/checkout")`. Here, `"chat"` is the name we chose for our channel.

### What TalkativeBot does when you call `handle`

TalkativeBot uses the address to look for a question waiting for an answer in that chat. If there’s no pending question, your `CheckoutStartResolver` recognises `/checkout` and TalkativeBot starts `CheckoutConversation`. Your `CheckoutTopic` then calls `ask` with “Would you like to check out?”

When the customer replies, your webhook handler calls the same method again. This time TalkativeBot finds the saved question and passes the answer to `CheckoutTopic.onInput`. Your webhook handler doesn’t need to know which topic asked the question.

### Which ID should you use?

Use the same address for the command and every reply. The third argument to `ConversationAddress` is the session ID. When you supply one, TalkativeBot looks up the question by channel and session ID, so choose a session ID that’s unique to that chat within the channel. If each sender has just one chat, pass `null` for the session ID. TalkativeBot will use the channel and sender ID instead.

### Do you need to implement `InputChannel`?

An existing webhook can call `bot.handle` directly, as we did above. Implement `InputChannel` if you want the Spring Boot starter to start and stop a listener for you, as it does for the console.

## How your application sends the reply

Calling `bot.handle` returns a `CompletableFuture<Void>`. So where do you get the question to send to the customer?

When a topic calls `ask`, TalkativeBot creates an `OutgoingMessage` and calls `send` on the first registered output channel that supports the address. For the console, that method prints the question. For your chat app, **you implement `OutputChannel`** and use your provider’s API to send it.

**You write `ChatOutputChannel` in your application.** TalkativeBot provides the `OutputChannel` interface. The example assumes you already have a Spring bean called `ChatClient` that calls your chat provider’s API. Adapt `sendText` and `sendButtons` to match the methods your client provides.

```java
package example.checkout;

import com.atchurey.tools.talkativebot.core.channel.ConversationAddress;
import com.atchurey.tools.talkativebot.core.channel.OutgoingMessage;
import com.atchurey.tools.talkativebot.core.channel.OutputChannel;
import com.atchurey.tools.talkativebot.core.questions.Option;
import com.atchurey.tools.talkativebot.core.questions.Question;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.springframework.stereotype.Component;

// Your application uses this channel to send TalkativeBot replies to your chat provider.
@Component
public class ChatOutputChannel implements OutputChannel {

    private final ChatClient chatClient;

    public ChatOutputChannel(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String name() {
        return "chat";
    }

    @Override
    public boolean supports(ConversationAddress address) {
        return name().equals(address.getChannel());
    }

    @Override
    public CompletableFuture<Void> send(OutgoingMessage message) {
        ConversationAddress address = message.getAddress();

        if (!message.isQuestion()) {
            return chatClient.sendText(address, message.getText());
        }

        Question question = message.getQuestion();
        if (!question.isChoice()) {
            return chatClient.sendText(address, question.getText());
        }

        // Each button maps the value sent back to the webhook to the label the customer sees.
        Map<String, String> buttons = new LinkedHashMap<>();
        for (Option option : question.getOptions()) {
            String replyValue = String.valueOf(option.getValue());
            buttons.put(replyValue, option.getText());
        }

        return chatClient.sendButtons(address, question.getText(), buttons);
    }
}
```

`@Component` registers `ChatOutputChannel` as a Spring bean. Here’s what each method does in this example.

| Method | What your implementation does |
| --- | --- |
| `name()` | Returns `"chat"`, the name you chose when creating the address. |
| `supports(address)` | Returns `true` when `"chat".equals(address.getChannel())`. |
| `send(message)` | Uses `message.getAddress()` to find the recipient, sends the message through your provider and returns a `CompletableFuture<Void>` that reports whether the send succeeded. |

For the checkout question, `sendButtons` receives two entries. The customer sees **Yes** and **Not yet**, and your webhook receives `"1"` or `"2"` when they tap a button. For a free-text question such as “Where should we deliver?” or a closing message from `conclude`, the channel calls `sendText` without buttons.

## Follow one button tap through checkout

Once you’ve connected your provider, send `/checkout` in the chat. You should see “Would you like to check out?” with **Yes** and **Not yet** buttons.

1. Tap **Yes**. Your chat provider sends the button selection to your webhook.
2. Your handler reads the button value and calls `handleWebhookMessage("customer-42", "session-7", "1")` for our example chat.
3. TalkativeBot matches `"1"` to **Yes** and calls `CheckoutTopic.onInput`. That closes the topic, so TalkativeBot plays `DeliveryTopic`.
4. TalkativeBot calls your output channel’s `send` method with the delivery question. You should now see **Pickup** and **Delivery** in the same chat.

If the second question never arrives, check [channel selection](../reference/troubleshooting.md). See [incoming and outgoing messages](../reference/messages.md) for provider metadata or the [distributed joke bot](../examples/distributed-joke-bot.md) for a working integration using Spring Cloud Stream.

Next, [save a question across restarts](saving-conversations.md).
