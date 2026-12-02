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
import no.nordicbit.railtrack.domain.AvvikStatus;
import no.nordicbit.railtrack.domain.RailTrackModels.AntallRad;
import no.nordicbit.railtrack.domain.RailTrackModels.MaanedTrend;
import no.nordicbit.railtrack.domain.RailTrackModels.OmradeStatistikk;
import no.nordicbit.railtrack.domain.RailTrackModels.PeriodeSammenligning;
import no.nordicbit.railtrack.domain.RailTrackModels.StatistikkOversikt;
import no.nordicbit.railtrack.domain.Rolle;
import no.nordicbit.railtrack.service.AvvikService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Strategisk styringsbilde for Ledelse (også tilgjengelig for Driftskoordinator/Kvalitetsingeniør).
 * Jernbanedrift er sesongavhengig: viser 12-måneders sesongprofil med årsnormal,
 * år-over-år-sammenligning (siste 30 dager mot samme periode i fjor), og klikkbar områdebelastning.
 * Bevisst fritt for operativ saksbehandling og individmåling (AML/GDPR).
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

        add(
                lagToppseksjon(bruker.rolle(), stats),
                lagSesongKpiRad(stats),
                lagGrafRad(stats),
                lagStatusLopKort(stats),
                lagKategoriKort(stats.perKategori())
        );
    }

    private HorizontalLayout lagToppseksjon(Rolle rolle, StatistikkOversikt stats) {
        PeriodeSammenligning p = stats.periodeSammenligning();
        String nivaaTekst = vurderNivaaMotFjor(p.innmeldteNaa30d(), p.innmeldteFjor30d());

        H2 tittel = new H2("Styringsoversikt — sesong, trend og områdebilde (Område 1–3)");
        tittel.getStyle().set("margin", "0").set("color", "#142B49");

        Paragraph under = new Paragraph(
                "Siste 30 dager sammenlignet med samme sesong i fjor (" + nivaaTekst
                        + ") · Aggregert på område- og fagnivå uten individovervåking (AML/GDPR).");
        under.getStyle().set("margin", "0.25rem 0 0 0").set("color", "#465466").set("font-weight", "500");

        VerticalLayout venstre = new VerticalLayout(tittel, under);
        venstre.setPadding(false);
        venstre.setSpacing(false);

        HorizontalLayout rad = new HorizontalLayout(venstre);
        rad.setWidthFull();
        rad.setJustifyContentMode(JustifyContentMode.BETWEEN);
        rad.setAlignItems(Alignment.CENTER);

        if (rolle == Rolle.LEDELSE) {
            Button nedboring = new Button("Gå til avviksliste (lesemodus) →", e ->
                    getUI().ifPresent(ui -> ui.navigate(
                            AvvikOversiktView.class, QueryParameters.simple(Map.of("vis", "alle")))));
            nedboring.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
            rad.add(nedboring);
        }
        return rad;
    }

    private Div lagSesongKpiRad(StatistikkOversikt stats) {
        PeriodeSammenligning p = stats.periodeSammenligning();
        double mndSnitt = stats.trendSiste12Maaneder().stream()
                .mapToLong(MaanedTrend::innmeldte).average().orElse(0.0);

        boolean overNormal = p.innmeldteFjor30d() > 0 && p.innmeldteNaa30d() > p.innmeldteFjor30d() * 1.15;
        boolean underNormal = p.innmeldteFjor30d() > 0 && p.innmeldteNaa30d() < p.innmeldteFjor30d() * 0.85;

        long lukkeGradNaa = p.innmeldteNaa30d() == 0 ? 100
                : Math.round((p.lukkedeNaa30d() * 100.0) / p.innmeldteNaa30d());
        long lukkeGradFjor = p.innmeldteFjor30d() == 0 ? 100
                : Math.round((p.lukkedeFjor30d() * 100.0) / p.innmeldteFjor30d());

        Div grid = new Div();
        grid.addClassName("rt-kpi-grid");
        grid.add(
                lagStyringsKort(
                        "Sesongvolum (siste 30 d vs. i fjor)",
                        p.innmeldteNaa30d() + " avvik",
                        overNormal ? "#9A4D00" : underNormal ? "#0D652D" : "#142B49",
                        overNormal ? "#FEF3E0" : underNormal ? "#E6F4EA" : "#E8F2FC",
                        "Samme sesong i fjor: " + p.innmeldteFjor30d()
                                + " · 12-mnd snitt: " + String.format(Locale.ROOT, "%.1f/mnd", mndSnitt)
                ),
                lagStyringsKort(
                        "Lukkingsgrad (siste 30 d)",
                        lukkeGradNaa + " %",
                        lukkeGradNaa < 75 ? "#A50E0E" : "#0D652D",
                        lukkeGradNaa < 75 ? "#FCE8E6" : "#E6F4EA",
                        p.lukkedeNaa30d() + " av " + p.innmeldteNaa30d() + " lukket (samme sesong i fjor: " + lukkeGradFjor + " %)"
                ),
                lagStyringsKort(
                        "Kritiske avvik (risikobilde)",
                        stats.totaltKritiskeAapne() + " åpne nå",
                        stats.totaltKritiskeAapne() > 0 ? "#A50E0E" : "#0D652D",
                        stats.totaltKritiskeAapne() > 0 ? "#FCE8E6" : "#E6F4EA",
                        "Siste 30 d: " + p.kritiskeNaa30d() + " kritiske (samme sesong i fjor: " + p.kritiskeFjor30d() + ")"
                ),
                lagStyringsKort(
                        "Gj.sn. behandlingstid (siste 90 d)",
                        formaterTimer(p.snittBehandlingTimerNaa()),
                        "#005EB8",
                        "#E8F2FC",
                        "Årsgjennomsnitt (12 mnd): " + formaterTimer(p.snittBehandlingTimerAar())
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
                .set("font-size", "1.65rem")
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

    private FlexLayout lagGrafRad(StatistikkOversikt stats) {
        Div trendKort = lagSesong12MndSvgKort(stats.trendSiste12Maaneder());
        trendKort.getStyle().set("flex", "1 1 560px");

        Div omradeKort = lagOmradeStabletGrafKort(stats.perOmrade());
        omradeKort.getStyle().set("flex", "1 1 360px");

        FlexLayout rad = new FlexLayout(trendKort, omradeKort);
        rad.setWidthFull();
        rad.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        rad.getStyle().set("gap", "1rem");
        return rad;
    }

    /**
     * Inline SVG 12-måneders sesonggraf (Innmeldte vs. Lukkede) med stiplet årsnormal.
     * Viser tydelige sesongtopper (vinter, vårsmelting, høststorm) fremfor korte kortsiktige svingninger.
     */
    private Div lagSesong12MndSvgKort(List<MaanedTrend> maaneder) {
        Div kort = new Div();
        kort.addClassName("rt-card");

        double snittInn = maaneder.stream().mapToLong(MaanedTrend::innmeldte).average().orElse(0.0);
        MaanedTrend siste = maaneder.isEmpty() ? new MaanedTrend("Des", 0, 0) : maaneder.get(maaneder.size() - 1);
        String vurdering = siste.innmeldte() > snittInn + 1.0
                ? "Siste måned (" + siste.maanedEtikett() + ": " + siste.innmeldte() + ") ligger over årsnormalen (" + String.format(Locale.ROOT, "%.1f", snittInn) + "/mnd)."
                : "Viser sesongmønster over 12 måneder (vinter-is, vårsmelting/ras, sommersolslyng, høststorm) mot årsnormal ("
                + String.format(Locale.ROOT, "%.1f", snittInn) + "/mnd).";

        H3 h = new H3("Sesongutvikling siste 12 måneder mot årsnormal");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph(vurdering);
        p.getStyle().set("margin", "0 0 0.75rem 0").set("font-size", "0.86rem").set("color", "#465466");

        long maksVal = maaneder.stream()
                .mapToLong(m -> Math.max(m.innmeldte(), m.lukkede()))
                .max()
                .orElse(4L);
        long yMax = Math.max(4L, ((maksVal + 3) / 2) * 2);

        int width = 620;
        int height = 230;
        int padLeft = 34;
        int padRight = 16;
        int padTop = 26;
        int padBottom = 38;
        int plotW = width - padLeft - padRight;
        int plotH = height - padTop - padBottom;

        StringBuilder svg = new StringBuilder();
        svg.append("<svg viewBox='0 0 ").append(width).append(" ").append(height)
                .append("' style='width:100%;height:auto;display:block;' role='img' aria-label='12-måneders sesonggraf over innmeldte mot lukkede avvik'>");

        int steg = (int) Math.max(1, yMax / 4);
        for (int i = 0; i <= yMax; i += steg) {
            int y = padTop + plotH - (int) Math.round((i * 1.0 / yMax) * plotH);
            svg.append("<line x1='").append(padLeft).append("' y1='").append(y)
                    .append("' x2='").append(width - padRight).append("' y2='").append(y)
                    .append("' stroke='#E6EBF1' stroke-width='1'/>");
            svg.append("<text x='").append(padLeft - 7).append("' y='").append(y + 4)
                    .append("' text-anchor='end' font-size='10' fill='#465466'>").append(i).append("</text>");
        }

        int n = Math.max(1, maaneder.size());
        double gruppeBredde = plotW / (double) n;
        int stolpeBredde = Math.min(16, (int) (gruppeBredde * 0.34));

        for (int idx = 0; idx < maaneder.size(); idx++) {
            MaanedTrend m = maaneder.get(idx);
            double senter = padLeft + gruppeBredde * idx + gruppeBredde / 2.0;

            int hInn = (int) Math.round((m.innmeldte() * 1.0 / yMax) * plotH);
            int yInn = padTop + plotH - hInn;
            int xInn = (int) Math.round(senter - stolpeBredde - 1);

            int hLukk = (int) Math.round((m.lukkede() * 1.0 / yMax) * plotH);
            int yLukk = padTop + plotH - hLukk;
            int xLukk = (int) Math.round(senter + 1);

            svg.append("<rect x='").append(xInn).append("' y='").append(yInn)
                    .append("' width='").append(stolpeBredde).append("' height='").append(Math.max(2, hInn))
                    .append("' rx='2' fill='#142B49'/>");
            if (m.innmeldte() > 0) {
                svg.append("<text x='").append(xInn + stolpeBredde / 2).append("' y='").append(yInn - 4)
                        .append("' text-anchor='middle' font-size='10' font-weight='700' fill='#142B49'>")
                        .append(m.innmeldte()).append("</text>");
            }

            svg.append("<rect x='").append(xLukk).append("' y='").append(yLukk)
                    .append("' width='").append(stolpeBredde).append("' height='").append(Math.max(2, hLukk))
                    .append("' rx='2' fill='#1E8E3E'/>");

            String sikkerMnd = m.maanedEtikett().replaceAll("[^A-Za-zÆØÅæøå]", "");
            svg.append("<text x='").append((int) Math.round(senter)).append("' y='").append(height - 12)
                    .append("' text-anchor='middle' font-size='10' font-weight='600' fill='#202B38'>")
                    .append(sikkerMnd).append("</text>");
        }

        // Stiplet årsnormal
        int ySnitt = padTop + plotH - (int) Math.round((snittInn / yMax) * plotH);
        svg.append("<line x1='").append(padLeft).append("' y1='").append(ySnitt)
                .append("' x2='").append(width - padRight).append("' y2='").append(ySnitt)
                .append("' stroke='#B06000' stroke-width='2' stroke-dasharray='6 4'/>");
        svg.append("<text x='").append(width - padRight).append("' y='").append(Math.max(padTop, ySnitt - 6))
                .append("' text-anchor='end' font-size='10' font-weight='700' fill='#9A4D00'>Årsnormal (snitt: ")
                .append(String.format(Locale.ROOT, "%.1f", snittInn)).append("/mnd)</text>");

        svg.append("</svg>");

        HorizontalLayout legend = new HorizontalLayout(
                lagLegendPunkt("#142B49", "Nye innmeldte"),
                lagLegendPunkt("#1E8E3E", "Lukkede avvik"),
                lagLegendPunkt("#B06000", "12-mnd årsnormal")
        );
        legend.setSpacing(true);
        legend.getStyle().set("margin-top", "0.4rem");

        kort.add(h, p, new Html(svg.toString()), legend);
        return kort;
    }

    private Div lagOmradeStabletGrafKort(List<OmradeStatistikk> omrader) {
        Div kort = new Div();
        kort.addClassName("rt-card");

        H3 h = new H3("Belastning per område (klikk for nedboring)");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph("Sammenligner åpen restanse og risikonivå på tvers av Område 1, 2 og 3.");
        p.getStyle().set("margin", "0 0 0.9rem 0").set("font-size", "0.86rem").set("color", "#465466");

        kort.add(h, p);

        long maksAapne = omrader.stream().mapToLong(OmradeStatistikk::aapne).max().orElse(1L);
        if (maksAapne == 0) maksAapne = 1L;

        for (OmradeStatistikk o : omrader) {
            Div blokk = new Div();
            blokk.getStyle()
                    .set("margin-bottom", "0.8rem")
                    .set("padding", "0.5rem 0.65rem")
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

            Span tall = new Span(o.aapne() + " åpne"
                    + (o.kritiskeAapne() > 0 ? " (" + o.kritiskeAapne() + " kritisk)" : "")
                    + " · " + o.lukkede() + " lukket");
            tall.getStyle().set("font-size", "0.82rem").set("color", "#465466");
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

        H3 h = new H3("Gjennomstrømning i prosessen (statusfordeling)");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph("Synliggjør hvor i behandlingsløpet avvikene akkumuleres, uten operativ detaljstøy.");
        p.getStyle().set("margin", "0 0 0.85rem 0").set("font-size", "0.86rem").set("color", "#465466");

        FlexLayout stegRad = new FlexLayout();
        stegRad.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        stegRad.getStyle().set("gap", "0.6rem");

        for (AvvikStatus s : AvvikStatus.values()) {
            long antall = antallPerStatus.getOrDefault(s.dbVerdi(), 0L);
            boolean flaskehals = (s == AvvikStatus.REGISTRERT || s == AvvikStatus.TIL_KONTROLL) && antall >= 2;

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

        H3 h = new H3("Gruppering per jernbanefaglig kategori (totalt aktive)");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph("Forankret i Bane NORs offentlige fagdisipliner (Spor, Signal, Kontaktledning, Grunnforhold og ras, Sikkerhet) — valideres mot avdelingens interne kodeverk i møtet.");
        p.getStyle().set("margin", "0 0 0.75rem 0").set("font-size", "0.84rem").set("color", "#465466");
        kort.add(h, p);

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

    private static String vurderNivaaMotFjor(long naa, long fjor) {
        if (fjor == 0) return "ny sesongmåling";
        long pct = Math.round(((naa - fjor) * 100.0) / fjor);
        if (pct > 15) return "over fjorårets sesongnivå: +" + pct + " %";
        if (pct < -15) return "under fjorårets sesongnivå: " + pct + " %";
        return "på nivå med samme sesong i fjor (" + (pct >= 0 ? "+" : "") + pct + " %)";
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
