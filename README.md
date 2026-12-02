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

1. Install JDK 21 or higher (e.g. from https://adoptium.net/temurin/releases/) and a Java IDE with Maven, like IntelliJ IDEA, Eclipse or VS Code. Make sure the IDE uses JDK 21 or higher for these projects. If you run Maven from a terminal, `mvn -version` must show Java 21 or higher.
2. Let your IDE build and run the tests with Maven. Some IDEs use their own build by default, and then the Promptopus tasks may not build and their tests won't run. If your IDE has a setting for this, turn it on. For example, in IntelliJ IDEA: *Settings → Build, Execution, Deployment → Build Tools → Maven → Runner*, tick **Delegate IDE build/run actions to Maven**.
3. Download this repo: **Code → Download ZIP**, or `git clone`.
4. Make a participant ID at https://www.uuidgenerator.net/ and keep it.
5. Ask the researcher for your group (A, B, C or D).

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

LangChain4j is a Java library for talking to LLMs. You send the model a request made of messages, and it answers. There are two kinds of message:

- **System message:** instructions from the app's developer, e.g. "Reply with a JSON object only."
- **User message:** the text that comes from the app's user, e.g. a customer's review.

`model.chat("some text")` is a shortcut: it sends the whole text as one user message, with no system message.

Scenario 1 sends a system message and a user message. Scenario 2 sends one text with `model.chat(...)`. In each task, keep the kind of message the code already uses.

**The model.** Your class gets it in the constructor (here `OrderExtractor`; in scenario 2 it's `ReviewAssistant`). In the tests it's a fake model that just records what you send.

```java
public OrderExtractor(ChatModel model) {
    this.model = model;
}
```

**The model's name, and an if/else.** Read the name, then use an if/else to decide what each model gets:

```java
String name = model.defaultRequestParameters().modelName();   // e.g. "llama3.2:3b"

if (name.startsWith("llama")) {
    // what llama models get
} else {
    // what all other models get
}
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
          "llama3.2.*": { "prompt": "Greet the user in one short sentence, without emojis.", "params": { "temperature": 0 } },
          "llama.*": { "prompt": "Greet the user in one short sentence." }
        }
      }
    }
  }
}
```

- A prompt's name is its path without `default`: here, `tasks.greet`.
- The first matching key wins, from top to bottom, so put narrower keys first. Here, `llama3.2:3b` gets "…without emojis." with temperature 0, `llama3.1` gets "…in one short sentence.", and `mistral` gets "Greet the user.".
- A variant replaces the default. Nothing is added from the default.
- `params` are optional settings sent with the request, like `"temperature": 0`.
- `\n` is a new line.

#### How a variant key matches a model name

A variant key is a *regex* (a text pattern). It must match the **whole** model name. Case doesn't matter.

- `.` means any one character.
- `.*` means any text, or nothing.
- So to match every name that starts with some text, write that text followed by `.*`.
- A `*` on its own is **not** a wildcard like in file names. Always write `.*`.

| Key | Matches | Doesn't match |
|---|---|---|
| `llama.*` | `llama3.2`, `llama3.2:3b`, `llama3.1:8b` | `codellama:7b` (it doesn't start with `llama`) |
| `llama3.2.*` | `llama3.2`, `llama3.2:3b` | `llama3.1:8b` |
| `llama3.2` | only `llama3.2` | `llama3.2:3b` (the whole name must match) |
| `llama*` | `llama`, but no name with a version | `llama3.2`, `llama3.2:3b` (`*` alone is not a wildcard) |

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
- A model gets the default instead of a variant: no key matched. Check the key against the whole name, and use `.*`, not `*` (`llama3.2.*`, not `llama3.2` or `llama3.2*`).

## 5. How to do each task

**Time each task on its own:** start when you open the task's README (step 1), and stop when all its tests pass (step 4). Reading section 3 or 4 counts. The setup in section 1 and the first build's download don't.

1. Read the task's README and section 3 or 4.
2. Open only the task's folder in your IDE, as a Maven project. Keep it where it is: the Promptopus tasks need the `lib` folder next to it.
3. Run the tests (right-click `src/test/java` → *Run tests*, or `mvn clean test`). At the start one test fails, so a red result or `BUILD FAILURE` is expected. SLF4J warnings are harmless. If the tests can't be found or don't run, check your IDE's build setting ([section 1](#1-before-you-start), step 2), or run `mvn clean test` in the task's folder. If you see anything else, write to the researcher.
4. Change the code until all tests pass.
5. Write down the minutes. The form asks for them.

## 6. When you're done

1. Fill in the questionnaire: https://docs.google.com/forms/d/e/1FAIpQLSe3qsENKT9st33RCsB_0zPMb0TUoQSK9A73McB4cxJFZWMfCw/viewform
2. Email a zip of the whole experiment folder (you can leave out `target` and `.git`) to ashraf.hosam.ibrahim@gmail.com, with your group and participant ID in the subject, e.g. `Group B - 1f0c2a7e-...`.

Thanks for taking part!
