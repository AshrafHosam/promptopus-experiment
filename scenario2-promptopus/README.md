# Scenario 2: Review assistant, with Promptopus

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

## The JSON file today

`src/main/resources/scenario2-prompts.json` already holds the two prompts and the answer rule:

```json
{
  "format": {
    "answer-rule": {
      "default": { "prompt": "Answer in English, in one line." }
    }
  },
  "tasks": {
    "summarize": {
      "default": { "prompt": "Summarize the customer review.\n#@format.answer-rule@#" }
    },
    "classify": {
      "default": { "prompt": "Classify the customer review as positive, negative or neutral.\n#@format.answer-rule@#" }
    }
  }
}
```

`format.answer-rule` is the answer rule. `tasks.summarize` and `tasks.classify` are the two prompts, and both include it with `#@format.answer-rule@#`.

## How to do it

See [section 4 of the main README](../README.md#4-promptopus-basics) for the basics.

1. In the JSON, replace the `answer-rule` block with this one. It adds a variant for these models. Both prompts include the answer rule, so this one change covers both:

   ```json
   "answer-rule": {
     "default": {
       "prompt": "Answer in English, in one line.",
       "variants": {
         "gemma4.*": { "prompt": "Answer in English, in one line, without quotes or notes." }
       }
     }
   }
   ```

   The key `gemma4.*` matches every name that starts with `gemma4` (see [How a variant key matches a model name](../README.md#how-a-variant-key-matches-a-model-name)).

2. Add these imports, and wrap the model in the constructor:

   ```java
   import io.github.ashrafhosam.promptopus.core.PromptRegistry;
   import io.github.ashrafhosam.promptopus.core.Promptopus;
   ```

   ```java
   this.model = Promptopus.of(PromptRegistry.fromClasspath("scenario2-prompts.json")).chatModel(model);
   ```

3. In both methods, send the prompt's name instead of its texts. The `Review: …` line stays in Java:

   ```java
   return model.chat("#@tasks.summarize@#\nReview: " + review);
   ```

   ```java
   return model.chat("#@tasks.classify@#\nReview: " + review);
   ```

The model-specific part belongs in the JSON, so don't check the model's name in Java. Only change `ReviewAssistant.java` and `scenario2-prompts.json`.

## Tests

`ReviewAssistantTest` uses a fake model (`RecordingChatModel`) that records what your code sends. At the start, 1 test passes and 1 fails. You're done when both pass. The tests compare the exact text, so copy the sentences from this README.
