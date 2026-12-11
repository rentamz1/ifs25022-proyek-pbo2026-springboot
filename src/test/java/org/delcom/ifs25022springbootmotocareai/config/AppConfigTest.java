package org.delcom.ifs25022springbootmotocareai.config;

import static org.delcom.ifs25022springbootmotocareai.TestData.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import jakarta.servlet.http.HttpServletResponse;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

class AppConfigTest {

    @TempDir
    Path dir;

    @Test
    void wiresAllBeans() throws Exception {
        AppConfig config = new AppConfig();
        var source = h2();
        var clock = config.clock();
        assertEquals("Asia/Jakarta", clock.getZone().getId());
        var users = config.userRepository(source);
        var bikes = config.motorcycleRepository(source);
        var records = config.serviceRecordRepository(source);
        var notes = config.notificationRepository(source);
        var hasher = config.passwordHasher();
        var client = config.openAiClient("http://localhost", "k", "m");
        var parserAi = config.serviceParserAiService(client);
        var advisorAi = config.mechanicAdvisorAiService(client);
        var broadcaster = config.notificationBroadcaster();
        var auth = config.authUseCase(users, hasher);
        assertNotNull(config.userUseCase(users, hasher));
        var garage = config.motorcycleUseCase(bikes, records, clock);
        var services = config.serviceRecordUseCase(records, bikes, garage, clock);
        var reminders = config.reminderUseCase(records, bikes, notes, broadcaster, clock);
        assertNotNull(config.serviceParserUseCase(parserAi, garage, services, clock));
        assertNotNull(config.mechanicAdvisorUseCase(advisorAi, garage, services));
        var samples = config.sampleDataUseCase(garage, services, clock);
        assertNotNull(config.maintenanceSchedulerService(reminders));
        assertNotNull(config.motoCarePresenter());
        assertNotNull(config.systemHealthDonutSvg());

        config.seedData(auth, samples, "admin", "admin").run(new DefaultApplicationArguments());
        assertEquals(1, bikes.findAll().size());

        var storage = config.fileStorage(dir.toString());
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class, RETURNS_DEEP_STUBS);
        config.uploadResources(storage).addResourceHandlers(registry);
        verify(registry).addResourceHandler("/uploads/**");
    }

    @Test
    void cachesStaticFiles() throws Exception {
        var filter = new AppConfig().staticCacheFilter();
        for (String path : new String[]{"/VAADIN/build/a", "/VAADIN/static/a", "/icons/a", "/images/a",
                "/manifest.webmanifest", "/"}) {
            var response = new MockHttpServletResponse();
            filter.doFilter(new MockHttpServletRequest("GET", path), response, (req, res) -> {
                var http = (HttpServletResponse) res;
                http.setHeader("Cache-Control", "max-age=3600");
                http.addHeader("Cache-Control", "no-store");
                http.setHeader("X-Test", "1");
                http.addHeader("X-Test", "2");
            });
            String expected = switch (path) {
                case "/VAADIN/build/a", "/VAADIN/static/a" -> "public, max-age=31536000, immutable";
                case "/icons/a", "/images/a" -> "public, max-age=31536000";
                case "/manifest.webmanifest" -> "public, max-age=86400";
                default -> "max-age=3600";
            };
            assertEquals(expected, response.getHeader("Cache-Control"));
            assertEquals("/".equals(path) ? 2 : 1, response.getHeaders("Cache-Control").size());
            assertEquals(2, response.getHeaders("X-Test").size());
        }
    }
}
