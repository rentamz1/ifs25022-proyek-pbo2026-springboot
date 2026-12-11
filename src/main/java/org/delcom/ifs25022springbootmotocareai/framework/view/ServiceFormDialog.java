package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import java.time.LocalDate;
import java.util.List;
import org.delcom.ifs25022springbootmotocareai.adapter.storage.FileStorage;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.usecase.ServiceRecordUseCase;

final class ServiceFormDialog {

    private ServiceFormDialog() {
    }

    static void open(int userId, ServiceRecord old, List<Motorcycle> bikes, ServiceRecordUseCase services,
                     FileStorage storage, LocalDate today, Runnable onSaved) {
        boolean isNew = old == null;
        Dialog dialog = Ui.dialog(isNew ? "Catat servis" : "Edit servis");

        Select<Motorcycle> bike = new Select<>();
        bike.setLabel("Motor");
        bike.setItems(bikes);
        bike.setItemLabelGenerator(m -> m == null ? "" : m.name() + " · " + m.plateNumber());
        Select<SparePart> part = new Select<>();
        part.setLabel("Komponen");
        part.setItems(SparePartCatalog.all());
        part.setItemLabelGenerator(p -> p == null ? "" : p.name());
        part.setHelperText("Interval dan gambar terisi otomatis");
        DatePicker date = new DatePicker("Tanggal servis", isNew ? today : old.serviceDate());
        date.setMax(today);
        IntegerField odometer = ViewSupport.number("Odometer servis (KM)", "Angka saat diservis",
                isNew ? null : old.serviceOdometer());
        IntegerField km = ViewSupport.number("Interval KM", "Ganti lagi setelah sekian KM",
                isNew ? null : old.intervalKm());
        IntegerField months = ViewSupport.number("Interval bulan", "Atau setelah sekian bulan",
                isNew ? null : old.intervalMonths());
        IntegerField cost = ViewSupport.number("Biaya (Rp)", "Tanpa titik atau koma",
                isNew ? 0 : Math.toIntExact(old.cost()));
        TextArea notes = new TextArea("Catatan");
        notes.setHelperText("Opsional, misalnya nama bengkel");
        if (!isNew && old.notes() != null) {
            notes.setValue(old.notes());
        }
        Checkbox reminder = new Checkbox("Aktifkan pengingat", isNew || old.reminderEnabled());
        Image preview = new Image(isNew ? Motorcycle.DEFAULT_IMAGE : old.imagePath(), "Gambar komponen");
        preview.addClassName("mc-thumb");
        // null berarti memakai gambar katalog.
        String[] image = {!isNew && old.imagePath().startsWith("/uploads/") ? old.imagePath() : null};

        bikes.stream().filter(m -> !isNew && m.id() == old.motorcycleId()).findFirst().ifPresent(bike::setValue);
        if (isNew && !bikes.isEmpty()) {
            bike.setValue(bikes.getFirst());
            odometer.setValue(bikes.getFirst().currentOdometer());
        }
        if (!isNew) {
            SparePartCatalog.find(old.partCode()).ifPresent(part::setValue);
        }
        part.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                km.setValue(e.getValue().intervalKm());
                months.setValue(e.getValue().intervalMonths());
                if (image[0] == null) {
                    preview.setSrc(e.getValue().imagePath());
                }
            }
        });

        Div fields = new Div(bike, part, preview, date, odometer, km, months, cost, notes, reminder,
                new Paragraph("Foto nota atau komponen (opsional)"), Ui.imageUpload(storage, path -> {
                    image[0] = path;
                    preview.setSrc(path);
                }));
        fields.addClassName("mc-card");
        dialog.add(fields);

        Button save = Ui.primary("Simpan");
        ViewSupport.saving(dialog, save, () -> {
            if (bike.getValue() == null || part.getValue() == null) {
                Ui.error("Motor dan komponen wajib dipilih");
                return;
            }
            ServiceDraft draft = new ServiceDraft(bike.getValue().id(), part.getValue().code(),
                    ViewSupport.value(odometer, -1), ViewSupport.value(km, 0), ViewSupport.value(months, 0),
                    date.getValue(), ViewSupport.value(cost, 0), notes.getValue(), image[0],
                    reminder.getValue());
            if (isNew) {
                services.create(userId, draft);
            } else {
                services.update(userId, old.id(), draft);
            }
            dialog.close();
            Ui.success("Catatan servis disimpan");
            onSaved.run();
        });
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), save);
        dialog.open();
    }
}
