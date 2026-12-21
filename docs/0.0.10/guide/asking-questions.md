# Asking questions

In [your first conversation](../first-conversation.md), saying yes ended the conversation. Let’s keep it going long enough to ask how the customer wants to receive the order.

## Continue checkout when the customer says yes

Right now, both answers call `conclude`, which ends the conversation. We want **Not yet** to end it and **Yes** to lead to another question. Replace `onInput` in `CheckoutTopic.java` with this method.

```java
@Override
public void onInput(SelectedAnswer answer) {
    if (answer.getValue() == 1) {
        super.onInput(answer);
    } else {
        conclude("No problem. Your cart can wait.");
    }
}
```

When the customer answers **Yes**, `super.onInput(answer)` closes `CheckoutTopic`. TalkativeBot then looks for the next topic to play. Let’s add one so the customer gets a follow-up question.

## Offer two choices

Add `DeliveryTopic.java` beside `CheckoutTopic.java`. Both belong to `CheckoutConversation`. TalkativeBot plays `CheckoutTopic` first because its default `order` is 0. We’ll give `DeliveryTopic` an `order` of 1.

```java
package example.checkout;

import com.atchurey.tools.talkativebot.core.channel.SelectedAnswer;
import com.atchurey.tools.talkativebot.core.conversation.Facts;
import com.atchurey.tools.talkativebot.core.questions.Option;
import com.atchurey.tools.talkativebot.core.questions.Question;
import com.atchurey.tools.talkativebot.core.topic.interfaces.Topic;
import com.atchurey.tools.talkativebot.springbootstarter.topic.AbstractTopic;

@Topic(key = "delivery", conversation = CheckoutConversation.class, order = 1)
public class DeliveryTopic extends AbstractTopic {

    @Override
    protected void doPlay(Facts facts) {
        Option[] options = {
            new Option(1, "Pickup"),
            new Option(2, "Delivery")
        };

        ask(Question.choice("How would you like to receive your order?", options));
    }

    @Override
    public void onInput(SelectedAnswer answer) {
        conclude("You chose " + answer.getText() + ".");
    }
}
```

Restart the application and enter `Yes`. When the bot asks how you’d like to receive your order, type `2`. You should see `You chose Delivery.` The conversation ends here because `DeliveryTopic.onInput` calls `conclude`.

## When the customer needs to type an answer

For an address, use `ask(Question.text("Where should we deliver?"))`. The customer can then type their address in their own words. We’ll add that question once we know how to remember who chose delivery.

Wait for the customer to answer before asking another question. TalkativeBot saves one unanswered question for this checkout. Asking two questions in a row can replace the first before the customer answers it.

Next, [handle an answer](handling-answers.md).
