package org.delcom.ifs25022springbootmotocareai.adapter.scheduler;

import org.delcom.ifs25022springbootmotocareai.usecase.ReminderUseCase;
import org.springframework.scheduling.annotation.Scheduled;

public class MaintenanceSchedulerService {

    private static final System.Logger LOG = System.getLogger(MaintenanceSchedulerService.class.getName());

    private final ReminderUseCase reminders;

    public MaintenanceSchedulerService(ReminderUseCase reminders) {
        this.reminders = reminders;
    }

    @Scheduled(initialDelay = 10_000, fixedDelay = 60_000)
    public void run() {
        try {
            reminders.evaluate();
        } catch (RuntimeException e) {
            LOG.log(System.Logger.Level.ERROR, "Evaluasi pengingat gagal", e);
        }
    }
}
