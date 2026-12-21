# TalkativeBot

Ask a question, save the customer’s choices and continue the conversation when they reply. TalkativeBot works with Java 17 and Spring Boot 3.4.

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4+-green.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

## Documentation

[Read the TalkativeBot 0.0.10 guide](docs/0.0.10/README.md) directly on GitHub.

- [Install the library](docs/0.0.10/installation.md) and [run your first conversation](docs/0.0.10/first-conversation.md).
- Explore the [console checkout](docs/0.0.10/examples/console-checkout.md), [distributed joke bot](docs/0.0.10/examples/distributed-joke-bot.md) or [leave request and approval](docs/0.0.10/examples/leave-approval.md) example.
- Look up [Spring Boot settings](docs/0.0.10/reference/configuration.md), [API methods](docs/0.0.10/reference/api-reference.md) or [troubleshooting advice](docs/0.0.10/reference/troubleshooting.md).

## Modules

| Module | Purpose |
| --- | --- |
| `talkativebot-core` | Conversation engine, messages, channels and in-memory storage for Java applications |
| `talkativebot-spring-boot-starter` | Spring configuration, topic discovery, Redis, JPA and messaging adapters |
| `example-console` | Run checkout in a terminal |
| `example-stream-redis` | Follow a conversation across two applications using RabbitMQ and Redis |
| `example-leave-approval` | Request leave as an employee and review queued requests as a manager in one terminal |

![TalkativeBot architecture](docs/images/architecture.svg)

## Building from source

Run `./mvnw clean verify` for the whole project. For aggregate Javadocs run
`./mvnw clean prepare-package javadoc:aggregate -DskipTests` and open
`target/site/apidocs/index.html`.

The Markdown guides live in `docs/<release>/`. Edit them here. Atchurey.com reads the same files at build time. Keep relative links between guides so they work on GitHub too.

## Production-readiness

TalkativeBot is currently pre-v1.0. Till then, it is suitable for prototypes, internal tools, and controlled production experiments.

Supported:
- resumable pending interactions
- pluggable output/input channels
- in-memory, Redis, and JPA pending stores
- Spring Boot auto-configuration
- conversation runtime rehydration

Current limitations:
- no built-in distributed locking
- no built-in retry/dead-letter strategy
- no built-in metrics/tracing module yet
- conversation API may change before 1.0

See the [design notes and roadmap](docs/design-notes/README.md) for maintainer decisions and open work.

## Versioning

TalkativeBot follows semantic versioning after 1.0.

Before 1.0, public APIs may change between minor versions. Public extension points
are documented in the [extension points](docs/0.0.10/reference/extension-points.md).
