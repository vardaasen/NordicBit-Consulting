package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import no.nordicbit.railtrack.domain.RailTrackModels.AntallRad;
import no.nordicbit.railtrack.domain.RailTrackModels.OmradeStatistikk;
import no.nordicbit.railtrack.domain.RailTrackModels.StatistikkOversikt;
import no.nordicbit.railtrack.service.AvvikService;

@Route(value = "ledelse", layout = MainLayout.class)
@PageTitle("Ledelsesoversikt | RailTrack")
@RolesAllowed({"LEDELSE", "DRIFTSKOORDINATOR", "KVALITETSINGENIOR"})
public class LedelseDashboardView extends VerticalLayout {

    public LedelseDashboardView(AvvikService service, SecurityHelper security) {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        StatistikkOversikt stats = service.hentStatistikk(security.krevBruker());

        H2 tittel = new H2("Ledelsesoversikt — nøkkeltall på tvers av Område 1, 2 og 3");
        tittel.getStyle().set("margin", "0").set("color", "#142B49");

        Paragraph beskrivelse = new Paragraph(
                "Sanntidsaggregert statistikk beregnet direkte i PostgreSQL (SQL GROUP BY og FILTER).");
        beskrivelse.getStyle().set("margin", "0").set("color", "#465466");

        Div kpiGrid = new Div();
        kpiGrid.addClassName("rt-kpi-grid");
        kpiGrid.add(
                lagKpiKort("Åpne avvik totalt", String.valueOf(stats.totaltAapne()), "#142B49"),
                lagKpiKort("Kritiske åpne avvik", String.valueOf(stats.totaltKritiskeAapne()), "#A50E0E"),
                lagKpiKort("Lukkede avvik", String.valueOf(stats.totaltLukkede()), "#0D652D")
        );

        Div omradeKort = new Div();
        omradeKort.addClassName("rt-card");
        omradeKort.setWidthFull();
        H3 omradeTittel = new H3("Fordeling per driftsområde");
        omradeTittel.getStyle().set("margin", "0 0 0.75rem 0");

        Grid<OmradeStatistikk> omradeGrid = new Grid<>(OmradeStatistikk.class, false);
        omradeGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        omradeGrid.setAllRowsVisible(true);
        omradeGrid.addColumn(OmradeStatistikk::omradeNavn).setHeader("Område");
        omradeGrid.addColumn(OmradeStatistikk::totaltAktive).setHeader("Totalt aktive");
        omradeGrid.addColumn(OmradeStatistikk::aapne).setHeader("Åpne");
        omradeGrid.addColumn(OmradeStatistikk::kritiskeAapne).setHeader("Kritiske åpne");
        omradeGrid.addColumn(OmradeStatistikk::lukkede).setHeader("Lukkede");
        omradeGrid.setItems(stats.perOmrade());
        omradeKort.add(omradeTittel, omradeGrid);

        HorizontalLayout bunn = new HorizontalLayout(
                lagFordelingsKort("Fordeling per status", stats.perStatus()),
                lagFordelingsKort("Fordeling per kategori", stats.perKategori())
        );
        bunn.setWidthFull();

        add(tittel, beskrivelse, kpiGrid, omradeKort, bunn);
    }

    private static Div lagKpiKort(String etikett, String verdi, String farge) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        Span v = new Span(verdi);
        v.addClassName("rt-kpi-value");
        v.getStyle().set("color", farge).set("display", "block");
        Span l = new Span(etikett);
        l.addClassName("rt-kpi-label");
        kort.add(v, l);
        return kort;
    }

    private static Div lagFordelingsKort(String tittel, java.util.List<AntallRad> rader) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        H3 h = new H3(tittel);
        h.getStyle().set("margin", "0 0 0.75rem 0");
        kort.add(h);

        for (AntallRad rad : rader) {
            HorizontalLayout linje = new HorizontalLayout();
            linje.setWidthFull();
            linje.setJustifyContentMode(JustifyContentMode.BETWEEN);
            linje.getStyle()
                    .set("padding", "0.4rem 0")
                    .set("border-bottom", "1px solid #E6EBF1");

            Span navn = new Span(rad.navn());
            Span antall = new Span(String.valueOf(rad.antall()));
            antall.getStyle().set("font-weight", "700").set("color", "#142B49");
            linje.add(navn, antall);
            kort.add(linje);
        }
        return kort;
    }
}
