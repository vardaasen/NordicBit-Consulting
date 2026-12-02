package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.Html;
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
import no.nordicbit.railtrack.domain.Alvorlighetsgrad;
import no.nordicbit.railtrack.domain.AvvikStatus;
import no.nordicbit.railtrack.domain.RailTrackModels.AntallRad;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikFilter;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikOversikt;
import no.nordicbit.railtrack.domain.RailTrackModels.DagTrend;
import no.nordicbit.railtrack.domain.RailTrackModels.OmradeStatistikk;
import no.nordicbit.railtrack.domain.RailTrackModels.StatistikkOversikt;
import no.nordicbit.railtrack.domain.Rolle;
import no.nordicbit.railtrack.service.AvvikService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Situasjonsbilde for Ledelse (og tilgjengelig for Driftskoordinator/Kvalitetsingeniør).
 * Direkte forankret i styrings-use-casene UC-L1..UC-L4 (ADR-006):
 *  - UC-L1: Hva brenner akkurat nå?
 *  - UC-L2: Ligger noe ufordelt eller står fast i prosessen?
 *  - UC-L3: Hvilket område (1, 2 eller 3) har størst trykk?
 *  - UC-L4: Tar vi igjen etterslepet, eller vokser køen?
 */
@Route(value = "ledelse", layout = MainLayout.class)
@PageTitle("Situasjonsbilde | RailTrack")
@RolesAllowed({"LEDELSE", "DRIFTSKOORDINATOR", "KVALITETSINGENIOR"})
public class LedelseDashboardView extends VerticalLayout {

    public LedelseDashboardView(AvvikService service, SecurityHelper security) {
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("max-width", "1240px").set("margin", "0 auto");

        var bruker = security.krevBruker();
        StatistikkOversikt stats = service.hentStatistikk(bruker);
        List<AvvikOversikt> aapneAvvik = service.sokAvvik(bruker,
                new AvvikFilter(null, null, null, null, null, "alvorlighet", null, Boolean.TRUE, null));

        add(
                lagToppseksjon(bruker.rolle(), stats),
                lagKontekstKpiRad(stats),
                lagKreverOppmerksomhetKort(aapneAvvik),
                lagGrafRad(stats),
                lagStatusLopKort(stats),
                lagKategoriKort(stats.perKategori())
        );
    }

    private HorizontalLayout lagToppseksjon(Rolle rolle, StatistikkOversikt stats) {
        H2 tittel = new H2("Situasjonsbilde — driftsavdeling (Område 1–3)");
        tittel.getStyle().set("margin", "0").set("color", "#142B49");

        String sammendrag = stats.totaltKritiskeAapne() > 0
                ? stats.totaltKritiskeAapne() + " kritisk åpent avvik krever oppfølging · "
                + stats.ikkeTildelteAapne() + " uten ansvarlig · "
                + stats.totaltAapne() + " åpne avvik totalt på tvers av tre områder."
                : "Ingen kritiske åpne avvik akkurat nå · "
                + stats.ikkeTildelteAapne() + " uten ansvarlig · "
                + stats.totaltAapne() + " åpne avvik totalt.";

        Paragraph under = new Paragraph(sammendrag);
        under.getStyle().set("margin", "0.25rem 0 0 0").set("color", "#465466").set("font-weight", "500");

        VerticalLayout venstre = new VerticalLayout(tittel, under);
        venstre.setPadding(false);
        venstre.setSpacing(false);

        HorizontalLayout rad = new HorizontalLayout(venstre);
        rad.setWidthFull();
        rad.setJustifyContentMode(JustifyContentMode.BETWEEN);
        rad.setAlignItems(Alignment.CENTER);

        if (rolle == Rolle.LEDELSE) {
            Button nedboring = new Button("Åpne detaljliste (lesemodus) →", e ->
                    getUI().ifPresent(ui -> ui.navigate(
                            AvvikOversiktView.class, QueryParameters.simple(Map.of("vis", "alle")))));
            nedboring.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
            rad.add(nedboring);
        }
        return rad;
    }

