package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import no.nordicbit.railtrack.domain.RailTrackModels.AntallRad;
import no.nordicbit.railtrack.domain.RailTrackModels.DagTrend;
import no.nordicbit.railtrack.domain.RailTrackModels.OmradeStatistikk;
import no.nordicbit.railtrack.domain.RailTrackModels.StatistikkOversikt;
import no.nordicbit.railtrack.domain.Rolle;
import no.nordicbit.railtrack.service.AvvikService;

import java.util.List;
import java.util.Map;

@Route(value = "ledelse", layout = MainLayout.class)
@PageTitle("Ledelsesoversikt | RailTrack")
@RolesAllowed({"LEDELSE", "DRIFTSKOORDINATOR", "KVALITETSINGENIOR"})
public class LedelseDashboardView extends VerticalLayout {

    public LedelseDashboardView(AvvikService service, SecurityHelper security) {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        var bruker = security.krevBruker();
        StatistikkOversikt stats = service.hentStatistikk(bruker);

        H2 tittel = new H2("Styringsoversikt — nøkkeltall og utvikling (Område 1–3)");
        tittel.getStyle().set("margin", "0").set("color", "#142B49");

        Paragraph beskrivelse = new Paragraph(
                "Sanntidsaggregert styringsgrunnlag direkte fra PostgreSQL (SQL GROUP BY og 7-dagers tidsserie) uten manuell rapportering.");
        beskrivelse.getStyle().set("margin", "0.2rem 0 0 0").set("color", "#465466");

        VerticalLayout toppTekst = new VerticalLayout(tittel, beskrivelse);
        toppTekst.setPadding(false);
        toppTekst.setSpacing(false);

        HorizontalLayout toppRad = new HorizontalLayout(toppTekst);
        toppRad.setWidthFull();
        toppRad.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toppRad.setAlignItems(Alignment.CENTER);

        if (bruker.rolle() == Rolle.LEDELSE) {
            Button nedboring = new Button("Se enkeltavvik (lesemodus) →", e ->
                    getUI().ifPresent(ui -> ui.navigate(
                            AvvikOversiktView.class, QueryParameters.simple(Map.of("vis", "alle")))));
            nedboring.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
            toppRad.add(nedboring);
        }

        Div kpiGrid = new Div();
        kpiGrid.addClassName("rt-kpi-grid");
        kpiGrid.add(
                lagKpiKort("Åpne avvik totalt", String.valueOf(stats.totaltAapne()), "#142B49",
                        stats.ikkeTildelteAapne() + " venter på tildeling"),
                lagKpiKort("Kritiske åpne avvik", String.valueOf(stats.totaltKritiskeAapne()), "#A50E0E",
                        "Krever høyeste prioritet"),
                lagKpiKort("Venter på kontroll / lukking", String.valueOf(stats.tilKontroll()), "#005EB8",
                        "Utbedret og klar for verifisering"),
                lagKpiKort("Lukkede avvik", String.valueOf(stats.totaltLukkede()), "#0D652D",
                        "Verifisert og avsluttet")
        );

        Div omradeKort = new Div();
        omradeKort.addClassName("rt-card");
        omradeKort.setWidthFull();
        H3 omradeTittel = new H3("Belastning og status per driftsområde");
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

        Div trendKort = lagTrendKort(stats.trendSiste7Dager());

        HorizontalLayout bunn = new HorizontalLayout(
                lagFordelingsKort("Fordeling per status", stats.perStatus()),
                lagFordelingsKort("Fordeling per kategori (risikoområder)", stats.perKategori())
        );
        bunn.setWidthFull();

        add(toppRad, kpiGrid, omradeKort, trendKort, bunn);
    }

    private static Div lagKpiKort(String etikett, String verdi, String farge, String undertekst) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        Span v = new Span(verdi);
        v.addClassName("rt-kpi-value");
        v.getStyle().set("color", farge).set("display", "block");
        Span l = new Span(etikett);
        l.addClassName("rt-kpi-label");
        l.getStyle().set("display", "block").set("font-weight", "600");
        Span sub = new Span(undertekst);
        sub.getStyle().set("font-size", "0.78rem").set("color", "#465466");
        kort.add(v, l, sub);
        return kort;
    }

    private static Div lagTrendKort(List<DagTrend> trend) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        long sumInn = trend.stream().mapToLong(DagTrend::innmeldte).sum();
        long sumLukk = trend.stream().mapToLong(DagTrend::lukkede).sum();
        long netto = sumInn - sumLukk;
        String vurdering = netto > 0
                ? "Restansen økte med +" + netto + " avvik siste 7 dager — følg med på kapasitet og tildeling."
                : netto < 0
                ? "Restansen sank med " + netto + " avvik siste 7 dager — god fremdrift på utbedring."
                : "Balanse mellom innmeldte og lukkede avvik siste 7 dager.";

        H3 h = new H3("Utvikling siste 7 dager (fortid → fremtidig belastning)");
        h.getStyle().set("margin", "0 0 0.35rem 0");

        Div oppsummering = new Div();
        oppsummering.addClassName("rt-info-banner");
        oppsummering.getStyle().set("margin-bottom", "0.75rem").set("font-size", "0.88rem");
        oppsummering.setText("Innmeldte: " + sumInn + " | Lukkede: " + sumLukk + " — " + vurdering);

        Grid<DagTrend> grid = new Grid<>(DagTrend.class, false);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_COMPACT);
        grid.setAllRowsVisible(true);
        grid.addColumn(DagTrend::dato).setHeader("Dato");
        grid.addColumn(DagTrend::innmeldte).setHeader("Nye innmeldte");
        grid.addColumn(DagTrend::lukkede).setHeader("Lukkede");
        grid.addColumn(d -> {
            long diff = d.innmeldte() - d.lukkede();
            return diff > 0 ? "+" + diff : String.valueOf(diff);
        }).setHeader("Netto endring");
        grid.setItems(trend);

        kort.add(h, oppsummering, grid);
        return kort;
    }

    private static Div lagFordelingsKort(String tittel, List<AntallRad> rader) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        H3 h = new H3(tittel);
        h.getStyle().set("margin", "0 0 0.75rem 0");
        kort.add(h);

        long maks = rader.stream().mapToLong(AntallRad::antall).max().orElse(1L);
        if (maks == 0) maks = 1L;

        for (AntallRad rad : rader) {
            Div blokk = new Div();
            blokk.getStyle().set("padding", "0.35rem 0").set("border-bottom", "1px solid #E6EBF1");

            HorizontalLayout linje = new HorizontalLayout();
            linje.setWidthFull();
            linje.setJustifyContentMode(JustifyContentMode.BETWEEN);
            linje.setPadding(false);

            Span navn = new Span(rad.navn());
            Span antall = new Span(String.valueOf(rad.antall()));
            antall.getStyle().set("font-weight", "700").set("color", "#142B49");
            linje.add(navn, antall);

            Div spor = new Div();
            spor.getStyle()
                    .set("height", "6px")
                    .set("background", "#E8F2FC")
                    .set("border-radius", "999px")
                    .set("margin-top", "0.25rem");
            Div fyll = new Div();
            long prosent = Math.round((rad.antall() * 100.0) / maks);
            fyll.getStyle()
                    .set("height", "100%")
                    .set("width", prosent + "%")
                    .set("background", "#005EB8")
                    .set("border-radius", "999px");
            spor.add(fyll);

            blokk.add(linje, spor);
            kort.add(blokk);
        }
        return kort;
    }
}
