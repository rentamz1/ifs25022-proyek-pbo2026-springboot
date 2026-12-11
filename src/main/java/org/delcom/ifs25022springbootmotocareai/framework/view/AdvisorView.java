package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.List;
import org.delcom.ifs25022springbootmotocareai.domain.entity.*;
import org.delcom.ifs25022springbootmotocareai.domain.repository.IUserRepository;
import org.delcom.ifs25022springbootmotocareai.framework.auth.AuthSession;
import org.delcom.ifs25022springbootmotocareai.usecase.MechanicAdvisorUseCase;
import org.delcom.ifs25022springbootmotocareai.usecase.MotorcycleUseCase;

@Route(value = "advisor", layout = MainLayout.class)
@PageTitle("Asisten Mekanik | MotoCare AI")
public class AdvisorView extends Div {

    public AdvisorView(IUserRepository users, MotorcycleUseCase garage, MechanicAdvisorUseCase advisor) {
        addClassName("mc-page");
        AuthSession.currentUser(users).ifPresent(user -> {
            List<Motorcycle> bikes = garage.list(user.id(), null);
            Select<Motorcycle> bike = new Select<>();
            bike.setLabel("Motor");
            bike.setItems(bikes);
            bike.setItemLabelGenerator(m -> m == null ? "" : m.name() + " · " + m.plateNumber());
            TextArea complaint = new TextArea("Keluhan atau kebutuhan");
            complaint.setHelperText("Contoh: tarikan awal bergetar saat macet");
            complaint.setMaxLength(1000);
            ProgressBar progress = new ProgressBar();
            progress.setIndeterminate(true);
            progress.setVisible(false);
            progress.getElement().setAttribute("aria-label", "AI sedang memproses");
            Div result = ViewSupport.cards();
            Button ask = Ui.primary("Analisis");
            ask.setEnabled(!bikes.isEmpty());
            if (!bikes.isEmpty()) {
                bike.setValue(bikes.getFirst());
            }
            ask.addClickListener(e -> {
                int bikeId = bike.getValue().id();
                String text = complaint.getValue();
                ask.setEnabled(false);
                progress.setVisible(true);
                result.removeAll();
                ViewSupport.async(() -> advisor.diagnose(user.id(), bikeId, text),
                        diagnosis -> show(diagnosis, result), () -> {
                            progress.setVisible(false);
                            ask.setEnabled(true);
                        });
            });
            add(new H1("Asisten Mekanik"), new PageCard(null, bike, complaint, progress, ask,
                    new Paragraph("Hasil AI adalah saran awal. Pastikan ke mekanik, terutama untuk rem dan ban.")),
                    result);
        });
    }

    private void show(AiMechanicDiagnosis diagnosis, Div result) {
        result.add(new PageCard("Diagnosis",
                new Paragraph("Komponen: " + diagnosis.komponenTerkait()),
                new Paragraph("Urgensi: " + diagnosis.tingkatUrgensi()),
                new Paragraph(diagnosis.analisisKerusakan())));
        result.add(card("Pilihan terbaik", diagnosis.bestPickSparepart()));
        diagnosis.alternatifSparepart().forEach(item -> result.add(card("Alternatif", item)));
        diagnosis.rekomendasiAlatAksesori().forEach(item -> result.add(card("Alat / aksesori", item)));
    }

    private PageCard card(String title, SparePartRecommendation item) {
        return new PageCard(title, new Paragraph(item.name()), new Paragraph(item.reason()),
                link(item.tokopediaUrl(), "Cari di Tokopedia", item.name()),
                link(item.shopeeUrl(), "Cari di Shopee", item.name()));
    }

    private Anchor link(String url, String text, String name) {
        Anchor anchor = new Anchor(url, text);
        anchor.getElement().setAttribute("target", "_blank");
        anchor.getElement().setAttribute("rel", "noopener noreferrer");
        anchor.getElement().setAttribute("aria-label", text + ": " + name);
        return anchor;
    }
}
