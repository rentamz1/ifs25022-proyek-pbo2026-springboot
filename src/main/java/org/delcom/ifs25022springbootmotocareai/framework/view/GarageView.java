package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.OrderedList;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.delcom.ifs25022springbootmotocareai.adapter.presenter.MotoCarePresenter;
import org.delcom.ifs25022springbootmotocareai.adapter.storage.FileStorage;
import org.delcom.ifs25022springbootmotocareai.domain.entity.Motorcycle;
import org.delcom.ifs25022springbootmotocareai.domain.entity.User;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;
import org.delcom.ifs25022springbootmotocareai.framework.auth.AuthSession;
import org.delcom.ifs25022springbootmotocareai.usecase.MotorcycleUseCase;

@Route(value = "garasi", layout = MainLayout.class)
@PageTitle("Garasi | MotoCare AI")
public class GarageView extends Div {

    private final transient MotorcycleUseCase garage;
    private final transient MotoCarePresenter presenter;
    private final transient FileStorage storage;
    private final transient Clock clock;
    private transient User user;
    private final TextField search = new TextField("Cari nama atau plat");
    private final Div content = ViewSupport.cards();

    public GarageView(IUserRepository users, MotorcycleUseCase garage, MotoCarePresenter presenter,
                      FileStorage storage, Clock clock) {
        this.garage = garage;
        this.presenter = presenter;
        this.storage = storage;
        this.clock = clock;
        addClassName("mc-page");
        AuthSession.currentUser(users).ifPresent(current -> {
            user = current;
            search.setValueChangeMode(ValueChangeMode.LAZY);
            search.addValueChangeListener(e -> refresh());
            Button addButton = Ui.primary("Tambah motor");
            addButton.addClickListener(e -> form(null));
            Div toolbar = ViewSupport.toolbar();
            toolbar.add(search, addButton);
            add(new H1("Garasi"), toolbar, content);
            refresh();
        });
    }

    private void refresh() {
        content.removeAll();
        List<Motorcycle> bikes = garage.list(user.id(), search.getValue());
        if (bikes.isEmpty() && search.getValue().isBlank()) {
            content.add(new PageCard("Mulai dalam 3 langkah", new OrderedList(
                    new ListItem("Tekan Tambah motor, isi nama, plat, tahun, dan odometer."),
                    new ListItem("Buka Logbook Servis, pilih komponen dari katalog bergambar."),
                    new ListItem("Pantau jadwal penggantian bulanan di Dashboard.")),
                    new Button("Tambah motor pertama", e -> form(null))));
            return;
        }
        if (bikes.isEmpty()) {
            content.add(new Paragraph("Tidak ada motor yang cocok."));
        }
        bikes.forEach(bike -> content.add(card(bike)));
    }

    private PageCard card(Motorcycle bike) {
        Paragraph daily = new Paragraph("Rata-rata harian: belum cukup data servis");
        ViewSupport.attempt(() -> garage.kmPerDay(user.id(), bike.id()).ifPresent(km ->
                daily.setText(String.format(Locale.forLanguageTag("id-ID"), "Rata-rata harian: %.1f KM", km))));
        Div actions = ViewSupport.toolbar();
        actions.add(new Button("Update odometer", e -> odometer(bike)),
                new Button("Edit", e -> form(bike)),
                new Button("Hapus", e -> ViewSupport.confirm("Hapus motor",
                        "Semua catatan servis " + bike.name() + " ikut terhapus.", "Hapus", () -> {
                            garage.delete(user.id(), bike.id());
                            refresh();
                        })));
        return new PageCard(bike.name(), Ui.thumbnail(bike.imagePath(), bike.name()),
                new Paragraph(bike.plateNumber() + " · " + bike.year()),
                new Paragraph("Odometer: " + presenter.km(bike.currentOdometer())), daily, actions);
    }

    private void odometer(Motorcycle bike) {
        Dialog dialog = Ui.dialog("Update odometer");
        IntegerField field = ViewSupport.number("Odometer (KM)", "Angka yang tertera di speedometer",
                bike.currentOdometer());
        field.setWidthFull();
        dialog.add(field);
        Button save = Ui.primary("Simpan");
        ViewSupport.saving(dialog, save, () -> {
            garage.updateOdometer(user.id(), bike.id(), ViewSupport.value(field, -1));
            dialog.close();
            refresh();
        });
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), save);
        dialog.open();
    }

    private void form(Motorcycle bike) {
        boolean isNew = bike == null;
        Dialog dialog = Ui.dialog(isNew ? "Tambah motor" : "Edit motor");
        TextField name = new TextField("Nama motor");
        name.setHelperText("Contoh: Yamaha Aerox 155");
        TextField plate = new TextField("Plat nomor");
        plate.setHelperText("Contoh: BB 1234 XX");
        IntegerField year = ViewSupport.number("Tahun", "Tahun produksi",
                isNew ? LocalDate.now(clock).getYear() : bike.year());
        IntegerField km = ViewSupport.number("Odometer (KM)", "Jarak tempuh saat ini",
                isNew ? null : bike.currentOdometer());
        if (!isNew) {
            name.setValue(bike.name());
            plate.setValue(bike.plateNumber());
        }
        String[] image = {isNew ? null : bike.imagePath()};
        Div fields = new Div(name, plate, year, km, new Paragraph("Foto motor (opsional)"),
                Ui.imageUpload(storage, path -> image[0] = path));
        fields.addClassName("mc-card");
        dialog.add(fields);

        Button save = Ui.primary("Simpan");
        ViewSupport.saving(dialog, save, () -> {
            if (isNew) {
                garage.add(user.id(), name.getValue(), plate.getValue(), ViewSupport.value(year, 0),
                        ViewSupport.value(km, -1), image[0]);
            } else {
                garage.update(user.id(), bike.id(), name.getValue(), plate.getValue(),
                        ViewSupport.value(year, 0), ViewSupport.value(km, -1), image[0]);
            }
            dialog.close();
            Ui.success("Data motor disimpan");
            refresh();
        });
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), save);
        dialog.open();
    }
}
