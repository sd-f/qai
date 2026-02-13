package ai.project;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkiverse.langchain4j.ToolBox;

@RegisterAiService
public interface LlmInterface {

    @ToolBox(BrainTools.class)
    @SystemMessage("{systemMessage}")
    @UserMessage("{userMessage}")
    String callLLM(String systemMessage, String userMessage);

}
