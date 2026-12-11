package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;

public class ImagePreviewDialog extends Dialog {

    private final Image image;
    private boolean zoomed;

    public ImagePreviewDialog(String path, String name) {
        addClassName("mc-dialog");
        setWidth("min(94vw, 580px)");
        getElement().setAttribute("aria-label", "Pratinjau " + name);
        Span badge = new Span("Pratinjau");
        badge.addClassName("mc-dialog-badge");
        getHeader().add(new H2(name), badge);

        image = new Image(path, name);
        image.addClassName("mc-preview");
        image.addClickListener(e -> zoom(!zoomed));
        Div frame = new Div(image);
        frame.addClassName("mc-preview-frame");
        add(frame);

        getFooter().add(new Button("Perkecil", e -> zoom(false)),
                new Button("Perbesar", e -> zoom(true)),
                new Button("Tutup", e -> close()));
        zoom(false);
    }

    private void zoom(boolean value) {
        zoomed = value;
        image.setWidth(value ? "180%" : "100%");
    }
}
