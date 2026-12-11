package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

@Component
public class SeoAndAccessibilityInitListener implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.addIndexHtmlRequestListener(response -> {
            var document = response.getDocument();
            document.select("html").attr("lang", "id");
            if (document.title().isBlank()) {
                document.title("MotoCare AI");
            }
            document.head().appendElement("meta").attr("name", "description")
                    .attr("content", "Logbook servis motor, pelacak suku cadang, dan asisten mekanik.");
        });
        event.getSource().addUIInitListener(init -> init.getUI().addAfterNavigationListener(
                navigation -> init.getUI().getPage().executeJs("""
                        setTimeout(() => {
                          const indicator = document.querySelector('vaadin-connection-indicator');
                          const main = document.querySelector('main');
                          if (indicator && main) main.appendChild(indicator);
                        }, 300);
                        """)));
    }
}
