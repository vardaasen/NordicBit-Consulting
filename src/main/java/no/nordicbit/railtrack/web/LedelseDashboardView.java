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
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import no.nordicbit.railtrack.avvik.Alvorlighetsgrad;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikFilter;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikOversikt;
import no.nordicbit.railtrack.avvik.AvvikStatus;
import no.nordicbit.railtrack.avvik.AvvikTjeneste;
import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.inspeksjon.InspeksjonTjeneste;
import no.nordicbit.railtrack.inspeksjon.Inspeksjonsoppdrag;
import no.nordicbit.railtrack.komponent.Komponent;
import no.nordicbit.railtrack.komponent.KomponentRepository;
import no.nordicbit.railtrack.komponent.Omrade;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.MaanedTrend;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.OmradeStatistikk;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.PeriodeSammenligning;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.StatistikkOversikt;
import no.nordicbit.railtrack.statistikk.StatistikkTjeneste;
import no.nordicbit.railtrack.web.komponenter.BanekartKomponent;
import no.nordicbit.railtrack.web.komponenter.RisikomatriseKomponent;
import no.nordicbit.railtrack.web.komponenter.SesongGrafKomponent;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Strategisk styringsbilde for Ledelse (også tilgjengelig for Driftskoordinator/Kvalitetsingeniør).
 * Kobler sammen interaktivt Banekart (OpenStreetMap standard + Kartverket NLOD), områdefilter (Område 1–3),
 * horisontalt arbeidsflyt-veikart med liggetid, 3×3 risikomatrise og 12-måneders sesong- og fagkategorigraf.
 * Aggregert på område- og fagnivå uten individovervåking (AML/GDPR).
 */
@Route(value = "ledelse", layout = MainLayout.class)
@PageTitle("Situasjonsbilde | RailTrack")
@RolesAllowed({"LEDELSE", "DRIFTSKOORDINATOR", "KVALITETSINGENIOR"})
public class LedelseDashboardView extends VerticalLayout {

    private final StatistikkOversikt stats;
    private final List<Omrade> omrader;
    private final List<Komponent> komponenter;
    private final List<AvvikOversikt> aapneAvvik;
    private final List<Inspeksjonsoppdrag> oppdrag;

    private final BanekartKomponent banekart;
    private final Div valgtKontekstBoks = new Div();
    private final Div veikartHolder = new Div();
    private final Div omradeHolder = new Div();
    private final Div matriseHolder = new Div();

    private final Tabs faneLinje = new Tabs();
    private final Tab faneFlyt = new Tab("1. Arbeidsflyt & risikomatrise");
    private final Tab faneKart = new Tab("2. Banekart & driftsområder");
    private final Tab faneSesong = new Tab("3. Sesong & planlegging");

    private final VerticalLayout faneFlytInnhold = new VerticalLayout();
    private final VerticalLayout faneKartInnhold = new VerticalLayout();
    private final VerticalLayout faneSesongInnhold = new VerticalLayout();

    private Long valgtOmradeId = null;
    private Long valgtKomponentId = null;
    private AvvikStatus valgtVeikartStatus = null;

    public LedelseDashboardView(
            StatistikkTjeneste statistikkTjeneste,
            AvvikTjeneste avvikTjeneste,
            InspeksjonTjeneste inspeksjonTjeneste,
            KomponentRepository komponentRepository,
            SecurityHelper security) {
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("max-width", "1240px").set("margin", "0 auto").set("box-sizing", "border-box");

        BrukerInfo bruker = security.krevBruker();
        this.stats = statistikkTjeneste.hentStatistikk(bruker);
        this.omrader = komponentRepository.hentOmrader();
        this.komponenter = komponentRepository.hentKomponenter();
        this.aapneAvvik = avvikTjeneste.sokAvvik(bruker, new AvvikFilter(
                null, null, null, null, null, "alvorlighet", null, Boolean.TRUE, null));
        this.oppdrag = inspeksjonTjeneste.hentOppdrag(bruker, null);

        this.banekart = new BanekartKomponent(omrader, this::velgKomponent, this::velgOmrade);

        Div kartKort = lagKartSeksjon();
        veikartHolder.setWidthFull();
        omradeHolder.setWidthFull();
        matriseHolder.setWidthFull();

        faneFlytInnhold.setWidthFull();
        faneFlytInnhold.setPadding(false);
        faneFlytInnhold.setSpacing(true);
        faneFlytInnhold.add(veikartHolder, matriseHolder);

        faneKartInnhold.setWidthFull();
        faneKartInnhold.setPadding(false);
        faneKartInnhold.setSpacing(true);
        faneKartInnhold.add(kartKort, omradeHolder);
        faneKartInnhold.setVisible(false);

        faneSesongInnhold.setWidthFull();
        faneSesongInnhold.setPadding(false);
        faneSesongInnhold.setSpacing(true);
        faneSesongInnhold.add(new SesongGrafKomponent(stats));
        faneSesongInnhold.setVisible(false);

        faneLinje.setWidthFull();
        faneLinje.add(faneFlyt, faneKart, faneSesong);
        faneLinje.addSelectedChangeListener(e -> visValgtFane(e.getSelectedTab()));

        add(
                lagToppseksjon(bruker.rolle(), stats),
                lagKpiRad(stats),
                lagBeslutningsGuideKort(),
                faneLinje,
                faneFlytInnhold,
                faneKartInnhold,
                faneSesongInnhold
        );

        oppdaterKobletVisning();
    }

