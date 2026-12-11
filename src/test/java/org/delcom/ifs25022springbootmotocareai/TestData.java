package org.delcom.ifs25022springbootmotocareai;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import javax.sql.DataSource;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.h2.jdbcx.JdbcDataSource;

public final class TestData {

    public static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-15T05:00:00Z"), ZoneOffset.UTC);
    public static final LocalDate TODAY = LocalDate.of(2026, 6, 15);
    public static final LocalDateTime NOW = TODAY.atTime(5, 0);

    private TestData() {
    }

    public static DataSource h2() {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        return source;
    }

    public static ServiceRecord record(int userId, int bikeId, String code, int dueKm,
                                       LocalDate serviced, LocalDate due, boolean reminder) {
        SparePart part = SparePartCatalog.find(code).orElseThrow();
        return new ServiceRecord(0, userId, bikeId, code, part.name(), part.subsystem(), 500, 100, dueKm, 2,
                serviced, due, 1000, "catatan", null, reminder, NOW);
    }
}
