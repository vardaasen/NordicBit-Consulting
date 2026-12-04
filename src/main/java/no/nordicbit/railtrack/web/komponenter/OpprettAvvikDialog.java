package no.nordicbit.railtrack.web.komponenter;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import no.nordicbit.railtrack.avvik.Alvorlighetsgrad;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikDetalj;
import no.nordicbit.railtrack.avvik.AvvikModeller.DuplikatTreff;
import no.nordicbit.railtrack.avvik.AvvikModeller.OpprettAvvikKommando;
import no.nordicbit.railtrack.avvik.AvvikTjeneste;
import no.nordicbit.railtrack.felles.DomeneUnntak;
import no.nordicbit.railtrack.komponent.Komponent;
import no.nordicbit.railtrack.web.SecurityHelper;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Komponent-først dialog for registrering av avvik med eksakt duplikatkontroll på komponenten (END-02).
 */
public class OpprettAvvikDialog extends Dialog {

    public OpprettAvvikDialog(
            List<Komponent> komponenter,
            AvvikTjeneste avvikTjeneste,
            SecurityHelper security,
            Consumer<Long> vedOpprettetEllerValgt) {
        setHeaderTitle("Registrer avvik på beskrevet komponent");
        setWidth("min(660px, 95vw)");

        ComboBox<Komponent> kompFelt = new ComboBox<>("Komponent som inspiseres *");
        kompFelt.setItems(komponenter);
        kompFelt.setItemLabelGenerator(k -> k.kode() + " — " + k.navn() + " (" + k.omradeNavn() + " · " + k.kategoriNavn() + ")");
        kompFelt.setWidthFull();

        Div kompInfo = new Div();
        kompInfo.addClassName("rt-info-banner");
        kompInfo.setWidthFull();
        kompInfo.setVisible(false);

        Div dupBanner = new Div();
        dupBanner.addClassName("rt-dup-warning");
        dupBanner.setWidthFull();
        dupBanner.setVisible(false);

        ComboBox<Alvorlighetsgrad> alvorFelt = new ComboBox<>("Alvorlighetsgrad *");
        alvorFelt.setItems(Alvorlighetsgrad.values());
        alvorFelt.setItemLabelGenerator(Alvorlighetsgrad::etikettMedSymbol);
        alvorFelt.setValue(Alvorlighetsgrad.MIDDELS);
        alvorFelt.setWidthFull();

        TextField tittelFelt = new TextField("Kort tittel *");
        tittelFelt.setPlaceholder("F.eks. Ustabilt hovedsignal ved sporveksel 14");
        tittelFelt.setWidthFull();

        TextArea beskrFelt = new TextArea("Beskrivelse av funn *");
        beskrFelt.setPlaceholder("Beskriv observasjon på komponenten, omfang og eventuelle strakstiltak...");
        beskrFelt.setWidthFull();
        beskrFelt.setMinHeight("110px");

        kompFelt.addValueChangeListener(e -> {
            Komponent valgt = e.getValue();
            if (valgt == null) {
                kompInfo.setVisible(false);
                dupBanner.setVisible(false);
                return;
            }
            kompInfo.setText(valgt.omradeNavn() + " · " + valgt.kategoriNavn()
                    + " · Fast lokasjon: " + valgt.sted() + " — " + valgt.beskrivelse());
            kompInfo.setVisible(true);

            List<DuplikatTreff> treff = avvikTjeneste.sjekkDuplikater(
                    security.krevBruker(), valgt.omradeId(), valgt.kategoriId(), valgt.id(), valgt.sted());
            if (treff.isEmpty()) {
                dupBanner.setVisible(false);
                return;
            }
            dupBanner.removeAll();
            Span head = new Span("Eksisterende åpne avvik for " + valgt.kode() + " / " + valgt.omradeNavn() + ":");
            head.getStyle().set("font-weight", "700").set("display", "block").set("margin-bottom", "0.35rem");
            dupBanner.add(head);
            for (DuplikatTreff d : treff) {
                HorizontalLayout rad = new HorizontalLayout();
                rad.setAlignItems(FlexComponent.Alignment.CENTER);
                String tag = Objects.equals(d.komponentId(), valgt.id()) ? "[Eksakt komponent] " : "[Område] ";
                rad.add(new Span(tag + "#" + d.id() + " " + d.tittel() + " (" + d.status().dbVerdi() + ")"));
                Button apne = new Button("Åpne #" + d.id(), ev -> {
                    close();
                    vedOpprettetEllerValgt.accept(d.id());
                });
                apne.addThemeVariants(ButtonVariant.LUMO_SMALL);
                rad.add(apne);
                dupBanner.add(rad);
            }
            dupBanner.setVisible(true);
        });

        Details matriseHjelp = new Details("Vis risikomatrise (Konsekvens × Sannsynlighet)",
                new RisikomatriseKomponent(null, true));
        matriseHjelp.setOpened(false);
        matriseHjelp.setWidthFull();

        VerticalLayout layout = new VerticalLayout(kompFelt, kompInfo, dupBanner, alvorFelt, matriseHjelp, tittelFelt, beskrFelt);
        layout.setPadding(false);
        layout.setSpacing(true);
        add(layout);

        Button avbryt = new Button("Avbryt", e -> close());
        Button lagre = new Button("Lagre avvik", e -> {
            Komponent valgt = kompFelt.getValue();
            if (valgt == null) {
                visFeil("Velg komponenten som inspiseres.");
                return;
            }
            try {
                AvvikDetalj opprettet = avvikTjeneste.opprettAvvik(security.krevBruker(), new OpprettAvvikKommando(
                        valgt.omradeId(), valgt.kategoriId(), valgt.id(), null,
                        tittelFelt.getValue(), valgt.sted(), beskrFelt.getValue(),
                        alvorFelt.getValue() == null ? null : alvorFelt.getValue().dbVerdi(), null));
                close();
                Notification n = Notification.show("Avvik #" + opprettet.avvik().id() + " registrert på " + valgt.kode() + ".",
                        3500, Notification.Position.TOP_END);
                n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                vedOpprettetEllerValgt.accept(opprettet.avvik().id());
            } catch (DomeneUnntak ex) {
                visFeil(ex.getMessage());
            }
        });
        lagre.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(avbryt, lagre);
    }

    private static void visFeil(String m) {
        Notification n = Notification.show(m, 4500, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