    private void visValgtFane(Tab valgt) {
        faneFlytInnhold.setVisible(valgt == faneFlyt);
        faneKartInnhold.setVisible(valgt == faneKart);
        faneSesongInnhold.setVisible(valgt == faneSesong);
        if (valgt == faneKart) {
            banekart.oppdaterStorrelse();
        }
    }

    /**
     * Handlingsrettet beslutningsguide øverst på ledelsesvisningen:
     * oppsummerer de 3 viktigste styringspunktene utledet direkte fra dataene
     * og lenker med ett klikk til riktig fane.
     */
    private Div lagBeslutningsGuideKort() {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();
        kort.getStyle().set("border-left", "5px solid #142B49");

        H3 h = new H3("Hva bør ledelsen ta stilling til nå?");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.06rem").set("color", "#142B49");
        Paragraph sub = new Paragraph("Tre konkrete fokusområder utledet fra dagens driftstall. Velg et punkt for å åpne tilhørende detaljvisning under.");
        sub.getStyle().set("margin", "0 0 0.75rem 0").set("font-size", "0.84rem").set("color", "#465466");

        // 1. Mest belastet område (kritiske / åpne)
        OmradeStatistikk mestKritisk = stats.perOmrade().stream()
                .max((a, b) -> {
                    int cmp = Long.compare(a.kritiskeAapne(), b.kritiskeAapne());
                    return cmp != 0 ? cmp : Long.compare(a.aapne(), b.aapne());
                }).orElse(null);

        String punkt1Tittel = mestKritisk == null
                ? "1. Driftsområder i balanse"
                : "1. Høyest trykk: " + mestKritisk.omradeNavn();
        String punkt1Tekst = mestKritisk == null
                ? "Ingen åpne avvik registrert på tvers av Område 1–3."
                : mestKritisk.kritiskeAapne() + " kritiske og " + mestKritisk.aapne()
                + " åpne avvik totalt. Anbefaling: avklar ressursbehov i ukens driftsmøte.";

        // 2. Flaskehals i arbeidsflyten
        Map<AvvikStatus, Long> telling = new LinkedHashMap<>();
        for (AvvikOversikt a : aapneAvvik) {
            telling.merge(a.status(), 1L, Long::sum);
        }
        var toppSteg = telling.entrySet().stream().max(Map.Entry.comparingByValue()).orElse(null);
        String punkt2Tittel = toppSteg == null
                ? "2. Ingen opphopning i flyten"
                : "2. Flaskehals: " + toppSteg.getKey().dbVerdi() + " (" + toppSteg.getValue() + " stk)";
        String punkt2Tekst = toppSteg == null
                ? "Alle avvik er ferdigbehandlet."
                : (toppSteg.getKey() == AvvikStatus.REGISTRERT
                ? "Flest åpne avvik venter på tildeling. Anbefaling: følg opp koordineringskapasitet og faggruppefordeling."
                : "Størst konsentrasjon står i «" + toppSteg.getKey().dbVerdi()
                + "». Anbefaling: kontroller liggetid mot normal behandlingstid ("
                + formaterTimer(stats.periodeSammenligning().snittBehandlingTimerNaa()) + ").");

        // 3. Kvalitet & sesongberedskap
        String punkt3Tittel = "3. Kvalitet & sesongplanlegging";
        String punkt3Tekst = stats.tilKontroll() + " avvik står til kontroll/lukking nå og "
                + stats.ikkeTildelteAapne() + " mangler ansvarlig. Bruk 12-mnd sesonggrafen for bemanning før neste sesongtopp.";

        FlexLayout rad = new FlexLayout();
        rad.setWidthFull();
        rad.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        rad.getStyle().set("gap", "0.75rem");

        rad.add(
                lagGuidePunkt(punkt1Tittel, punkt1Tekst, "#C5221F", "Åpne på Banekart →", () -> {
                    if (mestKritisk != null) {
                        velgOmrade(mestKritisk.omradeId());
                    }
                    faneLinje.setSelectedTab(faneKart);
                }),
                lagGuidePunkt(punkt2Tittel, punkt2Tekst, "#D97706", "Se arbeidsflyt & risiko →", () ->
                        faneLinje.setSelectedTab(faneFlyt)),
                lagGuidePunkt(punkt3Tittel, punkt3Tekst, "#005EB8", "Se 12-mnd sesonggraf →", () ->
                        faneLinje.setSelectedTab(faneSesong))
        );

        kort.add(h, sub, rad);
        return kort;
    }

