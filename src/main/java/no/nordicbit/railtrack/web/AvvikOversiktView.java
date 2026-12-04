package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import no.nordicbit.railtrack.avvik.Alvorlighetsgrad;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikFilter;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikOversikt;
import no.nordicbit.railtrack.avvik.AvvikStatus;
import no.nordicbit.railtrack.avvik.AvvikTjeneste;
import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.BrukerRepository;
import no.nordicbit.railtrack.bruker.Handling;
import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.felles.DomeneUnntak;
import no.nordicbit.railtrack.inspeksjon.InspeksjonKommandoer.OpprettInspeksjonsoppdragKommando;
import no.nordicbit.railtrack.inspeksjon.InspeksjonStatus;
import no.nordicbit.railtrack.inspeksjon.InspeksjonTjeneste;
import no.nordicbit.railtrack.inspeksjon.Inspeksjonsoppdrag;
import no.nordicbit.railtrack.komponent.Kategori;
import no.nordicbit.railtrack.komponent.Komponent;
import no.nordicbit.railtrack.komponent.KomponentRepository;
import no.nordicbit.railtrack.komponent.Omrade;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.StatistikkOversikt;
import no.nordicbit.railtrack.statistikk.StatistikkTjeneste;
import no.nordicbit.railtrack.vedlegg.VedleggTjeneste;
import no.nordicbit.railtrack.web.komponenter.AvvikDetaljPanel;
import no.nordicbit.railtrack.web.komponenter.AvvikTabellKomponent;
import no.nordicbit.railtrack.web.komponenter.BanekartKomponent;
import no.nordicbit.railtrack.web.komponenter.FlyttavleKomponent;
import no.nordicbit.railtrack.web.komponenter.OpprettAvvikDialog;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Hovedarbeidsflate (/web/ — v2.0):
 * Driftskoordinator starter i interaktivt Banekart (OpenStreetMap + Kartverket NLOD) over alle 15 beskrevne
 * anleggskomponenter med ett-klikks veksling til Flyttavle eller Tabell og side-ved-side detaljpanel.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Driftsflate | RailTrack")
@PermitAll
public class AvvikOversiktView extends VerticalLayout implements BeforeEnterObserver {

    private enum VisningsModus {
        BANEKART, FLYTTAVLE, TABELL
    }

    private final AvvikTjeneste avvikTjeneste;
    private final InspeksjonTjeneste inspeksjonTjeneste;
    private final StatistikkTjeneste statistikkTjeneste;
    private final SecurityHelper security;

    private final List<Omrade> omrader;
    private final List<Kategori> kategorier;
    private final List<Komponent> komponenter;
    private final List<BrukerInfo> brukere;

    private final TextField sokFelt = new TextField();
    private final ComboBox<Omrade> omradeFilter = new ComboBox<>("Område");
    private final ComboBox<Kategori> kategoriFilter = new ComboBox<>("Kategori");
    private final ComboBox<AvvikStatus> statusFilter = new ComboBox<>("Status");
    private final ComboBox<Alvorlighetsgrad> alvorFilter = new ComboBox<>("Alvorlighetsgrad");
    private final ComboBox<String> sorteringFilter = new ComboBox<>("Sortering");

    private final Div koordinatorStripe = new Div();
    private final Span antallLabel = new Span();
    private final BanekartKomponent banekart;
    private final FlyttavleKomponent flyttavle;
    private final AvvikTabellKomponent tabell;
    private final Div komponentFokusBoks = new Div();
    private final AvvikDetaljPanel detaljPanel;

    private Button kartKnapp;
    private Button tavleKnapp;
    private Button tabellKnapp;
    private Button fokusKnapp;

    private VisningsModus modus;
    private boolean kunAapne;
    private boolean kunUtildelte;
    private boolean fokusModus = true;
    private Long valgtKomponentId = null;
    private List<AvvikOversikt> sisteTreff = List.of();
    private List<Inspeksjonsoppdrag> sisteOppdrag = List.of();

