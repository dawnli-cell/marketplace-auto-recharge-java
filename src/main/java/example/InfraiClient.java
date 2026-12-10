package example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class InfraiClient {
    public static final String AUTORECHARGE_CAPABILITY = "infrai.account.autorecharge.configure";
    private static final String BASE_URL = "https://api.infrai.cc/v1";
    private final String key;
    private final HttpClient http;

    public InfraiClient(String key) {
        if (key == null || key.isBlank()) throw new IllegalArgumentException("INFRAI_API_KEY is required");
        this.key = key;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String configureAutorecharge(String triggerBalance, String rechargeAmount) {
        return request("PUT", "/account/autorecharge/configure",
                "{\"trigger_balance\":" + triggerBalance + ",\"recharge_amount\":" + rechargeAmount + "}");
    }

    public String configureAutorecharge(java.math.BigDecimal trigger, java.math.BigDecimal amount) {
        return configureAutorecharge(trigger.toPlainString(), amount.toPlainString());
    }

    public String sendEmail(String to, String subject, String body) {
        return request("POST", "/email/send", json(to, subject, body));
    }

    private String json(String to, String subject, String body) {
        return "{\"to\":\"" + escape(to) + "\",\"subject\":\"" + escape(subject)
                + "\",\"body\":\"" + escape(body) + "\"}";
    }

    private String escape(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }

    private String request(String method, String path, String body) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                    .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (!envelope.contains("\"ok\":true")) throw new IllegalStateException(error(envelope));
            return envelope;
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Infrai request failed", e);
        }
    }

    private String error(String envelope) {
        Matcher matcher = Pattern.compile("\\\"message\\\"\\s*:\\s*\\\"([^\\\"]+)").matcher(envelope);
        return matcher.find() ? matcher.group(1) : "Infrai request rejected";
    }

    // The same key is used by account.autorecharge.configure and email.send.
    public static InfraiClient fromEnvironment() { return new InfraiClient(System.getenv("INFRAI_API_KEY")); }
}
