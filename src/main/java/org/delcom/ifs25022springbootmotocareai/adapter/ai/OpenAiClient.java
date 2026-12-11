package org.delcom.ifs25022springbootmotocareai.adapter.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.delcom.ifs25022springbootmotocareai.domain.exception.DomainException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class OpenAiClient {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final HttpClient http;
    private final String endpoint;
    private final String key;
    private final String model;

    public OpenAiClient(HttpClient http, String endpoint, String key, String model) {
        this.http = http;
        this.endpoint = endpoint;
        this.key = key;
        this.model = model;
    }

    /** Mengirim prompt dan mengembalikan isi jawaban sebagai JSON. */
    public JsonNode completeJson(String systemPrompt, String userPrompt) throws DomainException {
        String body = MAPPER.writeValueAsString(Map.of("model", model, "messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt))));
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint + "/chat/completions"))
                    .timeout(Duration.ofSeconds(60))
                    .header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new DomainException("Layanan AI gagal (HTTP " + response.statusCode() + ")");
            }
            String content = MAPPER.readTree(response.body())
                    .path("choices").path(0).path("message").path("content").asString("");
            return MAPPER.readTree(content.strip().replaceAll("^```[a-zA-Z]*|```$", ""));
        } catch (JacksonException | IllegalArgumentException e) {
            throw new DomainException("Respons atau konfigurasi AI tidak valid", e);
        } catch (IOException e) {
            throw new DomainException("Tidak dapat terhubung ke layanan AI", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan AI dibatalkan", e);
        }
    }
}
