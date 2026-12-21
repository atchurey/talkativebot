# Distributed joke bot

What changes when the conversation and the chat interface run in different applications? In this example one application tells jokes and a second one acts as the audience. RabbitMQ carries the messages and Redis remembers which question is waiting for a reply.

## Before you start

Use the repository containing these guides with Java 17 or 21. You’ll need Redis on port 6379, RabbitMQ on port 5672 and internet access to the Official Joke API. Leave ports 8080 and 8081 free.

Check the `local_rabbit` binder in each agent’s `application.yml`. Agent one reads `RABBITMQ_USERNAME` and `RABBITMQ_PASSWORD` from its environment. Agent two ships with sample settings. Point both at the same local broker and virtual host using credentials for your development environment.

## Start the two applications

In a terminal at the repository root, install the example’s dependencies and start the joke service first.

```bash
./mvnw -pl example-stream-redis/agent-one,example-stream-redis/agent-two -am install -DskipTests
./mvnw -pl example-stream-redis/agent-one spring-boot:run
```

Wait for the consumer to start. Open another terminal at the same root.

```bash
./mvnw -pl example-stream-redis/agent-two spring-boot:run
```

### Running against the published 0.0.10 library

If you’re using the [v0.0.10 example source](https://github.com/atchurey/talkativebot/tree/v0.0.10/example-stream-redis), the example POMs still reference an old snapshot. In `example-stream-redis/pom.xml`, `agent-one/pom.xml` and `agent-two/pom.xml` under that directory, change each parent version from `0.0.7-SNAPSHOT` to `0.0.10`. Skip the install command and run the two applications in separate terminals with the published dependencies.

```bash
./mvnw -f example-stream-redis/agent-one/pom.xml spring-boot:run
./mvnw -f example-stream-redis/agent-two/pom.xml spring-boot:run
```

## Follow one exchange

1. Agent two sends `/Start` automatically. You don’t type into either terminal.
2. Agent one recognises the command, fetches a joke and sends the setup with a “What?” option.
3. Agent two selects the first option. Its numeric value identifies the joke.
4. Agent one uses that ID to retrieve the punchline. The topic can play again, so the exchange can repeat.

Watch both logs. Stop agent two first with Ctrl+C, then stop agent one. If nothing arrives, check that each application consumes from its own queue and sends to the other agent’s destination.

## If the joke never arrives

Check agent one’s log for the request to `https://official-joke-api.appspot.com/jokes/general/random`. An HTTP 503 means the external service couldn’t supply the joke. Agent one can receive the start command successfully and still have no question to send back. Once the service recovers, restart agent two to send a fresh command.

## Read the code

In [agent one](https://github.com/atchurey/talkativebot/tree/v0.0.10/example-stream-redis/agent-one/src/main/java/com/demo/examplestreamredisagentone), follow `JokeFactoryConversationStartResolver`, `JokeFactoryTopic` and `JokeFactoryRuntime`. Redis saves the pending interaction. The runtime keeps the jokes themselves in a local map, so restarting the service can lose a punchline.

In [agent two](https://github.com/atchurey/talkativebot/tree/v0.0.10/example-stream-redis/agent-two/src/main/java/com/demo/examplestreamredisagenttwo), compare the initial message in `AgentTwoApplication` with the automatic replies in `MessagingStream`. This is where a real chat interface would wait for a person’s answer.
