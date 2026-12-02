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
import no.nordicbit.railtrack.domain.RailTrackModels.OmradeStatistikk;
import no.nordicbit.railtrack.domain.RailTrackModels.PeriodeSammenligning;
import no.nordicbit.railtrack.domain.RailTrackModels.StatistikkOversikt;
import no.nordicbit.railtrack.domain.RailTrackModels.UkeTrend;
import no.nordicbit.railtrack.domain.Rolle;
import no.nordicbit.railtrack.service.AvvikService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Strategisk styringsbilde for Ledelse (også tilgjengelig for Driftskoordinator/Kvalitetsingeniør).
 * Bevisst fritt for operativ saksbehandling og individmåling (AML/GDPR): fokuserer på
 * periode-sammenligning (nå vs. forrige periode), normalnivå, trender og gruppering per område/kategori.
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
                lagPeriodeKpiRad(stats),
                lagGrafRad(stats),
                lagStatusLopKort(stats),
                lagKategoriKort(stats.perKategori())
        );
    }

    private HorizontalLayout lagToppseksjon(Rolle rolle, StatistikkOversikt stats) {
        PeriodeSammenligning p = stats.periodeSammenligning();
        String nivaaTekst = vurderNivaaMotForrige(p.innmeldteNaa14d(), p.innmeldteForrige14d());

        H2 tittel = new H2("Styringsoversikt — trend og situasjon (Område 1–3)");
        tittel.getStyle().set("margin", "0").set("color", "#142B49");

        Paragraph under = new Paragraph(
                "Sammenligning siste 14 dager mot forrige 14-dagersperiode (" + nivaaTekst
                        + ") · Aggregert på område- og kategorinivå uten individovervåking.");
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

    private Div lagPeriodeKpiRad(StatistikkOversikt stats) {
        PeriodeSammenligning p = stats.periodeSammenligning();

        long diffInn = p.innmeldteNaa14d() - p.innmeldteForrige14d();
        String pctStr = p.innmeldteForrige14d() == 0
                ? "ny baseline"
                : String.format(Locale.ROOT, "%+d%% mot forrige 14 d (%d)",
                Math.round((diffInn * 100.0) / p.innmeldteForrige14d()), p.innmeldteForrige14d());
        boolean overNormal = diffInn > 2;
        boolean underNormal = diffInn < -2;

        long lukkeGradNaa = p.innmeldteNaa14d() == 0 ? 100
                : Math.round((p.lukkedeNaa14d() * 100.0) / p.innmeldteNaa14d());
        long lukkeGradForrige = p.innmeldteForrige14d() == 0 ? 100
                : Math.round((p.lukkedeForrige14d() * 100.0) / p.innmeldteForrige14d());

        String behandlNaa = formaterTimer(p.snittBehandlingTimerNaa());
        String behandlForrige = formaterTimer(p.snittBehandlingTimerForrige());

        Div grid = new Div();
        grid.addClassName("rt-kpi-grid");
        grid.add(
                lagStyringsKort(
                        "Innmeldt volum (siste 14 d)",
                        p.innmeldteNaa14d() + " avvik",
                        overNormal ? "#9A4D00" : underNormal ? "#0D652D" : "#142B49",
                        overNormal ? "#FEF3E0" : underNormal ? "#E6F4EA" : "#E8F2FC",
                        (overNormal ? "Over normalnivå: " : underNormal ? "Under normalnivå: " : "På normalt nivå: ") + pctStr
                ),
                lagStyringsKort(
                        "Lukkingsgrad (kapasitet vs. tilgang)",
                        lukkeGradNaa + " %",
                        lukkeGradNaa < 75 ? "#A50E0E" : "#0D652D",
                        lukkeGradNaa < 75 ? "#FCE8E6" : "#E6F4EA",
                        p.lukkedeNaa14d() + " av " + p.innmeldteNaa14d() + " lukket (forrige periode: " + lukkeGradForrige + " %)"
                ),
                lagStyringsKort(
                        "Kritiske avvik (risikobilde)",
                        stats.totaltKritiskeAapne() + " åpne nå",
                        stats.totaltKritiskeAapne() > 0 ? "#A50E0E" : "#0D652D",
                        stats.totaltKritiskeAapne() > 0 ? "#FCE8E6" : "#E6F4EA",
                        "Siste 14 d: " + p.kritiskeNaa14d() + " kritiske (forrige 14 d: " + p.kritiskeForrige14d() + ")"
                ),
                lagStyringsKort(
                        "Gj.sn. behandlingstid (lukkede)",
                        behandlNaa,
                        "#005EB8",
                        "#E8F2FC",
                        "Forrige 14-dagersperiode: " + behandlForrige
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
        Div trendKort = lagFireUkersTrendSvgKort(stats.trendSiste4Uker());
        trendKort.getStyle().set("flex", "1 1 480px");

        Div omradeKort = lagOmradeStabletGrafKort(stats.perOmrade());
        omradeKort.getStyle().set("flex", "1 1 400px");

        FlexLayout rad = new FlexLayout(trendKort, omradeKort);
        rad.setWidthFull();
        rad.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        rad.getStyle().set("gap", "1rem");
        return rad;
    }

    /**
     * Inline SVG-graf over siste 4 uker (Innmeldte vs. Lukkede) med stiplet normalnivå-linje (gjennomsnitt).
     * Bruker kun heltall og faste etiketter fra SQL (100 % XSS-trygg).
     */
    private Div lagFireUkersTrendSvgKort(List<UkeTrend> uker) {
        Div kort = new Div();
        kort.addClassName("rt-card");

        double snittInn = uker.stream().mapToLong(UkeTrend::innmeldte).average().orElse(0.0);
        UkeTrend sisteUke = uker.isEmpty() ? new UkeTrend("Siste 7 d", 0, 0) : uker.get(uker.size() - 1);
        String nivaa = sisteUke.innmeldte() > snittInn + 1.0
                ? "Siste uke ligger over 4-ukers gjennomsnittet (" + String.format(Locale.ROOT, "%.1f", snittInn) + "/uke)."
                : sisteUke.innmeldte() < snittInn - 1.0
                ? "Siste uke ligger under 4-ukers gjennomsnittet (" + String.format(Locale.ROOT, "%.1f", snittInn) + "/uke)."
                : "Siste uke ligger nær 4-ukers gjennomsnittet (" + String.format(Locale.ROOT, "%.1f", snittInn) + "/uke).";

        H3 h = new H3("Utvikling siste 4 uker mot normalnivå (innmeldt vs. lukket)");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph(nivaa);
        p.getStyle().set("margin", "0 0 0.75rem 0").set("font-size", "0.88rem").set("color", "#465466");

        long maksVal = uker.stream()
                .mapToLong(u -> Math.max(u.innmeldte(), u.lukkede()))
                .max()
                .orElse(4L);
        long yMax = Math.max(4L, ((maksVal + 3) / 2) * 2);

        int width = 560;
        int height = 225;
        int padLeft = 36;
        int padRight = 18;
        int padTop = 26;
        int padBottom = 38;
        int plotW = width - padLeft - padRight;
        int plotH = height - padTop - padBottom;

        StringBuilder svg = new StringBuilder();
        svg.append("<svg viewBox='0 0 ").append(width).append(" ").append(height)
                .append("' style='width:100%;height:auto;display:block;' role='img' aria-label='4-ukers trendgraf over innmeldte mot lukkede avvik med normalnivålinje'>");

        int steg = (int) Math.max(1, yMax / 4);
        for (int i = 0; i <= yMax; i += steg) {
            int y = padTop + plotH - (int) Math.round((i * 1.0 / yMax) * plotH);
            svg.append("<line x1='").append(padLeft).append("' y1='").append(y)
                    .append("' x2='").append(width - padRight).append("' y2='").append(y)
                    .append("' stroke='#E6EBF1' stroke-width='1'/>");
            svg.append("<text x='").append(padLeft - 8).append("' y='").append(y + 4)
                    .append("' text-anchor='end' font-size='11' fill='#465466'>").append(i).append("</text>");
        }

        // Doble stolper per uke
        int n = Math.max(1, uker.size());
        double gruppeBredde = plotW / (double) n;
        int stolpeBredde = Math.min(34, (int) (gruppeBredde * 0.28));

        for (int idx = 0; idx < uker.size(); idx++) {
            UkeTrend u = uker.get(idx);
            double senter = padLeft + gruppeBredde * idx + gruppeBredde / 2.0;

            int hInn = (int) Math.round((u.innmeldte() * 1.0 / yMax) * plotH);
            int yInn = padTop + plotH - hInn;
            int xInn = (int) Math.round(senter - stolpeBredde - 3);

            int hLukk = (int) Math.round((u.lukkede() * 1.0 / yMax) * plotH);
            int yLukk = padTop + plotH - hLukk;
            int xLukk = (int) Math.round(senter + 3);

            svg.append("<rect x='").append(xInn).append("' y='").append(yInn)
                    .append("' width='").append(stolpeBredde).append("' height='").append(Math.max(2, hInn))
                    .append("' rx='4' fill='#142B49'/>");
            svg.append("<text x='").append(xInn + stolpeBredde / 2).append("' y='").append(yInn - 5)
                    .append("' text-anchor='middle' font-size='11' font-weight='700' fill='#142B49'>")
                    .append(u.innmeldte()).append("</text>");

            svg.append("<rect x='").append(xLukk).append("' y='").append(yLukk)
                    .append("' width='").append(stolpeBredde).append("' height='").append(Math.max(2, hLukk))
                    .append("' rx='4' fill='#1E8E3E'/>");
            svg.append("<text x='").append(xLukk + stolpeBredde / 2).append("' y='").append(yLukk - 5)
                    .append("' text-anchor='middle' font-size='11' font-weight='700' fill='#0D652D'>")
                    .append(u.lukkede()).append("</text>");

            String sikkerEtikett = u.ukeEtikett().replaceAll("[^A-Za-zÆØÅæøå0-9 -]", "");
            svg.append("<text x='").append((int) Math.round(senter)).append("' y='").append(height - 12)
                    .append("' text-anchor='middle' font-size='11' font-weight='600' fill='#202B38'>")
                    .append(sikkerEtikett).append("</text>");
        }

        // Stiplet normalnivå-linje (4-ukers snitt innmeldte)
        int ySnitt = padTop + plotH - (int) Math.round((snittInn / yMax) * plotH);
        svg.append("<line x1='").append(padLeft).append("' y1='").append(ySnitt)
                .append("' x2='").append(width - padRight).append("' y2='").append(ySnitt)
                .append("' stroke='#B06000' stroke-width='2' stroke-dasharray='6 4'/>");
        svg.append("<text x='").append(width - padRight).append("' y='").append(Math.max(padTop, ySnitt - 6))
                .append("' text-anchor='end' font-size='10' font-weight='700' fill='#9A4D00'>Normalnivå (snitt: ")
                .append(String.format(Locale.ROOT, "%.1f", snittInn)).append(")</text>");

        svg.append("</svg>");

        HorizontalLayout legend = new HorizontalLayout(
                lagLegendPunkt("#142B49", "Nye innmeldte"),
                lagLegendPunkt("#1E8E3E", "Lukkede avvik"),
                lagLegendPunkt("#B06000", "4-ukers normalnivå")
        );
        legend.setSpacing(true);
        legend.getStyle().set("margin-top", "0.4rem");

        kort.add(h, p, new Html(svg.toString()), legend);
        return kort;
    }

    private Div lagOmradeStabletGrafKort(List<OmradeStatistikk> omrader) {
        Div kort = new Div();
        kort.addClassName("rt-card");

        H3 h = new H3("Belastning per område (åpne avvik × alvorlighetsgrad)");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph("Sammenligner åpen restanse og risikonivå på tvers av Område 1, 2 og 3.");
        p.getStyle().set("margin", "0 0 0.9rem 0").set("font-size", "0.88rem").set("color", "#465466");

        kort.add(h, p);

        long maksAapne = omrader.stream().mapToLong(OmradeStatistikk::aapne).max().orElse(1L);
        if (maksAapne == 0) maksAapne = 1L;

        for (OmradeStatistikk o : omrader) {
            Div blokk = new Div();
            blokk.getStyle().set("margin-bottom", "0.95rem");

            HorizontalLayout topp = new HorizontalLayout();
            topp.setWidthFull();
            topp.setPadding(false);
            topp.setJustifyContentMode(JustifyContentMode.BETWEEN);

            Span navn = new Span(o.omradeNavn());
            navn.getStyle().set("font-weight", "700").set("color", "#142B49");

            Span tall = new Span(o.aapne() + " åpne"
                    + (o.kritiskeAapne() > 0 ? " (" + o.kritiskeAapne() + " kritisk)" : "")
                    + " · " + o.lukkede() + " lukket totalt");
            tall.getStyle().set("font-size", "0.84rem").set("color", "#465466");
            topp.add(navn, tall);

            Div spor = new Div();
            spor.getStyle()
                    .set("height", "26px")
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
        p.getStyle().set("margin", "0 0 0.85rem 0").set("font-size", "0.88rem").set("color", "#465466");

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

        H3 h = new H3("Gruppering per teknisk kategori (totalt aktive)");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph("Kategoristrukturen er foreløpig (v1.1) og valideres mot kundens interne gruppering i oppfølgingsmøtet.");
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

    private static String vurderNivaaMotForrige(long naa, long forrige) {
        if (forrige == 0) return "ny måleperiode";
        long pct = Math.round(((naa - forrige) * 100.0) / forrige);
        if (pct > 15) return "over normalnivå: +" + pct + " % flere innmeldte";
        if (pct < -15) return "under normalnivå: " + pct + " % færre innmeldte";
        return "på normalt nivå (" + (pct >= 0 ? "+" : "") + pct + " %)";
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
