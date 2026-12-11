package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import java.util.ArrayList;
import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.usecase.ServiceParserUseCase;

final class ServiceParserDialog {

    private record Row(SparePart part, IntegerField odometer, IntegerField km, IntegerField months,
                       IntegerField cost, TextField notes, PageCard card) {
    }

    private ServiceParserDialog() {
    }

    static void open(int userId, List<Motorcycle> bikes, ServiceParserUseCase parser, Runnable onSaved) {
        Dialog dialog = Ui.dialog("Baca catatan bengkel (AI)");
        Select<Motorcycle> bike = new Select<>();
        bike.setLabel("Motor");
        bike.setItems(bikes);
        bike.setItemLabelGenerator(m -> m == null ? "" : m.name() + " · " + m.plateNumber());
        bike.setValue(bikes.getFirst());
        TextArea note = new TextArea("Catatan bengkel");
        note.setHelperText("Contoh: ganti oli di km 15200 65rb, kampas rem depan 85rb");
        note.setMaxLength(1000);
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "AI sedang memproses");
        Div preview = new Div();
        List<Row> rows = new ArrayList<>();

        Button process = new Button("Proses AI");
        Button save = Ui.primary("Simpan hasil");
        save.setEnabled(false);

        process.addClickListener(e -> {
            int bikeId = bike.getValue().id();
            String text = note.getValue();
            process.setEnabled(false);
            save.setEnabled(false);
            bike.setEnabled(false);
            progress.setVisible(true);
            rows.clear();
            preview.removeAll();
            ViewSupport.async(() -> parser.parse(userId, bikeId, text), items -> {
                items.forEach(item -> addRow(item, rows, preview, save));
                save.setEnabled(true);
            }, () -> {
                progress.setVisible(false);
                process.setEnabled(true);
                bike.setEnabled(true);
            });
        });

        save.addClickListener(e -> ViewSupport.attempt(() -> {
            List<AiGeneratedServiceItem> items = rows.stream().map(r -> new AiGeneratedServiceItem(
                    r.part().code(), ViewSupport.value(r.odometer(), -1), ViewSupport.value(r.km(), 0),
                    ViewSupport.value(r.months(), 0), ViewSupport.value(r.cost(), 0),
                    r.notes().getValue())).toList();
            parser.save(userId, bike.getValue().id(), items);
            dialog.close();
            Ui.success("Hasil AI disimpan");
            onSaved.run();
        }));

        Div body = new Div(bike, note, progress, preview);
        body.addClassName("mc-card");
        dialog.add(body);
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), process, save);
        dialog.open();
    }

    private static void addRow(AiGeneratedServiceItem item, List<Row> rows, Div preview, Button save) {
        SparePart part = SparePartCatalog.find(item.partCode()).orElseThrow();
        Image image = new Image(part.imagePath(), part.name());
        image.addClassName("mc-thumb");
        IntegerField odometer = ViewSupport.number("Odometer (KM)", null, item.serviceOdometer());
        IntegerField km = ViewSupport.number("Interval KM", null, item.intervalKm());
        IntegerField months = ViewSupport.number("Interval bulan", null, item.intervalMonths());
        IntegerField cost = ViewSupport.number("Biaya (Rp)", null, (int) Math.min(item.cost(), Integer.MAX_VALUE));
        TextField notes = new TextField("Catatan");
        notes.setValue(item.notes() == null ? "" : item.notes());

        PageCard card = new PageCard(part.name(), image, odometer, km, months, cost, notes);
        Row row = new Row(part, odometer, km, months, cost, notes, card);
        card.add(new Button("Buang baris", e -> {
            rows.remove(row);
            preview.remove(row.card());
            save.setEnabled(!rows.isEmpty());
        }));
        rows.add(row);
        preview.add(card);
    }
}
