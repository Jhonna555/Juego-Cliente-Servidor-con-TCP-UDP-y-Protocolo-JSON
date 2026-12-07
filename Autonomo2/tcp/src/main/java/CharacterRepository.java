
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CharacterRepository {

    private final List<MovieCharacter> characters;

    public CharacterRepository() throws IOException {

        Path file = Path.of("data", "characters.json");

        if (!Files.isRegularFile(file)) {
            throw new IOException(
                    "No se encontro characters.json");
        }

        Gson gson = new Gson();

        Type listType = new TypeToken<
                List<MovieCharacter>>() {}.getType();

        try (Reader reader = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {

            characters = gson.fromJson(reader, listType);
        }

        validateCharacters();

        System.out.println(
                "Personajes cargados: " + characters.size());
    }

    private void validateCharacters() throws IOException {

        if (characters == null || characters.size() < 3) {
            throw new IOException(
                    "Se necesitan al menos tres personajes");
        }

        for (MovieCharacter character : characters) {

            if (character == null
                    || character.getName() == null
                    || character.getName().isBlank()) {

                throw new IOException(
                        "Personaje sin nombre valido");
            }

            if (character.getQuotes() == null
                    || character.getQuotes().size() != 4
                    || character.getQuotes().stream()
                        .anyMatch(q -> q == null || q.isBlank())) {

                throw new IOException(
                        character.getName()
                        + " debe tener cuatro frases validas");
            }

            if (character.getImage() == null
                    || character.getImage().isBlank()
                    || !Files.isRegularFile(
                        Path.of(character.getImage()))) {

                throw new IOException(
                        "Imagen no encontrada para "
                        + character.getName());
            }
        }
    }

    public List<MovieCharacter> getCharacters() {

        return new ArrayList<>(characters);
    }

    public List<MovieCharacter> getShuffledCharacters() {

        List<MovieCharacter> shuffled =
                new ArrayList<>(characters);

        Collections.shuffle(shuffled);

        return shuffled;
    }

    public static void main(String[] args)
            throws IOException {

        CharacterRepository repository =
                new CharacterRepository();

        for (MovieCharacter character :
                repository.getCharacters()) {

            System.out.println(
                    character.getName()
                    + " | Frases: "
                    + character.getQuotes().size()
                    + " | Imagen: "
                    + character.getImage());
        }

        System.out.println(
                "Catalogo de personajes validado correctamente.");
    }
}
