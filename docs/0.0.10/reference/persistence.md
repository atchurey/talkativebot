# Persistence

## PendingInteraction model

A pending interaction captures everything needed to resume after an async human reply:

- `ConversationAddress`
- Conversation type (FQCN string)
- Current topic key
- `Question` being asked
- `Facts` snapshot
- Timestamps and TTL metadata

Pending interaction keys are scope-aware.
The default scope keeps the legacy address key so existing persisted interactions can still be found:

```text
scope = default
key   = address.persistenceKey()
```

Non-default scopes append the scope value:

```text
key = address.persistenceKey() + "|scope:" + scope
```

This allows multiple internal workflow lanes to wait for replies for the same external address.

## Store implementations

| Store     | Property value     | Implementation                                                                                                    |
| --------- | ------------------ | ----------------------------------------------------------------------------------------------------------------- |
| In-memory | `memory` (default) | `InMemoryPendingInteractionStore` — scope-aware `ConcurrentHashMap`, expiry checked on read                       |
| Redis     | `redis`            | `RedisPendingInteractionStore` — key `talkativebot:pending-interaction:{pendingInteractionKey}`, Redis TTL        |
| Database  | `database`         | `JpaPendingInteractionStore` — `PendingInteractionEntity` with scoped `addressKey`, JSON payload, and `expiresAt` |

Misconfiguration is fail-fast: selecting `redis` or `database` without the required beans throws at startup via conditional failure beans.

_Limitations:_

- One pending interaction per address/scope pair — no stacked questions inside the same workflow lane
- JPA `deleteExpired()` exists but is not scheduled automatically
- Ongoing or persisted conversations break if conversation classes are renamed

## Store requirements

**Redis.** The starter requires Spring Data Redis, `RedisOperations<String, Object>` and an `ObjectMapper`. Configure the same key and value serializers across instances. Verify one instance can read a question saved by another before routing live traffic to both.

**JPA.** The starter registers the repository and scans `PendingInteractionEntity`. The table is `talkative_pending_interactions`. Its `address_key` is unique, `scope` identifies the workflow and `expires_at` supports expiry queries. Use the [versioned entity](https://github.com/atchurey/talkativebot/blob/v0.0.10/talkativebot-spring-boot-starter/src/main/java/com/atchurey/tools/talkativebot/springbootstarter/store/jpa/PendingInteractionEntity.java) when preparing your schema.

For a restart check, follow [Saving and resuming conversations](../guide/saving-conversations.md).
