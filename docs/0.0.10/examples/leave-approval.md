# Leave request and approval

Albert asks for leave. Ama, his manager, needs to decide whether to approve it. How does Ama get a question from the bot when she hasn’t sent it a message?

In this example, **your application starts a conversation with Ama** as soon as Albert submits his request. You’ll play both people in one terminal. First you’ll approve a request. Then you’ll see what happens when another request arrives while Ama is still reviewing the first one.

```text
Albert (employee)              Leave application                 Ama (manager)
       │                               │                               │
       ├── Submit leave request ──────►│                               │
       │                         Save request #1                       │
       │◄── Request submitted ─────────┤                               │
       │                               ├── Review request #1 ─────────►│
       │                               │◄── Approve ───────────────────┤
       │                         Record decision                       │
       │◄── Request approved ──────────┤                               │
```

Albert’s conversation ends when he submits the request. Ama’s conversation has its own address and its own questions. The **request ID** connects the two conversations.

## Run the example

Use Java 17 or 21 and a checkout of the TalkativeBot repository that includes `example-leave-approval`. We added this module after the 0.0.10 release, so you won’t find it in the `v0.0.10` tag.

From the repository root, install the matching libraries locally and start the console.

```bash
./mvnw -pl talkativebot-spring-boot-starter -am install -DskipTests
./mvnw -pl example-leave-approval spring-boot:run
```

The heading above each reply tells you who received it. Type `exit` to quit.

## Why do we prefix messages with `employee` or `manager`?

In a real messaging application, the employee and the manager would each be chatting with the bot separately. Their chat provider would include information identifying the sender with each incoming message. Your application would use this information to construct the appropriate [`ConversationAddress`](../guide/messaging-channels.md).

For this example, we’re using a single console to simulate both participants. Since the console has no way of knowing who is typing, we prefix each message with `employee` or `manager` to identify the sender.

The console removes the prefix before passing the message to TalkativeBot.

For example, when you type `employee /leave`, TalkativeBot receives `/leave` from the employee’s address. When you type `manager Approve`, it receives `Approve` from the manager’s address.

**The prefix is only a convenience for this console example. It isn’t a TalkativeBot requirement.**

## Exercise 1. Submit and approve a request

As Albert, type `employee /leave`. The bot asks what type of leave you want. Answer each question in turn. Use a start date today or later.

```text
employee Annual
employee 2035-01-15
employee 5
employee Submit
```

Watch who receives the next two messages.

```text
[Bot → Employee · Albert Atchurey]
Request #1 submitted for approval.

[Bot → Manager · Ama Mensah]
Albert Atchurey has requested leave.

Request number   #1
Leave type       Annual
Start date       Monday, 15 January 2035
Duration         5 working days

  1. Approve
  2. Decline
```

Now reply as Ama.

```text
manager Approve
```

Ama sees confirmation of her decision. Albert receives a notification even though his conversation has already ended.

```text
[Bot → Manager · Ama Mensah]
Request #1 approved.

[Bot → Employee · Albert Atchurey]
Leave request #1 was approved.
```

### How did the bot know to ask Ama?

Albert’s `/leave` command starts `LeaveRequestConversation` through [a start resolver](../guide/automatic-start.md). When Albert confirms, `ConfirmRequestTopic` calls `LeaveRequestService.submit`. The service saves a request with Albert as the employee and `PENDING_APPROVAL` as its status.

Ama doesn’t need a command. Here’s the method in `LeaveWorkflow` that starts her conversation.

```java
private void startApprovalIfIdle(LeaveRequest request) {
    Participant manager = request.getEmployee().getManager();
    ConversationAddress managerAddress = addressFor(manager);

    if (pendingInteractionStore.findByAddress(managerAddress).isPresent()) {
        return;
    }

    LeaveApprovalConversation approval =
            new LeaveApprovalConversation(talkativeBot, managerAddress);

    approval.getFacts().put("request_id", request.getRequestId());
    talkativeBot.play(approval).join();
}
```

The application knows who manages Albert. It looks up Ama’s address and checks whether she already has a question waiting. If she’s free, the application creates a conversation at her address, supplies the request ID as a [fact](../guide/remembering-choices.md) and calls `play`.

`DecisionTopic` reads that ID and retrieves the request through the [conversation runtime](../guide/application-services.md). Both conversations use the same `LeaveRequestService` bean. The service keeps the request after Albert’s conversation ends.

The call to `join()` waits for this turn to finish. You can keep using the console while Ama decides.

### How does Albert receive the decision?

After Ama answers, `LeaveWorkflow` checks whether the request has been approved or declined. It looks up the requester’s address and sends a message through `OutputChannelRegistry`.

```java
ConversationAddress employeeAddress = addressFor(request.getEmployee());
String text = "Leave request #" + request.getRequestId() + " was " + decision;

OutgoingMessage notification = OutgoingMessage.text(employeeAddress, text);
outputChannelRegistry.send(notification).join();
```

A notification needs no reply. If Albert is halfway through a new request, he can still answer the question he was looking at before the notification arrived.

## Exercise 2. Queue two requests and decline one

Keep the same console running. Albert started with 12 working days across annual and personal leave. The five days Ama just approved leave him with seven.

Submit a second request as Albert.

```text
employee /leave
employee Personal
employee 2035-02-05
employee 2
employee Submit
```

Leave Ama’s question unanswered. Submit a third request as Albert.

```text
employee /leave
employee Annual
employee 2035-03-05
employee 1
employee Submit
```

Albert gets a confirmation for request #3. Ama still sees the question about **request #2**. Type `manager Decline`. The bot asks Ama why she’s declining the request. The application keeps request #3 in the queue until Ama gives a reason.

```text
manager We need the whole team that week
```

Albert receives the reason and gets the two reserved days back. Ama now sees request #3. Type `manager Approve`. The bot skips the question about a reason and Albert receives the decision.

To check the balance, start another request and choose a leave type and date. The bot should let you request up to six days. Try entering `employee 7` and notice how the bot explains the limit and lets you try again.

### Why does the application wait?

TalkativeBot keeps one pending question per address and scope. Asking Ama about request #3 too soon could replace her question about request #2. The application keeps the queue in its own request history and selects the oldest request still awaiting a decision.

There’s a timing detail worth remembering if you adapt this example. TalkativeBot clears the previous question after `onInput` returns. `LeaveWorkflow` waits for `handle` to finish before starting the next review so that cleanup can’t erase the new question.

## Where else could you use this?

An expense claim, a purchase request or a customer support escalation follows the same pattern. Save the request, start a conversation with the person who can decide, then notify the requester.

This console simulates one employee and one manager. It processes one message at a time and forgets requests when you exit. In a real application, use authenticated identities, verify who can decide each request and store decisions durably. The example takes the number of working days from the employee and leaves holiday calendars and overlapping dates to your leave policy.