    public AvvikOversiktView(
            AvvikTjeneste avvikTjeneste,
            InspeksjonTjeneste inspeksjonTjeneste,
            VedleggTjeneste vedleggTjeneste,
            StatistikkTjeneste statistikkTjeneste,
            KomponentRepository komponentRepository,
            BrukerRepository brukerRepository,
            SecurityHelper security) {
        this.avvikTjeneste = avvikTjeneste;
        this.inspeksjonTjeneste = inspeksjonTjeneste;
        this.statistikkTjeneste = statistikkTjeneste;
        this.security = security;
        this.omrader = komponentRepository.hentOmrader();
        this.kategorier = komponentRepository.hentKategorier();
        this.komponenter = komponentRepository.hentKomponenter();
        this.brukere = brukerRepository.hentAlleAktive();

        setWidthFull();
        setPadding(true);
        setSpacing(true);

        BrukerInfo bruker = security.krevBruker();
        populerFilterValg();
        initRolleStandard(bruker.rolle());

        this.detaljPanel = new AvvikDetaljPanel(
                avvikTjeneste, vedleggTjeneste, security, brukere, this::oppdaterAlt);
        this.banekart = new BanekartKomponent(omrader, this::velgKomponentFraKart, this::zoomTilOmrade);
        this.flyttavle = new FlyttavleKomponent(this::velgAvvik);
        this.tabell = new AvvikTabellKomponent(this::velgAvvik);

        add(lagTopp(bruker));
        if (bruker.rolle() == Rolle.DRIFTSKOORDINATOR) {
            add(koordinatorStripe);
        } else if (bruker.rolle() == Rolle.FELTTEKNIKER) {
            add(lagFeltBanner());
        }
        add(lagFilterKort());

        Div masterPane = new Div();
        masterPane.addClassName("rt-card");
        masterPane.addClassName("rt-master-pane");
        antallLabel.getStyle().set("font-weight", "600").set("color", "#142B49").set("display", "block").set("margin-bottom", "0.6rem");
        masterPane.add(antallLabel, banekart, flyttavle, tabell);

        komponentFokusBoks.setVisible(false);
        Div hoyreKolonne = new Div(komponentFokusBoks, detaljPanel);
        hoyreKolonne.addClassName("rt-detail-pane");
        detaljPanel.removeClassName("rt-detail-pane");

        Div masterDetail = new Div(masterPane, hoyreKolonne);
        masterDetail.addClassName("rt-master-detail");
        add(masterDetail);

        oppdaterVisningsModus();
        oppdaterAlt();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        BrukerInfo bruker = security.krevBruker();
        var params = event.getLocation().getQueryParameters().getParameters();
        if (bruker.rolle() == Rolle.LEDELSE && !params.containsKey("vis")) {
            event.forwardTo(LedelseDashboardView.class);
            return;
        }
        if (params.containsKey("omrade") && !params.get("omrade").isEmpty()) {
            try {
                long omrId = Long.parseLong(params.get("omrade").get(0));
                omrader.stream().filter(o -> o.id() == omrId).findFirst().ifPresent(o -> {
                    omradeFilter.setValue(o);
                    kunAapne = true;
                    oppdaterAlt();
                });
            } catch (NumberFormatException ignored) {
                // Ignorer ugyldig parameter
            }
        }
    }

    private void initRolleStandard(Rolle rolle) {
        switch (rolle) {
            case DRIFTSKOORDINATOR -> {
                modus = VisningsModus.BANEKART;
                kunAapne = true;
            }
            case GEOLOG -> {
                modus = VisningsModus.TABELL;
                kunAapne = true;
                kategorier.stream().filter(k -> k.navn().toLowerCase().contains("grunnforhold"))
                        .findFirst().ifPresent(kategoriFilter::setValue);
            }
            case KVALITETSINGENIOR -> {
                modus = VisningsModus.TABELL;
                statusFilter.setValue(AvvikStatus.TIL_KONTROLL);
            }
            case FELTINGENIOR -> {
                modus = VisningsModus.TABELL;
                kunAapne = true;
            }
            case FELTTEKNIKER, LEDELSE -> {
                modus = VisningsModus.TABELL;
                kunAapne = false;
            }
        }
    }

