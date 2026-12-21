# API reference

The package names below are relative to `com.atchurey.tools.talkativebot`. See the [extension points](extension-points.md) for a package inventory and the [first conversation](../first-conversation.md) for complete imports.

## TalkativeBot

`core.bot.TalkativeBot` is the starting point for application code. Spring Boot registers it as a bean.

| Method | Return type | Use |
| --- | --- | --- |
| `play(Conversation<T>)` | `CompletableFuture<T>` | Attach the runtime and start the next playable topic. |
| `handle(IncomingMessage)` | `CompletableFuture<Void>` | Route a message to a saved question or start resolver. |
| `ask(Conversation<?>, ConversationTopic, Question)` | `CompletableFuture<Void>` | Save a pending question before sending it. |
| `conclude(Conversation<?>, String)` | `CompletableFuture<Void>` | Send a final message and abandon the conversation. |
| `getBotConfigProperties()` | `TalkativeBotProperties` | Read the bot settings, including the console address. |

`ask` and `conclude` also accept an `OutgoingMessage` as the last argument. An outgoing message passed to `ask` must contain a question. The send future describes the send operation. A later reply arrives in a separate call to `handle`.

## Conversations and topics

Extend `core.conversation.AbstractConversation<T>`. The type parameter describes the result of playing the conversation. Use `Void` when you don’t need a result.

| Callback | Called when |
| --- | --- |
| `onTopicPlayed(ConversationTopic)` | A topic has played. |
| `onConversationClosed()` | No further topic is playable during normal progression. |
| `onAlreadyClosed()` | Code tries to play a closed conversation. |

`springbootstarter.topic.AbstractTopic` supplies these helpers.

| Method | Effect |
| --- | --- |
| `doPlay(Facts)` | Implement this to run a step. |
| `canPlayWithFacts(Facts)` | Return false to skip a step for the current facts. |
| `ask(Question)` | Wait for input on this topic. |
| `onInput(SelectedAnswer)` | Handle a reply. The base implementation closes this topic. |
| `fact(name, value)` and `fact(name)` | Write and read conversation facts. |
| `conclude(String)` | Send a final reply and end the conversation. |
| `abandonConversation()` | End without sending a reply. |

See [core concepts](concepts.md) for `@Topic` attributes and ordering.

## Questions and answers

Create an open prompt with `Question.text(text)` or offer choices with `Question.choice(text, options)`. The choice factory rejects null or empty options.

`SelectedAnswer.getRawInput()` returns the submitted text. `getText()` returns the selected label or the submitted text for free input. `getOption()` returns an `Optional<Option>`. Check `hasOption()` before using `getValue()` because it throws `IllegalStateException` for a text answer. `getMessage()` gives you the incoming event.

## Full method signatures

Maven Central publishes the [core Javadoc JAR](https://repo.maven.apache.org/maven2/com/atchurey/tools/talkativebot-core/0.0.10/talkativebot-core-0.0.10-javadoc.jar) and [starter Javadoc JAR](https://repo.maven.apache.org/maven2/com/atchurey/tools/talkativebot-spring-boot-starter/0.0.10/talkativebot-spring-boot-starter-0.0.10-javadoc.jar). Attach them in your IDE or extract each into a separate directory and open its `index.html`.
