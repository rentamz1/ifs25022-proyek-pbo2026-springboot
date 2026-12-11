package org.delcom.ifs25022springbootmotocareai.config;

import static org.delcom.ifs25022springbootmotocareai.TestData.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.mock.web.MockFilterChain;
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
        for (String path : new String[]{"/VAADIN/build/a", "/VAADIN/static/a", "/icons/a", "/images/a", "/"}) {
            var response = new MockHttpServletResponse();
            filter.doFilter(new MockHttpServletRequest("GET", path), response, new MockFilterChain());
            assertEquals(!"/".equals(path), response.containsHeader("Cache-Control"));
        }
    }
}
