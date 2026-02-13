package ai.project;

import dev.langchain4j.model.embedding.EmbeddingModel;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class Llm {

    @Inject LlmInterface llmService;
    @Inject EmbeddingModel embeddingModel;

    public String callLLM(String systemMessage, String userMessage) {
        return llmService.callLLM(systemMessage, userMessage);
    }

    public float[] embed(String text) {
        if (text == null || text.isBlank()) return new float[0];
        return embeddingModel.embed(text).content().vector();
    }

}
