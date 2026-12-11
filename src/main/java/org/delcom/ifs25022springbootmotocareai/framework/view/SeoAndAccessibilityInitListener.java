package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

@Component
public class SeoAndAccessibilityInitListener implements VaadinServiceInitListener {

    private static final String INLINE_STYLES = loadStyles();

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
            optimizeStylesheets(document.head());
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

    private static void optimizeStylesheets(Element head) {
        for (Element link : head.select("link[rel=stylesheet]")) {
            String href = link.attr("href");
            if (href.contains("styles.css")) {
                link.replaceWith(new Element("style").appendChild(new DataNode(INLINE_STYLES)));
            } else if (href.contains("lumo.css")) {
                link.attr("media", "print").attr("onload", "this.media='all'");
                head.appendElement("noscript").appendElement("link")
                        .attr("rel", "stylesheet").attr("href", href);
            }
        }
    }

    private static String loadStyles() {
        try (InputStream stream = SeoAndAccessibilityInitListener.class
                .getResourceAsStream("/META-INF/resources/styles.css")) {
            if (stream == null) {
                return "";
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal membaca styles.css", e);
        }
    }
}
