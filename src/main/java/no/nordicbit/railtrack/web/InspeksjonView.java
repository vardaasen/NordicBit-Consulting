package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.BrukerRepository;
import no.nordicbit.railtrack.bruker.Handling;
import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.felles.DomeneUnntak;
import no.nordicbit.railtrack.inspeksjon.InspeksjonKommandoer.OpprettInspeksjonsoppdragKommando;
import no.nordicbit.railtrack.inspeksjon.InspeksjonTjeneste;
import no.nordicbit.railtrack.inspeksjon.Inspeksjonsoppdrag;
import no.nordicbit.railtrack.komponent.Komponent;
import no.nordicbit.railtrack.komponent.KomponentRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Dedikert side for beskrevne inspeksjonsoppdrag (/web/inspeksjoner — END-03 / ADR-008).
 * Skjema for utsendelse vises kun for roller som har Handling.OPPRETT_INSPEKSJONSOPPDRAG i aktiv Driftsmodell.
 */
@Route(value = "inspeksjoner", layout = MainLayout.class)
@PageTitle("Inspeksjonsoppdrag | RailTrack")
@PermitAll
public class InspeksjonView extends VerticalLayout {

    private final InspeksjonTjeneste tjeneste;
    private final SecurityHelper security;
    private final Grid<Inspeksjonsoppdrag> grid = new Grid<>(Inspeksjonsoppdrag.class, false);

    public InspeksjonView(
            InspeksjonTjeneste tjeneste,
            KomponentRepository komponentRepository,
            BrukerRepository brukerRepository,
            SecurityHelper security) {
        this.tjeneste = tjeneste;
        this.security = security;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 tittel = new H2("Beskrevne inspeksjonsoppdrag (Område 1–3)");
        tittel.getStyle().set("margin", "0").set("color", "#142B49");
        Paragraph sub = new Paragraph("Felttekniker sendes kun på beskrevne inspeksjonsoppdrag knyttet til en konkret komponent i anleggsregisteret.");
        sub.getStyle().set("margin", "0.2rem 0 0 0").set("color", "#465466").set("font-size", "0.92rem");
        add(tittel, sub);

        if (security.harTilgang(Handling.OPPRETT_INSPEKSJONSOPPDRAG)) {
            add(lagOpprettKort(komponentRepository.hentKomponenter(), brukerRepository.hentAlleAktive()));
        }

        add(lagTabellKort());
        oppdater();
    }

    private Div lagOpprettKort(List<Komponent> komponenter, List<BrukerInfo> brukere) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        H3 h = new H3("Send ut nytt beskrevet inspeksjonsoppdrag");
        h.getStyle().set("margin", "0 0 0.6rem 0").set("font-size", "1rem").set("color", "#142B49");

        ComboBox<Komponent> kompValg = new ComboBox<>("Komponent som skal inspiseres *");
        kompValg.setItems(komponenter);
        kompValg.setItemLabelGenerator(k -> k.kode() + " — " + k.navn() + " (" + k.omradeNavn() + ")");
        kompValg.setWidthFull();

        ComboBox<BrukerInfo> ansvarligValg = new ComboBox<>("Ansvarlig (Felttekniker) *");
        ansvarligValg.setItems(brukere);
        ansvarligValg.setItemLabelGenerator(b -> b.navn() + " (" + b.rolle().visningsnavn() + ")");
        brukere.stream().filter(b -> b.rolle() == Rolle.FELTTEKNIKER).findFirst().ifPresent(ansvarligValg::setValue);
        ansvarligValg.setWidthFull();

        DatePicker datoFelt = new DatePicker("Planlagt dato *");
        datoFelt.setValue(LocalDate.now());

        TextField tittelFelt = new TextField("Oppdragstittel *");
        tittelFelt.setPlaceholder("F.eks. Kvartalskontroll av sporveksel 14");
        tittelFelt.setWidthFull();

        TextArea beskrivelseFelt = new TextArea("Oppdragsbeskrivelse (påkrevd, minst 5 tegn) *");
        beskrivelseFelt.setPlaceholder("Beskriv nøyaktig hva som skal kontrolleres, måles og eventuelt fotograferes...");
        beskrivelseFelt.setWidthFull();
        beskrivelseFelt.setMinHeight("85px");

        Button send = new Button("Send ut inspeksjonsoppdrag", e -> {
            try {
                tjeneste.opprett(security.krevBruker(), new OpprettInspeksjonsoppdragKommando(
                        kompValg.getValue() == null ? null : kompValg.getValue().id(),
                        ansvarligValg.getValue() == null ? null : ansvarligValg.getValue().id(),
                        tittelFelt.getValue(),
                        beskrivelseFelt.getValue(),
                        datoFelt.getValue() == null ? null : datoFelt.getValue().toString()
                ));
                tittelFelt.clear();
                beskrivelseFelt.clear();
                oppdater();
                Notification n = Notification.show("Inspeksjonsoppdraget ble sendt ut.", 3500, Notification.Position.TOP_END);
                n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (DomeneUnntak ex) {
                Notification n = Notification.show(ex.getMessage(), 4500, Notification.Position.TOP_END);
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        send.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout rad1 = new HorizontalLayout(kompValg, ansvarligValg, datoFelt);
        rad1.setWidthFull();
        kort.add(h, rad1, tittelFelt, beskrivelseFelt, send);
        return kort;
    }

    private Div lagTabellKort() {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();
        kort.getStyle().set("flex-grow", "1");

        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setWidthFull();
        grid.setAllRowsVisible(true);

        grid.addComponentColumn(o -> {
            Span pill = new Span(o.komponentKode());
            pill.addClassName("rt-komp-pill");
            return pill;
        }).setHeader("Kode").setAutoWidth(true).setFlexGrow(0);

        grid.addComponentColumn(o -> {
            Div d = new Div();
            Span t = new Span(o.tittel());
            t.getStyle().set("font-weight", "600").set("color", "#142B49").set("display", "block");
            Span b = new Span(o.beskrivelse());
            b.getStyle().set("font-size", "0.84rem").set("color", "#465466");
            d.add(t, b);
            return d;
        }).setHeader("Oppdrag og beskrivelse").setFlexGrow(3);

        grid.addColumn(o -> o.komponentNavn() + " · " + o.omradeNavn()).setHeader("Komponent").setFlexGrow(1);
        grid.addColumn(Inspeksjonsoppdrag::tildeltTilNavn).setHeader("Ansvarlig").setAutoWidth(true);
        grid.addColumn(o -> o.planlagtDato().toString()).setHeader("Dato").setSortable(true).setAutoWidth(true);
        grid.addComponentColumn(o -> {
            Span st = new Span(o.status().dbVerdi());
            st.setClassName("rt-badge rt-status-pill");
            return st;
        }).setHeader("Status").setAutoWidth(true);
        grid.addColumn(o -> String.valueOf(o.antallAvvik())).setHeader("Meldte avvik").setAutoWidth(true);

        kort.add(grid);
        return kort;
    }

    private void oppdater() {
        grid.setItems(tjeneste.hentOppdrag(security.krevBruker(), null));
    }
}
