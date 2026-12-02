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
import no.nordicbit.railtrack.domain.RailTrackModels.MaanedKategoriRad;
import no.nordicbit.railtrack.domain.RailTrackModels.MaanedTrend;
import no.nordicbit.railtrack.domain.RailTrackModels.OmradeStatistikk;
import no.nordicbit.railtrack.domain.RailTrackModels.PeriodeSammenligning;
import no.nordicbit.railtrack.domain.RailTrackModels.StatistikkOversikt;
import no.nordicbit.railtrack.domain.Rolle;
import no.nordicbit.railtrack.service.AvvikService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Strategisk styringsbilde for Ledelse (også tilgjengelig for Driftskoordinator/Kvalitetsingeniør).
 * Kombinerer 12-måneders sesongprofil med jernbanefaglig kategorifordeling (interaktivt filter),
 * slik at ledelsen ser hvilke fagområder som driver hver sesongtopp (vinter, vårsmelting, sommer, høst).
 * Aggregert på område- og fagnivå uten individovervåking (AML/GDPR).
 */
@Route(value = "ledelse", layout = MainLayout.class)
@PageTitle("Situasjonsbilde | RailTrack")
@RolesAllowed({"LEDELSE", "DRIFTSKOORDINATOR", "KVALITETSINGENIOR"})
public class LedelseDashboardView extends VerticalLayout {

    private static final Map<String, String> KATEGORI_FARGER = Map.of(
            "Spor", "#142B49",
            "Signal", "#005EB8",
            "Kontaktledning", "#0D652D",
            "Grunnforhold og ras", "#B06000",
            "Sikkerhet og anlegg", "#6E7B8B"
    );

    private final StatistikkOversikt stats;
    private String valgtKategori = null; // null = Alle fagområder (stablet)
    private final Div sesongGrafHolder = new Div();
    private final FlexLayout filterChips = new FlexLayout();
    private final Paragraph sesongForklaring = new Paragraph();

