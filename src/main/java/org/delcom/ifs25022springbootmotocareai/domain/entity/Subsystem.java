package org.delcom.ifs25022springbootmotocareai.domain.entity;

public enum Subsystem {
    MESIN_PELUMAS("Mesin & Pelumas"),
    PENGEREMAN("Pengereman"),
    TRANSMISI("Transmisi"),
    KELISTRIKAN("Kelistrikan"),
    BAN_KAKI("Ban & Kaki-kaki");

    private final String label;

    Subsystem(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
