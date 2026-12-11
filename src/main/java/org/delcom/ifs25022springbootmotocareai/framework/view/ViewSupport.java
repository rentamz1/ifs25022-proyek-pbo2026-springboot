package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.IntegerField;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import org.delcom.ifs25022springbootmotocareai.domain.entity.HealthStatus;
import org.delcom.ifs25022springbootmotocareai.domain.exception.DomainException;

final class ViewSupport {

    interface Action {
        void run() throws DomainException;
    }

    private ViewSupport() {
    }

    static void attempt(Action action) {
        try {
            action.run();
        } catch (DomainException e) {
            Ui.error(e.getMessage());
        }
    }

    /** Menjalankan aksi tombol dengan ProgressBar di dalam dialog. */
    static void saving(Dialog dialog, Button button, Action action) {
        ProgressBar bar = Ui.progress();
        dialog.add(bar);
        Ui.busyOnClick(button, bar);
        button.addClickListener(e -> {
            try {
                attempt(action);
            } finally {
                Ui.done(bar);
            }
        });
    }

    static Span status(HealthStatus status) {
        Span span = new Span(status.label());
        span.addClassNames("mc-status", "mc-status-" + status.name().toLowerCase(Locale.ROOT));
        return span;
    }

    static Div toolbar() {
        Div toolbar = new Div();
        toolbar.addClassName("mc-toolbar");
        return toolbar;
    }

    static Div cards() {
        Div cards = new Div();
        cards.addClassName("mc-cards");
        return cards;
    }

    static IntegerField number(String label, String helper, Integer value) {
        IntegerField field = new IntegerField(label);
        field.setHelperText(helper);
        field.setValue(value);
        return field;
    }

    static int value(IntegerField field, int fallback) {
        return field.getValue() == null ? fallback : field.getValue();
    }

    static void confirm(String title, String message, String actionText, Action action) {
        Dialog dialog = Ui.dialog(title);
        dialog.add(new Paragraph(message));
        Button yes = Ui.primary(actionText);
        saving(dialog, yes, () -> {
            action.run();
            dialog.close();
        });
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), yes);
        dialog.open();
    }

    /** Menjalankan tugas lambat di luar UI thread; hasilnya dikirim lewat Push. */
    static <T> void async(Callable<T> task, Consumer<T> onSuccess, Runnable onFinish) {
        UI ui = UI.getCurrent();
        CompletableFuture.supplyAsync(() -> {
            try {
                return task.call();
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }).whenComplete((result, failure) -> ui.access(() -> {
            onFinish.run();
            if (failure == null) {
                onSuccess.accept(result);
            } else if (failure.getCause() instanceof DomainException e) {
                Ui.error(e.getMessage());
            } else {
                Ui.error("Terjadi kesalahan, silakan coba lagi");
            }
        }));
    }
}
