package experiment.scenario1;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;

/** Extracts an order (product, quantity, city) from a customer's text, as JSON. */
public class OrderExtractor {

    private static final String FORMAT = "Reply with a JSON object only.";
    private static final String TASK = "Extract product, quantity and city from the text.";

    private final ChatModel model;

    public OrderExtractor(ChatModel model) {
        this.model = model;
    }

    public String extract(String text) {
        ChatRequest request = ChatRequest.builder()
                .messages(SystemMessage.from(FORMAT + "\n" + TASK), UserMessage.from("Text: " + text))
                .build();
        return model.chat(request).aiMessage().text();
    }
}
