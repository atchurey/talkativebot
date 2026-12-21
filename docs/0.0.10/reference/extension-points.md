# Extension Points and Package Inventory

All packages below are relative to `com.atchurey.tools.talkativebot`.

## Package inventory

### talkativebot-core (main packages)

| Package                 | Key types                                                                                                                                                                                                                                                                                            |
| ----------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `core.bot`              | `TalkativeBot`                                                                                                                                                                                                                                                                                       |
| `core.configs`          | `TalkativeBotProperties`                                                                                                                                                                                                                                                                             |
| `core.conversation`     | `Conversation`, `AbstractConversation`, `ConversationFactory`, `ReflectionConversationFactory`, `Facts`, `ConversationRuntime`, `ConversationRuntimeRegistry`, `RuntimeAwareConversation`                                                                                                            |
| `core.topic`            | `ConversationTopic`, `TopicScanner`, `TopicFactory`, `ReflectionTopicFactory`, `TopicDescriptor`                                                                                                                                                                                                     |
| `core.topic.interfaces` | `@Topic`                                                                                                                                                                                                                                                                                             |
| `core.channel`          | `InputChannel`, `OutputChannel`, `IncomingMessage`, `OutgoingMessage`, `ConversationAddress`, `ConversationScope`, `ChannelInfo`, `ExternalIdentity`, `ReferralContext`, `PendingInteraction`, `PendingInteractionStore`, `ConversationStartResolver`, `ScopedConversationStartResolver`, registries |
| `core.channel.console`  | `ConsoleInputChannel`, `ConsoleOutputChannel`                                                                                                                                                                                                                                                        |
| `core.questions`        | `Question`, `Option`, `QuestionType`                                                                                                                                                                                                                                                                 |
| `core.store`            | `InMemoryPendingInteractionStore`                                                                                                                                                                                                                                                                    |

### talkativebot-spring-boot-starter (main packages)

| Package                                | Key types                                                                                                                                                                                             |
| -------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `springbootstarter.configs`            | `TalkativeBotAutoConfiguration`, `TalkativeBotConsoleAutoConfiguration`, `TalkativeBotRedisAutoConfiguration`, `TalkativeBotJpaAutoConfiguration`, `TalkativeBotConversationRuntimeAutoConfiguration` |
| `springbootstarter.configs.properties` | `SpringBootTalkativeBotProperties`                                                                                                                                                                    |
| `springbootstarter.topic`              | `AbstractTopic`, `SpringTopicScanner`, `SpringTopicFactory`                                                                                                                                           |
| `springbootstarter.channels`           | `InputChannelLifecycle`                                                                                                                                                                               |
| `springbootstarter.channels.stream`    | `SpringCloudStreamInputConsumer`, `SpringCloudStreamOutputChannel`                                                                                                                                    |
| `springbootstarter.store.redis`        | `RedisPendingInteractionStore`                                                                                                                                                                        |
| `springbootstarter.store.jpa`          | `JpaPendingInteractionStore`, `PendingInteractionEntity`                                                                                                                                              |

## Extension Points

Choose an extension based on the decision your application needs to make.

| Extension                         | Use case                                                |
| --------------------------------- | ------------------------------------------------------- |
| `AbstractConversation`            | Orchestration callbacks, conversation-level flow        |
| `AbstractTopic` + `@Topic`        | Questions, facts, branching, replay                     |
| `ConversationStartResolver`       | Map inbound text/commands to `ConversationStartRequest` |
| `ScopedConversationStartResolver` | Limit a start resolver to selected conversation scopes  |
| `ConversationRuntimeInitializer`  | Shared WebClients, repositories per conversation type   |
| `InputChannel` / `OutputChannel`  | WhatsApp, Slack, REST webhooks, custom transports       |
| `PendingInteractionStore`         | Custom persistence backends                             |
| `OptionSelector`                  | Non-standard option matching (NLP, fuzzy match)         |
| `TopicScanner` / `TopicFactory`   | Non-Spring topic discovery                              |
| `ConversationMessageRouter` | Choose the address, scope and routing mode before lookup. |
| `ConversationFactory` | Recreate a conversation from its type and address. |
