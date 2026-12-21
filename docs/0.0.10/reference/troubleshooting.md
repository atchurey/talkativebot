# Troubleshooting

Start with the last thing you saw. If the bot asked the right question but couldn’t handle the reply, check the address and saved question before changing your topic code.

## The console starts but I never see a question

Check `topic-base-package` against the Java package containing your topics. Check that `@Topic(conversation = ...)` points to the class you actually started. For console input, enable `channels.console-enabled` and leave `channels.enabled` on.

If you replaced the startup runner with the [command resolver](../guide/automatic-start.md), type `/checkout`. The resolver waits for an incoming message.

## The bot says it doesn’t know how to start a conversation

Compare the incoming address and scope with the ones used when asking. A different session ID, an expired question or a restart with in-memory storage can leave nothing to resume. In the console, wait for the first prompt before typing an answer.

For a new command, confirm a resolver recognises the text and supports the [selected scope](routing.md).

## I get an invalid option error

Send a listed option value or label. A button can display “Delivery” while sending a provider-specific identifier that the default selector can’t match. Translate that identifier in your adapter or supply an `OptionSelector`. The original question remains pending after a failed match.

## A step repeats or is skipped

Check `canPlayWithFacts`, the saved facts and whether `onInput` closes the topic. A topic that stays open may play again. A replayable topic needs a condition that stops it when its work is done. A `next` key only takes precedence if its target is playable.

## A question is saved but the customer sees nothing

The bot saves before sending. Verify an `OutputChannel` supports the address, then inspect the send future and the provider response. With more than one matching channel, registration order matters.

## Redis or database startup fails

Check the [store requirements](persistence.md). Verify the selected store has its dependencies and beans, and that your application can reach it. For JPA, check the table against the entity for your library version.

## Replies fail after a deployment

Pending interactions contain the conversation’s fully qualified class name and the topic key. Preserve both across deployments until old interactions expire. The default factory also needs the public constructor taking `TalkativeBot` and `ConversationAddress`.

If a runtime resource can’t be found, confirm the initializer supports this conversation type and registers the exact key your topic uses. Every process that handles replies needs that initializer.
