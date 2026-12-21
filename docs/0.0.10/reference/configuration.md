# Spring Boot configuration

All properties use the prefix `atchurey.tools.talkativebot`.

| Property                                   | Type     | Default                                                       | Description                                                     |
| ------------------------------------------ | -------- | ------------------------------------------------------------- | --------------------------------------------------------------- |
| `topic-base-package`                       | String   | `null` (scanner falls back to `com.atchurey.tools.talkative`) | Classpath package root for `@Topic` scanning                    |
| `channels.enabled`                         | boolean  | `true`                                                        | Enables `InputChannelLifecycle` for `InputChannel` beans        |
| `channels.console-enabled`                 | boolean  | `false`                                                       | Registers `ConsoleInputChannel` and `ConsoleOutputChannel`      |
| `channels.console-address.channel`         | String   | `"console"`                                                   | Console channel identifier                                      |
| `channels.console-address.user-id`         | String   | `"console-user"`                                              | Default console user id                                         |
| `channels.console-address.session-id`      | String   | `"console-session"`                                           | Default console session id                                      |
| `channels.console-address.conversation-id` | String   | `null`                                                        | Legacy optional field; prefer `session-id` for new integrations |
| `pending-interaction.store`                | enum     | `memory`                                                      | `memory`, `redis`, or `database`                                |
| `pending-interaction.ttl`                  | Duration | `30m`                                                         | TTL for pending interactions (all store types)                  |

## Example configuration

```properties
atchurey.tools.talkativebot.pending-interaction.store=memory
atchurey.tools.talkativebot.pending-interaction.ttl=30m
atchurey.tools.talkativebot.topic-base-package=com.example.myapp.topics
atchurey.tools.talkativebot.channels.enabled=true
atchurey.tools.talkativebot.channels.console-enabled=true
```

## Auto-configuration

Registered in `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`:

```text
TalkativeBotConversationRuntimeAutoConfiguration  (before main)
TalkativeBotRedisAutoConfiguration                (before main, conditional)
TalkativeBotJpaAutoConfiguration                  (before main, conditional)
TalkativeBotAutoConfiguration
TalkativeBotConsoleAutoConfiguration
```

`TalkativeBotAutoConfiguration` provides (when not overridden):

- `TalkativeBot` bean
- `SpringTopicScanner`, `SpringTopicFactory`
- `ReflectionConversationFactory`
- `DefaultConversationMessageRouter`
- `OutputChannelRegistry`, `ConversationStartRegistry`
- `InputChannelLifecycle` when channels enabled
- Store bean selected by `pending-interaction.store`

`TalkativeBotConsoleAutoConfiguration` registers console channels when `channels.console-enabled=true`.

## Required application conventions

- Set `atchurey.tools.talkativebot.topic-base-package` to the package containing `@Topic` classes
- Conversation classes: public constructor `(TalkativeBot, ConversationAddress)`
- Topic classes: Spring `@Component` or constructor `(Conversation<?>)` / no-arg
- For stream integration: declare `SpringCloudStreamOutputChannel` and `Consumer<IncomingMessage>` beans

## Core-only usage

Without the starter, you must supply implementations of `TopicScanner` and `TopicFactory` (core provides `ReflectionTopicFactory` only).
`ConsoleInputChannel` and `ConsoleOutputChannel` are available in core; `InMemoryPendingInteractionStore` is the default store.
