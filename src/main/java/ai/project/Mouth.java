package ai.project;

import ai.project.services.FileService;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@ApplicationScoped
public class Mouth {

    private static final Path MOUTH = Path.of("ai", "MOUTH.md");

    @Inject FileService fileService;

    public void speak(String output) {
        if (output == null || output.isBlank()) return;
        fileService.writeStringToFile(MOUTH, output);

    }

    public void clear() {
        fileService.writeStringToFile(MOUTH, "");
    }

}
