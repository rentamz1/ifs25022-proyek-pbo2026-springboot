package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import java.io.ByteArrayInputStream;
import java.util.function.Consumer;
import org.delcom.ifs25022springbootmotocareai.adapter.storage.FileStorage;
import org.delcom.ifs25022springbootmotocareai.domain.exception.ValidationException;

final class Ui {

    private Ui() {
    }

    static void success(String message) {
        Notification.show(message, 3000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    static void error(String message) {
        Notification.show(message, 5000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    static Button primary(String text) {
        Button button = new Button(text);
        button.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        return button;
    }

    static Dialog dialog(String title) {
        Dialog dialog = new Dialog();
        dialog.addClassName("mc-dialog");
        dialog.setWidth("min(94vw, 580px)");
        dialog.getElement().setAttribute("aria-label", title);
        Span badge = new Span("MotoCare");
        badge.addClassName("mc-dialog-badge");
        dialog.getHeader().add(new H2(title), badge);
        return dialog;
    }

    static ProgressBar progress() {
        ProgressBar bar = new ProgressBar();
        bar.setIndeterminate(true);
        bar.getStyle().set("display", "none");
        bar.getElement().setAttribute("aria-label", "Sedang memproses");
        return bar;
    }

    /** Menampilkan progress di browser saat tombol diklik, sebelum server merespons. */
    static void busyOnClick(Button button, ProgressBar bar) {
        button.getElement().executeJs("this.addEventListener('click', () => $0.style.display = '')",
                bar.getElement());
    }

    static void done(ProgressBar bar) {
        bar.getElement().executeJs("this.style.display = 'none'");
    }

    static Button thumbnail(String path, String name) {
        Image image = new Image(path, name);
        image.addClassName("mc-thumb");
        Button button = new Button(image, e -> new ImagePreviewDialog(path, name).open());
        button.addClassName("mc-thumb-button");
        button.setAriaLabel("Perbesar gambar " + name);
        return button;
    }

    static Upload imageUpload(FileStorage storage, Consumer<String> onSaved) {
        Upload upload = new Upload(UploadHandler.inMemory((metadata, bytes) -> {
            try {
                onSaved.accept(storage.save(metadata.fileName(), new ByteArrayInputStream(bytes)));
                success("Gambar diunggah");
            } catch (ValidationException e) {
                error(e.getMessage());
            }
        }));
        upload.setAcceptedFileTypes("image/jpeg", "image/png", "image/webp");
        upload.setMaxFileSize(FileStorage.MAX_BYTES);
        upload.setMaxFiles(1);
        upload.setUploadButton(new Button("Pilih gambar"));
        return upload;
    }
}
