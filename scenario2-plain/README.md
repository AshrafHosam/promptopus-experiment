# Scenario 2: Review assistant, with Plain Code

No AI tools, and don't change the tests (see [Rules](../README.md#rules)).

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

Its two methods each send one text:

```java
public String summarize(String review) {
    return model.chat(SUMMARIZE + "\n" + ANSWER_RULE + "\nReview: " + review);
}

public String classify(String review) {
    return model.chat(CLASSIFY + "\n" + ANSWER_RULE + "\nReview: " + review);
}
```

So every model gets these two prompts:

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

## The problem

Suppose all `gemma4` models add quotes or notes around their answers.

## Your task

- For every `gemma4` model (every name that starts with `gemma4`, e.g. `gemma4:31b-cloud` or `gemma4:e4b`), the answer rule must be `Answer in English, in one line, without quotes or notes.`, in both prompts.
- All other models (including the older `gemma3`) keep the answer rule as it is.

Model names are always lower case. Everything else stays the same.

## How to do it

See [section 3 of the main README](../README.md#3-plain-code-langchain4j-basics).

1. Read the model's name.
2. If it starts with `gemma4`, use the new answer rule in both methods.
3. Otherwise, keep the answer rule as it is today.

Only change `ReviewAssistant.java`.

## Tests

`ReviewAssistantTest` uses a fake model (`RecordingChatModel`) that records what your code sends. At the start, 1 test passes and 1 fails. You're done when both pass. The tests compare the exact text, so copy the sentences from this README.
