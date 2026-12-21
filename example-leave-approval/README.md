# Leave request and approval

Play Albert, an employee requesting leave, and Ama, the manager who reviews it. The application starts Ama’s conversation automatically and queues further requests until she finishes her review.

From the TalkativeBot repository root, use Java 17 or 21 and run

```bash
./mvnw -pl talkativebot-spring-boot-starter -am install -DskipTests
./mvnw -pl example-leave-approval spring-boot:run
```

Type `employee /leave` to begin. Prefix replies with `employee` or `manager`. Type `exit` to quit. The example stores everything in memory.

Follow the [two exercises](../docs/0.0.10/examples/leave-approval.md) or trace the flow in the source.

1. [LeaveConsole](src/main/java/com/example/leave/channels/LeaveConsole.java) maps each role to a chat address.
2. [ConfirmRequestTopic](src/main/java/com/example/leave/topics/request/ConfirmRequestTopic.java) saves the employee’s request through [LeaveRequestService](src/main/java/com/example/leave/services/LeaveRequestService.java).
3. [LeaveWorkflow](src/main/java/com/example/leave/workflow/LeaveWorkflow.java) starts the manager’s conversation and notifies the employee after a decision.
4. [DecisionTopic](src/main/java/com/example/leave/topics/approval/DecisionTopic.java) asks for approval. A decline leads to [DeclineReasonTopic](src/main/java/com/example/leave/topics/approval/DeclineReasonTopic.java).
