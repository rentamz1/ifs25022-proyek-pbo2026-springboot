package org.delcom.ifs25022springbootmotocareai.domain.entity;

/** Nilai 0 pada odometer atau interval berarti "pakai nilai bawaan". */
public record AiGeneratedServiceItem(String partCode, int serviceOdometer, int intervalKm,
                                     int intervalMonths, long cost, String notes) {
}
