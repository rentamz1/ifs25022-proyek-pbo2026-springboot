package org.delcom.ifs25022springbootmotocareai.adapter;

import static org.delcom.ifs25022springbootmotocareai.TestData.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.delcom.ifs25022springbootmotocareai.adapter.presenter.*;
import org.delcom.ifs25022springbootmotocareai.adapter.scheduler.MaintenanceSchedulerService;
import org.delcom.ifs25022springbootmotocareai.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25022springbootmotocareai.adapter.storage.FileStorage;
import org.delcom.ifs25022springbootmotocareai.domain.entity.HealthStatus;
import org.delcom.ifs25022springbootmotocareai.domain.exception.ValidationException;
import org.delcom.ifs25022springbootmotocareai.usecase.ReminderUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SupportAdapterTest {

    @TempDir
    Path dir;

    @Test
    void fileStorage() throws Exception {
        FileStorage storage = new FileStorage(dir.toString());
        String path = storage.save("a.PNG", input(1));
        assertTrue(Files.exists(storage.root().resolve(path.substring("/uploads/".length()))));
        assertThrows(ValidationException.class, () -> storage.save(null, input(1)));
        assertThrows(ValidationException.class, () -> storage.save("a.exe", input(1)));
        assertThrows(ValidationException.class, () -> storage.save("a.png", input(0)));
        assertThrows(ValidationException.class, () -> storage.save("a.png", input(FileStorage.MAX_BYTES + 1)));
        InputStream broken = mock(InputStream.class);
        when(broken.readNBytes(anyInt())).thenThrow(new IOException());
        assertThrows(UncheckedIOException.class, () -> storage.save("a.png", broken));
        Path file = Files.createFile(dir.resolve("berkas"));
        assertThrows(UncheckedIOException.class, () -> new FileStorage(file.toString()));
    }

    @Test
    void presenter() {
        MotoCarePresenter presenter = new MotoCarePresenter();
        assertEquals("Rp 1,000,000.00", presenter.money(1_000_000));
        assertTrue(presenter.date(TODAY).contains("2026"));
        var ok = record(1, 1, "BUSI", 900, TODAY.minusMonths(1), TODAY.plusDays(2), true);
        var late = record(1, 1, "BUSI", 900, TODAY.minusMonths(1), TODAY.minusDays(2), true);
        assertTrue(presenter.usage(ok, 600, TODAY).startsWith("sudah dipakai 1 bulan 0 hari"));
        assertEquals("sisa 2 hari / sisa 300 KM", presenter.remaining(ok, 600, TODAY));
        assertEquals("lewat 2 hari / lewat 100 KM", presenter.remaining(late, 1000, TODAY));
    }

    @Test
    void donut() {
        SystemHealthDonutSvg donut = new SystemHealthDonutSvg();
        assertTrue(donut.render(Map.of()).contains(">0</text>"));
        String svg = donut.render(Map.of(HealthStatus.AMAN, 3L, HealthStatus.LEWAT_BATAS, 1L));
        assertTrue(svg.contains("Aman 75%"));
        assertTrue(svg.contains("#DC2626"));
    }

    @Test
    void schedulerAndHasher() {
        ReminderUseCase reminders = mock(ReminderUseCase.class);
        MaintenanceSchedulerService scheduler = new MaintenanceSchedulerService(reminders);
        scheduler.run();
        doThrow(new IllegalStateException()).when(reminders).evaluate();
        assertDoesNotThrow(scheduler::run);

        BCryptPasswordHasher hasher = new BCryptPasswordHasher();
        String hash = hasher.hash("rahasia12");
        assertTrue(hasher.matches("rahasia12", hash));
        assertFalse(hasher.matches("lain", hash));
    }

    private InputStream input(int size) {
        return new ByteArrayInputStream(new byte[size]);
    }
}