    private static Div lagGuidePunkt(String tittel, String tekst, String farge, String knappTekst, Runnable handling) {
        Div boks = new Div();
        boks.getStyle()
                .set("flex", "1 1 280px")
                .set("background", "#F8FAFC")
                .set("border", "1px solid #D5DFE9")
                .set("border-top", "4px solid " + farge)
                .set("border-radius", "10px")
                .set("padding", "0.75rem 0.85rem")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("justify-content", "space-between")
                .set("gap", "0.45rem");

        Span t = new Span(tittel);
        t.getStyle().set("font-weight", "800").set("color", "#142B49").set("font-size", "0.9rem");
        Paragraph p = new Paragraph(tekst);
        p.getStyle().set("margin", "0").set("font-size", "0.82rem").set("color", "#334155").set("line-height", "1.4");

        Button b = new Button(knappTekst, e -> handling.run());
        b.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        b.getStyle().set("align-self", "flex-start").set("padding-left", "0").set("font-weight", "700");

        boks.add(t, p, b);
        return boks;
    }

    private Div lagKartSeksjon() {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        H3 h = new H3("Geografisk situasjonsbilde — Banekart koblet til område og prosessflyt");
        h.getStyle().set("margin", "0 0 0.2rem 0").set("font-size", "1.06rem").set("color", "#142B49");

        Paragraph p = new Paragraph("Velg et driftsområde (Område 1–3) i kartet eller i stolpediagrammet under for å filtrere prosessflyt og zoome inn på anlegget. Klikk en markør for komponentstatus.");
        p.getStyle().set("margin", "0 0 0.7rem 0").set("font-size", "0.85rem").set("color", "#465466");

        valgtKontekstBoks.setVisible(false);
        valgtKontekstBoks.getStyle().set("margin-top", "0.65rem");

        kort.add(h, p, banekart, valgtKontekstBoks);
        return kort;
    }

    private void velgOmrade(Long omradeId) {
        this.valgtOmradeId = omradeId;
        this.valgtKomponentId = null;
        this.valgtVeikartStatus = null;
        oppdaterKobletVisning();
    }

    private void velgKomponent(long komponentId) {
        this.valgtKomponentId = komponentId;
        komponenter.stream().filter(k -> k.id() == komponentId).findFirst()
                .ifPresent(k -> this.valgtOmradeId = k.omradeId());
        oppdaterKobletVisning();
    }

    private void velgVeikartStatus(AvvikStatus status) {
        this.valgtVeikartStatus = (this.valgtVeikartStatus == status) ? null : status;
        List<AvvikOversikt> filtrerteAapne = valgtOmradeId == null
                ? aapneAvvik
                : aapneAvvik.stream().filter(a -> a.omradeId() == valgtOmradeId).toList();
        veikartHolder.removeAll();
        veikartHolder.add(lagArbeidsflytVeikartKort(stats, filtrerteAapne));
    }

    private void oppdaterKobletVisning() {
        List<AvvikOversikt> filtrerteAapne = valgtOmradeId == null
                ? aapneAvvik
                : aapneAvvik.stream().filter(a -> a.omradeId() == valgtOmradeId).toList();

        banekart.oppdater(komponenter, aapneAvvik, oppdrag, valgtKomponentId, valgtOmradeId);
        oppdaterValgtKontekst(filtrerteAapne);

        veikartHolder.removeAll();
        veikartHolder.add(lagArbeidsflytVeikartKort(stats, filtrerteAapne));

        omradeHolder.removeAll();
        omradeHolder.add(lagOmradeStabletGrafKort(stats.perOmrade(), stats.totaltAapne()));

        Map<Alvorlighetsgrad, Long> antallPerGrad = new EnumMap<>(Alvorlighetsgrad.class);
        for (Alvorlighetsgrad g : Alvorlighetsgrad.values()) {
            antallPerGrad.put(g, 0L);
        }
        for (AvvikOversikt a : filtrerteAapne) {
            antallPerGrad.computeIfPresent(a.alvorlighetsgrad(), (k, v) -> v + 1L);
        }
        matriseHolder.removeAll();
        matriseHolder.add(new RisikomatriseKomponent(antallPerGrad, false));
    }

