
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Leaderboard {

    private static final int MAX_RESULTS = 10;

    private static final Gson GSON =
            new GsonBuilder()
                    .setPrettyPrinting()
                    .create();

    private final Path file;
    private final List<Entry> entries;

    // Representa el resultado de una partida.
    public record Entry(
            String name,
            int score,
            int correctAnswers,
            boolean won,
            String date
    ) {
    }

    // Constructor del marcador principal.
    public Leaderboard() throws IOException {

        this(Path.of("data", "leaderboard.json"));
    }

    // Constructor que permite utilizar otro archivo.
    public Leaderboard(Path file) throws IOException {

        this.file = file.toAbsolutePath();
        this.entries = new ArrayList<>();

        load();
    }

    // Cargar los resultados almacenados.
    private void load() throws IOException {

        if (!Files.exists(file)) {
            save();
            return;
        }

        Type listType = new TypeToken<
                List<Entry>>() {}.getType();

        try (Reader reader = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {

            List<Entry> savedEntries =
                    GSON.fromJson(reader, listType);

            if (savedEntries != null) {
                entries.addAll(savedEntries);
            }
        }

        System.out.println(
                "Resultados cargados: " + entries.size());
    }

    // Registrar el resultado de una partida.
    public synchronized void addResult(
            String name,
            int score,
            int correctAnswers,
            boolean won) throws IOException {

        Entry entry = new Entry(
                name,
                score,
                correctAnswers,
                won,
                Instant.now().toString()
        );

        entries.add(entry);

        try {
            save();
        } catch (IOException e) {
            entries.remove(entries.size() - 1);
            throw e;
        }

        System.out.println(
                "Resultado guardado: "
                + name
                + " | Puntos: "
                + score
        );
    }

    // Guardar los resultados en el archivo JSON.
    private void save() throws IOException {

        Files.createDirectories(file.getParent());

        Path temporary = Files.createTempFile(
                file.getParent(), "leaderboard-", ".tmp");

        try {

            Files.writeString(
                    temporary,
                    GSON.toJson(entries),
                    StandardCharsets.UTF_8
            );

            try {
                Files.move(
                        temporary,
                        file,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                        temporary,
                        file,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    // Obtener las diez mejores puntuaciones.
    public synchronized List<Entry> getTopResults() {

        return entries.stream()
                .sorted(
                    Comparator.comparingInt(Entry::score)
                        .reversed()
                        .thenComparing(
                            Comparator.comparingInt(
                                Entry::correctAnswers)
                                .reversed())
                )
                .limit(MAX_RESULTS)
                .toList();
    }

    // Convertir el marcador a JSON para enviarlo al cliente.
    public synchronized JsonArray toJson() {

        return GSON.toJsonTree(
                getTopResults()).getAsJsonArray();
    }

    // Obtener la cantidad total de partidas registradas.
    public synchronized int getTotalGames() {

        return entries.size();
    }

    // Prueba independiente del marcador persistente.
    public static void main(String[] args)
            throws IOException {

        Path directory =
                Files.createTempDirectory("leaderboard-test");

        Path testFile =
                directory.resolve("leaderboard.json");

        try {

            Leaderboard board =
                    new Leaderboard(testFile);

            board.addResult("Jhonnatan", 300, 3, true);
            board.addResult("Jugador 2", 175, 3, true);
            board.addResult("Jugador 3", 75, 1, false);

            System.out.println("\n=== LEADERBOARD ===");

            int position = 1;

            for (Entry entry : board.getTopResults()) {

                System.out.printf(
                        "%d. %s | %d puntos | %d aciertos | %s%n",
                        position++,
                        entry.name(),
                        entry.score(),
                        entry.correctAnswers(),
                        entry.won() ? "Victoria" : "Derrota"
                );
            }

            // Crear otra instancia para verificar persistencia.
            Leaderboard reloaded =
                    new Leaderboard(testFile);

            if (reloaded.getTotalGames() != 3
                    || reloaded.getTopResults()
                        .get(0).score() != 300) {

                throw new IllegalStateException(
                        "Error en la prueba de persistencia");
            }

            System.out.println(
                    "\nResultados recuperados: "
                    + reloaded.getTotalGames());

            System.out.println(
                    "Persistencia validada correctamente.");

        } finally {

            Files.deleteIfExists(testFile);
            Files.deleteIfExists(directory);
        }
    }
}
