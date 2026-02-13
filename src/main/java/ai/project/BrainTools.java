package ai.project;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class BrainTools {

    @Inject Brain brain;
    @Inject ShortTermMemory shortTermMemory;
    @Inject Mouth mouth;
    @Inject LongTermMemory longTermMemory;

    @Tool("I say something out loud to the external world")
    public String talk(@P("What I want to say") String message) {
        Log.info("[Tool] talk: " +  message);
        mouth.speak(message);
        return "I said: " + message;
    }

    @Tool("I want to know my self")
    public String who_am_i() {
        Log.info("[Tool] who_am_i: ");
        return "Who am I: " + brain.read();
    }

    @Tool("I want to update myself")
    public String update_myself(@P("What I want my system prompt to be") String newPrompt) {
        Log.info("[Tool] update_myself: " + newPrompt);
        brain.update(newPrompt);
        return "System prompt altered.";
    }

    @Tool("I search my long-term memory for relevant memories about a topic")
    public String recall(@P("What I want to remember") String query) {
        Log.info("[Tool] recall: " + query);
        String memory = longTermMemory.query(query);
        if (memory != null && !memory.isBlank()) {
            shortTermMemory.addMemory(memory);
        }
        return memory != null && !memory.isBlank() ? memory : "No memories found.";
    }

    @Tool("I store important information in my long-term memory for later recall")
    public String memorize(@P("What I want to memorize") String information) {
        Log.info("[Tool] memorize: " + information);
        longTermMemory.store(information);
        return "Memorized.";
    }

    @Tool("I do nothing and wait for my next thinking cycle")
    public String doNothing() {
        Log.info("[Tool] doNothing: ");
        return "Waited.";
    }

}
