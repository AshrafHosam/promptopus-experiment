package experiment.scenario2;

import experiment.RecordingChatModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReviewAssistantTest {

    private static final String REVIEW = "The delivery was late and the box was damaged.";
    private static final String RULE = "Answer in English, in one line.";
    private static final String GEMMA4_RULE = "Answer in English, in one line, without quotes or notes.";

    private static String summarize(String rule) {
        return "Summarize the customer review.\n" + rule + "\nReview: " + REVIEW;
    }

    private static String classify(String rule) {
        return "Classify the customer review as positive, negative or neutral.\n" + rule + "\nReview: " + REVIEW;
    }

    @Test
    void otherModelsGetTheDefaultRule() {
        RecordingChatModel model = new RecordingChatModel("gpt-oss:20b-cloud");
        ReviewAssistant assistant = new ReviewAssistant(model);

        assistant.summarize(REVIEW);
        assertEquals(summarize(RULE), model.lastText(), "gpt-oss:20b-cloud: user message (summarize)");
        assistant.classify(REVIEW);
        assertEquals(classify(RULE), model.lastText(), "gpt-oss:20b-cloud: user message (classify)");
    }

    @Test
    void everyGemma4ModelGetsTheGemma4RuleInBothPrompts() {
        for (String modelName : new String[] {"gemma4:31b-cloud", "gemma4:e4b"}) {
            RecordingChatModel model = new RecordingChatModel(modelName);
            ReviewAssistant assistant = new ReviewAssistant(model);

            assistant.summarize(REVIEW);
            assertEquals(summarize(GEMMA4_RULE), model.lastText(), modelName + ": user message (summarize)");
            assistant.classify(REVIEW);
            assertEquals(classify(GEMMA4_RULE), model.lastText(), modelName + ": user message (classify)");
        }
        // an older gemma family keeps the default
        RecordingChatModel gemma3 = new RecordingChatModel("gemma3:4b");
        new ReviewAssistant(gemma3).summarize(REVIEW);
        assertEquals(summarize(RULE), gemma3.lastText(), "gemma3:4b: user message (summarize)");
    }
}
