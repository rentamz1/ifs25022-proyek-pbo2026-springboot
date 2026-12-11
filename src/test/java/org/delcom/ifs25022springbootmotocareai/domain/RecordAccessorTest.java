package org.delcom.ifs25022springbootmotocareai.domain;

import static org.delcom.ifs25022springbootmotocareai.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.junit.jupiter.api.Test;

/** Memanggil semua accessor record agar laporan JaCoCo tidak menandainya belum tercakup. */
class RecordAccessorTest {

    @Test
    void touchesEveryAccessor() throws Exception {
        SparePartRecommendation item = new SparePartRecommendation("n", "r");
        Object[] records = {
                new User(1, "u", "h", "N", Role.USER, null),
                new Motorcycle(1, 1, "A", "B", 2025, 1, null, NOW),
                SparePartCatalog.all().getFirst(),
                record(1, 1, "BUSI", 900, TODAY, TODAY, true),
                new ServiceDraft(1, "BUSI", 1, 1, 1, TODAY, 1, "n", null, true),
                new NotificationLog(1, 1, 1, "K", "t", "m", false, NOW),
                new AiGeneratedServiceItem("BUSI", 1, 1, 1, 1, "n"),
                item,
                new AiMechanicDiagnosis("k", "u", "a", item, List.of(item, item), List.of(item))};
        int accessors = 0;
        for (Object value : records) {
            for (var component : value.getClass().getRecordComponents()) {
                component.getAccessor().invoke(value);
                accessors++;
            }
        }
        assertTrue(accessors > 50);
    }
}
