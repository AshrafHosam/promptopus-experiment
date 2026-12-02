# Scenario 1: Order extraction, with Plain Code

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

## How to do it

See [section 3 of the main README](../README.md#3-plain-code-langchain4j-basics) for the basics.

1. Add the new first line next to `FORMAT`:

   ```java
   private static final String STRICT_FORMAT = "Return ONLY a raw JSON object. Never wrap it in ``` fences.";
   ```

2. Add this import:

   ```java
   import dev.langchain4j.model.chat.request.ChatRequestParameters;
   ```

3. Replace `extract` with this. It reads the model's name and uses an if/else to build the request:

   ```java
   public String extract(String text) {
       String name = model.defaultRequestParameters().modelName();
       ChatRequest request;
       if (name.startsWith("glm-5.3-flash")) {
           // the new first line, and temperature 0
           request = ChatRequest.builder()
                   .messages(SystemMessage.from(STRICT_FORMAT + "\n" + TASK), UserMessage.from("Text: " + text))
                   .parameters(ChatRequestParameters.builder().temperature(0.0).build())
                   .build();
       } else {
           // all other models: the request as it is today
           request = ChatRequest.builder()
                   .messages(SystemMessage.from(FORMAT + "\n" + TASK), UserMessage.from("Text: " + text))
                   .build();
       }
       return model.chat(request).aiMessage().text();
   }
   ```

Only change `OrderExtractor.java`.

## Tests

`OrderExtractorTest` uses a fake model (`RecordingChatModel`) that records what your code sends. At the start, 1 test passes and 1 fails. You're done when both pass. The tests compare the exact text, so copy the sentences from this README.
