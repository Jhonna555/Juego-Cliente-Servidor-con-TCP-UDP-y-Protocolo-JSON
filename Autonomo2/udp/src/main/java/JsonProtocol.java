
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;
import com.google.gson.GsonBuilder;

public final class JsonProtocol {

    private static final Gson GSON = new GsonBuilder()
            .setStrictness(Strictness.STRICT)
            .create();

    private JsonProtocol() {
    }

    // Crear un mensaje JSON con tipo y contenido.
    public static String createMessage(
            String type, JsonObject payload) {

        JsonObject message = new JsonObject();

        message.addProperty("type", type);

        message.add("payload",
                payload == null
                        ? new JsonObject()
                        : payload);

        return GSON.toJson(message);
    }

    // Crear un mensaje sin contenido adicional.
    public static String createMessage(String type) {
        return createMessage(type, new JsonObject());
    }

    // Interpretar y validar un mensaje recibido.
    public static JsonObject parseMessage(String json) {

        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException(
                    "El mensaje esta vacio");
        }

        JsonObject message = GSON.fromJson(
                json, JsonObject.class);

        if (message == null
                || !message.has("type")
                || !message.get("type").isJsonPrimitive()
                || !message.getAsJsonPrimitive("type").isString()
                || message.get("type").getAsString().isBlank()) {

            throw new IllegalArgumentException(
                    "El mensaje no tiene un tipo valido");
        }

        if (!message.has("payload")
                || !message.get("payload").isJsonObject()) {

            throw new IllegalArgumentException(
                    "El payload debe ser un objeto JSON");
        }

        return message;
    }

    // Obtener el tipo de mensaje.
    public static String getType(JsonObject message) {
        return message.get("type").getAsString();
    }

    // Obtener el contenido del mensaje.
    public static JsonObject getPayload(
            JsonObject message) {

        return message.getAsJsonObject("payload");
    }

    // Crear un mensaje de error.
    public static String createError(
            String code, String description) {

        JsonObject payload = new JsonObject();

        payload.addProperty("code", code);
        payload.addProperty("message", description);

        return createMessage("error", payload);
    }
}
