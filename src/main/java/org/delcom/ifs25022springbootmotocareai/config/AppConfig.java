package org.delcom.ifs25022springbootmotocareai.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
import javax.sql.DataSource;
import org.delcom.ifs25022springbootmotocareai.adapter.ai.OpenAiClient;
import org.delcom.ifs25022springbootmotocareai.adapter.ai.OpenAiMechanicAdvisorAdapter;
import org.delcom.ifs25022springbootmotocareai.adapter.ai.OpenAiServiceParserAdapter;
import org.delcom.ifs25022springbootmotocareai.adapter.presenter.MotoCarePresenter;
import org.delcom.ifs25022springbootmotocareai.adapter.presenter.SystemHealthDonutSvg;
import org.delcom.ifs25022springbootmotocareai.adapter.repository.JdbcMotorcycleRepository;
import org.delcom.ifs25022springbootmotocareai.adapter.repository.JdbcNotificationRepository;
import org.delcom.ifs25022springbootmotocareai.adapter.repository.JdbcServiceRecordRepository;
import org.delcom.ifs25022springbootmotocareai.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25022springbootmotocareai.adapter.repository.SchemaInitializer;
import org.delcom.ifs25022springbootmotocareai.adapter.scheduler.MaintenanceSchedulerService;
import org.delcom.ifs25022springbootmotocareai.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25022springbootmotocareai.adapter.storage.FileStorage;
import org.delcom.ifs25022springbootmotocareai.domain.repository.*;
import org.delcom.ifs25022springbootmotocareai.framework.notification.NotificationBroadcaster;
import org.delcom.ifs25022springbootmotocareai.usecase.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig {

    private static final String CACHE_CONTROL = "Cache-Control";

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Asia/Jakarta"));
    }

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public IMotorcycleRepository motorcycleRepository(DataSource dataSource) {
        return new JdbcMotorcycleRepository(dataSource);
    }

    @Bean
    public IServiceRecordRepository serviceRecordRepository(DataSource dataSource) {
        return new JdbcServiceRecordRepository(dataSource);
    }

    @Bean
    public INotificationRepository notificationRepository(DataSource dataSource) {
        return new JdbcNotificationRepository(dataSource);
    }

    @Bean
    public IPasswordHasher passwordHasher() {
        return new BCryptPasswordHasher();
    }

    @Bean
    public OpenAiClient openAiClient(@Value("${app.openai.endpoint}") String endpoint,
                                     @Value("${app.openai.key}") String key,
                                     @Value("${app.openai.model}") String model) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
        return new OpenAiClient(http, endpoint, key, model);
    }

    @Bean
    public IServiceParserAiService serviceParserAiService(OpenAiClient client) {
        return new OpenAiServiceParserAdapter(client);
    }

    @Bean
    public IMechanicAdvisorAiService mechanicAdvisorAiService(OpenAiClient client) {
        return new OpenAiMechanicAdvisorAdapter(client);
    }

    @Bean
    public NotificationBroadcaster notificationBroadcaster() {
        return new NotificationBroadcaster();
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository users, IPasswordHasher hasher) {
        return new AuthUseCase(users, hasher);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository users, IPasswordHasher hasher) {
        return new UserUseCase(users, hasher);
    }

    @Bean
    public MotorcycleUseCase motorcycleUseCase(IMotorcycleRepository motorcycles,
                                               IServiceRecordRepository records, Clock clock) {
        return new MotorcycleUseCase(motorcycles, records, clock);
    }

    @Bean
    public ServiceRecordUseCase serviceRecordUseCase(IServiceRecordRepository records,
                                                     IMotorcycleRepository motorcycles, MotorcycleUseCase garage, Clock clock) {
        return new ServiceRecordUseCase(records, motorcycles, garage, clock);
    }

    @Bean
    public ReminderUseCase reminderUseCase(IServiceRecordRepository records, IMotorcycleRepository motorcycles,
                                           INotificationRepository notifications, NotificationBroadcaster publisher, Clock clock) {
        return new ReminderUseCase(records, motorcycles, notifications, publisher, clock);
    }

    @Bean
    public ServiceParserUseCase serviceParserUseCase(IServiceParserAiService ai, MotorcycleUseCase garage,
                                                     ServiceRecordUseCase services, Clock clock) {
        return new ServiceParserUseCase(ai, garage, services, clock);
    }

    @Bean
    public MechanicAdvisorUseCase mechanicAdvisorUseCase(IMechanicAdvisorAiService ai,
                                                         MotorcycleUseCase garage, ServiceRecordUseCase services) {
        return new MechanicAdvisorUseCase(ai, garage, services);
    }

    @Bean
    public SampleDataUseCase sampleDataUseCase(MotorcycleUseCase garage, ServiceRecordUseCase services,
                                               Clock clock) {
        return new SampleDataUseCase(garage, services, clock);
    }

    @Bean
    public MaintenanceSchedulerService maintenanceSchedulerService(ReminderUseCase reminders) {
        return new MaintenanceSchedulerService(reminders);
    }

    @Bean
    public MotoCarePresenter motoCarePresenter() {
        return new MotoCarePresenter();
    }

    @Bean
    public SystemHealthDonutSvg systemHealthDonutSvg() {
        return new SystemHealthDonutSvg();
    }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) {
        return new FileStorage(uploadDir);
    }

    @Bean
    public ApplicationRunner seedData(AuthUseCase auth, SampleDataUseCase samples,
                                      @Value("${app.root-username}") String username,
                                      @Value("${app.root-password}") String password) {
        return args -> samples.seed(auth.ensureRootAdmin(username, password).id());
    }

    @Bean
    public WebMvcConfigurer uploadResources(FileStorage storage) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/uploads/**")
                        .addResourceLocations(storage.root().toUri().toString());
            }
        };
    }

    @Bean
    public OncePerRequestFilter staticCacheFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain chain) throws ServletException, IOException {
                String path = request.getRequestURI().substring(request.getContextPath().length());
                String cacheControl = cachePolicyFor(path);
                if (cacheControl == null) {
                    chain.doFilter(request, response);
                    return;
                }
                response.setHeader(CACHE_CONTROL, cacheControl);
                chain.doFilter(request, new HttpServletResponseWrapper(response) {
                    @Override
                    public void setHeader(String name, String value) {
                        if (!CACHE_CONTROL.equalsIgnoreCase(name)) {
                            super.setHeader(name, value);
                        }
                    }

                    @Override
                    public void addHeader(String name, String value) {
                        if (!CACHE_CONTROL.equalsIgnoreCase(name)) {
                            super.addHeader(name, value);
                        }
                    }
                });
            }
        };
    }

    private static String cachePolicyFor(String path) {
        if (path.startsWith("/VAADIN/build/") || path.startsWith("/VAADIN/static/")) {
            return "public, max-age=31536000, immutable";
        }
        if (path.startsWith("/icons/") || path.startsWith("/images/")) {
            return "public, max-age=31536000";
        }
        if ("/manifest.webmanifest".equals(path)) {
            return "public, max-age=86400";
        }
        return null;
    }
}