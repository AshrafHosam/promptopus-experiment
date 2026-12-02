# Scenario 1: Order extraction, with Promptopus

No AI tools, and don't change the tests (see [Rules](../README.md#rules)).

In short: `glm-5.3-flash` models need a different first line in the system message, and temperature 0. All other models stay the same.

## The story

An online shop uses an LLM to turn a customer's message into an order (product, quantity and city) as JSON.

## The code today

`OrderExtractor` (in `src/main/java/experiment/scenario1/`) gets the model in its constructor:

```java
public OrderExtractor(ChatModel model) {
    this.model = model;
}
```

These two texts make up the system message:

```java
private static final String FORMAT = "Reply with a JSON object only.";
private static final String TASK = "Extract product, quantity and city from the text.";
```

`extract` sends them as the system message, with the customer's text as the user message:

```java
public String extract(String text) {
    ChatRequest request = ChatRequest.builder()
            .messages(SystemMessage.from(FORMAT + "\n" + TASK), UserMessage.from("Text: " + text))
            .build();
    return model.chat(request).aiMessage().text();
}
```

So every model gets this system message:

```
Reply with a JSON object only.
Extract product, quantity and city from the text.
```

and this user message:

```
Text: <the customer's message>
```

## Your task

`glm-5.3-flash` sometimes wraps the JSON in `` ``` `` fences. Its siblings `glm-5.2` and `glm-5.3` don't. So:

- For models whose name starts with `glm-5.3-flash` (e.g. `glm-5.3-flash:cloud` or `glm-5.3-flash:q4`):
  - the first line of the system message must be `Return ONLY a raw JSON object. Never wrap it in ``` fences.`
  - and the request must use temperature 0.
- All other models (including `glm-5.3`) stay as they are, with no temperature.

Model names are always lower case. Everything else stays the same.

## The JSON file today

`src/main/resources/scenario1-prompts.json` already holds the two lines of the system message as two prompts:

```json
{
  "format": {
    "json-only": {
      "default": { "prompt": "Reply with a JSON object only." }
    }
  },
  "tasks": {
    "extract-order": {
      "default": { "prompt": "Extract product, quantity and city from the text." }
    }
  }
}
```

`format.json-only` is the first line and `tasks.extract-order` the second.

## How to do it

See [section 4 of the main README](../README.md#4-promptopus-basics) for the basics.

1. In the JSON, replace the `json-only` block with this one. It adds a variant for these models:

   ```json
   "json-only": {
     "default": {
       "prompt": "Reply with a JSON object only.",
       "variants": {
         "glm-5.3-flash.*": {
           "prompt": "Return ONLY a raw JSON object. Never wrap it in ``` fences.",
           "params": { "temperature": 0 }
         }
       }
     }
   }
   ```

   The key `glm-5.3-flash.*` matches every name that starts with `glm-5.3-flash` (see [How a variant key matches a model name](../README.md#how-a-variant-key-matches-a-model-name)).

2. Add these imports, and wrap the model in the constructor:

   ```java
   import io.github.ashrafhosam.promptopus.core.PromptRegistry;
   import io.github.ashrafhosam.promptopus.core.Promptopus;
   ```

   ```java
   this.model = Promptopus.of(PromptRegistry.fromClasspath("scenario1-prompts.json")).chatModel(model);
   ```

3. In `extract`, send the two prompt names instead of `FORMAT + "\n" + TASK`. The user message stays as it is:

   ```java
   .messages(SystemMessage.from("#@format.json-only@#\n#@tasks.extract-order@#"), UserMessage.from("Text: " + text))
   ```

The model-specific part belongs in the JSON, so don't check the model's name in Java. Only change `OrderExtractor.java` and `scenario1-prompts.json`.

## Tests

`OrderExtractorTest` uses a fake model (`RecordingChatModel`) that records what your code sends. At the start, 1 test passes and 1 fails. You're done when both pass. The tests compare the exact text, so copy the sentences from this README.
