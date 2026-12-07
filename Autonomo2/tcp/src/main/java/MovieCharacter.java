
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

public class MovieCharacter {

    private int id;
    private String name;
    private String movie;
    private List<String> aliases;
    private String image;
    private List<String> quotes;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getMovie() {
        return movie;
    }

    public List<String> getAliases() {
        return aliases;
    }

    public String getImage() {
        return image;
    }

    public List<String> getQuotes() {
        return quotes;
    }

    public String getQuote(int index) {
        return quotes.get(index);
    }

    public boolean matchesAnswer(String answer) {

        if (answer == null || answer.isBlank()) {
            return false;
        }

        String normalizedAnswer = normalize(answer);

        if (normalize(name).equals(normalizedAnswer)) {
            return true;
        }

        if (aliases != null) {
            for (String alias : aliases) {
                if (normalize(alias).equals(normalizedAnswer)) {
                    return true;
                }
            }
        }

        return false;
    }

    private String normalize(String text) {

        return Normalizer
                .normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }
}
