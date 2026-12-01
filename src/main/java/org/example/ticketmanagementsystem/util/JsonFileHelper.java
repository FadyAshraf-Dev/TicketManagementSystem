package org.example.ticketmanagementsystem.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import org.example.ticketmanagementsystem.model.Ticket;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles reading/writing Ticket lists to a JSON file on disk using Gson.
 * Pure persistence only — no queue ordering logic lives here.
 */
public class JsonFileHelper {

    private final Path filePath;
    private final Gson gson;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public JsonFileHelper(String fileName) {
        this.filePath = Paths.get(fileName);
        this.gson = buildGson();
    }

    public JsonFileHelper(Path filePath) {
        this.filePath = filePath;
        this.gson = buildGson();
    }

    private Gson buildGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonSerializer<LocalDateTime>) (src, type, ctx) ->
                                new JsonPrimitive(src.format(DATE_FORMAT)))
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonDeserializer<LocalDateTime>) (json, type, ctx) ->
                                LocalDateTime.parse(json.getAsString(), DATE_FORMAT))
                .create();
    }

    public void ensureFileExists() throws IOException {
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }
        if (!Files.exists(filePath)) {
            writeTickets(new ArrayList<>());
        }
    }

    public synchronized void writeTickets(List<Ticket> tickets) throws IOException {
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }
        try (Writer writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {
            gson.toJson(tickets, writer);
        }
    }

    public synchronized List<Ticket> readTickets() throws IOException {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            Type listType = new TypeToken<List<Ticket>>() {}.getType();
            List<Ticket> tickets = gson.fromJson(reader, listType);
            return tickets != null ? tickets : new ArrayList<>();
        }
    }

    public Path getFilePath() {
        return filePath;
    }
}
