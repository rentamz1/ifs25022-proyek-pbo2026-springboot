package org.delcom.ifs25022springbootmotocareai.domain.entity;

import java.util.Comparator;

public enum SortOption {
    NEWEST("Terbaru",
            Comparator.comparing(ServiceRecord::serviceDate).thenComparingInt(ServiceRecord::id).reversed()),
    OLDEST("Terlama",
            Comparator.comparing(ServiceRecord::serviceDate).thenComparingInt(ServiceRecord::id)),
    HIGHEST_COST("Biaya tertinggi",
            Comparator.comparingLong(ServiceRecord::cost).reversed()),
    NEAREST_DUE("Jatuh tempo terdekat",
            Comparator.comparing(ServiceRecord::nextDueDate));

    private final String label;
    private final Comparator<ServiceRecord> comparator;

    SortOption(String label, Comparator<ServiceRecord> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() {
        return label;
    }

    public Comparator<ServiceRecord> comparator() {
        return comparator;
    }
}