    public LedelseDashboardView(AvvikService service, SecurityHelper security) {
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("max-width", "1240px").set("margin", "0 auto").set("box-sizing", "border-box");

        var bruker = security.krevBruker();
        this.stats = service.hentStatistikk(bruker);

        add(
                lagToppseksjon(bruker.rolle(), stats),
                lagKpiRad(stats),
                lagKombinertSesongKategoriKort(),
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

    /**
     * Kombinert 12-måneders sesong- og fagkategorigraf (inline SVG):
     * Viser stablede månedssøyler fargekodet etter fagdisiplin, og lar lederen
     * klikke på et enkelt fagområde for å isolere sesongtoppene for akkurat det faget.
     */
    private Div lagKombinertSesongKategoriKort() {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        H3 h = new H3("Sesongutvikling siste 12 måneder fordelt på fagområde");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.08rem");

        sesongForklaring.getStyle().set("margin", "0 0 0.75rem 0").set("font-size", "0.86rem").set("color", "#465466");

        filterChips.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        filterChips.getStyle().set("gap", "0.45rem").set("margin-bottom", "0.85rem");

        sesongGrafHolder.setWidthFull();

        oppdaterSesongKategoriVisning();

        kort.add(h, sesongForklaring, filterChips, sesongGrafHolder);
        return kort;
    }

    private void oppdaterSesongKategoriVisning() {
        // 1. Oppdater klikkbare fag-chips med totalantall siste 12 mnd
        filterChips.removeAll();
        long sumTotalt = stats.perKategori().stream().mapToLong(AntallRad::antall).sum();
        filterChips.add(lagKategoriChip("Alle fagområder (" + sumTotalt + ")", null, "#142B49"));
        for (AntallRad kat : stats.perKategori()) {
            String farge = KATEGORI_FARGER.getOrDefault(kat.navn(), "#005EB8");
            filterChips.add(lagKategoriChip(kat.navn() + " (" + kat.antall() + ")", kat.navn(), farge));
        }

        // 2. Aggreger data per måned (12 måneder i kronologisk rekkefølge)
        List<String> maaneder = new ArrayList<>();
        Map<String, Map<String, Long>> perMaaned = new LinkedHashMap<>();
        for (MaanedKategoriRad rad : stats.sesongPerKategori()) {
            if (!perMaaned.containsKey(rad.maanedEtikett())) {
                maaneder.add(rad.maanedEtikett());
                perMaaned.put(rad.maanedEtikett(), new LinkedHashMap<>());
            }
            if (valgtKategori == null || valgtKategori.equals(rad.kategoriNavn())) {
                perMaaned.get(rad.maanedEtikett()).put(rad.kategoriNavn(), rad.antall());
            }
        }

        List<Long> maanedSummer = maaneder.stream()
                .map(m -> perMaaned.get(m).values().stream().mapToLong(Long::longValue).sum())
                .toList();
        double snitt = maanedSummer.stream().mapToLong(Long::longValue).average().orElse(0.0);
        long maksVal = maanedSummer.stream().mapToLong(Long::longValue).max().orElse(4L);
        long yMax = Math.max(4L, ((maksVal + 3) / 4) * 4);

        if (valgtKategori == null) {
            sesongForklaring.setText("Stablede stolper viser hvilke fagområder som driver sesongtoppene (vinter-is, vårsmelting/ras, sommervarme, høststorm). Klikk på et fagområde for å isolere trenden mot eget årsgjennomsnitt ("
                    + String.format(Locale.ROOT, "%.1f/mnd", snitt) + ").");
        } else {
            sesongForklaring.setText("Isolert 12-måneders sesongprofil for «" + valgtKategori
                    + "» — gjennomsnitt " + String.format(Locale.ROOT, "%.1f avvik/mnd", snitt)
                    + ". Klikk «Alle fagområder» for å se helheten igjen.");
        }

        // 3. Bygg ren, responsiv inline SVG (kun heltall og godkjente kategori-/månedsnavn)
        int width = 920;
        int height = 255;
        int padLeft = 38;
        int padRight = 22;
        int padTop = 28;
        int padBottom = 38;
        int plotW = width - padLeft - padRight;
        int plotH = height - padTop - padBottom;

        StringBuilder svg = new StringBuilder();
        svg.append("<div style='width:100%;overflow-x:auto;'>");
        svg.append("<svg viewBox='0 0 ").append(width).append(" ").append(height)
                .append("' width='100%' height='255' preserveAspectRatio='xMidYMid meet' style='display:block;max-width:100%;' role='img' aria-label='12-måneders sesonggraf fordelt på fagområder'>");

        int steg = (int) Math.max(1, yMax / 4);
        for (int i = 0; i <= yMax; i += steg) {
            int y = padTop + plotH - (int) Math.round((i * 1.0 / yMax) * plotH);
            svg.append("<line x1='").append(padLeft).append("' y1='").append(y)
                    .append("' x2='").append(width - padRight).append("' y2='").append(y)
                    .append("' stroke='#E6EBF1' stroke-width='1'/>");
            svg.append("<text x='").append(padLeft - 8).append("' y='").append(y + 4)
                    .append("' text-anchor='end' font-size='11' fill='#465466'>").append(i).append("</text>");
        }

        int n = Math.max(1, maaneder.size());
        double gruppeBredde = plotW / (double) n;
        int stolpeBredde = Math.min(36, (int) (gruppeBredde * 0.56));

        for (int idx = 0; idx < maaneder.size(); idx++) {
            String mnd = maaneder.get(idx);
            Map<String, Long> katVerdier = perMaaned.get(mnd);
            long totalMnd = maanedSummer.get(idx);
            double senter = padLeft + gruppeBredde * idx + gruppeBredde / 2.0;
            int x = (int) Math.round(senter - stolpeBredde / 2.0);

            int gjeldendeY = padTop + plotH;
            for (var entry : katVerdier.entrySet()) {
                long v = entry.getValue();
                if (v <= 0) continue;
                int segH = Math.max(3, (int) Math.round((v * 1.0 / yMax) * plotH));
                gjeldendeY -= segH;
                String farge = KATEGORI_FARGER.getOrDefault(entry.getKey(), "#005EB8");
                svg.append("<rect x='").append(x).append("' y='").append(gjeldendeY)
                        .append("' width='").append(stolpeBredde).append("' height='").append(segH)
                        .append("' rx='2' fill='").append(farge).append("' stroke='#FFFFFF' stroke-width='1'/>");
            }

            if (totalMnd > 0) {
                svg.append("<text x='").append((int) Math.round(senter)).append("' y='").append(Math.max(padTop - 6, gjeldendeY - 5))
                        .append("' text-anchor='middle' font-size='11' font-weight='700' fill='#142B49'>")
                        .append(totalMnd).append("</text>");
            }

            String sikkerMnd = mnd.replaceAll("[^A-Za-zÆØÅæøå]", "");
            svg.append("<text x='").append((int) Math.round(senter)).append("' y='").append(height - 12)
                    .append("' text-anchor='middle' font-size='12' font-weight='600' fill='#202B38'>")
                    .append(sikkerMnd).append("</text>");
        }

        // Stiplet årsnormal
        int ySnitt = padTop + plotH - (int) Math.round((snitt / yMax) * plotH);
        svg.append("<line x1='").append(padLeft).append("' y1='").append(ySnitt)
                .append("' x2='").append(width - padRight).append("' y2='").append(ySnitt)
                .append("' stroke='#A50E0E' stroke-width='2' stroke-dasharray='6 4'/>");
        svg.append("<text x='").append(width - padRight).append("' y='").append(Math.max(padTop + 10, ySnitt - 6))
                .append("' text-anchor='end' font-size='11' font-weight='700' fill='#A50E0E'>Årsnormal (")
                .append(String.format(Locale.ROOT, "%.1f", snitt)).append("/mnd)</text>");

        svg.append("</svg></div>");

        sesongGrafHolder.removeAll();
        sesongGrafHolder.add(new Html(svg.toString()));
    }

    private Button lagKategoriChip(String etikett, String kategoriVerdi, String farge) {
        boolean aktiv = (kategoriVerdi == null && valgtKategori == null)
                || (kategoriVerdi != null && kategoriVerdi.equals(valgtKategori));

        Span prikk = new Span();
        prikk.getStyle()
                .set("display", "inline-block")
                .set("width", "9px")
                .set("height", "9px")
                .set("border-radius", "50%")
                .set("background", aktiv ? "#FFFFFF" : farge)
                .set("margin-right", "0.35rem");

        Button chip = new Button(etikett, prikk, e -> {
            valgtKategori = kategoriVerdi;
            oppdaterSesongKategoriVisning();
        });
        chip.addThemeVariants(ButtonVariant.LUMO_SMALL);
        if (aktiv) {
            chip.getStyle()
                    .set("background", farge)
                    .set("color", "#FFFFFF")
                    .set("font-weight", "700")
                    .set("border-radius", "999px");
        } else {
            chip.getStyle()
                    .set("background", "#F3F5F7")
                    .set("color", "#142B49")
                    .set("border", "1px solid #C5D0DC")
                    .set("border-radius", "999px");
        }
        return chip;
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
