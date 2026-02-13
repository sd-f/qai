package ai.project;

import ai.project.services.FileService;
import ai.project.services.ProtocolService;
import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@ApplicationScoped
public class Brain {

    private static final Path MY_SELF = Path.of("ai", "MYSELF.md");
    private static final Path INITIAL_SYSTEM_PROMPT = Path.of("doc", "INITIAL_SYSTEM_PROMPT.md");
    private static final Path CRITICAL_SYSTEM_PROMPT = Path.of("doc", "CRITICAL_SYSTEM_PROMPT.md");

    private String criticalSystemPrompt;

    @Inject Llm llm;
    @Inject Eyes eyes;
    @Inject ShortTermMemory shortTermMemory;
    @Inject FileService fileService;

    public void start(@Observes StartupEvent startupEvent) {
        criticalSystemPrompt = fileService.read(CRITICAL_SYSTEM_PROMPT);
        if (!Files.exists(MY_SELF)) {
            fileService.writeStringToFile(MY_SELF, fileService.read(INITIAL_SYSTEM_PROMPT));
        }
    }

    /**
     * Scheduled thinking loop. See doc/software/INNER_LOOP.md
     */
    @Scheduled(every = "{thinking.every}", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    public void thinking() {
        String perception = eyes.readEyes();
        if (perception != null && !perception.isBlank()) {
            shortTermMemory.addPerception(perception);
            eyes.clearEyes();
        }

        String mySelf = read();
        String memory = shortTermMemory.read();

        // constructing system prompt from critical and short-term memory
        String thinkingPrompt = criticalSystemPrompt + "\n\n"
                + mySelf
                + "\n=== My short-term memory:\n\n"
                + memory;

        try {

            String thoughts = llm.callLLM(thinkingPrompt, "*inner impulse*");
            if (thoughts != null && !thoughts.isBlank()) {
                shortTermMemory.addThoughts(thoughts);
            }
        } catch (Exception e) {
            Log.error(e.getMessage());
        }
    }

    // TODO find a better method name, reading from brain sounds weird
    public String read() {
        return fileService.read(MY_SELF);
    }

    public void update(String newPrompt) {
        fileService.writeStringToFile(MY_SELF, newPrompt);
    }
}
