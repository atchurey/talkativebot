# Handling answers

At the delivery prompt, try typing `2`. Restart checkout and type `Delivery` instead. Why does the bot reply `You chose Delivery.` both times?

## Choose the value you need

TalkativeBot matches the reply to one of the options you supplied to `Question.choice`. It passes that option and the original reply to `onInput(SelectedAnswer answer)`.

| Method | Customer typed `2` | Customer typed `Delivery` |
| --- | --- | --- |
| `answer.getRawInput()` | `"2"` | `"Delivery"` |
| `answer.getValue()` | `2` | `2` |
| `answer.getText()` | `"Delivery"` | `"Delivery"` |

Use `getValue()` to decide what to do. For example, `answer.getValue() == 2` still means delivery if you rename the option to “Home delivery”. Use `getText()` to show the customer the label they chose.

For a free-text question, read `getRawInput()`. There’s no option to look up, so calling `getValue()` would throw `IllegalStateException`.

## What if they type something else?

Try typing `Courier` at the delivery prompt. With the default selector, an unmatched choice raises `IllegalArgumentException` before your topic receives the answer. The pending question is still there. Enter `2` to continue.

The console logs the error. If you connect a chat app, handle an invalid choice where your app calls `bot.handle`. You could reply “Please choose 1 for Pickup or 2 for Delivery.” Only send this reminder for an invalid choice. If the bot couldn’t load the question, asking the customer to type the same answer again won’t help.

## Should the conversation continue?

- Call `super.onInput(answer)` to close the current topic and let TalkativeBot look for the next topic to play.
- Call `conclude("Thanks!")` to send a final message and end the conversation.
- Call `abandonConversation()` to end it silently.

Put the follow-up question in the next topic’s `doPlay`. TalkativeBot clears the saved question after `onInput` returns. If you ask a new question inside `onInput`, that cleanup can remove the new question too.

Next, [remember a choice](remembering-choices.md) so another topic can use it.
