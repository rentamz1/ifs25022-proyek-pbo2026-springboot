package org.delcom.ifs25022springbootmotocareai.domain.entity;

public enum HealthStatus {
    AMAN("Aman"),
    SEGERA_GANTI("Segera Ganti"),
    LEWAT_BATAS("Lewat Batas");

    private final String label;

    HealthStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static HealthStatus evaluate(long remainingKm, long remainingDays) {
        if (remainingKm <= 0 || remainingDays <= 0) {
            return LEWAT_BATAS;
        }
        if (remainingKm <= 500 || remainingDays <= 14) {
            return SEGERA_GANTI;
        }
        return AMAN;
    }
}