    private HorizontalLayout lagTopp(BrukerInfo bruker) {
        String overskrift = switch (bruker.rolle()) {
            case DRIFTSKOORDINATOR -> "Driftskoordinering — Banekart og anleggsoversikt";
            case FELTINGENIOR -> "Teknisk fagkø — Feltingeniør";
            case GEOLOG -> "Geologisk fagkø — Grunnforhold og ras";
            case KVALITETSINGENIOR -> "Kontrollkø — Kvalitetsingeniør";
            case FELTTEKNIKER -> "Mine oppdrag — Felttekniker";
            case LEDELSE -> "Enkeltavvik (skrivebeskyttet nedboring)";
        };
        H2 h = new H2(overskrift);
        h.getStyle().set("margin", "0").set("color", "#142B49");

        String undertekst = switch (bruker.rolle()) {
            case DRIFTSKOORDINATOR -> "Samtlige 15 beskrevne anleggskomponenter langs Område 1–3. Klikk en markør på sporet for å se avvik, beskrive oppdrag eller lukke.";
            case FELTINGENIOR -> "Åpne tekniske avvik på tvers av Område 1–3. Velg et avvik for å legge inn teknisk tiltak, oppdragsbeskrivelse eller dokumenter.";
            case GEOLOG -> "Fokusert på Grunnforhold og ras. Velg et avvik for å inspisere feltbilder og dokumentere geologisk risikovurdering.";
            case KVALITETSINGENIOR -> "Avvik klare for dokumentasjonskontroll (Til kontroll). Verifiser vedlegg, vurderinger og historikk, og godkjenn eller returner.";
            case FELTTEKNIKER -> "Oversikt over dine tildelte oppdrag. Bruk Mobil-PWA (/felt/) for fokusert feltflyt.";
            case LEDELSE -> "Skrivebeskyttet nedboring i enkeltavvik på tvers av Område 1–3.";
        };
        Paragraph sub = new Paragraph(undertekst);
        sub.getStyle().set("margin", "0.2rem 0 0 0").set("color", "#465466").set("font-size", "0.9rem");

        VerticalLayout venstre = new VerticalLayout(h, sub);
        venstre.setPadding(false);
        venstre.setSpacing(false);

        HorizontalLayout knapper = new HorizontalLayout();
        knapper.setAlignItems(Alignment.CENTER);
        knapper.getStyle().set("flex-wrap", "wrap");

        if (bruker.rolle() == Rolle.LEDELSE) {
            Button tilbake = new Button("← Tilbake til styringsoversikt",
                    e -> getUI().ifPresent(ui -> ui.navigate(LedelseDashboardView.class)));
            tilbake.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            knapper.add(tilbake);
        } else {
            kartKnapp = new Button("Banekart", e -> settModus(VisningsModus.BANEKART));
            tavleKnapp = new Button("Flyttavle", e -> settModus(VisningsModus.FLYTTAVLE));
            tabellKnapp = new Button("Tabell", e -> settModus(VisningsModus.TABELL));
            knapper.add(kartKnapp, tavleKnapp, tabellKnapp);
        }

        if (bruker.rolle() == Rolle.GEOLOG || bruker.rolle() == Rolle.KVALITETSINGENIOR || bruker.rolle() == Rolle.FELTINGENIOR) {
            fokusKnapp = new Button("Vis alle aktive", e -> veksleFokus(bruker.rolle()));
            knapper.add(fokusKnapp);
        }

        if (security.harTilgang(Handling.REGISTRER_AVVIK)) {
            Button nytt = new Button("+ Meld avvik", e ->
                    new OpprettAvvikDialog(komponenter, avvikTjeneste, security, id -> {
                        oppdaterAlt();
                        velgAvvik(id);
                    }).open());
            nytt.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            knapper.add(nytt);
        }

        HorizontalLayout rad = new HorizontalLayout(venstre, knapper);
        rad.setWidthFull();
        rad.setJustifyContentMode(JustifyContentMode.BETWEEN);
        rad.setAlignItems(Alignment.CENTER);
        return rad;
    }