    private Div lagKontekstKpiRad(StatistikkOversikt stats) {
        long inn7 = stats.trendSiste7Dager().stream().mapToLong(DagTrend::innmeldte).sum();
        long lukk7 = stats.trendSiste7Dager().stream().mapToLong(DagTrend::lukkede).sum();
        long netto = inn7 - lukk7;
        String trendKontekst = netto > 0
                ? "Etterslepet økte med +" + netto + " siste 7 dager"
                : netto < 0
                ? "Etterslepet sank med " + netto + " siste 7 dager"
                : "I balanse siste 7 dager";

        Div grid = new Div();
        grid.addClassName("rt-kpi-grid");
        grid.add(
                lagSignalKort(
                        "Hva brenner nå?",
                        stats.totaltKritiskeAapne() + " kritiske",
                        stats.totaltKritiskeAapne() > 0 ? "#A50E0E" : "#0D652D",
                        stats.totaltKritiskeAapne() > 0 ? "#FCE8E6" : "#E6F4EA",
                        stats.totaltKritiskeAapne() > 0
                                ? "Krever umiddelbar prioritering og oppfølging"
                                : "Ingen kritiske avvik registrert som åpne"
                ),
                lagSignalKort(
                        "Ligger noe uten ansvarlig?",
                        stats.ikkeTildelteAapne() + " ufordelte",
                        stats.ikkeTildelteAapne() > 0 ? "#9A4D00" : "#0D652D",
                        stats.ikkeTildelteAapne() > 0 ? "#FEF3E0" : "#E6F4EA",
                        stats.ikkeTildelteAapne() > 0
                                ? "Venter på tildeling fra driftskoordinator"
                                : "Alle åpne avvik har tildelt ansvarlig"
                ),
                lagSignalKort(
                        "Hvor stopper arbeidet?",
                        stats.tilKontroll() + " til kontroll",
                        "#005EB8",
                        "#E8F2FC",
                        "Utbedret i felt — venter på kontroll før lukking"
                ),
                lagSignalKort(
                        "Utvikling siste 7 dager",
                        inn7 + " inn / " + lukk7 + " lukket",
                        netto > 0 ? "#142B49" : "#0D652D",
                        "#F3F5F7",
                        trendKontekst
                )
        );
        return grid;
    }

