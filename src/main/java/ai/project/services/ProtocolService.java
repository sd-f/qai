package ai.project.services;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@ApplicationScoped
public class ProtocolService {

    private static final Path PROTOCOL = Path.of("ai", "PROTOCOL.md");

    private static final int MAX_LENGTH = 10_000;
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Inject FileService fileService;

    public void append(String source, String text) {
        if (text == null || text.isBlank()) return;
        var current = fileService.read(PROTOCOL);
        var entry = "\n### [%s] %s\n\n%s\n".formatted(source, TIMESTAMP.format(LocalDateTime.now()), text);
        // TODO append only
        fileService.writeStringToFile(PROTOCOL, current + entry);
        Log.info(entry);
        archiveIfNeeded();

    }

    void archiveIfNeeded() {
        var content = fileService.read(PROTOCOL);
        if (content.length() <= MAX_LENGTH) return;

        int splitAt = content.indexOf("\n### ", content.length() / 2);
        if (splitAt < 0) return;

        var oldPart = content.substring(0, splitAt);
        var archiveTs = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now());
        var archive = Path.of("ai", "PROTOCOL_" + archiveTs + ".md");
        fileService.writeStringToFile(archive,  oldPart);
        fileService.writeStringToFile(PROTOCOL,  content.substring(splitAt + 1));
        Log.info(PROTOCOL + ": Archived to " + archive);
    }

}
