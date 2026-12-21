# Managing multiple conversations

So far, our chat application supports one conversation at a time. A customer starts checkout by sending `/checkout` and answers a series of questions about their order.

Now suppose we want to introduce another feature that allows customers to check the status of an existing order by sending `/status`.

What happens if a customer sends `/status` while the bot is waiting for their delivery address? By default, TalkativeBot treats the message as an answer to the pending question. In this case, we could end up saving `/status` as the customer's delivery address.

We want the customer to be able to check the status of an existing order without interrupting their ongoing checkout.

This is where **conversation scopes** come in.

## Route the command

TalkativeBot calls the message router before it looks for a pending question. That gives us a chance to recognise `/status` before the address topic sees it. Add this bean to `CheckoutApplication`. The routing types are in `com.atchurey.tools.talkativebot.core.channel`.

```java
@Bean
ConversationMessageRouter messageRouter() {
    ConversationScope status = ConversationScope.of("order-status");

    return (message, context) -> {
        ConversationAddress address = message.getAddress();

        if ("/status".equalsIgnoreCase(message.getText().trim())) {
            return ConversationRoute.resumeOrStart(address, status);
        }

        return ConversationRoute.resumeOrStart(address);
    };
}
```

## What happens when the customer types `/status`?

The router sends `/status` to the `order-status` scope. TalkativeBot checks that scope for a pending question. If it finds one, it treats the message as a reply. Otherwise it asks a start resolver which conversation to start. In either case, the address question stays open in the default scope.

To answer the command, you’ll need your own order status conversation and a `ScopedConversationStartResolver` bean. Have `supportsScope` return `true` for `ConversationScope.of("order-status")`. When `resolve` recognises `/status`, return a start request for the order status conversation.

For a one-message update, have the status topic look up the order and call `conclude` with the result. When the customer types `14 High Street`, the router sends that reply to the default scope. TalkativeBot finds the waiting address question and passes the reply to `AddressTopic`.

## What if the status topic asks for an order number?

Suppose the customer has several orders. Before you can give them an update, you need to know which order they’re asking about. Consider this exchange.

> **Bot:** Where should we deliver?
>
> **Customer:** /status
>
> **Bot:** What is your order number?
>
> **Customer:** W123456

When `W123456` arrives, **two conversations are waiting for an answer** at the same chat address.

| Conversation | Scope | Pending question |
| --- | --- | --- |
| Checkout | `ConversationScope.DEFAULT` | Where should we deliver? |
| Order status | `order-status` | What is your order number? |

Which question does `W123456` answer? The router we wrote earlier sends only `/status` to the order status conversation. It would send `W123456` to checkout, where `AddressTopic` would save it as the delivery address.

### Give the order status question priority

The customer paused checkout to ask about an order, and the bot just asked for the order number. It’s reasonable to treat their next message as the answer to that question. We’ll give the status conversation priority for as long as it’s waiting for a reply.

Replace the `messageRouter` bean in `CheckoutApplication` with this version.

```java
@Bean
ConversationMessageRouter messageRouter() {
    ConversationScope status = ConversationScope.of("order-status");

    return (message, context) -> {
        ConversationAddress address = message.getAddress();

        if ("/status".equalsIgnoreCase(message.getText().trim())) {
            return ConversationRoute.resumeOrStart(address, status);
        }

        if (context.findPendingInteraction(address, status).isPresent()) {
            return ConversationRoute.resumeOrStart(address, status);
        }

        return ConversationRoute.resumeOrStart(address);
    };
}
```

### How does the router know which question is still open?

TalkativeBot supplies the `context` parameter each time it calls your router. It’s a `ConversationRoutingContext`. Calling `context.findPendingInteraction(address, status)` looks for a saved question at this chat address in the `order-status` scope. It returns an `Optional<PendingInteraction>` without answering or removing the question.

Here’s how the updated router handles the next two messages.

1. **The customer sends `W123456`.** The order number question is still open, so `isPresent()` returns `true`. The router sends the reply to the status conversation. The status topic looks up the order and calls `conclude` with the result. The checkout question stays open.
2. **The customer sends `14 High Street`.** The status conversation has ended, so `isPresent()` returns `false`. The router falls back to the default scope. TalkativeBot finds the delivery question and passes the address to `AddressTopic`.

This priority is a rule we chose for our application. If the customer types an address while the order number question is still open, the status topic will receive it too.

See [routing and scopes](../reference/routing.md) for all four routing modes.

Next, [use your application’s services](application-services.md).
