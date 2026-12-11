package org.delcom.ifs25022springbootmotocareai.adapter.presenter;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.delcom.ifs25022springbootmotocareai.domain.entity.ServiceRecord;

public class MotoCarePresenter {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID"));

    public String money(long amount) {
        return String.format(Locale.US, "Rp %,d.00", amount);
    }

    public String date(LocalDate value) {
        return DATE.format(value);
    }

    public String km(long value) {
        return String.format(Locale.forLanguageTag("id-ID"), "%,d KM", value);
    }

    public String usage(ServiceRecord item, int currentOdometer, LocalDate today) {
        Period period = item.usedPeriod(today);
        return "sudah dipakai " + period.toTotalMonths() + " bulan " + period.getDays() + " hari / "
                + km(item.usedKm(currentOdometer));
    }

    public String remaining(ServiceRecord item, int currentOdometer, LocalDate today) {
        long days = item.remainingDays(today);
        long distance = item.remainingKm(currentOdometer);
        String time = days >= 0 ? "sisa " + days + " hari" : "lewat " + -days + " hari";
        String mileage = distance >= 0 ? "sisa " + km(distance) : "lewat " + km(-distance);
        return time + " / " + mileage;
    }
}
