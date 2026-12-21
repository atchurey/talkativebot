# Your first conversation

Start with the [Spring Boot setup](installation.md). Throughout this guide, we’ll use TalkativeBot to model a checkout flow, one question at a time.

In this first conversation, we’ll ask a customer whether they want to check out and respond to their choice. No order will be placed.

Create the following three files in `src/main/java/example/checkout/`.

## 1. Give the conversation a name

A conversation groups related questions. A checkout might eventually ask for an address and a payment method. For now it has one question.

**CheckoutConversation.java**

```java
package example.checkout;

import com.atchurey.tools.talkativebot.core.bot.TalkativeBot;
import com.atchurey.tools.talkativebot.core.channel.ConversationAddress;
import com.atchurey.tools.talkativebot.core.conversation.AbstractConversation;

public class CheckoutConversation extends AbstractConversation<Void> {

    public CheckoutConversation(TalkativeBot bot, ConversationAddress address) {
        super(bot, address);
    }
}
```

Keep the constructor public. When an answer arrives, TalkativeBot uses this constructor to recreate the conversation at the same address.

## 2. Ask the question

A **topic** is the part of a conversation responsible for one task. Here, `CheckoutTopic` finds out whether the customer wants to check out. When TalkativeBot **plays** this topic, it calls `doPlay` to ask the question. When the customer replies, TalkativeBot calls the topic’s `onInput` method with their answer.

**CheckoutTopic.java**

```java
package example.checkout;

import com.atchurey.tools.talkativebot.core.channel.SelectedAnswer;
import com.atchurey.tools.talkativebot.core.conversation.Facts;
import com.atchurey.tools.talkativebot.core.questions.Option;
import com.atchurey.tools.talkativebot.core.questions.Question;
import com.atchurey.tools.talkativebot.core.topic.interfaces.Topic;
import com.atchurey.tools.talkativebot.springbootstarter.topic.AbstractTopic;

@Topic(key = "checkout", conversation = CheckoutConversation.class)
public class CheckoutTopic extends AbstractTopic {

    @Override
    protected void doPlay(Facts facts) {
        Option[] options = {
            new Option(1, "Yes"),
            new Option(2, "Not yet")
        };

        ask(Question.choice("Would you like to check out?", options));
    }

    @Override
    public void onInput(SelectedAnswer answer) {
        if (answer.getValue() == 1) {
            conclude("Great! Let's review your cart.");
        } else {
            conclude("No problem. Your cart can wait.");
        }
    }
}
```

`ask` saves the question and sends it to the customer. Your application can continue running while the customer decides. If they choose **Yes**, `answer.getValue()` returns `1`. If they choose **Not yet**, it returns `2`. Both branches call `conclude`, which sends the closing message and ends checkout.

## 3. Start the conversation

**CheckoutApplication.java**

```java
package example.checkout;

import com.atchurey.tools.talkativebot.core.bot.TalkativeBot;
import com.atchurey.tools.talkativebot.core.channel.ConversationAddress;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CheckoutApplication {

    public static void main(String[] args) {
        SpringApplication.run(CheckoutApplication.class, args);
    }

    @Bean
    ApplicationRunner startCheckout(TalkativeBot bot) {
        return args -> {
            ConversationAddress address = bot.getBotConfigProperties()
                    .getChannels()
                    .getConsoleAddress();

            CheckoutConversation checkout = new CheckoutConversation(bot, address);
            bot.play(checkout);
        };
    }
}
```

Spring runs `startCheckout` when the application starts. Calling `bot.play(checkout)` plays the first topic. We use the console’s address so TalkativeBot can find the saved question when you type your answer in that console.

## 4. Try both answers

From the directory containing `pom.xml`, run the following command.

```bash
mvn spring-boot:run
```

Wait for the prompt, then enter `1` or `Yes` and press Enter.

```text
Would you like to check out?
1. Yes
2. Not yet
1
Great! Let's review your cart.
```

The conversation has ended, but the console is still listening. Press Ctrl+C and run the command again to try `2`. If the prompt never appears, check [troubleshooting](reference/troubleshooting.md).

Next, [ask a follow-up question](guide/asking-questions.md) so customers who say yes can choose delivery or pickup.
