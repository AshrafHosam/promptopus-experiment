# Promptopus Experiment

Thanks for helping with this study. You'll do two short Java tasks, then fill in a questionnaire (about 10–15 minutes).

Apps that use an LLM (large language model) often run on several models, and a prompt that works well on one model doesn't always work on another. You'll handle this in two ways, one task each:

- **Plain Code:** LangChain4j only. You write the model-specific part yourself in Java.
- **Promptopus:** a small library on top of LangChain4j. The prompts live in a JSON file, and Promptopus picks the right one for each model.

We want to find out which one is easier to use.

## Free and clarified consent term (FCCT)

You are invited to participate in a research study that introduces Promptopus, a Java library intended to give each LLM its own prompt and settings from a JSON file, with the goal of making applications that use several models easier to build and maintain. The study is part of a master's thesis in Software Engineering at the Free University of Bozen-Bolzano (UNIBZ), supervised by Prof. Eduardo Guerra.

**Participation:** The experiment is divided into two parts. In the first part, you will be asked to complete two implementation tasks: one using Plain Code (just LangChain4j, without Promptopus) and the other using Promptopus. The instructions for this part of the experiment can be found on: https://github.com/AshrafHosam/promptopus-experiment. Then, in the second part, you will be asked to answer the questions of the questionnaire.

**Confidentiality and anonymity:** All information collected in this research will be treated with strict confidentiality and used exclusively for scientific publications or events. Participant identities will remain anonymous in the research data and in publications, and data will only be accessed by the researchers responsible for the study.

**Contact information for those responsible for the research:** During the research period, participants are encouraged to ask questions or request additional information at any time by contacting the research team at: ashraf.hosam.ibrahim@gmail.com.

**Voluntary participation:** You have the right to decline participation or withdraw from the study at any time, without any penalty or consequence. To do so, simply exit the website before submitting the questionnaire. If you change your mind after submitting, email us your participant ID and we will delete your data.

**Data retention:** The data collected will be securely stored and retained for a period of two years after the completion of the project.

**Consent registration:** Since the questionnaire is conducted through an electronic form, you are required to select the option confirming your consent to participate in the study. If desired, you can request a copy of your responses or a signed copy of this consent document from the researchers.

## Rules

- No AI tools: no ChatGPT, Claude, Gemini, Copilot or AI suggestions in your IDE. We're measuring how easy each approach is for a person to use.
- Don't change the tests or `RecordingChatModel`. Only edit the files the task's README mentions.

## 1. Before you start

You need to know basic Java and how to run tests in your IDE. Sections 3 and 4 explain the rest.

