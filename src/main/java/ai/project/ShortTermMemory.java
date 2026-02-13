package ai.project;

import ai.project.services.FileService;
import ai.project.services.ProtocolService;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@ApplicationScoped
public class ShortTermMemory {


    private static final Path SHORT_TERM_MEMORY = Path.of("ai", "SHORT_TERM_MEMORY.md");
    private static final Path LONG_TERM_STORE_SYSTEM_PROMPT = Path.of("doc", "LONG_TERM_STORE_SYSTEM_PROMPT.md");
    private static final int MAX_LENGTH = 10_000;
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Inject Llm llm;
    @Inject LongTermMemory longTermMemory;
    @Inject FileService fileService;

    public String read() {
        return fileService.read(SHORT_TERM_MEMORY);
    }

    public void addPerception(String content) {
        append("IMPORTANT SENSORY INPUT: I saw:", content);
    }

    public void addThoughts(String content) {
        append("I thought:", content);
    }

    public void addExclamation(String content) {
        append("I said:", content);
    }

    public void addMemory(String content) {
        append("I remember:", content);
    }

    private void append(String source, String text) {
        if (text == null || text.isBlank()) return;
        var current = read();
        var entry = "\n### At [%s] %s\n\n%s\n".formatted(TIMESTAMP.format(LocalDateTime.now()), source, text);
        fileService.writeStringToFile(SHORT_TERM_MEMORY, current + entry);
        archiveIfNeeded();
    }

    void archiveIfNeeded() {
        var content = read();
        if (content.length() <= MAX_LENGTH) return;

        int splitAt = content.indexOf("\n### ", content.length() / 2);
        if (splitAt < 0) return;

        var oldPart = content.substring(0, splitAt);

        var summary = llm.callLLM(fileService.read(LONG_TERM_STORE_SYSTEM_PROMPT) + oldPart,
                "*compress*");
        longTermMemory.store(summary);

        var archiveTs = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now());
        var archive = Path.of("ai", "SHORT_TERM_MEMORY_" + archiveTs + ".md");
        fileService.writeStringToFile(archive, oldPart);
        fileService.writeStringToFile(SHORT_TERM_MEMORY, content.substring(splitAt + 1));
        Log.info("Short Term Memory: Archived to " + archive);
    }

}