    private void settModus(VisningsModus nyModus) {
        this.modus = nyModus;
        if (nyModus == VisningsModus.BANEKART || nyModus == VisningsModus.FLYTTAVLE) {
            kunAapne = true;
            statusFilter.clear();
        }
        if (nyModus != VisningsModus.BANEKART) {
            valgtKomponentId = null;
            komponentFokusBoks.setVisible(false);
        }
        oppdaterVisningsModus();
        oppdaterAlt();
        if (nyModus == VisningsModus.BANEKART) {
            banekart.oppdaterStorrelse();
        }
    }

    private void veksleFokus(Rolle rolle) {
        fokusModus = !fokusModus;
        nullstillFiltre();
        if (fokusModus) {
            initRolleStandard(rolle);
            fokusKnapp.setText("Vis alle aktive");
        } else {
            kunAapne = false;
            fokusKnapp.setText("Tilbake til fokusert fagkø");
        }
        oppdaterVisningsModus();
        oppdaterAlt();
    }

    private Div lagFeltBanner() {
        Div b = new Div();
        b.addClassName("rt-info-banner");
        b.setWidthFull();
        HorizontalLayout rad = new HorizontalLayout(
                new Span("Ute i felt? Mobil-PWA-en viser ditt ene aktive oppdrag i fokus (WIP = 1) med bilder og dokumenter."),
                new Anchor("/felt/", "Åpne Mobil-PWA (/felt/) →"));
        rad.setWidthFull();
        rad.setJustifyContentMode(JustifyContentMode.BETWEEN);
        b.add(rad);
        return b;
    }

    private void populerFilterValg() {
        omradeFilter.setItems(omrader);
        omradeFilter.setItemLabelGenerator(Omrade::navn);
        omradeFilter.setClearButtonVisible(true);

        kategoriFilter.setItems(kategorier);
        kategoriFilter.setItemLabelGenerator(Kategori::navn);
        kategoriFilter.setClearButtonVisible(true);

        statusFilter.setItems(AvvikStatus.values());
        statusFilter.setItemLabelGenerator(AvvikStatus::dbVerdi);
        statusFilter.setClearButtonVisible(true);

        alvorFilter.setItems(Alvorlighetsgrad.values());
        alvorFilter.setItemLabelGenerator(Alvorlighetsgrad::etikettMedSymbol);
        alvorFilter.setClearButtonVisible(true);

        sorteringFilter.setItems("alvorlighet", "nyeste", "eldste");
        sorteringFilter.setItemLabelGenerator(s -> switch (s) {
            case "nyeste" -> "Nyeste først";
            case "eldste" -> "Eldste først";
            default -> "Alvorlighetsgrad";
        });
        sorteringFilter.setValue("alvorlighet");
    }

    private Div lagFilterKort() {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();
        kort.getStyle().set("padding", "0.85rem 1.1rem");

        sokFelt.setWidth("min(420px, 100%)");
        sokFelt.setPlaceholder("Søk på komponentkode (SPV-104), tittel eller sted...");
        sokFelt.setClearButtonVisible(true);
        sokFelt.setValueChangeMode(ValueChangeMode.LAZY);
        sokFelt.addValueChangeListener(e -> oppdaterAlt());

        omradeFilter.addValueChangeListener(e -> oppdaterAlt());
        kategoriFilter.addValueChangeListener(e -> oppdaterAlt());
        statusFilter.addValueChangeListener(e -> oppdaterAlt());
        alvorFilter.addValueChangeListener(e -> oppdaterAlt());
        sorteringFilter.addValueChangeListener(e -> oppdaterAlt());

        Button nullstill = new Button("Nullstill", e -> {
            nullstillFiltre();
            oppdaterAlt();
        });

        FlexLayout avansert = new FlexLayout(omradeFilter, kategoriFilter, statusFilter, alvorFilter, sorteringFilter);
        avansert.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        avansert.getStyle().set("gap", "0.65rem").set("padding-top", "0.45rem");

        Details flere = new Details("Flere filtre og sortering", avansert);
        flere.setOpened(false);

        kort.add(new HorizontalLayout(sokFelt, nullstill), flere);
        return kort;
    }

