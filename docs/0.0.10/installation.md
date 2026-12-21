# Installation

For the walkthrough, start with an empty directory and a file named `pom.xml`. You’ll need a JDK (17 or later) and Maven 3.9. Check `mvn -version` to see which JDK Maven uses.

## Spring Boot

This is a complete Maven project file for the console walkthrough. If you already have a Spring Boot 3.4 application, copy just the TalkativeBot dependency. Maven Central supplies both the starter and its core dependency.

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.0</version>
    </parent>

    <groupId>example</groupId>
    <artifactId>checkout</artifactId>
    <version>1.0.0</version>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>com.atchurey.tools</groupId>
            <artifactId>talkativebot-spring-boot-starter</artifactId>
            <version>0.0.10</version>
        </dependency>
    </dependencies>
</project>
```

Create `src/main/resources/application.properties`. The first property tells the starter which Java package to scan for classes annotated with `@Topic`. The second lets you read questions and type replies in the terminal.

```properties
atchurey.tools.talkativebot.topic-base-package=example.checkout
atchurey.tools.talkativebot.channels.console-enabled=true
```

By default, TalkativeBot keeps the question waiting for a reply in memory. You can [build your first conversation](first-conversation.md) without setting up a database.

## Plain Java

If you want to supply your own topic discovery and channel wiring, use the core library alone.

```xml
<dependency>
    <groupId>com.atchurey.tools</groupId>
    <artifactId>talkativebot-core</artifactId>
    <version>0.0.10</version>
</dependency>
```

Core includes the conversation engine, console channels and an in-memory store. Your application supplies a `TopicScanner` and wires the bot. The walkthrough uses Spring Boot for that wiring and uses the starter’s `AbstractTopic` helper. See [extension points](reference/extension-points.md) for the interfaces you can implement.
