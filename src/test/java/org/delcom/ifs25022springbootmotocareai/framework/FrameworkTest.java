package org.delcom.ifs25022springbootmotocareai.framework;

import static org.delcom.ifs25022springbootmotocareai.TestData.NOW;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.NotificationLog;
import org.delcom.ifs25022springbootmotocareai.framework.notification.NotificationBroadcaster;
import org.delcom.ifs25022springbootmotocareai.framework.web.RobotsController;
import org.junit.jupiter.api.Test;

class FrameworkTest {

    @Test
    void broadcaster() {
        NotificationBroadcaster broadcaster = new NotificationBroadcaster();
        NotificationLog log = new NotificationLog(1, 1, 1, "K", "t", "m", false, NOW);
        broadcaster.publish(log);
        List<NotificationLog> received = new ArrayList<>();
        broadcaster.register(1, item -> {
            throw new IllegalStateException("UI tertutup");
        });
        Runnable unregister = broadcaster.register(1, received::add);
        broadcaster.publish(log);
        unregister.run();
        broadcaster.publish(log);
        assertEquals(1, received.size());
    }

    @Test
    void robots() {
        assertTrue(new RobotsController().robots().contains("User-agent"));
    }
}
