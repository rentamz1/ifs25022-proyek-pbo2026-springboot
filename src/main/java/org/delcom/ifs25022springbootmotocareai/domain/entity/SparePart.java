package org.delcom.ifs25022springbootmotocareai.domain.entity;

public record SparePart(String code, String name, Subsystem subsystem,
                        int intervalKm, int intervalMonths, String imagePath) {
}
