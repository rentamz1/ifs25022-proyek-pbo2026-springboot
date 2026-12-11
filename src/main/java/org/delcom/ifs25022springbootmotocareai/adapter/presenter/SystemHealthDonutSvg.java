package org.delcom.ifs25022springbootmotocareai.adapter.presenter;

import java.util.Locale;
import java.util.Map;
import org.delcom.ifs25022springbootmotocareai.domain.entity.HealthStatus;

public class SystemHealthDonutSvg {

    private static final Map<HealthStatus, String> COLORS = Map.of(
            HealthStatus.AMAN, "#059669",
            HealthStatus.SEGERA_GANTI, "#D97706",
            HealthStatus.LEWAT_BATAS, "#DC2626");

    public String render(Map<HealthStatus, Long> counts) {
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        StringBuilder segments = new StringBuilder();
        StringBuilder summary = new StringBuilder("Kondisi komponen:");
        double offset = 0;
        for (HealthStatus status : HealthStatus.values()) {
            double percent = total == 0 ? 0 : counts.getOrDefault(status, 0L) * 100.0 / total;
            String text = status.label() + " " + Math.round(percent) + "%";
            summary.append(' ').append(text).append(';');
            if (percent > 0) {
                segments.append(String.format(Locale.US,
                        "<circle cx='60' cy='60' r='45' fill='none' stroke='%s' stroke-width='18' "
                                + "pathLength='100' stroke-dasharray='%.3f %.3f' stroke-dashoffset='%.3f' "
                                + "transform='rotate(-90 60 60)'><title>%s</title></circle>",
                        COLORS.get(status), percent, 100 - percent, -offset, text));
                offset += percent;
            }
        }
        return "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 120 120' width='100%' role='img' "
                + "aria-label='" + summary + "'>"
                + "<circle cx='60' cy='60' r='45' fill='none' stroke='#E2E8F0' stroke-width='18'/>"
                + segments
                + "<text x='60' y='66' text-anchor='middle' font-size='20' font-weight='700' fill='#0F172A'>"
                + total + "</text></svg>";
    }
}
