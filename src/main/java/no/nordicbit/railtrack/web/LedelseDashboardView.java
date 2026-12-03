package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import no.nordicbit.railtrack.avvik.AvvikStatus;
import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.AntallRad;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.MaanedTrend;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.OmradeStatistikk;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.PeriodeSammenligning;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.StatistikkOversikt;
import no.nordicbit.railtrack.statistikk.StatistikkTjeneste;
import no.nordicbit.railtrack.web.komponenter.SesongGrafKomponent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Strategisk styringsbilde for Ledelse (også tilgjengelig for Driftskoordinator/Kvalitetsingeniør).
 * Beholder kunde-godkjent 12-måneders sesong- og fagkategorigraf, områdefordeling og prosessflyt.
 * Aggregert på område- og fagnivå uten individovervåking (AML/GDPR).
 */
@Route(value = "ledelse", layout = MainLayout.class)
@PageTitle("Situasjonsbilde | RailTrack")
@RolesAllowed({"LEDELSE", "DRIFTSKOORDINATOR", "KVALITETSINGENIOR"})
public class LedelseDashboardView extends VerticalLayout {

    public LedelseDashboardView(StatistikkTjeneste statistikkTjeneste, SecurityHelper security) {
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("max-width", "1240px").set("margin", "0 auto").set("box-sizing", "border-box");

        var bruker = security.krevBruker();
        StatistikkOversikt stats = statistikkTjeneste.hentStatistikk(bruker);

        add(
                lagToppseksjon(bruker.rolle(), stats),
                lagKpiRad(stats),
                new SesongGrafKomponent(stats),
                lagNedreRad(stats)
        );
    }

    private HorizontalLayout lagToppseksjon(Rolle rolle, StatistikkOversikt stats) {
        H2 tittel = new H2("Styringsoversikt — sesong, fag og område (Område 1–3)");
        tittel.getStyle().set("margin", "0").set("color", "#142B49");

        Paragraph under = new Paragraph(
                stats.totaltAapne() + " åpne avvik på tvers av tre driftsområder · "
                        + stats.totaltKritiskeAapne() + " kritiske · Aggregert uten individmåling (AML/GDPR).");
        under.getStyle().set("margin", "0.25rem 0 0 0").set("color", "#465466").set("font-weight", "500");

        VerticalLayout venstre = new VerticalLayout(tittel, under);
        venstre.setPadding(false);
        venstre.setSpacing(false);

        HorizontalLayout rad = new HorizontalLayout(venstre);
        rad.setWidthFull();
        rad.setJustifyContentMode(JustifyContentMode.BETWEEN);
        rad.setAlignItems(Alignment.CENTER);

        if (rolle == Rolle.LEDELSE) {
            Button nedboring = new Button("Se avviksliste (lesemodus) →", e ->
                    getUI().ifPresent(ui -> ui.navigate(
                            AvvikOversiktView.class, QueryParameters.simple(Map.of("vis", "alle")))));
            nedboring.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
            rad.add(nedboring);
        }
        return rad;
    }

    private Div lagKpiRad(StatistikkOversikt stats) {
        PeriodeSammenligning p = stats.periodeSammenligning();
        double mndSnitt = stats.trendSiste12Maaneder().stream()
                .mapToLong(MaanedTrend::innmeldte).average().orElse(0.0);

        Div grid = new Div();
        grid.addClassName("rt-kpi-grid");
        grid.add(
                lagStyringsKort(
                        "Kritiske åpne avvik",
                        stats.totaltKritiskeAapne() + " åpne nå",
                        stats.totaltKritiskeAapne() > 0 ? "#A50E0E" : "#0D652D",
                        stats.totaltKritiskeAapne() > 0 ? "#FCE8E6" : "#E6F4EA",
                        stats.totaltKritiskeAapne() > 0
                                ? "Krever høyeste prioritet og løpende oppfølging"
                                : "Ingen kritiske åpne avvik registrert"
                ),
                lagStyringsKort(
                        "Åpen restanse nå",
                        stats.totaltAapne() + " åpne",
                        "#142B49",
                        "#E8F2FC",
                        stats.ikkeTildelteAapne() + " uten ansvarlig · " + stats.tilKontroll() + " til kontroll"
                ),
                lagStyringsKort(
                        "Gj.sn. behandlingstid (lukkede)",
                        formaterTimer(p.snittBehandlingTimerNaa()),
                        "#005EB8",
                        "#E8F2FC",
                        "Siste 90 dager · 12-mnd snitt: " + formaterTimer(p.snittBehandlingTimerAar())
                ),
                lagStyringsKort(
                        "Innmeldt takt (siste 30 d)",
                        p.innmeldteNaa30d() + " nye",
                        p.innmeldteNaa30d() > mndSnitt * 1.25 ? "#9A4D00" : "#0D652D",
                        p.innmeldteNaa30d() > mndSnitt * 1.25 ? "#FEF3E0" : "#E6F4EA",
                        "12-mnd gjennomsnitt: " + String.format(Locale.ROOT, "%.1f avvik/mnd", mndSnitt)
                )
        );
        return grid;
    }