    private void oppdaterValgtKontekst(List<AvvikOversikt> filtrerteAapne) {
        valgtKontekstBoks.removeAll();
        if (valgtOmradeId == null && valgtKomponentId == null) {
            valgtKontekstBoks.setVisible(false);
            return;
        }
        valgtKontekstBoks.setVisible(true);
        valgtKontekstBoks.setClassName("rt-komp-fokus");

        HorizontalLayout rad = new HorizontalLayout();
        rad.setWidthFull();
        rad.setJustifyContentMode(JustifyContentMode.BETWEEN);
        rad.setAlignItems(Alignment.CENTER);
        rad.getStyle().set("flex-wrap", "wrap");

        if (valgtKomponentId != null) {
            Komponent k = komponenter.stream().filter(x -> x.id() == valgtKomponentId).findFirst().orElse(null);
            if (k != null) {
                long kompAapne = aapneAvvik.stream().filter(a -> Objects.equals(a.komponentId(), k.id())).count();
                Span txt = new Span(k.kode() + " — " + k.navn() + " (" + k.omradeNavn() + " · " + k.kategoriNavn()
                        + ") · " + (kompAapne == 0 ? "Frisk (0 åpne avvik)" : kompAapne + " åpne avvik"));
                txt.getStyle().set("font-weight", "600").set("color", "#142B49").set("font-size", "0.88rem");
                rad.add(txt);
            }
        } else {
            String omrNavn = omrader.stream().filter(o -> o.id() == valgtOmradeId)
                    .map(Omrade::navn).findFirst().orElse("Område " + valgtOmradeId);
            long utildelte = filtrerteAapne.stream().filter(a -> a.ansvarligId() == null).count();
            Span txt = new Span("Filtrert på " + omrNavn + ": " + filtrerteAapne.size() + " åpne avvik (" + utildelte + " ikke tildelt).");
            txt.getStyle().set("font-weight", "600").set("color", "#142B49").set("font-size", "0.88rem");
            rad.add(txt);
        }

        HorizontalLayout knapper = new HorizontalLayout();
        Button nullstill = new Button("Vis alle områder", e -> velgOmrade(null));
        nullstill.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        Button seListe = new Button("Åpne i avviksliste →", e ->
                getUI().ifPresent(ui -> ui.navigate(
                        AvvikOversiktView.class,
                        QueryParameters.simple(valgtOmradeId == null
                                ? Map.of("vis", "alle")
                                : Map.of("vis", "alle", "omrade", String.valueOf(valgtOmradeId))))));
        seListe.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
        knapper.add(nullstill, seListe);
        rad.add(knapper);
        valgtKontekstBoks.add(rad);
    }

