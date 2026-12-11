package org.delcom.ifs25022springbootmotocareai.domain.entity;

import java.util.List;
import java.util.Optional;

public final class SparePartCatalog {

    public static final String ENGINE_OIL = "OLI_MESIN";

    private static final List<SparePart> PARTS = List.of(
            part(ENGINE_OIL, "Oli Mesin", Subsystem.MESIN_PELUMAS, 2500, 2, "oli-mesin"),
            part("OLI_GARDAN", "Oli Gardan", Subsystem.MESIN_PELUMAS, 8000, 6, "oli-gardan"),
            part("KAMPAS_REM_DEPAN", "Kampas Rem Depan", Subsystem.PENGEREMAN, 12000, 12, "kampas-rem-depan"),
            part("KAMPAS_REM_BELAKANG", "Kampas Rem Belakang", Subsystem.PENGEREMAN, 15000, 14, "kampas-rem-belakang"),
            part("VBELT_CVT", "V-Belt & Roller CVT", Subsystem.TRANSMISI, 20000, 18, "vbelt-cvt"),
            part("RANTAI_GIR", "Rantai & Gir Set", Subsystem.TRANSMISI, 15000, 12, "rantai-gir"),
            part("FILTER_UDARA", "Filter Udara", Subsystem.MESIN_PELUMAS, 10000, 8, "filter-udara"),
            part("BUSI", "Busi", Subsystem.KELISTRIKAN, 8000, 6, "busi"),
            part("BAN", "Ban Depan & Belakang", Subsystem.BAN_KAKI, 20000, 24, "ban-motor"),
            part("AKI", "Aki Motor", Subsystem.KELISTRIKAN, 24000, 24, "aki-motor"));

    private SparePartCatalog() {
    }

    private static SparePart part(String code, String name, Subsystem subsystem, int km, int months, String image) {
        return new SparePart(code, name, subsystem, km, months, "/images/parts/" + image + ".svg");
    }

    public static List<SparePart> all() {
        return PARTS;
    }

    public static Optional<SparePart> find(String code) {
        return PARTS.stream().filter(p -> p.code().equals(code)).findFirst();
    }
}
