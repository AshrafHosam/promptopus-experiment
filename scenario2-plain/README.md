# Scenario 2: Review assistant, with Plain Code

No AI tools, and don't change the tests (see [Rules](../README.md#rules)).

In short: `gemma4` models need a different answer rule. All other models stay the same.

## The story

A shop uses an LLM to summarize and classify customer reviews.

## The code today

`ReviewAssistant` (in `src/main/java/experiment/scenario2/`) gets the model in its constructor:

```java
public ReviewAssistant(ChatModel model) {
    this.model = model;
}
```

It has three texts. The last one, the answer rule, is used by both prompts:

```java
private static final String SUMMARIZE = "Summarize the customer review.";
private static final String CLASSIFY = "Classify the customer review as positive, negative or neutral.";
private static final String ANSWER_RULE = "Answer in English, in one line.";
```

Each method sends one text with `model.chat(...)`, so the rules and the review go to the model together as one user message. Keep it that way: this task doesn't use a system message.

```java
public String summarize(String review) {
    return model.chat(SUMMARIZE + "\n" + ANSWER_RULE + "\nReview: " + review);
}

public String classify(String review) {
    return model.chat(CLASSIFY + "\n" + ANSWER_RULE + "\nReview: " + review);
}
```

So every model gets these two prompts, each as one user message:

```
Summarize the customer review.
Answer in English, in one line.
Review: <the review>
```

```
Classify the customer review as positive, negative or neutral.
Answer in English, in one line.
Review: <the review>
```

## Your task

Suppose all `gemma4` models add quotes or notes around their answers. So:

- For every `gemma4` model (every name that starts with `gemma4`, e.g. `gemma4:31b-cloud` or `gemma4:e4b`), the answer rule must be `Answer in English, in one line, without quotes or notes.`, in both prompts.
- All other models (including the older `gemma3`) keep the answer rule as it is.

Model names are always lower case. Everything else stays the same.

## How to do it

See [section 3 of the main README](../README.md#3-plain-code-langchain4j-basics) for the basics.

1. Add the new answer rule next to the others:

   ```java
   private static final String GEMMA4_RULE = "Answer in English, in one line, without quotes or notes.";
   ```

2. Add this method. It reads the model's name and uses an if/else to pick the answer rule:

   ```java
   private String rule() {
       String name = model.defaultRequestParameters().modelName();
       if (name.startsWith("gemma4")) {
           return GEMMA4_RULE;
       } else {
           return ANSWER_RULE;
       }
   }
   ```

3. In both methods, use `rule()` instead of `ANSWER_RULE`. Keep sending one text with `model.chat(...)`:

   ```java
   return model.chat(SUMMARIZE + "\n" + rule() + "\nReview: " + review);
   ```

   ```java
   return model.chat(CLASSIFY + "\n" + rule() + "\nReview: " + review);
   ```

Only change `ReviewAssistant.java`.

## Tests

`ReviewAssistantTest` uses a fake model (`RecordingChatModel`) that records what your code sends. At the start, 1 test passes and 1 fails. You're done when both pass. The tests compare the exact text, so copy the sentences from this README.
