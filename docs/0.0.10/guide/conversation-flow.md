# Controlling conversation flow

After the customer chooses **Delivery**, we need to ask where to send the order. If they choose **Pickup**, we can finish checkout without asking for an address.

## How TalkativeBot chooses the next topic

When a topic closes and the conversation is still open, TalkativeBot looks for the next topic to play. By default, it picks the playable topic with the lowest `order`. If two have the same order, their keys break the tie alphabetically. If no topic can play, the conversation ends.

In our checkout, `checkout` plays first (order 0), followed by `delivery` (order 1). We’ll give `address` order 2. That tells TalkativeBot when to ask for an address. We still need to tell it **whether** to ask.

## Ask for an address only for delivery

Use `canPlayWithFacts` when an earlier answer determines whether a topic should play. In the [previous lesson](remembering-choices.md), `DeliveryTopic` saved the customer’s choice as `needs_delivery`. Add `AddressTopic.java` in `example.checkout` to read that fact.

```java
package example.checkout;

import com.atchurey.tools.talkativebot.core.channel.SelectedAnswer;
import com.atchurey.tools.talkativebot.core.conversation.Facts;
import com.atchurey.tools.talkativebot.core.questions.Question;
import com.atchurey.tools.talkativebot.core.topic.interfaces.Topic;
import com.atchurey.tools.talkativebot.springbootstarter.topic.AbstractTopic;

@Topic(key = "address", conversation = CheckoutConversation.class, order = 2)
public class AddressTopic extends AbstractTopic {

    @Override
    protected boolean canPlayWithFacts(Facts facts) {
        return Boolean.TRUE.equals(facts.get("needs_delivery"));
    }

    @Override
    protected void doPlay(Facts facts) {
        ask(Question.text("Where should we deliver?"));
    }

    @Override
    public void onInput(SelectedAnswer answer) {
        String address = answer.getRawInput();

        fact("address", address);
        conclude("Thanks! We'll deliver to " + address + ".");
    }
}
```

When the customer chooses **Delivery**, `needs_delivery` is `true`. The check returns `true`, so TalkativeBot can play `AddressTopic` and ask “Where should we deliver?”

For **Pickup**, the check returns `false`. TalkativeBot skips `AddressTopic` and looks for another topic it can play. The check also returns `false` if the fact is missing.

## Try each path

Restart the application for each run.

| Replies | Expected result |
| --- | --- |
| `Not yet` | The bot replies “No problem. Your cart can wait.” |
| `Yes`, `Pickup` | The conversation ends without another message because there are no more questions to ask. |
| `Yes`, `Delivery`, `14 High Street` | The bot replies “Thanks! We'll deliver to 14 High Street.” |

To send a pickup confirmation too, check for `!needsDelivery` in `DeliveryTopic.onInput`. In that case, call `conclude("We'll see you at the store.")` and return before calling `super.onInput(answer)`.

## What does `next` do?

Suppose you add a payment question with a lower `order` than the address question. You want delivery customers to give their address before they pay. Setting `next = "address"` on the **delivery** topic tells TalkativeBot to check the topic with the key `address` first. If that topic is missing or can’t play, TalkativeBot uses the usual ordering.

**In 0.0.10**, TalkativeBot may lose track of the answered topic’s `next` setting when it resumes after a reply. See [issue #25](https://github.com/atchurey/talkativebot/issues/25). For this checkout, keep `address` at order 2 and give payment order 3. Delivery customers will get both questions in sequence. Pickup customers will go straight to payment.

## When can a topic play again?

By default, once a topic closes, TalkativeBot skips it for the rest of the conversation. Set `canReplay = true` if you want to ask the same question again, for example when a customer can add several items. Use `canPlayWithFacts` to stop asking once the customer says they’re done. Otherwise the same topic may keep winning by order.

Next, [start checkout when someone sends a message](automatic-start.md).