    private static Div lagSignalKort(String sporsmal, String hovedTall, String farge, String bakgrunn, String kontekst) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.getStyle()
                .set("border-top", "4px solid " + farge)
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "0.35rem");

        Span q = new Span(sporsmal);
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
                .set("padding", "0.3rem 0.55rem")
                .set("border-radius", "6px");

        kort.add(q, val, ctx);
        return kort;
    }

    /**
     * UC-L1 & UC-L2: Viser kun de konkrete avvikene som krever oppmerksomhet nå
     * (kritiske eller uten tildelt ansvarlig), som lesbare kort i stedet for rå tabell.
     */
    private Div lagKreverOppmerksomhetKort(List<AvvikOversikt> aapneAvvik) {
        List<AvvikOversikt> fokus = aapneAvvik.stream()
                .filter(a -> a.alvorlighetsgrad() == Alvorlighetsgrad.KRITISK
                        || a.ansvarligId() == null
                        || a.status() == AvvikStatus.TIL_KONTROLL)
                .limit(4)
                .toList();

        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        H3 h = new H3("Krever oppmerksomhet nå (kritiske, ufordelte eller klare for lukking)");
        h.getStyle().set("margin", "0 0 0.75rem 0").set("font-size", "1.05rem");
        kort.add(h);

        if (fokus.isEmpty()) {
            Div ok = new Div();
            ok.addClassName("rt-info-banner");
            ok.setText("Ingen kritiske, ufordelte eller ventende avvik akkurat nå.");
            kort.add(ok);
            return kort;
        }

        FlexLayout liste = new FlexLayout();
        liste.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        liste.getStyle().set("gap", "0.75rem");

        for (AvvikOversikt a : fokus) {
            Div item = new Div();
            item.getStyle()
                    .set("flex", "1 1 280px")
                    .set("border", "1px solid #D5DCE4")
                    .set("border-left", a.alvorlighetsgrad() == Alvorlighetsgrad.KRITISK
                            ? "4px solid #A50E0E"
                            : a.ansvarligId() == null ? "4px solid #B06000" : "4px solid #005EB8")
                    .set("border-radius", "8px")
                    .set("padding", "0.85rem")
                    .set("background", "#FAFBFD");

            String grunn = a.alvorlighetsgrad() == Alvorlighetsgrad.KRITISK
                    ? "KRITISK — krever oppfølging"
                    : a.ansvarligId() == null
                    ? "UTEN ANSVARLIG — venter tildeling"
                    : "KLAR FOR KONTROLL / LUKKING";

            Span tag = new Span(grunn);
            tag.getStyle()
                    .set("font-size", "0.74rem")
                    .set("font-weight", "700")
                    .set("color", a.alvorlighetsgrad() == Alvorlighetsgrad.KRITISK ? "#A50E0E" : "#142B49");

            Span tittel = new Span(a.tittel());
            tittel.getStyle()
                    .set("display", "block")
                    .set("font-weight", "700")
                    .set("color", "#142B49")
                    .set("margin", "0.2rem 0");

            Span meta = new Span(a.omradeNavn() + " · " + a.sted() + " · " + SecurityHelper.formaterRelativTid(a.opprettetTid()));
            meta.getStyle().set("display", "block").set("font-size", "0.82rem").set("color", "#465466");

            Span status = new Span("Status: " + a.status().dbVerdi()
                    + " · Ansvarlig: " + (a.ansvarligNavn() == null ? "Ikke tildelt" : a.ansvarligNavn()));
            status.getStyle().set("display", "block").set("font-size", "0.82rem").set("color", "#202B38").set("margin-top", "0.25rem");

            item.add(tag, tittel, meta, status);
            liste.add(item);
        }
        kort.add(liste);
        return kort;
    }

    /**
     * Side-ved-side hovedgrafer: UC-L4 (SVG trendgraf) og UC-L3 (stablet områdebelastning).
     */
    private FlexLayout lagGrafRad(StatistikkOversikt stats) {
        Div trendKort = lagTrendSvgKort(stats.trendSiste7Dager());
        trendKort.getStyle().set("flex", "1 1 460px");

        Div omradeKort = lagOmradeStabletGrafKort(stats.perOmrade());
        omradeKort.getStyle().set("flex", "1 1 420px");

        FlexLayout rad = new FlexLayout(trendKort, omradeKort);
        rad.setWidthFull();
        rad.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        rad.getStyle().set("gap", "1rem");
        return rad;
    }

    /**
     * UC-L4: Ekte inline SVG-stolpegraf (Innmeldte vs. Lukkede siste 7 dager).
     * Bruker kun heltall og formatert DD.MM-dato fra PostgreSQL (null brukertekst i SVG).
     */
    private Div lagTrendSvgKort(List<DagTrend> trend) {
        Div kort = new Div();
        kort.addClassName("rt-card");

        long sumInn = trend.stream().mapToLong(DagTrend::innmeldte).sum();
        long sumLukk = trend.stream().mapToLong(DagTrend::lukkede).sum();
        long netto = sumInn - sumLukk;
        String konklusjon = netto > 0
                ? "Køen vokser: +" + netto + " flere innmeldte enn lukkede siste 7 dager."
                : netto < 0
                ? "God fremdrift: " + Math.abs(netto) + " flere lukkede enn innmeldte siste 7 dager."
                : "Stabilt: like mange avvik lukket som innmeldt siste 7 dager.";

        H3 h = new H3("Tar vi igjen etterslepet? (Siste 7 dager)");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph(konklusjon);
        p.getStyle().set("margin", "0 0 0.75rem 0").set("font-size", "0.88rem").set("color", "#465466");

        long maksVal = trend.stream()
                .mapToLong(d -> Math.max(d.innmeldte(), d.lukkede()))
                .max()
                .orElse(1L);
        long yMax = Math.max(3L, maksVal + 1);

        int width = 560;
        int height = 210;
        int padLeft = 34;
        int padRight = 16;
        int padTop = 24;
        int padBottom = 36;
        int plotW = width - padLeft - padRight;
        int plotH = height - padTop - padBottom;

        StringBuilder svg = new StringBuilder();
        svg.append("<svg viewBox='0 0 ").append(width).append(" ").append(height)
                .append("' style='width:100%;height:auto;display:block;' role='img' aria-label='Trendgraf over innmeldte mot lukkede avvik siste 7 dager'>");

        // Rutenett + Y-akse
        for (int i = 0; i <= yMax; i++) {
            int y = padTop + plotH - (int) Math.round((i * 1.0 / yMax) * plotH);
            svg.append("<line x1='").append(padLeft).append("' y1='").append(y)
                    .append("' x2='").append(width - padRight).append("' y2='").append(y)
                    .append("' stroke='#E6EBF1' stroke-width='1'/>");
            svg.append("<text x='").append(padLeft - 8).append("' y='").append(y + 4)
                    .append("' text-anchor='end' font-size='11' fill='#465466'>").append(i).append("</text>");
        }

        // Doble stolper per dag
        int n = Math.max(1, trend.size());
        double gruppeBredde = plotW / (double) n;
        int stolpeBredde = Math.min(20, (int) (gruppeBredde * 0.30));

        for (int idx = 0; idx < trend.size(); idx++) {
            DagTrend d = trend.get(idx);
            double senter = padLeft + gruppeBredde * idx + gruppeBredde / 2.0;

            int hInn = (int) Math.round((d.innmeldte() * 1.0 / yMax) * plotH);
            int yInn = padTop + plotH - hInn;
            int xInn = (int) Math.round(senter - stolpeBredde - 2);

            int hLukk = (int) Math.round((d.lukkede() * 1.0 / yMax) * plotH);
            int yLukk = padTop + plotH - hLukk;
            int xLukk = (int) Math.round(senter + 2);

            // Innmeldte (Bane NOR Navy)
            svg.append("<rect x='").append(xInn).append("' y='").append(yInn)
                    .append("' width='").append(stolpeBredde).append("' height='").append(Math.max(2, hInn))
                    .append("' rx='3' fill='#142B49'/>");
            if (d.innmeldte() > 0) {
                svg.append("<text x='").append(xInn + stolpeBredde / 2).append("' y='").append(yInn - 5)
                        .append("' text-anchor='middle' font-size='11' font-weight='700' fill='#142B49'>")
                        .append(d.innmeldte()).append("</text>");
            }

            // Lukkede (Grønn)
            svg.append("<rect x='").append(xLukk).append("' y='").append(yLukk)
                    .append("' width='").append(stolpeBredde).append("' height='").append(Math.max(2, hLukk))
                    .append("' rx='3' fill='#1E8E3E'/>");
            if (d.lukkede() > 0) {
                svg.append("<text x='").append(xLukk + stolpeBredde / 2).append("' y='").append(yLukk - 5)
                        .append("' text-anchor='middle' font-size='11' font-weight='700' fill='#0D652D'>")
                        .append(d.lukkede()).append("</text>");
            }

            // X-akse dato (kun siffer og punktum)
            String sikkerDato = d.dato().replaceAll("[^0-9.]", "");
            svg.append("<text x='").append((int) Math.round(senter)).append("' y='").append(height - 12)
                    .append("' text-anchor='middle' font-size='11' fill='#465466'>").append(sikkerDato).append("</text>");
        }
        svg.append("</svg>");

        HorizontalLayout legend = new HorizontalLayout(
                lagLegendPunkt("#142B49", "Nye innmeldte (" + sumInn + ")"),
                lagLegendPunkt("#1E8E3E", "Lukkede (" + sumLukk + ")")
        );
        legend.setSpacing(true);
        legend.getStyle().set("margin-top", "0.4rem");

        kort.add(h, p, new Html(svg.toString()), legend);
        return kort;
    }

    /**
     * UC-L3: Stablet horisontal stolpegraf per driftsområde fordelt på alvorlighetsgrad.
     */
    private Div lagOmradeStabletGrafKort(List<OmradeStatistikk> omrader) {
        Div kort = new Div();
        kort.addClassName("rt-card");

        H3 h = new H3("Hvilket område har størst trykk? (Åpne per alvorlighet)");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph("Viser både total mengde åpne avvik og risikonivå for Område 1, 2 og 3.");
        p.getStyle().set("margin", "0 0 0.9rem 0").set("font-size", "0.88rem").set("color", "#465466");

        kort.add(h, p);

        long maksAapne = omrader.stream().mapToLong(OmradeStatistikk::aapne).max().orElse(1L);
        if (maksAapne == 0) maksAapne = 1L;

        for (OmradeStatistikk o : omrader) {
            Div blokk = new Div();
            blokk.getStyle().set("margin-bottom", "0.9rem");

            HorizontalLayout topp = new HorizontalLayout();
            topp.setWidthFull();
            topp.setPadding(false);
            topp.setJustifyContentMode(JustifyContentMode.BETWEEN);

            Span navn = new Span(o.omradeNavn());
            navn.getStyle().set("font-weight", "700").set("color", "#142B49");

            Span tall = new Span(o.aapne() + " åpne"
                    + (o.kritiskeAapne() > 0 ? " (" + o.kritiskeAapne() + " kritisk)" : "")
                    + " · " + o.lukkede() + " lukket");
            tall.getStyle().set("font-size", "0.84rem").set("color", "#465466");
            topp.add(navn, tall);

            Div spor = new Div();
            spor.getStyle()
                    .set("height", "24px")
                    .set("width", "100%")
                    .set("background", "#EEF2F6")
                    .set("border-radius", "6px")
                    .set("overflow", "hidden")
                    .set("display", "flex")
                    .set("margin-top", "0.3rem");

            if (o.aapne() > 0) {
                double totalBreddePct = (o.aapne() * 100.0) / maksAapne;
                Div aktivStolpe = new Div();
                aktivStolpe.getStyle()
                        .set("width", Math.round(totalBreddePct) + "%")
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
                .set("font-size", "0.78rem")
                .set("font-weight", "700")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center");
        beholder.add(seg);
    }

    /**
     * UC-L2: Visuelt statusløp i prosessrekkefølge som synliggjør flaskehalser.
     */
    private Div lagStatusLopKort(StatistikkOversikt stats) {
        Map<String, Long> antallPerStatus = new LinkedHashMap<>();
        for (AvvikStatus s : AvvikStatus.values()) {
            antallPerStatus.put(s.dbVerdi(), 0L);
        }
        for (AntallRad r : stats.perStatus()) {
            antallPerStatus.put(r.navn(), r.antall());
        }

        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        H3 h = new H3("Hvor i arbeidsflyten står avvikene nå? (Flaskehalsoversikt)");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph("Viser fordelingen fra ny innmelding til verifisert lukking.");
        p.getStyle().set("margin", "0 0 0.85rem 0").set("font-size", "0.88rem").set("color", "#465466");

        FlexLayout stegRad = new FlexLayout();
        stegRad.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        stegRad.getStyle().set("gap", "0.6rem");

        for (AvvikStatus s : AvvikStatus.values()) {
            long antall = antallPerStatus.getOrDefault(s.dbVerdi(), 0L);
            boolean flaskehals = (s == AvvikStatus.REGISTRERT || s == AvvikStatus.TIL_KONTROLL) && antall > 0;

            Div boks = new Div();
            boks.getStyle()
                    .set("flex", "1 1 130px")
                    .set("padding", "0.75rem")
                    .set("border-radius", "8px")
                    .set("border", flaskehals ? "2px solid #005EB8" : "1px solid #D5DCE4")
                    .set("background", s == AvvikStatus.LUKKET ? "#E6F4EA" : flaskehals ? "#E8F2FC" : "#FFFFFF")
                    .set("text-align", "center");

            Span tall = new Span(String.valueOf(antall));
            tall.getStyle()
                    .set("display", "block")
                    .set("font-size", "1.6rem")
                    .set("font-weight", "700")
                    .set("color", s == AvvikStatus.LUKKET ? "#0D652D" : "#142B49");

            Span etikett = new Span(s.dbVerdi());
            etikett.getStyle().set("font-size", "0.82rem").set("font-weight", "600").set("color", "#202B38");

            boks.add(tall, etikett);
            stegRad.add(boks);
        }

        kort.add(h, p, stegRad);
        return kort;
    }

    private Div lagKategoriKort(List<AntallRad> kategorier) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        H3 h = new H3("Hvilke tekniske fagområder dominerer? (Kategori)");
        h.getStyle().set("margin", "0 0 0.75rem 0").set("font-size", "1.05rem");
        kort.add(h);

        long maks = kategorier.stream().mapToLong(AntallRad::antall).max().orElse(1L);
        if (maks == 0) maks = 1L;

        for (AntallRad rad : kategorier) {
            Div blokk = new Div();
            blokk.getStyle().set("padding", "0.35rem 0");

            HorizontalLayout linje = new HorizontalLayout();
            linje.setWidthFull();
            linje.setPadding(false);
            linje.setJustifyContentMode(JustifyContentMode.BETWEEN);

            Span navn = new Span(rad.navn());
            navn.getStyle().set("font-weight", "600").set("color", "#142B49");
            Span antall = new Span(rad.antall() + " avvik");
            antall.getStyle().set("font-size", "0.86rem").set("color", "#465466");
            linje.add(navn, antall);

            Div spor = new Div();
            spor.getStyle()
                    .set("height", "8px")
                    .set("background", "#E8F2FC")
                    .set("border-radius", "999px")
                    .set("margin-top", "0.25rem");
            Div fyll = new Div();
            fyll.getStyle()
                    .set("height", "100%")
                    .set("width", Math.round((rad.antall() * 100.0) / maks) + "%")
                    .set("background", "#005EB8")
                    .set("border-radius", "999px");
            spor.add(fyll);

            blokk.add(linje, spor);
            kort.add(blokk);
        }
        return kort;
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
