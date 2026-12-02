package experiment.scenario2;

import dev.langchain4j.model.chat.ChatModel;

/** Summarizes and classifies customer reviews. Both answers follow the same answer rule. */
public class ReviewAssistant {

    private static final String SUMMARIZE = "Summarize the customer review.";
    private static final String CLASSIFY = "Classify the customer review as positive, negative or neutral.";
    private static final String ANSWER_RULE = "Answer in English, in one line.";

    private final ChatModel model;

    public ReviewAssistant(ChatModel model) {
        this.model = model;
    }

    public String summarize(String review) {
        return model.chat(SUMMARIZE + "\n" + ANSWER_RULE + "\nReview: " + review);
    }

    public String classify(String review) {
        return model.chat(CLASSIFY + "\n" + ANSWER_RULE + "\nReview: " + review);
    }
}