    private static Div lagStyringsKort(String overskrift, String hovedTall, String farge, String bakgrunn, String kontekst) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.getStyle()
                .set("border-top", "4px solid " + farge)
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "0.35rem");

        Span q = new Span(overskrift);
        q.getStyle().set("font-size", "0.82rem").set("font-weight", "600").set("color", "#465466");

        Span val = new Span(hovedTall);
        val.getStyle()
                .set("font-size", "1.6rem")
                .set("font-weight", "700")
                .set("color", farge)
                .set("line-height", "1.15");

        Span ctx = new Span(kontekst);
        ctx.getStyle()
                .set("font-size", "0.82rem")
                .set("color", "#202B38")
                .set("background", bakgrunn)
                .set("padding", "0.35rem 0.55rem")
                .set("border-radius", "6px");

        kort.add(q, val, ctx);
        return kort;
    }

    private FlexLayout lagNedreRad(StatistikkOversikt stats) {
        Div omradeKort = lagOmradeStabletGrafKort(stats.perOmrade(), stats.totaltAapne());
        omradeKort.getStyle().set("flex", "1 1 480px");

        Div prosessKort = lagAapenProsessFlytKort(stats);
        prosessKort.getStyle().set("flex", "1 1 380px");

        FlexLayout rad = new FlexLayout(omradeKort, prosessKort);
        rad.setWidthFull();
        rad.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        rad.getStyle().set("gap", "1rem");
        return rad;
    }

    private Div lagOmradeStabletGrafKort(List<OmradeStatistikk> omrader, long totaltAapne) {
        Div kort = new Div();
        kort.addClassName("rt-card");

        H3 h = new H3("Fordeling av åpne avvik per område (klikk for å se listen)");
        h.getStyle().set("margin", "0 0 0.2rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph("Lengden viser hvert områdes andel av alle " + totaltAapne
                + " åpne avvik, fargekodet etter alvorlighetsgrad.");
        p.getStyle().set("margin", "0 0 0.85rem 0").set("font-size", "0.85rem").set("color", "#465466");

        kort.add(h, p);

        long nevner = Math.max(1L, totaltAapne);

        for (OmradeStatistikk o : omrader) {
            long andelPct = Math.round((o.aapne() * 100.0) / nevner);

            Div blokk = new Div();
            blokk.getStyle()
                    .set("margin-bottom", "0.75rem")
                    .set("padding", "0.55rem 0.7rem")
                    .set("border-radius", "8px")
                    .set("border", "1px solid #E6EBF1")
                    .set("cursor", "pointer");
            blokk.setTitle("Klikk for å se åpne avvik i " + o.omradeNavn());
            blokk.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate(
                    AvvikOversiktView.class,
                    QueryParameters.simple(Map.of("vis", "alle", "omrade", String.valueOf(o.omradeId()))))));

            HorizontalLayout topp = new HorizontalLayout();
            topp.setWidthFull();
            topp.setPadding(false);
            topp.setJustifyContentMode(JustifyContentMode.BETWEEN);

            Span navn = new Span(o.omradeNavn() + " →");
            navn.getStyle().set("font-weight", "700").set("color", "#005EB8");

            Span tall = new Span(o.aapne() + " av " + totaltAapne + " åpne (" + andelPct + " %)"
                    + (o.kritiskeAapne() > 0 ? " · " + o.kritiskeAapne() + " kritisk" : ""));
            tall.getStyle().set("font-size", "0.82rem").set("color", "#465466");
            topp.add(navn, tall);

            Div spor = new Div();
            spor.getStyle()
                    .set("height", "22px")
                    .set("width", "100%")
                    .set("background", "#EEF2F6")
                    .set("border-radius", "6px")
                    .set("overflow", "hidden")
                    .set("display", "flex")
                    .set("margin-top", "0.3rem");

            if (o.aapne() > 0) {
                Div aktivStolpe = new Div();
                aktivStolpe.getStyle()
                        .set("width", andelPct + "%")
                        .set("height", "100%")
                        .set("display", "flex");

                leggTilSegment(aktivStolpe, o.kritiskeAapne(), o.aapne(), "#C5221F", "Kritisk");
                leggTilSegment(aktivStolpe, o.hoyeAapne(), o.aapne(), "#E37400", "Høy");
                leggTilSegment(aktivStolpe, o.middelsAapne(), o.aapne(), "#005EB8", "Middels");
                leggTilSegment(aktivStolpe, o.laveAapne(), o.aapne(), "#1E8E3E", "Lav");
                spor.add(aktivStolpe);
            }

            blokk.add(topp, spor);
            kort.add(blokk);
        }

        HorizontalLayout legend = new HorizontalLayout(
                lagLegendPunkt("#C5221F", "■ Kritisk"),
                lagLegendPunkt("#E37400", "▲ Høy"),
                lagLegendPunkt("#005EB8", "◆ Middels"),
                lagLegendPunkt("#1E8E3E", "● Lav")
        );
        legend.setSpacing(true);
        kort.add(legend);
        return kort;
    }

    private static void leggTilSegment(Div beholder, long verdi, long total, String farge, String etikett) {
        if (verdi <= 0 || total <= 0) {
            return;
        }
        double pct = (verdi * 100.0) / total;
        Div seg = new Div();
        seg.setText(String.valueOf(verdi));
        seg.setTitle(etikett + ": " + verdi);
        seg.getStyle()
                .set("width", pct + "%")
                .set("background", farge)
                .set("color", "#FFFFFF")
                .set("font-size", "0.76rem")
                .set("font-weight", "700")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center");
        beholder.add(seg);
    }

    private Div lagAapenProsessFlytKort(StatistikkOversikt stats) {
        Map<String, Long> antallPerStatus = new LinkedHashMap<>();
        for (AvvikStatus s : AvvikStatus.values()) {
            antallPerStatus.put(s.dbVerdi(), 0L);
        }
        for (AntallRad r : stats.perStatus()) {
            antallPerStatus.put(r.navn(), r.antall());
        }

        Div kort = new Div();
        kort.addClassName("rt-card");

        H3 h = new H3("Hvor i arbeidsflyten står de åpne avvikene?");
        h.getStyle().set("margin", "0 0 0.2rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph("Fordeling av de " + stats.totaltAapne()
                + " åpne avvikene (" + stats.totaltLukkede() + " lukkede avvik i historikken).");
        p.getStyle().set("margin", "0 0 0.85rem 0").set("font-size", "0.85rem").set("color", "#465466");

        VerticalLayout stegListe = new VerticalLayout();
        stegListe.setPadding(false);
        stegListe.setSpacing(false);
        stegListe.getStyle().set("gap", "0.45rem");

        AvvikStatus[] aapneSteg = {
                AvvikStatus.REGISTRERT,
                AvvikStatus.TILDELT,
                AvvikStatus.UNDER_VURDERING,
                AvvikStatus.UNDER_UTBEDRING,
                AvvikStatus.TIL_KONTROLL
        };
        long nevner = Math.max(1L, stats.totaltAapne());

        for (AvvikStatus s : aapneSteg) {
            long antall = antallPerStatus.getOrDefault(s.dbVerdi(), 0L);
            long pct = Math.round((antall * 100.0) / nevner);

            Div rad = new Div();
            rad.setWidthFull();

            HorizontalLayout topp = new HorizontalLayout();
            topp.setWidthFull();
            topp.setPadding(false);
            topp.setJustifyContentMode(JustifyContentMode.BETWEEN);

            Span lbl = new Span(s.dbVerdi());
            lbl.getStyle().set("font-size", "0.86rem").set("font-weight", "600").set("color", "#142B49");
            Span tall = new Span(antall + " (" + pct + " %)");
            tall.getStyle().set("font-size", "0.84rem").set("color", "#465466");
            topp.add(lbl, tall);

            Div spor = new Div();
            spor.getStyle()
                    .set("height", "8px")
                    .set("width", "100%")
                    .set("background", "#EEF2F6")
                    .set("border-radius", "999px")
                    .set("margin-top", "0.2rem");
            Div fyll = new Div();
            fyll.getStyle()
                    .set("height", "100%")
                    .set("width", pct + "%")
                    .set("background", "#005EB8")
                    .set("border-radius", "999px");
            spor.add(fyll);

            rad.add(topp, spor);
            stegListe.add(rad);
        }

        kort.add(h, p, stegListe);
        return kort;
    }

    private static String formaterTimer(double timer) {
        if (timer <= 0.1) return "—";
        if (timer < 24.0) return String.format(Locale.ROOT, "%.0f timer", timer);
        return String.format(Locale.ROOT, "%.1f dager", timer / 24.0);
    }

    private static HorizontalLayout lagLegendPunkt(String farge, String tekst) {
        Span prikk = new Span();
        prikk.getStyle()
                .set("display", "inline-block")
                .set("width", "10px")
                .set("height", "10px")
                .set("border-radius", "3px")
                .set("background", farge);
        Span lbl = new Span(tekst);
        lbl.getStyle().set("font-size", "0.8rem").set("color", "#465466");
        HorizontalLayout hl = new HorizontalLayout(prikk, lbl);
        hl.setAlignItems(Alignment.CENTER);
        hl.setPadding(false);
        hl.getStyle().set("gap", "0.35rem");
        return hl;
    }
}
