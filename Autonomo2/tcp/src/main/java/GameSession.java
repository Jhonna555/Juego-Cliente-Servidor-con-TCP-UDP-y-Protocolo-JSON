
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class GameSession {

    public static final int GAME_DURATION = 60;
    public static final int REQUIRED_CORRECT = 3;

    private final String playerName;
    private final List<MovieCharacter> characters;

    private final Set<Integer> solvedCharacters;

    // Almacenar intentos y pistas por personaje.
    private final Map<Integer, Integer> characterAttempts;
    private final Map<Integer, Integer> characterHints;

    private int characterIndex;
    private int quoteIndex;
    private int score;

    private long startTime;
    private boolean started;
    private boolean finished;
    private boolean won;

    public GameSession(
            String playerName,
            List<MovieCharacter> characters) {

        if (characters == null
                || characters.size() < REQUIRED_CORRECT) {

            throw new IllegalArgumentException(
                    "Personajes insuficientes");
        }

        this.playerName = playerName;
        this.characters = new ArrayList<>(characters);

        this.solvedCharacters = new HashSet<>();
        this.characterAttempts = new HashMap<>();
        this.characterHints = new HashMap<>();
    }

    // Iniciar una nueva partida.
    public void start() {

        Collections.shuffle(characters);

        solvedCharacters.clear();
        characterAttempts.clear();
        characterHints.clear();

        characterIndex = 0;
        quoteIndex = 0;
        score = 0;

        started = true;
        finished = false;
        won = false;

        startTime = System.nanoTime();
    }

    // Validar una respuesta.
    public boolean guess(String answer) {

        if (!isActive()) {
            return false;
        }

        if (answer == null || answer.isBlank()) {
            return false;
        }

        MovieCharacter current = getCurrentCharacter();

        int id = current.getId();

        if (solvedCharacters.contains(id)) {
            return false;
        }

        int attempts = characterAttempts
                .getOrDefault(id, 0) + 1;

        characterAttempts.put(id, attempts);

        if (!current.matchesAnswer(answer)) {
            return false;
        }

        score += calculatePoints(attempts);

        solvedCharacters.add(id);

        if (solvedCharacters.size() >= REQUIRED_CORRECT) {
            finished = true;
            won = true;
        }

        return true;
    }

    // Calcular puntos segun los intentos.
    public static int calculatePoints(int attempts) {

        return Math.max(
                10,
                100 - 25 * (Math.max(1, attempts) - 1)
        );
    }

    // Mostrar otra frase del mismo personaje.
    public boolean more() {

        if (!isActive() || isCurrentSolved()) {
            return false;
        }

        if (quoteIndex >=
                getCurrentCharacter().getQuotes().size() - 1) {

            return false;
        }

        quoteIndex++;

        characterHints.put(
                getCurrentCharacter().getId(),
                quoteIndex);

        return true;
    }

    // Cambiar a un personaje no resuelto.
    public boolean next() {

        if (!isActive()) {
            return false;
        }

        for (int i = 1; i < characters.size(); i++) {

            int nextIndex =
                    (characterIndex + i) % characters.size();

            MovieCharacter candidate =
                    characters.get(nextIndex);

            if (!solvedCharacters.contains(
                    candidate.getId())) {

                characterIndex = nextIndex;

                // Recuperar la pista anterior.
                quoteIndex = characterHints.getOrDefault(
                        candidate.getId(), 0);

                return true;
            }
        }

        return false;
    }

    // Obtener el tiempo restante.
    public int getRemainingSeconds() {

        if (!started) {
            return GAME_DURATION;
        }

        long elapsed = System.nanoTime() - startTime;

        long remaining =
                TimeUnit.SECONDS.toNanos(GAME_DURATION)
                - elapsed;

        if (remaining <= 0) {

            if (!finished) {
                finished = true;
                won = false;
            }

            return 0;
        }

        return (int) (
                (remaining + 999_999_999L)
                / 1_000_000_000L
        );
    }

    public boolean isActive() {

        return started
                && !finished
                && getRemainingSeconds() > 0;
    }

    public boolean isFinished() {

        getRemainingSeconds();

        return finished;
    }

    public boolean isWon() {

        return won;
    }

    public boolean isCurrentSolved() {

        return solvedCharacters.contains(
                getCurrentCharacter().getId());
    }

    public MovieCharacter getCurrentCharacter() {

        return characters.get(characterIndex);
    }

    public String getCurrentQuote() {

        return getCurrentCharacter().getQuote(quoteIndex);
    }

    public String getPlayerName() {

        return playerName;
    }

    public int getScore() {

        return score;
    }

    public int getCorrectAnswers() {

        return solvedCharacters.size();
    }

    public int getAttempts() {

        return characterAttempts.getOrDefault(
                getCurrentCharacter().getId(), 0);
    }

    public int getQuoteNumber() {

        return quoteIndex + 1;
    }
}