    private HorizontalLayout lagToppseksjon(Rolle rolle, StatistikkOversikt stats) {
        H2 tittel = new H2("Styringsoversikt — kart, sesong, fag og område (Område 1–3)");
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

    private Div lagOmradeStabletGrafKort(List<OmradeStatistikk> omraderStats, long totaltAapne) {
        Div kort = new Div();
        kort.addClassName("rt-card");

        H3 h = new H3("Fordeling per område (klikk for å filtrere kart & prosessflyt)");
        h.getStyle().set("margin", "0 0 0.2rem 0").set("font-size", "1.05rem");

        Paragraph p = new Paragraph("Lengden viser hvert områdes andel av alle " + totaltAapne
                + " åpne avvik, fargekodet etter alvorlighetsgrad. Klikk igjen for å vise alle.");
        p.getStyle().set("margin", "0 0 0.85rem 0").set("font-size", "0.85rem").set("color", "#465466");

        kort.add(h, p);

        long nevner = Math.max(1L, totaltAapne);

        for (OmradeStatistikk o : omraderStats) {
            long andelPct = Math.round((o.aapne() * 100.0) / nevner);
            boolean valgt = Objects.equals(valgtOmradeId, o.omradeId());

            Div blokk = new Div();
            blokk.getStyle()
                    .set("margin-bottom", "0.75rem")
                    .set("padding", "0.55rem 0.7rem")
                    .set("border-radius", "8px")
                    .set("border", valgt ? "2px solid #005EB8" : "1px solid #E6EBF1")
                    .set("background", valgt ? "#F4F8FD" : "#FFFFFF")
                    .set("cursor", "pointer");
            blokk.setTitle("Klikk for å zoome Banekartet og filtrere prosessflyten til " + o.omradeNavn());
            blokk.addClickListener(e -> velgOmrade(valgt ? null : o.omradeId()));

            HorizontalLayout topp = new HorizontalLayout();
            topp.setWidthFull();
            topp.setPadding(false);
            topp.setJustifyContentMode(JustifyContentMode.BETWEEN);

            Span navn = new Span((valgt ? "● " : "") + o.omradeNavn());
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

    private Div lagArbeidsflytVeikartKort(StatistikkOversikt stats, List<AvvikOversikt> filtrerteAapne) {
        AvvikStatus[] aapneSteg = {
                AvvikStatus.REGISTRERT,
                AvvikStatus.TILDELT,
                AvvikStatus.UNDER_VURDERING,
                AvvikStatus.UNDER_UTBEDRING,
                AvvikStatus.TIL_KONTROLL
        };
        Map<AvvikStatus, String> rolleHint = Map.of(
                AvvikStatus.REGISTRERT, "Venter koordinator",
                AvvikStatus.TILDELT, "Venter oppstart",
                AvvikStatus.UNDER_VURDERING, "Fag / geolog",
                AvvikStatus.UNDER_UTBEDRING, "Aktivt i felt",
                AvvikStatus.TIL_KONTROLL, "Kvalitet & lukking"
        );
        Map<AvvikStatus, Double> stegVekt = Map.of(
                AvvikStatus.REGISTRERT, 10.0,
                AvvikStatus.TILDELT, 30.0,
                AvvikStatus.UNDER_VURDERING, 50.0,
                AvvikStatus.UNDER_UTBEDRING, 70.0,
                AvvikStatus.TIL_KONTROLL, 90.0
        );

        Map<AvvikStatus, List<AvvikOversikt>> avvikPerStatus = new LinkedHashMap<>();
        for (AvvikStatus s : aapneSteg) {
            avvikPerStatus.put(s, new ArrayList<>());
        }
        for (AvvikOversikt a : filtrerteAapne) {
            List<AvvikOversikt> liste = avvikPerStatus.get(a.status());
            if (liste != null) {
                liste.add(a);
            }
        }

        OffsetDateTime naa = OffsetDateTime.now();
        long total = filtrerteAapne.size();
        long nevner = Math.max(1L, total);

        // Finn flaskehals (steget med flest åpne avvik)
        AvvikStatus flaskehals = null;
        long maksAntall = 0L;
        for (AvvikStatus s : aapneSteg) {
            long c = avvikPerStatus.get(s).size();
            if (c > maksAntall) {
                maksAntall = c;
                flaskehals = s;
            }
        }

        // Beregn samlet progresjon og gjennomsnittlig liggetid
        double vektetProgresjon = filtrerteAapne.stream()
                .mapToDouble(a -> stegVekt.getOrDefault(a.status(), 50.0))
                .average()
                .orElse(0.0);
        double snittAlderTimer = filtrerteAapne.stream()
                .filter(a -> a.opprettetTid() != null)
                .mapToDouble(a -> Math.max(0.0, Duration.between(a.opprettetTid(), naa).toMinutes() / 60.0))
                .average()
                .orElse(0.0);
        double histBehandlingTimer = stats.periodeSammenligning().snittBehandlingTimerNaa();

        long faseInntak = avvikPerStatus.get(AvvikStatus.REGISTRERT).size()
                + avvikPerStatus.get(AvvikStatus.TILDELT).size();
        long faseAktiv = avvikPerStatus.get(AvvikStatus.UNDER_VURDERING).size()
                + avvikPerStatus.get(AvvikStatus.UNDER_UTBEDRING).size();
        long faseKontroll = avvikPerStatus.get(AvvikStatus.TIL_KONTROLL).size();

        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        String scopeTekst = valgtOmradeId == null
                ? "alle tre områder"
                : omrader.stream().filter(o -> o.id() == valgtOmradeId).map(Omrade::navn).findFirst().orElse("valgt område");

        H3 h = new H3("Arbeidsflyt-veikart — hvor står driften nå? (" + scopeTekst + ")");
        h.getStyle().set("margin", "0 0 0.2rem 0").set("font-size", "1.06rem").set("color", "#142B49");

        Paragraph p = new Paragraph("Prosessløpet for " + total + " åpne avvik fra innmelding til lukking, med gjennomsnittlig liggetid per steg og sammenligning mot historisk behandlingstid. Klikk en stasjon for å se avvikene som står der.");
        p.getStyle().set("margin", "0 0 0.7rem 0").set("font-size", "0.84rem").set("color", "#465466");

        // 1. Samlet 3-fase driftsdiagnose (hvor ligger tyngdepunktet?)
        Div diagnose = new Div();
        diagnose.addClassName("rt-veikart-diagnose");

        diagnose.add(
                lagVeikartPill(
                        "Samlet progresjon i løpet",
                        total == 0 ? "100 % (alt lukket)" : Math.round(vektetProgresjon) + " % gjennom arbeidsflyten",
                        faseInntak + " i inntak · " + faseAktiv + " i aktiv behandling · " + faseKontroll + " til kontroll",
                        "#005EB8"
                ),
                lagVeikartPill(
                        "Gj.sn. alder (åpne) vs. lukketid",
                        total == 0 ? "—" : formaterTimer(snittAlderTimer) + " (snitt lukking: " + formaterTimer(histBehandlingTimer) + ")",
                        (total > 0 && histBehandlingTimer > 0 && snittAlderTimer > histBehandlingTimer)
                                ? "Åpne avvik har ligget lenger enn gjennomsnittlig total behandlingstid"
                                : "Innenfor normal gjennomsnittlig behandlingstid for driften",
                        (total > 0 && histBehandlingTimer > 0 && snittAlderTimer > histBehandlingTimer) ? "#9A4D00" : "#0D652D"
                ),
                lagVeikartPill(
                        "Største opphopning nå",
                        flaskehals == null
                                ? "Ingen åpne avvik ✓"
                                : flaskehals.dbVerdi() + " (" + maksAntall + " · " + Math.round((maksAntall * 100.0) / nevner) + " %)",
                        flaskehals == null
                                ? "Alle avvik i valgt område er ferdigbehandlet"
                                : "Tyngdepunktet i driften ligger her — klikk stasjonen under for detaljer",
                        flaskehals == AvvikStatus.REGISTRERT ? "#A50E0E" : "#142B49"
                )
        );

        // 2. Proporsjonal 3-fase fremdriftslinje (100 % bar)
        Div faseBarWrap = new Div();
        faseBarWrap.getStyle().set("margin-bottom", "0.9rem");
        if (total > 0) {
            Div bar = new Div();
            bar.getStyle()
                    .set("height", "22px")
                    .set("width", "100%")
                    .set("background", "#EEF2F6")
                    .set("border-radius", "8px")
                    .set("overflow", "hidden")
                    .set("display", "flex");
            leggTilSegment(bar, faseInntak, total, "#D97706", "Inntak & fordeling (Registrert + Tildelt)");
            leggTilSegment(bar, faseAktiv, total, "#005EB8", "Aktiv behandling (Under vurdering + Under utbedring)");
            leggTilSegment(bar, faseKontroll, total, "#137333", "Kontroll & lukking (Til kontroll)");

            HorizontalLayout faseLegend = new HorizontalLayout(
                    lagLegendPunkt("#D97706", "Inntak & fordeling: " + Math.round((faseInntak * 100.0) / nevner) + " %"),
                    lagLegendPunkt("#005EB8", "Aktiv behandling: " + Math.round((faseAktiv * 100.0) / nevner) + " %"),
                    lagLegendPunkt("#137333", "Kontroll & lukking: " + Math.round((faseKontroll * 100.0) / nevner) + " %")
            );
            faseLegend.setSpacing(true);
            faseLegend.getStyle().set("flex-wrap", "wrap").set("margin-top", "0.35rem");
            faseBarWrap.add(bar, faseLegend);
        }

        // 3. Horisontalt veikart (5 stasjoner + endestasjon ✓ Lukket)
        Div spor = new Div();
        spor.addClassName("rt-veikart-spor");

        for (int i = 0; i < aapneSteg.length; i++) {
            AvvikStatus s = aapneSteg[i];
            List<AvvikOversikt> stegAvvik = avvikPerStatus.get(s);
            long antall = stegAvvik.size();
            long pct = Math.round((antall * 100.0) / nevner);
            boolean erFlaskehals = (s == flaskehals && maksAntall > 0);
            boolean erValgt = (s == valgtVeikartStatus);

            double snittIStegTimer = stegAvvik.stream()
                    .map(a -> a.oppdatertTid() != null ? a.oppdatertTid() : a.opprettetTid())
                    .filter(Objects::nonNull)
                    .mapToDouble(t -> Math.max(0.0, Duration.between(t, naa).toMinutes() / 60.0))
                    .average()
                    .orElse(0.0);

            long kritiskeISteg = stegAvvik.stream()
                    .filter(a -> a.alvorlighetsgrad() == Alvorlighetsgrad.KRITISK).count();
            long godkjentKvalitet = stegAvvik.stream()
                    .filter(AvvikOversikt::godkjentAvKvalitet).count();

            Div stasjon = new Div();
            stasjon.addClassName("rt-veikart-stasjon");
            if (erFlaskehals) {
                stasjon.addClassName("rt-veikart-stasjon-flaskehals");
            }
            if (erValgt) {
                stasjon.addClassName("rt-veikart-stasjon-valgt");
            }
            stasjon.setTitle("Klikk for å se avvik i status «" + s.dbVerdi() + "»");
            stasjon.addClickListener(e -> velgVeikartStatus(s));

            Div topp = new Div();
            Span nrOgNavn = new Span((i + 1) + ". " + s.dbVerdi());
            nrOgNavn.getStyle().set("font-weight", "800").set("font-size", "0.84rem").set("color", "#142B49").set("display", "block");
            Span rolleTxt = new Span(rolleHint.getOrDefault(s, ""));
            rolleTxt.getStyle().set("font-size", "0.72rem").set("color", "#5F6B7A");
            topp.add(nrOgNavn, rolleTxt);

            Div tallRad = new Div();
            tallRad.getStyle().set("display", "flex").set("align-items", "baseline").set("gap", "0.35rem").set("margin", "0.2rem 0");
            Span stortTall = new Span(String.valueOf(antall));
            stortTall.getStyle()
                    .set("font-size", "1.65rem")
                    .set("font-weight", "800")
                    .set("line-height", "1.1")
                    .set("color", erFlaskehals ? "#B45309" : (antall == 0 ? "#94A3B8" : "#005EB8"));
            Span pctSpan = new Span("(" + pct + " %)");
            pctSpan.getStyle().set("font-size", "0.82rem").set("font-weight", "600").set("color", "#465466");
            tallRad.add(stortTall, pctSpan);

            Div bunn = new Div();
            bunn.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "0.25rem");

            Span tidTxt = new Span(antall == 0 ? "Ingen i kø" : "Snitt " + formaterTimer(snittIStegTimer) + " i steg");
            tidTxt.getStyle().set("font-size", "0.74rem").set("color", "#334155").set("font-weight", "600");
            bunn.add(tidTxt);

            Div merker = new Div();
            merker.getStyle().set("display", "flex").set("flex-wrap", "wrap").set("gap", "0.25rem");
            if (erFlaskehals) {
                merker.add(lagLitenChip("Flaskehals", "#9A4D00", "#FEF3E0"));
            }
            if (kritiskeISteg > 0) {
                merker.add(lagLitenChip("■ " + kritiskeISteg + " kritisk", "#A50E0E", "#FCE8E6"));
            }
            if (s == AvvikStatus.TIL_KONTROLL && godkjentKvalitet > 0) {
                merker.add(lagLitenChip("✓ " + godkjentKvalitet + " klar for lukking", "#0D652D", "#E6F4EA"));
            }
            if (merker.getComponentCount() > 0) {
                bunn.add(merker);
            }

            // Proporsjonal mini-linje nederst på stasjonen
            Div miniSpor = new Div();
            miniSpor.getStyle().set("height", "5px").set("background", "#E6EBF1").set("border-radius", "999px").set("overflow", "hidden").set("margin-top", "0.25rem");
            Div miniFyll = new Div();
            miniFyll.getStyle()
                    .set("height", "100%")
                    .set("width", pct + "%")
                    .set("background", erFlaskehals ? "#D97706" : "#005EB8");
            miniSpor.add(miniFyll);
            bunn.add(miniSpor);

            stasjon.add(topp, tallRad, bunn);
            spor.add(stasjon);

            Div pil = new Div(new Span("→"));
            pil.addClassName("rt-veikart-pil");
            spor.add(pil);
        }

        // Endestasjon: ✓ Lukket (forankrer historisk gjennomsnittlig behandlingstid!)
        Div lukketStasjon = new Div();
        lukketStasjon.addClassName("rt-veikart-stasjon");
        lukketStasjon.addClassName("rt-veikart-stasjon-lukket");

        Div lukketTopp = new Div();
        Span lukketNavn = new Span("✓ 6. Lukket");
        lukketNavn.getStyle().set("font-weight", "800").set("font-size", "0.84rem").set("color", "#0D652D").set("display", "block");
        Span lukketHint = new Span("Fullført historikk");
        lukketHint.getStyle().set("font-size", "0.72rem").set("color", "#2E6F40");
        lukketTopp.add(lukketNavn, lukketHint);

        Span lukketTall = new Span(String.valueOf(stats.totaltLukkede()));
        lukketTall.getStyle().set("font-size", "1.65rem").set("font-weight", "800").set("color", "#0D652D").set("line-height", "1.1");

        Div lukketBunn = new Div();
        Span snittTotal = new Span("Snitt totalt: " + formaterTimer(histBehandlingTimer));
        snittTotal.getStyle().set("font-size", "0.75rem").set("font-weight", "700").set("color", "#0D652D").set("display", "block");
        Span snittAar = new Span("12-mnd snitt: " + formaterTimer(stats.periodeSammenligning().snittBehandlingTimerAar()));
        snittAar.getStyle().set("font-size", "0.72rem").set("color", "#2E6F40");
        lukketBunn.add(snittTotal, snittAar);

        lukketStasjon.add(lukketTopp, lukketTall, lukketBunn);
        spor.add(lukketStasjon);

        kort.add(h, p, diagnose, faseBarWrap, spor);

        // 4. Klikkbar detaljstripe når leder velger en stasjon i veikartet
        if (valgtVeikartStatus != null) {
            List<AvvikOversikt> valgte = avvikPerStatus.getOrDefault(valgtVeikartStatus, List.of());
            Div detalj = new Div();
            detalj.addClassName("rt-veikart-detalj");

            HorizontalLayout hode = new HorizontalLayout();
            hode.setWidthFull();
            hode.setJustifyContentMode(JustifyContentMode.BETWEEN);
            hode.setAlignItems(Alignment.CENTER);
            hode.getStyle().set("flex-wrap", "wrap");

            Span t = new Span("Avvik i «" + valgtVeikartStatus.dbVerdi() + "» (" + valgte.size() + " i " + scopeTekst + ")");
            t.getStyle().set("font-weight", "700").set("color", "#142B49").set("font-size", "0.88rem");

            HorizontalLayout knapper = new HorizontalLayout();
            Button lukk = new Button("Skjul", e -> velgVeikartStatus(null));
            lukk.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            Button tilListe = new Button("Åpne i avviksliste →", e ->
                    getUI().ifPresent(ui -> ui.navigate(
                            AvvikOversiktView.class,
                            QueryParameters.simple(valgtOmradeId == null
                                    ? Map.of("vis", "alle")
                                    : Map.of("vis", "alle", "omrade", String.valueOf(valgtOmradeId))))));
            tilListe.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            knapper.add(lukk, tilListe);
            hode.add(t, knapper);
            detalj.add(hode);

            if (valgte.isEmpty()) {
                Paragraph tom = new Paragraph("Ingen åpne avvik står i dette steget akkurat nå.");
                tom.getStyle().set("margin", "0.4rem 0 0 0").set("font-size", "0.83rem").set("color", "#465466");
                detalj.add(tom);
            } else {
                Div liste = new Div();
                liste.getStyle().set("display", "flex").set("flex-wrap", "wrap").set("gap", "0.45rem").set("margin-top", "0.55rem");
                for (AvvikOversikt a : valgte) {
                    OffsetDateTime refTid = a.oppdatertTid() != null ? a.oppdatertTid() : a.opprettetTid();
                    double timer = refTid == null ? 0.0 : Math.max(0.0, Duration.between(refTid, naa).toMinutes() / 60.0);
                    String kode = a.komponentKode() != null ? a.komponentKode() + " · " : "";
                    Span chip = new Span(kode + a.tittel() + " (" + a.alvorlighetsgrad().dbVerdi() + " · " + formaterTimer(timer) + ")");
                    chip.getStyle()
                            .set("background", "#FFFFFF")
                            .set("border", "1px solid #C6D8EC")
                            .set("border-radius", "6px")
                            .set("padding", "0.3rem 0.55rem")
                            .set("font-size", "0.79rem")
                            .set("color", "#142B49");
                    liste.add(chip);
                }
                detalj.add(liste);
            }
            kort.add(detalj);
        }

        return kort;
    }

    private static Div lagVeikartPill(String tittel, String verdi, String under, String farge) {
        Div boks = new Div();
        boks.addClassName("rt-veikart-pill");
        boks.getStyle().set("border-left", "4px solid " + farge);

        Span lbl = new Span(tittel);
        lbl.getStyle().set("font-size", "0.74rem").set("font-weight", "700").set("color", "#5F6B7A");
        Span val = new Span(verdi);
        val.getStyle().set("font-size", "0.94rem").set("font-weight", "800").set("color", farge);
        Span sub = new Span(under);
        sub.getStyle().set("font-size", "0.75rem").set("color", "#334155");

        boks.add(lbl, val, sub);
        return boks;
    }

    private static Span lagLitenChip(String tekst, String farge, String bakgrunn) {
        Span s = new Span(tekst);
        s.getStyle()
                .set("font-size", "0.69rem")
                .set("font-weight", "700")
                .set("color", farge)
                .set("background", bakgrunn)
                .set("padding", "0.1rem 0.4rem")
                .set("border-radius", "999px")
                .set("white-space", "nowrap");
        return s;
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
