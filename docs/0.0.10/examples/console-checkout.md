# Console checkout

Follow a shopper from the first greeting to a payment choice. You can try the whole flow with a terminal, Java 17 and the Maven wrapper. The example uses an in-memory store and logs the checkout details. It doesn’t charge a card or create a real order.

## Run the application

From the root of the repository containing these guides, run the following commands. Use JDK 17 or 21 for the example builds. On JDK 23, enable annotation processing with `-Dmaven.compiler.proc=full` for Lombok.

```bash
./mvnw -pl talkativebot-spring-boot-starter -am install -DskipTests
./mvnw -pl example-console spring-boot:run
```

The first command makes the matching parent, core and starter available locally. The second runs just the console application.

### Running against the published 0.0.10 library

The [v0.0.10 tag](https://github.com/atchurey/talkativebot/tree/v0.0.10) still points the example at an old snapshot. In a checkout of that tag, change the parent version in `example-console/pom.xml` from `0.0.7-SNAPSHOT` to `0.0.10`. Then run just the example, using the published dependencies from Maven Central.

```bash
./mvnw -f example-console/pom.xml spring-boot:run
```

## Try a delivery

Wait for the greeting. Type each reply after the corresponding question.

| Step | Reply | What happens |
| --- | --- | --- |
| Greeting | `0` | Start checkout. |
| Cart review | `0` | Agree to proceed. |
| Delivery method | `1` | Select home delivery. |
| Shipping address | `14 High Street` | Save free text. |
| Payment method | `1` | Choose mobile money. |

Look for `Checkout details` in the log. Press Ctrl+C to stop the application. Start again and choose `1` at the greeting to leave checkout.

The example uses zero-based options. The numbers in the [first conversation](../first-conversation.md) are different because you choose the values when you create each option.

## Read the code

Start with [ExampleConsoleApplication](https://github.com/atchurey/talkativebot/blob/v0.0.10/example-console/src/main/java/com/example/console/ExampleConsoleApplication.java). Its runner starts checkout at the console address.

Open the [topics](https://github.com/atchurey/talkativebot/tree/v0.0.10/example-console/src/main/java/com/example/console/topics) and compare `DeliveryMethodTopic` with `ShippingAddressTopic`. One offers choices. The other reads the customer’s own words.

Finally, look at [CheckoutConversation](https://github.com/atchurey/talkativebot/blob/v0.0.10/example-console/src/main/java/com/example/console/conversations/CheckoutConversation.java) to see how it collects the facts. In this release the payment topic names a `complete_sale` successor that the demo doesn’t define. TalkativeBot falls back to the remaining playable topics. There is no separate sale-processing step.
