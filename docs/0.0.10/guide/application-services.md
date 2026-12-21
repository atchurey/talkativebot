# Using application services

In our checkout example, **TalkativeBot recreates the conversation and its topics whenever a customer replies to a pending question.** The `AddressTopic` instance that asks “Where should we deliver?” and the one that handles the customer’s answer are two different Java objects.

That’s why you can’t rely on a field you set in `doPlay` still having the same value in `onInput`. It also raises a question for Spring developers. If TalkativeBot creates these objects, how do you use a Spring bean inside a conversation or topic?

## What survives the hop from question to reply?

When a topic asks a question, TalkativeBot saves a copy of the conversation’s [facts](remembering-choices.md) with the pending question. When the customer replies, TalkativeBot restores those facts on the new conversation and attaches the **conversation runtime** before calling the topic’s `onInput` method.

| Where | What belongs here? | How long is it available? |
| --- | --- | --- |
| `Facts` | Lightweight, serializable key-value pairs collected during one conversation, such as `needs_delivery = true`. | TalkativeBot saves and restores them across replies for that conversation. |
| `ConversationRuntime` | Shared dependencies such as Spring services, repositories and HTTP clients. | Each application instance creates a runtime on first use and reuses it across conversations of the same type. |

For example, every checkout can use the same service to check a delivery address. Each customer’s address belongs in their own facts. Putting it in the runtime would make it available to other checkouts on the same server.

## Why can’t we inject a service directly into `AddressTopic`?

In this guide, we declared `AddressTopic` with `@Topic`. That tells TalkativeBot which conversation the topic belongs to. It doesn’t register the topic as a Spring bean.

Spring can inject dependencies into a topic you explicitly register as a bean. In our checkout, TalkativeBot creates both `CheckoutConversation` and its topics directly. Adding a service parameter to the `AddressTopic` constructor alone won’t give Spring a chance to inject it.

We’ll use a Spring bean called a **runtime initializer** to make a service available to all the topics in `CheckoutConversation`.

## Register a service with the checkout runtime

Suppose your application has a `DeliveryAreaService` bean with a method called `canDeliverTo(String address)`. We’ll use it to check the address the customer enters before we confirm delivery.

Add `CheckoutRuntimeInitializer.java` to the checkout package. This example assumes your service is in the same package.

```java
package example.checkout;

import com.atchurey.tools.talkativebot.core.conversation.Conversation;
import com.atchurey.tools.talkativebot.core.conversation.ConversationRuntime;
import com.atchurey.tools.talkativebot.core.conversation.ConversationRuntimeInitializer;
import com.atchurey.tools.talkativebot.core.conversation.DefaultConversationRuntime;
import org.springframework.stereotype.Component;

@Component
public class CheckoutRuntimeInitializer implements ConversationRuntimeInitializer {

    private final DeliveryAreaService deliveryAreaService;

    public CheckoutRuntimeInitializer(DeliveryAreaService deliveryAreaService) {
        this.deliveryAreaService = deliveryAreaService;
    }

    @Override
    public boolean supports(Class<? extends Conversation<?>> type) {
        return CheckoutConversation.class.equals(type);
    }

    @Override
    public ConversationRuntime initialize(Class<? extends Conversation<?>> type) {
        return DefaultConversationRuntime.builder()
                .put("deliveryArea", deliveryAreaService)
                .build();
    }
}
```

Spring creates `CheckoutRuntimeInitializer` and injects your `DeliveryAreaService` into its constructor. TalkativeBot uses `supports` to select this initializer for `CheckoutConversation`. The first time it calls `initialize`, the initializer registers the service under the key `"deliveryArea"`.

## Use the service when the customer replies

Remember the `CheckoutConversation` class you created in [Your first conversation](../first-conversation.md)? It’s part of your application. Because it extends TalkativeBot’s `AbstractConversation<Void>`, it inherits the `getRuntime()` method from the library.

In [AddressTopic](conversation-flow.md), replace just the `onInput` method. The customer’s reply comes from `answer`. The service comes from the runtime attached to the current conversation.

```java
@Override
public void onInput(SelectedAnswer answer) {
    String address = answer.getRawInput();

    CheckoutConversation checkout = (CheckoutConversation) conversation;
    DeliveryAreaService deliveryAreaService = checkout.getRuntime()
            .get("deliveryArea", DeliveryAreaService.class);

    if (!deliveryAreaService.canDeliverTo(address)) {
        conclude("Sorry, we don’t deliver to that address yet.");
        return;
    }

    fact("address", address);
    conclude("Thanks! We'll deliver to " + address + ".");
}
```

The `conversation` field inherited from `AbstractTopic` has the type `Conversation<?>`. That interface doesn’t declare `getRuntime()`, so we cast the current conversation to `CheckoutConversation` before calling it. We then look up the service using the same `"deliveryArea"` key we registered earlier.

If the service accepts the address, we save it as a fact and send the confirmation. Otherwise, we tell the customer we can’t deliver there. Both replies end this example conversation.

## What if the reply reaches another server?

Suppose one server asks for the address and another receives the reply. With a [shared Redis or database store](saving-conversations.md), the second server can restore the customer’s facts, including `needs_delivery`. It uses its own checkout runtime to look up its local `DeliveryAreaService` bean. There’s no need to serialize the service or send it between servers.

See the [architecture reference](../reference/architecture.md) for the runtime lifecycle or the [distributed joke bot](../examples/distributed-joke-bot.md) for an example that uses an API client.
