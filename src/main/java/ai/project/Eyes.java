package ai.project;

import ai.project.services.FileService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.nio.file.Path;

@ApplicationScoped
public class Eyes {

    private static final Path EYES = Path.of("ai", "EYES.md");

    @Inject FileService file;

    public String readEyes() {
        return file.read(EYES);
    }

    public void clearEyes() {
        file.clearFile(EYES);
    }

}