    private void oppdaterKoordinatorStripe() {
        koordinatorStripe.removeAll();
        StatistikkOversikt stats = statistikkTjeneste.hentStatistikk(security.krevBruker());
        FlexLayout bar = new FlexLayout();
        bar.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        bar.getStyle().set("gap", "0.5rem").set("align-items", "center");

        Span etikett = new Span("Krever beslutning:");
        etikett.getStyle().set("font-weight", "700").set("color", "#142B49").set("font-size", "0.86rem").set("margin-right", "0.25rem");
        bar.add(etikett);

        bar.add(
                triageKnapp("Banekart — alle åpne (" + stats.totaltAapne() + ")",
                        modus == VisningsModus.BANEKART && !kunUtildelte && alvorFilter.isEmpty() && statusFilter.isEmpty(), () -> {
                    nullstillFiltre();
                    modus = VisningsModus.BANEKART;
                    kunAapne = true;
                    oppdaterVisningsModus();
                    oppdaterAlt();
                    banekart.oppdaterStorrelse();
                }),
                triageKnapp("! Må tildeles (" + stats.ikkeTildelteAapne() + ")", kunUtildelte, () -> {
                    nullstillFiltre();
                    kunUtildelte = true;
                    kunAapne = true;
                    // Fokusert tildelingsmodus: legg kart og ekstra komponentramme til side mens man tildeler
                    modus = VisningsModus.TABELL;
                    valgtKomponentId = null;
                    komponentFokusBoks.setVisible(false);
                    oppdaterVisningsModus();
                    oppdaterAlt();
                    velgForsteTreff();
                }),
                triageKnapp("Kritiske åpne (" + stats.totaltKritiskeAapne() + ")",
                        alvorFilter.getValue() == Alvorlighetsgrad.KRITISK && kunAapne, () -> {
                    nullstillFiltre();
                    alvorFilter.setValue(Alvorlighetsgrad.KRITISK);
                    kunAapne = true;
                    valgtKomponentId = null;
                    komponentFokusBoks.setVisible(false);
                    oppdaterAlt();
                    velgForsteTreff();
                }),
                triageKnapp("Klar for lukking / Til kontroll (" + stats.tilKontroll() + ")",
                        statusFilter.getValue() == AvvikStatus.TIL_KONTROLL, () -> {
                    nullstillFiltre();
                    statusFilter.setValue(AvvikStatus.TIL_KONTROLL);
                    modus = VisningsModus.TABELL;
                    valgtKomponentId = null;
                    komponentFokusBoks.setVisible(false);
                    oppdaterVisningsModus();
                    oppdaterAlt();
                    velgForsteTreff();
                })
        );
        koordinatorStripe.add(bar);
    }

    private static Button triageKnapp(String tekst, boolean aktiv, Runnable r) {
        Button b = new Button(tekst, e -> r.run());
        b.addThemeVariants(ButtonVariant.LUMO_SMALL, aktiv ? ButtonVariant.LUMO_PRIMARY : ButtonVariant.LUMO_CONTRAST);
        return b;
    }

    private void nullstillFiltre() {
        sokFelt.clear();
        omradeFilter.clear();
        kategoriFilter.clear();
        statusFilter.clear();
        alvorFilter.clear();
        kunAapne = false;
        kunUtildelte = false;
    }

    private void oppdaterVisningsModus() {
        banekart.setVisible(modus == VisningsModus.BANEKART);
        flyttavle.setVisible(modus == VisningsModus.FLYTTAVLE);
        tabell.setVisible(modus == VisningsModus.TABELL);
        stilModusKnapp(kartKnapp, modus == VisningsModus.BANEKART);
        stilModusKnapp(tavleKnapp, modus == VisningsModus.FLYTTAVLE);
        stilModusKnapp(tabellKnapp, modus == VisningsModus.TABELL);
    }

