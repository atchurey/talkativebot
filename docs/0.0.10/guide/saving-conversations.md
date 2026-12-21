# Saving and resuming conversations

Start `/checkout`, answer `Yes` and choose `Delivery`. Stop the application when it asks “Where should we deliver?” Restart it and type `14 High Street`. Why don’t you get a confirmation?

When a topic asks a question, TalkativeBot saves the question, the topic’s key and the conversation’s facts together. This saved information is called a **pending interaction**. The default store keeps it in memory, so stopping the application also removes the question that “14 High Street” would have answered.

## Choose a store

- Choose **memory** for local experiments where every reply reaches the same running application.
- Choose **Redis** if several instances need to resume the same checkout and you want Redis to remove expired questions automatically.
- Choose **database** if you already use Spring Data JPA and want to keep pending questions in your database. You’ll need to create the table and clean up expired rows.

## Keep questions in Redis for 30 minutes

For example, if you already have Redis, include `spring-boot-starter-data-redis`, configure the connection and provide a compatible `RedisOperations<String, Object>` bean and an `ObjectMapper`. See [agent one’s Redis template](https://github.com/atchurey/talkativebot/blob/v0.0.10/example-stream-redis/agent-one/src/main/java/com/demo/examplestreamredisagentone/AgentOneApplication.java) for the serializers. Then set these properties:

```properties
atchurey.tools.talkativebot.pending-interaction.store=redis
atchurey.tools.talkativebot.pending-interaction.ttl=30m
```

The `ttl` setting gives the customer 30 minutes to answer each new question. Restarting your application during that time leaves the question in Redis.

If you prefer JPA, set `atchurey.tools.talkativebot.pending-interaction.store=database` and supply Spring Data JPA, a configured data source and an `ObjectMapper`. See the [storage reference](../reference/persistence.md) for the database schema and serialization settings.

## Check that a reply survives a restart

1. Use the [command-based start](automatic-start.md). An application runner that always starts a fresh checkout can overwrite the question you’re trying to recover.
2. Type `/checkout`, then `Yes` and `Delivery`. Stop at the address prompt.
3. Restart with the same store and console address. Type `14 High Street` before the question expires. Don’t start another checkout.
4. You should see “Thanks! We'll deliver to 14 High Street.” The console won’t repeat the question at startup. When your reply arrives, TalkativeBot loads the saved question, restores the facts and calls `AddressTopic.onInput`.

The store holds the current question and its facts. Keep completed orders and any history you need in your own application.

Next, [handle a second request in the same chat](multiple-conversations.md).
