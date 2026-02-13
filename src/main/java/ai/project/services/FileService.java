package ai.project.services;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@ApplicationScoped
public class FileService {

    public String read(Path fileName) {
        try {
            if (!Files.exists(fileName)) {
                Files.createFile(fileName);
            }
            return Files.readString(fileName);
        } catch (IOException e) {
            Log.error("Error reading file " + fileName, e);
            return "";
        }
    }

    public void writeStringToFile(Path fileName, String content) {
        try {
            Files.writeString(fileName, content);
        } catch (IOException e) {
            Log.error("Error writing to file " + fileName, e);
        }
    }

    public void clearFile(Path fileName) {
        try {
            Files.writeString(fileName, "");
        } catch (IOException e) {
            Log.error("Error clearing file " + fileName, e);
        }
    }
}
