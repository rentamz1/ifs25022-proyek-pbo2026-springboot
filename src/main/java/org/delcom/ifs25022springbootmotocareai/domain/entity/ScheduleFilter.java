package org.delcom.ifs25022springbootmotocareai.domain.entity;

public enum ScheduleFilter {
    THIS_MONTH("Bulan Ini"),
    NEXT_MONTH("Bulan Depan"),
    ALL("Semua Jadwal");

    private final String label;

    ScheduleFilter(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
