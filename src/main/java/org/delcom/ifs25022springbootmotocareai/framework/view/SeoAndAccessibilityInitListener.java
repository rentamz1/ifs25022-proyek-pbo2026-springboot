package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Element;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

@Component
public class SeoAndAccessibilityInitListener implements VaadinServiceInitListener {

    private static final System.Logger LOG = System.getLogger(SeoAndAccessibilityInitListener.class.getName());
    private static final String INLINE_STYLES = loadStyles();
    private static final List<String> PRELOAD_CHUNKS = loadPreloadChunks();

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
            for (String chunk : PRELOAD_CHUNKS) {
                document.head().appendElement("link")
                        .attr("rel", "modulepreload")
                        .attr("crossorigin", "")
                        .attr("href", "VAADIN/build/" + chunk);
            }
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

    private static List<String> loadPreloadChunks() {
        try {
            var resolver = new PathMatchingResourcePatternResolver();
            var resources = resolver.getResources(
                    "classpath*:META-INF/VAADIN/webapp/VAADIN/build/generated-flow-imports-*.js");
            return Arrays.stream(resources)
                    .map(Resource::getFilename)
                    .filter(name -> name != null && name.endsWith(".js"))
                    .distinct()
                    .toList();
        } catch (IOException e) {
            LOG.log(System.Logger.Level.WARNING, "Gagal memuat daftar chunk preload", e);
            return List.of();
        }
    }
}