    private static void stilModusKnapp(Button b, boolean aktiv) {
        if (b == null) return;
        b.removeThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_CONTRAST);
        b.addThemeVariants(aktiv ? ButtonVariant.LUMO_PRIMARY : ButtonVariant.LUMO_CONTRAST);
    }

    private void zoomTilOmrade(Long omradeId) {
        if (omradeId == null) {
            omradeFilter.clear();
        } else {
            omrader.stream().filter(o -> o.id() == omradeId).findFirst().ifPresent(omradeFilter::setValue);
        }
    }

    private void velgKomponentFraKart(long komponentId) {
        this.valgtKomponentId = komponentId;
        Komponent komp = komponenter.stream().filter(k -> k.id() == komponentId).findFirst().orElse(null);
        if (komp == null) {
            return;
        }
        List<AvvikOversikt> kompAvvik = sisteTreff.stream()
                .filter(a -> Objects.equals(a.komponentId(), komponentId))
                .toList();
        List<Inspeksjonsoppdrag> kompInsp = sisteOppdrag.stream()
                .filter(o -> o.komponentId() == komponentId && o.status() != InspeksjonStatus.FULLFORT)
                .toList();

        byggKomponentFokusBoks(komp, kompAvvik, kompInsp);
        if (!kompAvvik.isEmpty()) {
            detaljPanel.visAvvik(kompAvvik.getFirst().id());
        } else {
            detaljPanel.visTomTilstand();
        }
        oppdaterBanekartVisning();
    }

    private void byggKomponentFokusBoks(Komponent k, List<AvvikOversikt> avvik, List<Inspeksjonsoppdrag> insp) {
        komponentFokusBoks.removeAll();
        komponentFokusBoks.setVisible(true);
        komponentFokusBoks.setClassName("rt-komp-fokus");

        HorizontalLayout topp = new HorizontalLayout();
        topp.setWidthFull();
        topp.setJustifyContentMode(JustifyContentMode.BETWEEN);
        topp.setAlignItems(Alignment.CENTER);
        Span kode = new Span(k.kode() + " — " + k.navn());
        kode.getStyle().set("font-weight", "700").set("color", "#142B49").set("font-size", "0.95rem");
        Button lukk = new Button("✕", e -> {
            valgtKomponentId = null;
            komponentFokusBoks.setVisible(false);
            oppdaterBanekartVisning();
        });
        lukk.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
        topp.add(kode, lukk);

        String kmStr = String.format(Locale.forLanguageTag("nb-NO"), "%.1f", k.kmPosisjon());
        Span meta = new Span(k.omradeNavn() + " · " + k.kategoriNavn() + " · " + k.sted() + " (km " + kmStr + ")");
        meta.getStyle().set("font-size", "0.8rem").set("color", "#465466").set("display", "block").set("margin-top", "0.2rem");

        komponentFokusBoks.add(topp, meta);

        if (!insp.isEmpty()) {
            Span inspRad = new Span("◎ Aktivt inspeksjonsoppdrag: " + insp.getFirst().tittel() + " (" + insp.getFirst().status().dbVerdi() + ")");
            inspRad.getStyle().set("font-size", "0.8rem").set("font-weight", "600").set("color", "#005EB8").set("display", "block").set("margin-top", "0.35rem");
            komponentFokusBoks.add(inspRad);
        }

        if (avvik.isEmpty()) {
            Span frisk = new Span("✓ Frisk komponent — ingen åpne avvik registrert akkurat nå.");
            frisk.getStyle().set("font-size", "0.82rem").set("font-weight", "600").set("color", "#0D652D").set("display", "block").set("margin-top", "0.4rem");
            komponentFokusBoks.add(frisk);
        } else if (avvik.size() > 1) {
            Span lbl = new Span("Åpne avvik på " + k.kode() + " (" + avvik.size() + " — klikk for å bytte):");
            lbl.getStyle().set("font-size", "0.78rem").set("font-weight", "600").set("color", "#142B49").set("display", "block").set("margin-top", "0.45rem");
            FlexLayout valg = new FlexLayout();
            valg.setFlexWrap(FlexLayout.FlexWrap.WRAP);
            valg.getStyle().set("gap", "0.35rem").set("margin-top", "0.3rem");
            for (AvvikOversikt a : avvik) {
                Button b = new Button("#" + a.id() + " " + a.alvorlighetsgrad().dbVerdi() + " · " + a.status().dbVerdi(),
                        e -> detaljPanel.visAvvik(a.id()));
                b.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST);
                valg.add(b);
            }
            komponentFokusBoks.add(lbl, valg);
        }

        if (security.harTilgang(Handling.OPPRETT_INSPEKSJONSOPPDRAG)) {
            Button sendInsp = new Button("+ Send på inspeksjon (" + k.kode() + ")",
                    e -> aapneHurtigInspeksjonDialog(k));
            sendInsp.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            sendInsp.getStyle().set("margin-top", "0.5rem");
            komponentFokusBoks.add(sendInsp);
        }
    }

    private void aapneHurtigInspeksjonDialog(Komponent k) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Send ut inspeksjonsoppdrag — " + k.kode());
        dialog.setWidth("min(520px, 95vw)");

        Span info = new Span(k.navn() + " · " + k.omradeNavn() + " · " + k.sted());
        info.getStyle().set("font-size", "0.86rem").set("color", "#465466");

        ComboBox<BrukerInfo> tildeltFelt = new ComboBox<>("Felttekniker *");
        var teknikere = brukere.stream().filter(b -> b.rolle() == Rolle.FELTTEKNIKER).toList();
        tildeltFelt.setItems(teknikere);
        tildeltFelt.setItemLabelGenerator(BrukerInfo::navn);
        if (!teknikere.isEmpty()) {
            tildeltFelt.setValue(teknikere.getFirst());
        }
        tildeltFelt.setWidthFull();

        TextField tittelFelt = new TextField("Oppdragstittel *");
        tittelFelt.setValue("Inspeksjon av " + k.kode() + " — " + k.navn());
        tittelFelt.setWidthFull();

        TextArea beskrFelt = new TextArea("Oppdragsbeskrivelse (påkrevd) *");
        beskrFelt.setPlaceholder("Beskriv hva felttekniker skal inspisere, måle og fotografere på " + k.kode() + "...");
        beskrFelt.setWidthFull();

        DatePicker datoFelt = new DatePicker("Planlagt dato");
        datoFelt.setValue(LocalDate.now());
        datoFelt.setWidthFull();

        Button send = new Button("Send inspeksjonsoppdrag →", e -> {
            if (tildeltFelt.getValue() == null) {
                Notification.show("Velg felttekniker.", 3000, Notification.Position.TOP_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            try {
                String datoStr = datoFelt.getValue() == null ? null : datoFelt.getValue().toString();
                inspeksjonTjeneste.opprett(security.krevBruker(), new OpprettInspeksjonsoppdragKommando(
                        k.id(), tildeltFelt.getValue().id(), tittelFelt.getValue(), beskrFelt.getValue(), datoStr));
                dialog.close();
                Notification.show("Inspeksjonsoppdrag sendt til " + tildeltFelt.getValue().navn() + " på " + k.kode() + ".",
                        3500, Notification.Position.TOP_END).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                oppdaterAlt();
                velgKomponentFraKart(k.id());
            } catch (DomeneUnntak ex) {
                Notification.show(ex.getMessage(), 4000, Notification.Position.TOP_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        send.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button avbryt = new Button("Avbryt", e -> dialog.close());

        VerticalLayout skjema = new VerticalLayout(info, tildeltFelt, tittelFelt, beskrFelt, datoFelt);
        skjema.setPadding(false);
        skjema.setSpacing(true);
        dialog.add(skjema);
        dialog.getFooter().add(avbryt, send);
        dialog.open();
    }

    private void velgForsteTreff() {
        if (sisteTreff.isEmpty()) {
            return;
        }
        AvvikOversikt forste = sisteTreff.getFirst();
        if (modus == VisningsModus.BANEKART && forste.komponentId() != null) {
            velgKomponentFraKart(forste.komponentId());
        }
        detaljPanel.visAvvik(forste.id());
    }

    private void velgAvvik(long id) {
        detaljPanel.visAvvik(id);
        sisteTreff.stream().filter(a -> a.id() == id).findFirst()
                .ifPresent(a -> this.valgtKomponentId = a.komponentId());
        if (modus == VisningsModus.FLYTTAVLE) {
            oppdaterListeKun();
        }
    }

    private void oppdaterAlt() {
        if (security.krevBruker().rolle() == Rolle.DRIFTSKOORDINATOR) {
            oppdaterKoordinatorStripe();
        }
        oppdaterListeKun();
    }

    private void oppdaterListeKun() {
        BrukerInfo bruker = security.krevBruker();
        sisteTreff = avvikTjeneste.sokAvvik(bruker, new AvvikFilter(
                omradeFilter.getValue() == null ? null : omradeFilter.getValue().id(),
                kategoriFilter.getValue() == null ? null : kategoriFilter.getValue().id(),
                statusFilter.getValue(),
                alvorFilter.getValue(),
                sokFelt.getValue(),
                sorteringFilter.getValue(),
                null,
                (modus == VisningsModus.BANEKART || modus == VisningsModus.FLYTTAVLE || kunAapne) ? Boolean.TRUE : null,
                kunUtildelte ? Boolean.TRUE : null
        ));
        sisteOppdrag = inspeksjonTjeneste.hentOppdrag(bruker, null);

        String modusNavn = switch (modus) {
            case BANEKART -> "Banekart";
            case FLYTTAVLE -> "Flyttavle";
            case TABELL -> "Tabell";
        };
        long synligeKomponenter = filtrerteKomponenter().size();
        antallLabel.setText(modus == VisningsModus.BANEKART
                ? modusNavn + " — " + synligeKomponenter + " anleggskomponenter · " + sisteTreff.size() + " åpne avvik"
                : modusNavn + " — " + sisteTreff.size() + (kunAapne || modus == VisningsModus.FLYTTAVLE ? " åpne avvik" : " aktive avvik"));

        if (modus == VisningsModus.BANEKART) {
            oppdaterBanekartVisning();
        } else if (modus == VisningsModus.FLYTTAVLE) {
            flyttavle.oppdater(sisteTreff, detaljPanel.valgtId());
        } else {
            tabell.oppdater(sisteTreff);
        }
    }

    private List<Komponent> filtrerteKomponenter() {
        Long katId = kategoriFilter.getValue() == null ? null : kategoriFilter.getValue().id();
        String sok = sokFelt.getValue() == null ? "" : sokFelt.getValue().trim().toLowerCase();
        boolean aktivAvviksFilter = kunUtildelte || statusFilter.getValue() != null || alvorFilter.getValue() != null;
        var treffKompIds = sisteTreff.stream()
                .map(AvvikOversikt::komponentId)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
        return komponenter.stream()
                .filter(k -> katId == null || k.kategoriId() == katId)
                .filter(k -> !aktivAvviksFilter || treffKompIds.contains(k.id()))
                .filter(k -> sok.isEmpty()
                        || k.kode().toLowerCase().contains(sok)
                        || k.navn().toLowerCase().contains(sok)
                        || k.sted().toLowerCase().contains(sok))
                .toList();
    }

    private void oppdaterBanekartVisning() {
        Long omrId = omradeFilter.getValue() == null ? null : omradeFilter.getValue().id();
        banekart.oppdater(filtrerteKomponenter(), sisteTreff, sisteOppdrag, valgtKomponentId, omrId);
    }
}
