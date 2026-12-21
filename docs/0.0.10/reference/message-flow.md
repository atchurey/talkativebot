# Message lifecycle

## Inbound path

1. A channel sends an `IncomingMessage` to `TalkativeBot.handle`.
2. The router selects an address, scope and [routing mode](routing.md).
3. When resuming is allowed, the bot looks up a pending question. A match follows the resume sequence below.
4. If starting is allowed and there’s no question to resume, the first matching resolver supplies a conversation type, address, trigger and initial facts. The factory creates the conversation and the bot plays it.
5. If neither path applies, the bot sends its no-conversation response through the output channel.

## Resume sequence

When a `PendingInteraction` exists for the routed `ConversationAddress` and `ConversationScope`:

1. Load the pending interaction and match the option for a choice question.
2. Recreate the conversation via `ConversationFactory`.
3. Restore the saved facts and attach the runtime for that type.
4. Resolve the saved topic key and invoke `onInput(SelectedAnswer)`.
5. Delete the pending interaction for this address and scope.
6. Play the conversation in that scope to select the next topic.

For choice questions, `DefaultOptionSelector` matches option _value_ (integer parse) or _text_ (case-insensitive). Invalid choices throw `IllegalArgumentException`.

## Outbound path

`TalkativeBot.ask()` builds a `PendingInteraction` (address, conversation FQCN, topic key, question, facts snapshot), saves it with configured TTL, then sends `OutgoingMessage.question(...)` through `OutputChannelRegistry`.
Use `ask()` when the bot is waiting for a user answer.
Use `TalkativeBot.conclude()` for terminal notes that should close the conversation without creating a pending interaction.
The first `OutputChannel` where `supports(address)` returns true handles delivery.

## Address and persistence key

`ConversationAddress` carries `channel`, `userId`, and optional `sessionId`.
For non-legacy addresses, `persistenceKey()` prefers `sessionId` → `userId`, so one pending interaction exists per user/session address.
`channel` is not arbitrary provider metadata.
It must map to a supported TalkativeBot input/output channel for the application, because outbound delivery uses `OutputChannel.supports(address)` to select the transport.
For example, built-in output channels support values such as `console`, `spring-cloud-stream`, or `stream`.

`conversationId` is still accepted as a legacy constructor/JSON field for backward compatibility with existing integrations and persisted pending interactions.
New integrations should not use it for workflow lanes or platform thread ids.
Platform-specific conversation, session, or message ids belong in `IncomingMessage.channel` (`ChannelInfo`), and first-class workflow separation should be handled by a scoped conversation model.
Provider-specific surfaces such as Facebook Messenger, WhatsApp, or web checkout should also be described in `ChannelInfo` unless the application has registered matching TalkativeBot channels for those values.
