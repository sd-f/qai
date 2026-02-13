package ai.project;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

@ApplicationScoped
public class LongTermMemory {

    private static final Path STORE_FILE = Path.of("ai", "long_term_memory.json");

    @Inject
    Llm llm;

    private InMemoryEmbeddingStore<TextSegment> store;

    void onStartup(@Observes StartupEvent event) {
        if (Files.exists(STORE_FILE)) {
            store = InMemoryEmbeddingStore.fromFile(STORE_FILE);
            Log.info("LongTermMemory: Loading from " + STORE_FILE);
        } else {
            store = new InMemoryEmbeddingStore<>();
            Log.info("LongTermMemory: Initialized.");
        }
    }

    public void store(String information) {
        if (information == null || information.isBlank()) return;
        var embedding = new Embedding(llm.embed(information));
        store.add(embedding, TextSegment.from(information));
        store.serializeToFile(STORE_FILE);
        Log.info("LongTermMemory: Saved.");
    }

    public String query(String question) {
        if (question == null || question.isBlank()) return "";
        var embedding = new Embedding(llm.embed(question));
        var request = EmbeddingSearchRequest.builder()
                .queryEmbedding(embedding)
                .maxResults(3)
                .build();
        return store.search(request).matches().stream()
                .map(match -> match.embedded().text())
                .collect(Collectors.joining("\n"));
    }

}
