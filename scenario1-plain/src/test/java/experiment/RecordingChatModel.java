package experiment;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ChatRequestParameters;
import dev.langchain4j.model.chat.response.ChatResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * A fake chat model for the tests: it has a model name like a real one, records every request it receives and answers
 * "ok". No network, no API key, no cost.
 */
public class RecordingChatModel implements ChatModel {

    private final String modelName;
    private final List<ChatRequest> requests = new ArrayList<>();

    public RecordingChatModel(String modelName) {
        this.modelName = modelName;
    }

    @Override
    public ChatRequestParameters defaultRequestParameters() {
        return ChatRequestParameters.builder().modelName(modelName).build();
    }

    @Override
    public ChatResponse doChat(ChatRequest request) {
        requests.add(request);
        return ChatResponse.builder().aiMessage(AiMessage.from("ok")).build();
    }

    /** The text of the last user message the model received. */
    public String lastText() {
        ChatRequest last = requests.get(requests.size() - 1);
        return ((UserMessage) last.messages().get(last.messages().size() - 1)).singleText();
    }

    /** The text of the system message in the last request, or null if it had none. */
    public String lastSystemText() {
        return requests.get(requests.size() - 1).messages().stream()
                .filter(SystemMessage.class::isInstance)
                .map(message -> ((SystemMessage) message).text())
                .findFirst().orElse(null);
    }

    /** The temperature of the last request, or null if none was set. */
    public Double lastTemperature() {
        return requests.get(requests.size() - 1).parameters().temperature();
    }
}
