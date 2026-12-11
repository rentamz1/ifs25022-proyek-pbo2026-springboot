package org.delcom.ifs25022springbootmotocareai.adapter;

import static org.delcom.ifs25022springbootmotocareai.TestData.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import org.delcom.ifs25022springbootmotocareai.adapter.ai.*;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Motorcycle;
import org.delcom.ifs25022springbootmotocareai.domain.exception.DomainException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class AiAdapterTest {

    private final HttpClient http = mock(HttpClient.class);
    private final OpenAiClient client = new OpenAiClient(http, "http://ai.test", "k", "m");

    @SuppressWarnings("unchecked")
    private void reply(int status, String content) throws Exception {
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(status);
        when(response.body()).thenReturn(JsonMapper.builder().build().writeValueAsString(
                Map.of("choices", List.of(Map.of("message", Map.of("content", content))))));
        when(http.<String>send(any(), any())).thenReturn(response);
    }

    @Test
    void parsesServiceItems() throws Exception {
        reply(200, "```json\n[{\"partCode\":\"BUSI\",\"cost\":20000},{\"partCode\":\"X\"}]```");
        assertEquals(20000, new OpenAiServiceParserAdapter(client).parse("busi").getFirst().cost());
        reply(200, "{}");
        assertThrows(DomainException.class, () -> new OpenAiServiceParserAdapter(client).parse("x"));
    }

    @Test
    void parsesDiagnosis() throws Exception {
        Motorcycle bike = new Motorcycle(1, 1, "A", "B", 2025, 1000, null, NOW);
        OpenAiMechanicAdvisorAdapter advisor = new OpenAiMechanicAdvisorAdapter(client);
        reply(200, """
                {"analisisKerusakan":"aus","bestPickSparepart":{"name":"A"},
                "alternatifSparepart":[{"name":"B"},{"name":""},{"name":"C"}]}""");
        assertEquals(2, advisor.diagnose(bike,
                List.of(record(1, 1, "BUSI", 900, TODAY, TODAY, true)), "x").alternatifSparepart().size());
        for (String incomplete : List.of("{}",
                "{\"analisisKerusakan\":\"a\"}",
                "{\"analisisKerusakan\":\"a\",\"bestPickSparepart\":{\"name\":\"A\"}}")) {
            reply(200, incomplete);
            assertThrows(DomainException.class, () -> advisor.diagnose(bike, List.of(), "x"));
        }
    }

    @Test
    void reportsFailures() throws Exception {
        reply(500, "[]");
        assertThrows(DomainException.class, () -> client.completeJson("s", "u"));
        reply(200, "bukan json {");
        assertThrows(DomainException.class, () -> client.completeJson("s", "u"));
        assertThrows(DomainException.class,
                () -> new OpenAiClient(http, "bukan url", "k", "m").completeJson("s", "u"));
        doThrow(new IOException()).when(http).send(any(), any());
        assertThrows(DomainException.class, () -> client.completeJson("s", "u"));
        doThrow(new InterruptedException()).when(http).send(any(), any());
        assertThrows(DomainException.class, () -> client.completeJson("s", "u"));
        assertTrue(Thread.interrupted());
    }

    @Test
    void reportsMissingAiConfigurationBeforeMakingRequest() {
        for (OpenAiClient unconfigured : List.of(
                new OpenAiClient(http, null, "k", "m"),
                new OpenAiClient(http, "http://ai.test", "", "m"),
                new OpenAiClient(http, "http://ai.test", "k", " "),
                new OpenAiClient(http, "http://ai.test", "your-api-key", "m"),
                new OpenAiClient(http, "http://ai.test", "ISI_API_KEY_ANDA", "m"),
                new OpenAiClient(http, "http://ai.test", "k", "your-model"),
                new OpenAiClient(http, "http://ai.test", "k", "isi_nama_model"))) {
            DomainException error = assertThrows(DomainException.class,
                    () -> unconfigured.completeJson("s", "u"));
            assertTrue(error.getMessage().contains("OPENAI_KEY"));
        }
        verifyNoInteractions(http);
    }

    @Test
    void stubs() {
        assertEquals("OLI_MESIN", new InMemoryServiceParserAiService().parse("x").getFirst().partCode());
        assertEquals("CVT", new InMemoryMechanicAdvisorAiService().diagnose(null, List.of(), "x")
                .komponenTerkait());
    }
}
