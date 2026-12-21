# Introduction to TalkativeBot

A customer chooses delivery at checkout. You ask for an address, but they put their phone down. Twenty minutes later, a message arrives from them.

How do you know whether “14 High Street” answers your last question or starts a new conversation?

TalkativeBot remembers the question, who you asked and the choices the customer has already made. When the reply arrives, it hands the answer back to the part of your application that asked for it. You decide what happens next.

The same pattern works when a manager needs to approve a request or a patient needs to confirm an appointment. Your application can ask a question and carry on with other work while it waits.

## Try it in the console

[Install the starter](installation.md) and [run your first conversation](first-conversation.md). You’ll ask one question and respond to the answer. You only need Java, Maven and a terminal.

Prefer to start with a working application? Run the [console checkout](examples/console-checkout.md). For an example where two applications exchange messages, see the [distributed joke bot](examples/distributed-joke-bot.md).

To see how one person’s request can start a conversation with someone else, try [Leave request and approval](examples/leave-approval.md).

## Where TalkativeBot fits

- Your **application** decides which choices are available and performs the work, such as placing an order.
- A **channel** carries questions and answers between TalkativeBot and a person. The console is one channel. You can connect your own chat interface later.
- **TalkativeBot** remembers which question the customer is answering and passes the reply to the code that asked it. By default, restarting your application clears unanswered questions. [Choose Redis or a database](guide/saving-conversations.md) to keep them across restarts.

If you already have a project running, use the [API reference](reference/api-reference.md) to look up a method or [troubleshooting](reference/troubleshooting.md) to trace a missing reply.
