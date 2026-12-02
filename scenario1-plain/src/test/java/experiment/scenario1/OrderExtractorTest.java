package experiment.scenario1;

import experiment.RecordingChatModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class OrderExtractorTest {

    private static final String TEXT = "Please send 2 office chairs to Trento.";
    private static final String USER_TEXT = "Text: " + TEXT;
    private static final String DEFAULT_SYSTEM = "Reply with a JSON object only.\n"
            + "Extract product, quantity and city from the text.";
    private static final String STRICT_SYSTEM = "Return ONLY a raw JSON object. Never wrap it in ``` fences.\n"
            + "Extract product, quantity and city from the text.";

    @Test
    void otherModelsGetTheDefaultPrompt() {
        RecordingChatModel model = new RecordingChatModel("gpt-oss:20b-cloud");

        new OrderExtractor(model).extract(TEXT);

        assertEquals(DEFAULT_SYSTEM, model.lastSystemText(), "gpt-oss:20b-cloud");
        assertEquals(USER_TEXT, model.lastText(), "gpt-oss:20b-cloud");
        assertNull(model.lastTemperature(), "gpt-oss:20b-cloud");
    }

    @Test
    void glm53FlashGetsTheStrictPromptAndTemperatureZero() {
        RecordingChatModel flash = new RecordingChatModel("glm-5.3-flash:cloud");
        RecordingChatModel sibling = new RecordingChatModel("glm-5.3:cloud");

        new OrderExtractor(flash).extract(TEXT);
        new OrderExtractor(sibling).extract(TEXT);

        assertEquals(STRICT_SYSTEM, flash.lastSystemText(), "glm-5.3-flash:cloud");
        assertEquals(USER_TEXT, flash.lastText(), "glm-5.3-flash:cloud");
        assertEquals(0.0, flash.lastTemperature(), "glm-5.3-flash:cloud");
        // the other glm models keep the default
        assertEquals(DEFAULT_SYSTEM, sibling.lastSystemText(), "glm-5.3:cloud");
        assertEquals(USER_TEXT, sibling.lastText(), "glm-5.3:cloud");
        assertNull(sibling.lastTemperature(), "glm-5.3:cloud");
    }
}