1. Install JDK 21 or higher (e.g. from https://adoptium.net/temurin/releases/) and a Java IDE with Maven, like IntelliJ IDEA, Eclipse or VS Code.
2. Download this repo: **Code → Download ZIP**, or `git clone`.
3. Make a participant ID at https://www.uuidgenerator.net/ and keep it.
4. Ask the researcher for your group (A, B, C or D).

The first build downloads about 20 MB, so you need internet once. No real LLM is called, so you don't need an API key or an account.

If the build can't find `promptopus-core`, your Maven `settings.xml` probably has a company mirror (`<mirrorOf>*</mirrorOf>`). Rename that file for a moment and build again.

Questions at any time: write to the researcher at ashraf.hosam.ibrahim@gmail.com.

## 2. Your two tasks

Do them in this order:

| Group | First task | Second task |
|---|---|---|
| A | [`scenario1-plain`](scenario1-plain) | [`scenario2-promptopus`](scenario2-promptopus) |
| B | [`scenario2-plain`](scenario2-plain) | [`scenario1-promptopus`](scenario1-promptopus) |
| C | [`scenario2-promptopus`](scenario2-promptopus) | [`scenario1-plain`](scenario1-plain) |
| D | [`scenario1-promptopus`](scenario1-promptopus) | [`scenario2-plain`](scenario2-plain) |

`-plain` folders use Plain Code (section 3). `-promptopus` folders use Promptopus (section 4).

## 3. Plain Code: LangChain4j basics

Plain Code means LangChain4j alone. If a model needs something different, you write that choice in Java.

**The model.** Your class gets it in the constructor (here `OrderExtractor`; in scenario 2 it's `ReviewAssistant`). In the tests it's a fake model that just records what you send.

```java
public OrderExtractor(ChatModel model) {
    this.model = model;
}
```

**The model's name.** Use it to decide what each model gets, e.g. `if (name.startsWith("..."))`.

```java
String name = model.defaultRequestParameters().modelName();   // e.g. "glm-5.3-flash:cloud"
```

**Sending one text.** It goes to the model as a user message.

```java
String answer = model.chat("some prompt");
```

**System message and user message.** The system message holds the instructions; the user message holds the user's text.

```java
ChatRequest request = ChatRequest.builder()
        .messages(SystemMessage.from("some instructions"), UserMessage.from("some text"))
        .build();
String answer = model.chat(request).aiMessage().text();
```

**Temperature.** 0 gives the most predictable answers. If you don't set it, none is sent.

```java
ChatRequest request = ChatRequest.builder()
        .messages(SystemMessage.from("some instructions"), UserMessage.from("some text"))
        .parameters(ChatRequestParameters.builder().temperature(0.0).build())
        .build();
```

Imports: `SystemMessage` and `UserMessage` are in `dev.langchain4j.data.message`; `ChatRequest` and `ChatRequestParameters` are in `dev.langchain4j.model.chat.request`.

## 4. Promptopus basics

With Promptopus, the prompts live in a JSON file and Promptopus picks the right one by the model's name. Your Java code only says which prompt to use. It takes three steps.

### Step 1: the JSON file

The file is in `src/main/resources`. Each prompt has a `default` that every model gets, and `variants` give some models something else:

```json
{
  "tasks": {
    "greet": {
      "default": {
        "prompt": "Greet the user.",
        "variants": {
          "llama.*": {
            "prompt": "Greet the user in one short sentence.",
            "variants": {
              "llama3.2.*": { "prompt": "Greet the user in one short sentence, without emojis.", "params": { "temperature": 0 } }
            }
          }
        }
      }
    }
  }
}
```

- A prompt's name is its path without `default`: here, `tasks.greet`.
- A variant key is a regex that must match the whole model name (case doesn't matter). `.*` means "anything", so `llama.*` matches every name starting with `llama`. A `.` matches any character, which is fine for model names.
- The first matching key wins, from top to bottom, so put narrower keys first. Here, `llama3.2:3b` gets "…without emojis." with temperature 0, `llama3.1` gets "…in one short sentence.", and `mistral` gets "Greet the user.".
- The chosen part is used as it is. Nothing comes from the parts above it.
- `params` are optional settings sent with the request, like `"temperature": 0`.
- `\n` is a new line.

**Combining prompts:**

- A prompt can include another one with `#@name@#`. The included prompt also gets its own variant for the model.
- A message can name several prompts: `"#@part.one@#\n#@part.two@#"`.
- `params` only come from prompts named in the message, not from included ones. Two named prompts can't set the same param.

### Step 2: wrap the model

In the constructor:

```java
import io.github.ashrafhosam.promptopus.core.PromptRegistry;
import io.github.ashrafhosam.promptopus.core.Promptopus;

this.model = Promptopus.of(PromptRegistry.fromClasspath("my-prompts.json")).chatModel(model);
```

### Step 3: send the prompt's name instead of its text

```java
String answer = model.chat("#@tasks.greet@#\nName: " + userName);
```

A system message works the same way: `SystemMessage.from("#@tasks.greet@#")`.

**If something doesn't work:**

- You see `#@…@#` in the test output: the prompt name is wrong. Check its path in the JSON.
- A model gets the default instead of a variant: no key matched. Check the key against the whole name (`llama3.2.*`, not `llama3.2`).

## 5. How to do each task

1. Read the task's README and section 3 or 4.
2. Open only the task's folder in your IDE, as a Maven project. Keep it where it is: the Promptopus tasks need the `lib` folder next to it.
3. Run the tests (right-click `src/test/java` → *Run tests*, or `mvn test`). At the start one test fails, so a red result or `BUILD FAILURE` is expected. SLF4J warnings are harmless. If you see anything else, write to the researcher.
4. Change the code until all tests pass.
5. Note roughly how long it took.

## 6. When you're done

1. Fill in the questionnaire: https://docs.google.com/forms/d/e/1FAIpQLSe3qsENKT9st33RCsB_0zPMb0TUoQSK9A73McB4cxJFZWMfCw/viewform
2. Email a zip of the whole experiment folder (you can leave out `target` and `.git`) to ashraf.hosam.ibrahim@gmail.com, with your group and participant ID in the subject, e.g. `Group B - 1f0c2a7e-...`.

Thanks for taking part!
