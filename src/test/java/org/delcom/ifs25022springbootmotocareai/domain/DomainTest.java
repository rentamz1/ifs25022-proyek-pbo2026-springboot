package org.delcom.ifs25022springbootmotocareai.domain;

import static org.delcom.ifs25022springbootmotocareai.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.domain.exception.*;
import org.junit.jupiter.api.Test;

class DomainTest {

    @Test
    void healthStatusBoundaries() {
        assertEquals(HealthStatus.LEWAT_BATAS, HealthStatus.evaluate(0, 100));
        assertEquals(HealthStatus.LEWAT_BATAS, HealthStatus.evaluate(1000, 0));
        assertEquals(HealthStatus.SEGERA_GANTI, HealthStatus.evaluate(500, 100));
        assertEquals(HealthStatus.SEGERA_GANTI, HealthStatus.evaluate(501, 14));
        assertEquals(HealthStatus.AMAN, HealthStatus.evaluate(501, 15));
    }

    @Test
    void labelsAndCatalog() {
        for (HealthStatus value : HealthStatus.values()) {
            assertFalse(value.label().isBlank());
        }
        for (Subsystem value : Subsystem.values()) {
            assertFalse(value.label().isBlank());
        }
        for (ScheduleFilter value : ScheduleFilter.values()) {
            assertFalse(value.label().isBlank());
        }
        for (SortOption value : SortOption.values()) {
            assertFalse(value.label().isBlank());
            assertNotNull(value.comparator());
        }
        assertEquals(10, SparePartCatalog.all().size());
        assertTrue(SparePartCatalog.find("X").isEmpty());
        assertTrue(new User(1, "a", "h", "A", Role.ADMIN, null).isAdmin());
        assertFalse(new User(2, "b", "h", "B", Role.USER, null).isAdmin());
    }

    @Test
    void imageFallbacks() {
        assertEquals(Motorcycle.DEFAULT_IMAGE, bike(null).imagePath());
        assertEquals(Motorcycle.DEFAULT_IMAGE, bike(" ").imagePath());
        assertEquals("/uploads/a.png", bike("/uploads/a.png").imagePath());
        assertEquals("/images/parts/busi.svg", service("BUSI", " ").imagePath());
        assertEquals("/uploads/b.png", service("BUSI", "/uploads/b.png").imagePath());
        assertEquals(Motorcycle.DEFAULT_IMAGE, service("X", null).imagePath());
    }

    @Test
    void latestRecordPerPart() {
        ServiceRecord old = record(1, 1, "BUSI", 900, TODAY.minusDays(5), TODAY, true);
        ServiceRecord recent = record(1, 1, "BUSI", 900, TODAY, TODAY.plusDays(30), true);
        assertEquals(List.of(recent), ServiceRecord.latestPerPart(List.of(old, recent)));
        assertEquals(0, recent.usedKm(100));
        assertEquals(100, recent.usedKm(600));
        assertEquals(HealthStatus.SEGERA_GANTI, recent.status(600, TODAY));
    }

    @Test
    void marketplaceLinksAreEncoded() {
        SparePartRecommendation item = new SparePartRecommendation("Oli 10W 40", "x");
        assertTrue(item.tokopediaUrl().endsWith("q=Oli+10W+40"));
        assertTrue(item.shopeeUrl().endsWith("keyword=Oli+10W+40"));
    }

    @Test
    void exceptions() {
        Throwable cause = new RuntimeException();
        assertSame(cause, new DomainException("x", cause).getCause());
        assertEquals("v", new ValidationException("v").getMessage());
        assertEquals("n", new EntityNotFoundException("n").getMessage());
    }

    private Motorcycle bike(String image) {
        return new Motorcycle(1, 1, "A", "B", 2025, 0, image, NOW);
    }

    private ServiceRecord service(String code, String image) {
        return new ServiceRecord(1, 1, 1, code, "x", Subsystem.KELISTRIKAN, 0, 1, 1, 1, TODAY, TODAY, 0,
                null, image, true, NOW);
    }
}
