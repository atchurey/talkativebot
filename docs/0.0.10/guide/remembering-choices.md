# Remembering user choices

Only customers who choose delivery need to provide an address. How will the next topic know what they chose?

TalkativeBot gives each conversation a set of **facts**. A fact is a named value you can save in one topic and read in another.

## Save the choice

Replace `onInput` in `DeliveryTopic.java`. Instead of ending checkout with “You chose Delivery”, we’ll save the choice and let TalkativeBot look for the next topic to play.

```java
@Override
public void onInput(SelectedAnswer answer) {
    boolean needsDelivery = answer.getValue() == 2;

    fact("needs_delivery", needsDelivery);
    super.onInput(answer);
}
```

## Read it in another topic

The next topic can read `needs_delivery` without knowing which option number means delivery. In a method that receives `Facts facts`, retrieve the choice by the same name you used to save it.

```java
Boolean needsDelivery = facts.get("needs_delivery");
```

For **Delivery**, the value is `true`. For **Pickup**, it’s `false`. If no one has saved the choice yet, `facts.get` returns `null`. Checking `Boolean.TRUE.equals(needsDelivery)` lets us ask for an address only when the customer has chosen delivery.

## What should you save?

When TalkativeBot asks a question, it saves a copy of the conversation’s facts with the question. When the customer replies, TalkativeBot creates a new conversation object and restores those facts. A value you kept only in a field on the old topic won’t be there.

Use facts for values you’ll need during checkout, such as an order ID or a delivery date. Use the [conversation runtime](application-services.md) to access the service that looks up the order. If you need the delivery date after checkout ends, save it with the order in your application.

If you run checkout now, both **Pickup** and **Delivery** end without a confirmation. We removed `conclude` and haven’t added another topic yet. Next, [ask for an address only when the customer chooses delivery](conversation-flow.md).
