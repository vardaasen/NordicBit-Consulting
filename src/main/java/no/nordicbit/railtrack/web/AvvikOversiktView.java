package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import jakarta.annotation.security.PermitAll;
import no.nordicbit.railtrack.domain.Alvorlighetsgrad;
import no.nordicbit.railtrack.domain.AvvikStatus;
import no.nordicbit.railtrack.domain.DomeneUnntak;
import no.nordicbit.railtrack.domain.Handling;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikDetalj;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikFilter;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikOversikt;
import no.nordicbit.railtrack.domain.RailTrackModels.BrukerInfo;
import no.nordicbit.railtrack.domain.RailTrackModels.DuplikatTreff;
import no.nordicbit.railtrack.domain.RailTrackModels.FagligVurdering;
import no.nordicbit.railtrack.domain.RailTrackModels.HistorikkInnslag;
import no.nordicbit.railtrack.domain.RailTrackModels.Inspeksjonsoppdrag;
import no.nordicbit.railtrack.domain.RailTrackModels.Kategori;
import no.nordicbit.railtrack.domain.RailTrackModels.Komponent;
import no.nordicbit.railtrack.domain.RailTrackModels.Omrade;
import no.nordicbit.railtrack.domain.RailTrackModels.OppdaterAvvikKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OpprettAvvikKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OpprettInspeksjonsoppdragKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OpprettVurderingKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.StatistikkOversikt;
import no.nordicbit.railtrack.domain.RailTrackModels.VedleggInfo;
import no.nordicbit.railtrack.domain.Rolle;
import no.nordicbit.railtrack.domain.Vurderingstype;
import no.nordicbit.railtrack.service.AvvikService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Arbeidsflate | RailTrack")
@PermitAll
public class AvvikOversiktView extends VerticalLayout implements BeforeEnterObserver {

    private final AvvikService service;
    private final SecurityHelper security;

    private final List<Omrade> omrader;
    private final List<Kategori> kategorier;
    private final List<Komponent> komponenter;
    private final List<BrukerInfo> brukere;

    private final TextField sokFelt = new TextField("Søk");
    private final ComboBox<Omrade> omradeFilter = new ComboBox<>("Område");
    private final ComboBox<Kategori> kategoriFilter = new ComboBox<>("Kategori");
    private final ComboBox<AvvikStatus> statusFilter = new ComboBox<>("Status");
    private final ComboBox<Alvorlighetsgrad> alvorlighetFilter = new ComboBox<>("Alvorlighetsgrad");
    private final ComboBox<String> sorteringFilter = new ComboBox<>("Sortering");

    private final Grid<AvvikOversikt> grid = new Grid<>(AvvikOversikt.class, false);
    private final Span antallLabel = new Span();
    private final Div tomTilstand = new Div();
    private final Div koordinatorStripe = new Div();

    // Rolletilpasset tilstand (UJ-01..UJ-06)
    private boolean kunAapne = false;
    private boolean kunUtildelte = false;
    private boolean fokusModus = true;
    private Button fokusToggleBtn;

    public AvvikOversiktView(AvvikService service, SecurityHelper security) {
        this.service = service;
        this.security = security;
        this.omrader = service.hentOmrader();
        this.kategorier = service.hentKategorier();
        this.komponenter = service.hentKomponenter();
        this.brukere = service.hentAktiveBrukere();

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        BrukerInfo bruker = security.krevBruker();
        initRolleStandard(bruker.rolle());

        add(lagToppseksjon(bruker));
        if (bruker.rolle() == Rolle.DRIFTSKOORDINATOR) {
            oppdaterKoordinatorStripe();
            add(koordinatorStripe);
        } else if (bruker.rolle() == Rolle.FELTTEKNIKER) {
            add(lagFeltBanner());
        }
        add(lagFilterBar(bruker), lagTabellKort());
        oppdaterListe();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        BrukerInfo bruker = security.krevBruker();
        var params = event.getLocation().getQueryParameters().getParameters();
        boolean berOmAlle = params.containsKey("vis");
        if (bruker.rolle() == Rolle.LEDELSE && !berOmAlle) {
            event.forwardTo(LedelseDashboardView.class);
            return;
        }
        if (params.containsKey("omrade") && !params.get("omrade").isEmpty()) {
            try {
                long omrId = Long.parseLong(params.get("omrade").get(0));
                omrader.stream().filter(o -> o.id() == omrId).findFirst().ifPresent(o -> {
                    omradeFilter.setValue(o);
                    kunAapne = true;
                    oppdaterListe();
                });
            } catch (NumberFormatException ignored) {
                // Ignorer ugyldig omrade-parameter i URL
            }
        }
    }

    private void initRolleStandard(Rolle rolle) {
        switch (rolle) {
            case DRIFTSKOORDINATOR -> {
                kunAapne = true;
                kunUtildelte = false;
            }
            case GEOLOG -> {
                kunAapne = true;
                kategorier.stream()
                        .filter(k -> k.navn().toLowerCase().contains("grunnforhold"))
                        .findFirst()
                        .ifPresent(kategoriFilter::setValue);
            }
            case KVALITETSINGENIOR -> statusFilter.setValue(AvvikStatus.TIL_KONTROLL);
            case FELTINGENIOR -> kunAapne = true;
            case FELTTEKNIKER, LEDELSE -> kunAapne = false;
        }
    }

    private HorizontalLayout lagToppseksjon(BrukerInfo bruker) {
        String overskrift = switch (bruker.rolle()) {
            case DRIFTSKOORDINATOR -> "Driftskoordinering — full oversikt, oppdrag og lukking";
            case FELTINGENIOR -> "Teknisk fagkø — Feltingeniør";
            case GEOLOG -> "Geologisk fagkø — Grunnforhold og ras";
            case KVALITETSINGENIOR -> "Kontrollkø — Kvalitetsingeniør";
            case FELTTEKNIKER -> "Mine oppdrag og innmeldinger — Felttekniker";
            case LEDELSE -> "Enkeltavvik (skrivebeskyttet nedboring)";
        };
        String tekst = switch (bruker.rolle()) {
            case DRIFTSKOORDINATOR -> "Full oversikt på tvers av Område 1–3: opprett beskrevne inspeksjonsoppdrag, prioriter avvik og beskriv utbedringsoppdrag før tildeling.";
            case FELTINGENIOR -> "Fokusert oversikt over åpne tekniske avvik på beskrevne komponenter — med dokumenter, tiltak og inspeksjonsbestilling.";
            case GEOLOG -> "Forhåndsfiltrert på Grunnforhold og ras på tvers av Område 1–3 for fokusert risikovurdering.";
            case KVALITETSINGENIOR -> "Forhåndsfiltrert på avvik med status «Til kontroll» klare for kontroll av dokumentasjon, bilder og historikk.";
            case FELTTEKNIKER -> "Viser kun åpne oppdrag tildelt deg og dine egne innmeldinger (dataminimering på serversiden).";
            case LEDELSE -> "Skrivebeskyttet detaljvisning. Gå tilbake til styringsoversikten for nøkkeltall og sesongtrender.";
        };

        H2 tittel = new H2(overskrift);
        tittel.getStyle().set("margin", "0").set("color", "#142B49");

        Paragraph beskrivelse = new Paragraph(tekst);
        beskrivelse.getStyle().set("margin", "0.2rem 0 0 0").set("color", "#465466").set("font-size", "0.92rem");

        VerticalLayout venstre = new VerticalLayout(tittel, beskrivelse);
        venstre.setPadding(false);
        venstre.setSpacing(false);

        HorizontalLayout knapper = new HorizontalLayout();
        knapper.setAlignItems(Alignment.CENTER);

        if (bruker.rolle() == Rolle.LEDELSE) {
            Button tilbake = new Button("← Tilbake til styringsoversikt", e ->
                    getUI().ifPresent(ui -> ui.navigate(LedelseDashboardView.class)));
            tilbake.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            knapper.add(tilbake);
        }

        if (bruker.rolle() == Rolle.GEOLOG || bruker.rolle() == Rolle.KVALITETSINGENIOR || bruker.rolle() == Rolle.FELTINGENIOR) {
            fokusToggleBtn = new Button("Vis alle aktive avvik", e -> veksleFokusModus(bruker.rolle()));
            fokusToggleBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
            knapper.add(fokusToggleBtn);
        }

        if (security.harTilgang(Handling.OPPRETT_INSPEKSJONSOPPDRAG)) {
            Button inspBtn = new Button("Inspeksjonsoppdrag", e -> apneInspeksjonsoppdragDialog());
            inspBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
            knapper.add(inspBtn);
        }

        if (security.harTilgang(Handling.REGISTRER_AVVIK)) {
            Button nyttBtn = new Button("+ Registrer avvik på komponent", e -> apneOpprettDialog());
            nyttBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            knapper.add(nyttBtn);
        }

        HorizontalLayout rad = new HorizontalLayout(venstre, knapper);
        rad.setWidthFull();
        rad.setJustifyContentMode(JustifyContentMode.BETWEEN);
        rad.setAlignItems(Alignment.CENTER);
        return rad;
    }

    private void veksleFokusModus(Rolle rolle) {
        fokusModus = !fokusModus;
        sokFelt.clear();
        omradeFilter.clear();
        kategoriFilter.clear();
        statusFilter.clear();
        alvorlighetFilter.clear();
        kunUtildelte = false;

        if (fokusModus) {
            initRolleStandard(rolle);
            fokusToggleBtn.setText("Vis alle aktive avvik");
        } else {
            kunAapne = false;
            fokusToggleBtn.setText("Tilbake til fokusert fagkø");
        }
        oppdaterListe();
    }

    private Div lagFeltBanner() {
        Div banner = new Div();
        banner.addClassName("rt-info-banner");
        banner.setWidthFull();
        HorizontalLayout rad = new HorizontalLayout();
        rad.setWidthFull();
        rad.setJustifyContentMode(JustifyContentMode.BETWEEN);
        rad.setAlignItems(Alignment.CENTER);
        Span info = new Span("Ute i felt? Mobil-PWA-en viser dine beskrevne inspeksjons- og utbedringsoppdrag med bilder, dokumenter og komponentregister.");
        Anchor lenke = new Anchor("/felt/", "Åpne Mobil-PWA (/felt/) →");
        lenke.getStyle().set("font-weight", "700").set("color", "#005EB8").set("white-space", "nowrap");
        rad.add(info, lenke);
        banner.add(rad);
        return banner;
    }

    private void oppdaterKoordinatorStripe() {
        koordinatorStripe.removeAll();
        koordinatorStripe.setWidthFull();
        StatistikkOversikt stats = service.hentStatistikk(security.krevBruker());

        FlexLayout bar = new FlexLayout();
        bar.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        bar.getStyle().set("gap", "0.6rem");

        bar.add(
                lagTriageKnapp("Ikke tildelt (" + stats.ikkeTildelteAapne() + ")", kunUtildelte, () -> {
                    nullstillBasisfelt();
                    kunUtildelte = true;
                    kunAapne = true;
                    oppdaterListe();
                    oppdaterKoordinatorStripe();
                }),
                lagTriageKnapp("Kritiske åpne (" + stats.totaltKritiskeAapne() + ")",
                        alvorlighetFilter.getValue() == Alvorlighetsgrad.KRITISK && kunAapne && !kunUtildelte, () -> {
                    nullstillBasisfelt();
                    alvorlighetFilter.setValue(Alvorlighetsgrad.KRITISK);
                    kunAapne = true;
                    oppdaterListe();
                    oppdaterKoordinatorStripe();
                }),
                lagTriageKnapp("Til kontroll — klar for lukking (" + stats.tilKontroll() + ")",
                        statusFilter.getValue() == AvvikStatus.TIL_KONTROLL, () -> {
                    nullstillBasisfelt();
                    statusFilter.setValue(AvvikStatus.TIL_KONTROLL);
                    oppdaterListe();
                    oppdaterKoordinatorStripe();
                }),
                lagTriageKnapp("Alle åpne (" + stats.totaltAapne() + ")",
                        kunAapne && !kunUtildelte && statusFilter.isEmpty() && alvorlighetFilter.isEmpty(), () -> {
                    nullstillBasisfelt();
                    kunAapne = true;
                    oppdaterListe();
                    oppdaterKoordinatorStripe();
                }),
                lagTriageKnapp("Alle inkl. lukkede (" + (stats.totaltAapne() + stats.totaltLukkede()) + ")",
                        !kunAapne && !kunUtildelte && statusFilter.isEmpty() && alvorlighetFilter.isEmpty(), () -> {
                    nullstillBasisfelt();
                    oppdaterListe();
                    oppdaterKoordinatorStripe();
                })
        );
        koordinatorStripe.add(bar);
    }

    private void nullstillBasisfelt() {
        sokFelt.clear();
        omradeFilter.clear();
        kategoriFilter.clear();
        statusFilter.clear();
        alvorlighetFilter.clear();
        kunAapne = false;
        kunUtildelte = false;
    }

    private static Button lagTriageKnapp(String tekst, boolean aktiv, Runnable handling) {
        Button b = new Button(tekst, e -> handling.run());
        if (aktiv) {
            b.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        } else {
            b.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        }
        return b;
    }

    private Div lagFilterBar(BrukerInfo bruker) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        sokFelt.setClearButtonVisible(true);
        sokFelt.setValueChangeMode(ValueChangeMode.LAZY);
        sokFelt.addValueChangeListener(e -> oppdaterListe());

        omradeFilter.setItems(omrader);
        omradeFilter.setItemLabelGenerator(Omrade::navn);
        omradeFilter.setPlaceholder("Alle områder");
        omradeFilter.setClearButtonVisible(true);
        omradeFilter.addValueChangeListener(e -> oppdaterListe());

        kategoriFilter.setItems(kategorier);
        kategoriFilter.setItemLabelGenerator(Kategori::navn);
        kategoriFilter.setPlaceholder("Alle kategorier");
        kategoriFilter.setClearButtonVisible(true);
        kategoriFilter.addValueChangeListener(e -> oppdaterListe());

        statusFilter.setItems(AvvikStatus.values());
        statusFilter.setItemLabelGenerator(AvvikStatus::dbVerdi);
        statusFilter.setPlaceholder("Alle statuser");
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> oppdaterListe());

        alvorlighetFilter.setItems(Alvorlighetsgrad.values());
        alvorlighetFilter.setItemLabelGenerator(Alvorlighetsgrad::etikettMedSymbol);
        alvorlighetFilter.setPlaceholder("Alle grader");
        alvorlighetFilter.setClearButtonVisible(true);
        alvorlighetFilter.addValueChangeListener(e -> oppdaterListe());

        sorteringFilter.setItems("alvorlighet", "nyeste", "eldste");
        sorteringFilter.setItemLabelGenerator(s -> switch (s) {
            case "nyeste" -> "Nyeste først";
            case "eldste" -> "Eldste først";
            default -> "Alvorlighetsgrad (høyest først)";
        });
        sorteringFilter.setValue("alvorlighet");
        sorteringFilter.addValueChangeListener(e -> oppdaterListe());

        Button nullstill = new Button("Nullstill filter", e -> {
            nullstillBasisfelt();
            sorteringFilter.setValue("alvorlighet");
            oppdaterListe();
            if (bruker.rolle() == Rolle.DRIFTSKOORDINATOR) {
                oppdaterKoordinatorStripe();
            }
        });

        FlexLayout avansertFlex = new FlexLayout(
                omradeFilter, kategoriFilter, statusFilter, alvorlighetFilter, sorteringFilter);
        avansertFlex.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        avansertFlex.getStyle().set("gap", "0.75rem").set("align-items", "flex-end").set("padding-top", "0.5rem");

        Details flereFiltre = new Details("Flere filtre og sortering", avansertFlex);
        flereFiltre.setOpened(false);

        sokFelt.setWidth("min(440px, 100%)");
        sokFelt.setLabel(null);
        sokFelt.setAriaLabel("Søk i avvik");
        sokFelt.setPlaceholder("Søk på komponentkode (f.eks. SPV-104), tittel eller sted...");

        HorizontalLayout sokRad = new HorizontalLayout(sokFelt, nullstill);
        sokRad.setWidthFull();
        sokRad.setAlignItems(Alignment.CENTER);

        kort.add(sokRad, flereFiltre);
        return kort;
    }

    private Div lagTabellKort() {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();
        kort.getStyle().set("flex-grow", "1").set("display", "flex").set("flex-direction", "column");

        antallLabel.getStyle().set("font-weight", "600").set("color", "#142B49").set("margin-bottom", "0.5rem");

        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setWidthFull();
        grid.setMinHeight("360px");

        grid.addComponentColumn(a -> {
            Span badge = new Span(a.alvorlighetsgrad().etikettMedSymbol());
            badge.setClassName(SecurityHelper.alvorlighetCssKlasse(a.alvorlighetsgrad()));
            return badge;
        }).setHeader("Alvorlighet")
                .setComparator(java.util.Comparator.comparingInt(a -> a.alvorlighetsgrad().ordinal()))
                .setSortable(true)
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addComponentColumn(a -> {
            Div boks = new Div();
            HorizontalLayout tittelRad = new HorizontalLayout();
            tittelRad.setSpacing(true);
            tittelRad.setPadding(false);
            tittelRad.setAlignItems(Alignment.CENTER);
            if (a.komponentKode() != null) {
                Span kompBadge = new Span(a.komponentKode());
                kompBadge.getStyle()
                        .set("background", "#142B49")
                        .set("color", "#FFFFFF")
                        .set("font-size", "0.74rem")
                        .set("font-weight", "700")
                        .set("padding", "0.1rem 0.45rem")
                        .set("border-radius", "999px");
                tittelRad.add(kompBadge);
            }
            Span t = new Span(a.tittel());
            t.getStyle().set("font-weight", "600").set("color", "#142B49");
            tittelRad.add(t);
            if (a.antallVedlegg() > 0) {
                Span ved = new Span(a.antallVedlegg() + " vedlegg");
                ved.getStyle()
                        .set("background", "#E8F2FC")
                        .set("color", "#005EB8")
                        .set("font-size", "0.74rem")
                        .set("font-weight", "600")
                        .set("padding", "0.1rem 0.45rem")
                        .set("border-radius", "999px");
                tittelRad.add(ved);
            }

            String kompInfo = a.komponentNavn() != null ? a.komponentNavn() + " · " : "";
            Span s = new Span(kompInfo + a.sted() + " · " + a.omradeNavn() + " · " + a.kategoriNavn());
            s.getStyle().set("font-size", "0.84rem").set("color", "#465466").set("display", "block");
            boks.add(tittelRad, s);
            return boks;
        }).setHeader("Avvik og komponent")
                .setComparator(java.util.Comparator.comparing(AvvikOversikt::tittel, String.CASE_INSENSITIVE_ORDER))
                .setSortable(true)
                .setFlexGrow(2);

        grid.addComponentColumn(a -> {
            Span pill = new Span(a.status().dbVerdi());
            pill.setClassName("rt-badge rt-status-pill");
            return pill;
        }).setHeader("Status")
                .setComparator(java.util.Comparator.comparingInt(a -> a.status().ordinal()))
                .setSortable(true)
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addColumn(a -> a.ansvarligNavn() == null ? "Ikke tildelt" : a.ansvarligNavn())
                .setHeader("Ansvarlig")
                .setComparator(java.util.Comparator.comparing(
                        a -> a.ansvarligNavn() == null ? "" : a.ansvarligNavn(), String.CASE_INSENSITIVE_ORDER))
                .setSortable(true)
                .setAutoWidth(true);

        grid.addColumn(a -> SecurityHelper.formaterRelativTid(a.opprettetTid()))
                .setHeader("Meldt")
                .setComparator(java.util.Comparator.comparing(AvvikOversikt::opprettetTid))
                .setSortable(true)
                .setAutoWidth(true);

        grid.addComponentColumn(a -> {
            Button apne = new Button("Åpne", e -> apneDetaljDialog(a.id()));
            apne.addThemeVariants(ButtonVariant.LUMO_SMALL);
            return apne;
        }).setHeader("").setAutoWidth(true).setFlexGrow(0);

        grid.addItemClickListener(e -> apneDetaljDialog(e.getItem().id()));

        tomTilstand.addClassName("rt-info-banner");
        tomTilstand.setText("Ingen avvik samsvarer med gjeldende filter.");
        tomTilstand.setVisible(false);

        kort.add(antallLabel, tomTilstand, grid);
        return kort;
    }

    private void oppdaterListe() {
        try {
            BrukerInfo bruker = security.krevBruker();
            AvvikFilter filter = new AvvikFilter(
                    omradeFilter.getValue() == null ? null : omradeFilter.getValue().id(),
                    kategoriFilter.getValue() == null ? null : kategoriFilter.getValue().id(),
                    statusFilter.getValue(),
                    alvorlighetFilter.getValue(),
                    sokFelt.getValue(),
                    sorteringFilter.getValue(),
                    null,
                    kunAapne ? Boolean.TRUE : null,
                    kunUtildelte ? Boolean.TRUE : null
            );
            List<AvvikOversikt> treff = service.sokAvvik(bruker, filter);
            grid.setItems(treff);
            antallLabel.setText("Viser " + treff.size() + (kunAapne ? " åpne avvik" : " aktive avvik"));
            tomTilstand.setVisible(treff.isEmpty());
            grid.setVisible(!treff.isEmpty());
        } catch (RuntimeException ex) {
            visFeil(ex.getMessage());
        }
    }

    // --- END-03: Dialog for beskrevne inspeksjonsoppdrag (Driftskoordinator & Feltingeniør) ---

    private void apneInspeksjonsoppdragDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Beskrevne inspeksjonsoppdrag (Område 1–3)");
        dialog.setWidth("min(860px, 96vw)");
        dialog.setMaxHeight("90vh");

        VerticalLayout rot = new VerticalLayout();
        rot.setPadding(false);
        rot.setSpacing(true);

        Div listeContainer = new Div();
        listeContainer.setWidthFull();

        Runnable oppdaterOppdrag = () -> {
            listeContainer.removeAll();
            List<Inspeksjonsoppdrag> oppdrag = service.hentInspeksjonsoppdrag(security.krevBruker(), null);
            if (oppdrag.isEmpty()) {
                Paragraph tom = new Paragraph("Ingen inspeksjonsoppdrag opprettet ennå.");
                listeContainer.add(tom);
                return;
            }
            Grid<Inspeksjonsoppdrag> oppGrid = new Grid<>(Inspeksjonsoppdrag.class, false);
            oppGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
            oppGrid.setAllRowsVisible(true);
            oppGrid.addColumn(o -> o.komponentKode() + " — " + o.komponentNavn())
                    .setHeader("Komponent").setFlexGrow(2);
            oppGrid.addColumn(Inspeksjonsoppdrag::tittel).setHeader("Oppdrag").setFlexGrow(2);
            oppGrid.addColumn(Inspeksjonsoppdrag::tildeltTilNavn).setHeader("Tildelt").setAutoWidth(true);
            oppGrid.addColumn(o -> o.planlagtDato().toString()).setHeader("Dato").setAutoWidth(true);
            oppGrid.addColumn(o -> o.status().dbVerdi()).setHeader("Status").setAutoWidth(true);
            oppGrid.addColumn(o -> String.valueOf(o.antallAvvik())).setHeader("Avvik").setAutoWidth(true);
            oppGrid.setItems(oppdrag);
            listeContainer.add(oppGrid);
        };
        oppdaterOppdrag.run();

        // Skjema for nytt beskrevet inspeksjonsoppdrag
        Div skjemaKort = new Div();
        skjemaKort.addClassName("rt-card");
        skjemaKort.setWidthFull();

        H3 nyTittelH = new H3("Opprett nytt beskrevet inspeksjonsoppdrag");
        nyTittelH.getStyle().set("margin", "0 0 0.5rem 0").set("font-size", "1rem");

        ComboBox<Komponent> kompValg = new ComboBox<>("Komponent som skal inspiseres *");
        kompValg.setItems(komponenter);
        kompValg.setItemLabelGenerator(k -> k.kode() + " — " + k.navn() + " (" + k.omradeNavn() + ")");
        kompValg.setWidthFull();

        ComboBox<BrukerInfo> mottakerValg = new ComboBox<>("Tildel til (Felttekniker / fagperson) *");
        mottakerValg.setItems(brukere);
        mottakerValg.setItemLabelGenerator(b -> b.navn() + " (" + b.rolle().visningsnavn() + ")");
        brukere.stream().filter(b -> b.rolle() == Rolle.FELTTEKNIKER).findFirst().ifPresent(mottakerValg::setValue);
        mottakerValg.setWidthFull();

        DatePicker datoFelt = new DatePicker("Planlagt dato *");
        datoFelt.setValue(LocalDate.now());

        TextField oppTittel = new TextField("Oppdragstittel *");
        oppTittel.setPlaceholder("F.eks. Kontroll av vekselvarme før kuldeperiode");
        oppTittel.setWidthFull();

        TextArea oppBeskr = new TextArea("Oppdragsbeskrivelse (påkrevd — tekniker sendes aldri ut ubeskrevet) *");
        oppBeskr.setPlaceholder("Beskriv eksakt hva som skal kontrolleres, måles og dokumenteres med foto...");
        oppBeskr.setWidthFull();
        oppBeskr.setMinHeight("90px");

        Button opprettBtn = new Button("Send ut inspeksjonsoppdrag", e -> {
            try {
                service.opprettInspeksjonsoppdrag(security.krevBruker(), new OpprettInspeksjonsoppdragKommando(
                        kompValg.getValue() == null ? null : kompValg.getValue().id(),
                        mottakerValg.getValue() == null ? null : mottakerValg.getValue().id(),
                        oppTittel.getValue(),
                        oppBeskr.getValue(),
                        datoFelt.getValue() == null ? null : datoFelt.getValue().toString()
                ));
                oppTittel.clear();
                oppBeskr.clear();
                oppdaterOppdrag.run();
                visSuksess("Beskrevet inspeksjonsoppdrag er sendt ut til felttekniker.");
            } catch (DomeneUnntak ex) {
                visFeil(ex.getMessage());
            }
        });
        opprettBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout rad1 = new HorizontalLayout(kompValg, mottakerValg, datoFelt);
        rad1.setWidthFull();
        skjemaKort.add(nyTittelH, rad1, oppTittel, oppBeskr, opprettBtn);

        rot.add(listeContainer, skjemaKort);
        dialog.add(rot);
        dialog.getFooter().add(new Button("Lukk", e -> dialog.close()));
        dialog.open();
    }

    // --- END-02: Komponentbasert avviksregistrering ---

    private void apneOpprettDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Registrer avvik på beskrevet komponent");
        dialog.setWidth("min(680px, 95vw)");

        ComboBox<Komponent> komponentFelt = new ComboBox<>("Komponent som inspiseres *");
        komponentFelt.setItems(komponenter);
        komponentFelt.setItemLabelGenerator(k -> k.kode() + " — " + k.navn() + " (" + k.omradeNavn() + " · " + k.kategoriNavn() + ")");
        komponentFelt.setWidthFull();

        Div komponentInfo = new Div();
        komponentInfo.addClassName("rt-info-banner");
        komponentInfo.setWidthFull();
        komponentInfo.setVisible(false);

        ComboBox<Alvorlighetsgrad> alvorlighetFelt = new ComboBox<>("Alvorlighetsgrad *");
        alvorlighetFelt.setItems(Alvorlighetsgrad.values());
        alvorlighetFelt.setItemLabelGenerator(Alvorlighetsgrad::etikettMedSymbol);
        alvorlighetFelt.setValue(Alvorlighetsgrad.MIDDELS);
        alvorlighetFelt.setWidthFull();

        TextField tittelFelt = new TextField("Kort tittel *");
        tittelFelt.setPlaceholder("F.eks. Ustabilt hovedsignal ved sporveksel 14");
        tittelFelt.setWidthFull();

        TextArea beskrivelseFelt = new TextArea("Beskrivelse av funn *");
        beskrivelseFelt.setPlaceholder("Beskriv observasjon på komponenten, omfang og eventuelle strakstiltak...");
        beskrivelseFelt.setWidthFull();
        beskrivelseFelt.setMinHeight("110px");

        Div duplikatBanner = new Div();
        duplikatBanner.addClassName("rt-dup-warning");
        duplikatBanner.setWidthFull();
        duplikatBanner.setVisible(false);

        komponentFelt.addValueChangeListener(e -> {
            Komponent valgt = e.getValue();
            if (valgt == null) {
                komponentInfo.setVisible(false);
                duplikatBanner.setVisible(false);
                return;
            }
            komponentInfo.setText(valgt.omradeNavn() + " · " + valgt.kategoriNavn()
                    + " · Fast lokasjon: " + valgt.sted() + " — " + valgt.beskrivelse());
            komponentInfo.setVisible(true);

            List<DuplikatTreff> treff = service.sjekkDuplikater(
                    security.krevBruker(), valgt.omradeId(), valgt.kategoriId(), valgt.id(), valgt.sted());
            if (treff.isEmpty()) {
                duplikatBanner.setVisible(false);
                return;
            }
            duplikatBanner.removeAll();
            Span overskrift = new Span("Eksisterende åpne avvik for " + valgt.kode()
                    + " / " + valgt.omradeNavn() + " (" + treff.size() + ") — sjekk for duplikat:");
            overskrift.getStyle().set("font-weight", "700").set("display", "block").set("margin-bottom", "0.4rem");
            duplikatBanner.add(overskrift);
            for (DuplikatTreff d : treff) {
                HorizontalLayout rad = new HorizontalLayout();
                rad.setAlignItems(Alignment.CENTER);
                String relasjon = Objects.equals(d.komponentId(), valgt.id())
                        ? "[Eksakt komponenttreff] " : "[Relatert i området] ";
                Span info = new Span(relasjon + "#" + d.id() + " " + d.tittel() + " (" + d.status().dbVerdi() + ")");
                info.getStyle().set("font-size", "0.86rem");
                Button apneEks = new Button("Åpne #" + d.id(), ev -> {
                    dialog.close();
                    apneDetaljDialog(d.id());
                });
                apneEks.addThemeVariants(ButtonVariant.LUMO_SMALL);
                rad.add(info, apneEks);
                duplikatBanner.add(rad);
            }
            duplikatBanner.setVisible(true);
        });

        VerticalLayout innhold = new VerticalLayout(
                komponentFelt, komponentInfo, duplikatBanner, alvorlighetFelt, tittelFelt, beskrivelseFelt);
        innhold.setPadding(false);
        innhold.setSpacing(true);
        dialog.add(innhold);

        Button avbryt = new Button("Avbryt", e -> dialog.close());
        Button lagre = new Button("Lagre avvik", e -> {
            try {
                Komponent valgt = komponentFelt.getValue();
                if (valgt == null) {
                    visFeil("Velg komponenten som inspiseres.");
                    return;
                }
                OpprettAvvikKommando cmd = new OpprettAvvikKommando(
                        valgt.omradeId(),
                        valgt.kategoriId(),
                        valgt.id(),
                        null,
                        tittelFelt.getValue(),
                        valgt.sted(),
                        beskrivelseFelt.getValue(),
                        alvorlighetFelt.getValue() == null ? null : alvorlighetFelt.getValue().dbVerdi(),
                        null);
                AvvikDetalj opprettet = service.opprettAvvik(security.krevBruker(), cmd);
                dialog.close();
                oppdaterListe();
                if (security.krevBruker().rolle() == Rolle.DRIFTSKOORDINATOR) {
                    oppdaterKoordinatorStripe();
                }
                visSuksess("Avvik #" + opprettet.avvik().id() + " ble registrert på " + valgt.kode() + ".");
                apneDetaljDialog(opprettet.avvik().id());
            } catch (DomeneUnntak ex) {
                visFeil(ex.getMessage());
            }
        });
        lagre.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.getFooter().add(avbryt, lagre);
        dialog.open();
    }

    private void apneDetaljDialog(long avvikId) {
        Dialog dialog = new Dialog();
        dialog.setWidth("min(900px, 96vw)");
        dialog.setMaxHeight("92vh");

        VerticalLayout rot = new VerticalLayout();
        rot.setPadding(false);
        rot.setSpacing(true);
        dialog.add(rot);

        Button lukkBtn = new Button("Lukk vindu", e -> dialog.close());
        dialog.getFooter().add(lukkBtn);

        byggDetaljInnhold(dialog, rot, avvikId);
        dialog.open();
    }

    private void byggDetaljInnhold(Dialog dialog, VerticalLayout rot, long avvikId) {
        rot.removeAll();
        AvvikDetalj detalj;
        try {
            detalj = service.hentDetalj(security.krevBruker(), avvikId);
        } catch (DomeneUnntak ex) {
            visFeil(ex.getMessage());
            dialog.close();
            return;
        }

        AvvikOversikt a = detalj.avvik();
        dialog.setHeaderTitle("Avvik #" + a.id() + " — " + a.tittel());

        HorizontalLayout badges = new HorizontalLayout();
        badges.setSpacing(true);
        if (a.komponentKode() != null) {
            Span kp = new Span(a.komponentKode() + " — " + a.komponentNavn());
            kp.getStyle()
                    .set("background", "#142B49")
                    .set("color", "#FFFFFF")
                    .set("padding", "0.2rem 0.65rem")
                    .set("border-radius", "999px")
                    .set("font-size", "0.8rem")
                    .set("font-weight", "700");
            badges.add(kp);
        }
        Span sevBadge = new Span(a.alvorlighetsgrad().etikettMedSymbol());
        sevBadge.setClassName(SecurityHelper.alvorlighetCssKlasse(a.alvorlighetsgrad()));
        Span statusBadge = new Span("Status: " + a.status().dbVerdi());
        statusBadge.setClassName("rt-badge rt-status-pill");
        Span omradeBadge = new Span(a.omradeNavn() + " • " + a.kategoriNavn());
        omradeBadge.setClassName("rt-badge rt-status-pill");
        badges.add(sevBadge, statusBadge, omradeBadge);

        Div faktaBoks = new Div();
        faktaBoks.addClassName("rt-info-banner");
        faktaBoks.setWidthFull();
        faktaBoks.add(
                new Div(new Span("Sted: " + a.sted() + " | Innmelder: " + a.innmelderNavn()
                        + " | Ansvarlig: " + (a.ansvarligNavn() == null ? "Ikke tildelt" : a.ansvarligNavn()))),
                new Div(new Span("Opprettet: " + SecurityHelper.formaterTid(a.opprettetTid())
                        + " | Sist oppdatert: " + SecurityHelper.formaterTid(a.oppdatertTid())
                        + (a.lukketTid() != null ? " | Lukket: " + SecurityHelper.formaterTid(a.lukketTid()) : "")))
        );

        rot.add(badges, faktaBoks);

        if (a.oppdragsbeskrivelse() != null && !a.oppdragsbeskrivelse().isBlank()) {
            Div oppdragsBoks = new Div();
            oppdragsBoks.setWidthFull();
            oppdragsBoks.getStyle()
                    .set("background", "#EDF5FF")
                    .set("border", "1px solid #B7D4F4")
                    .set("border-left", "4px solid #142B49")
                    .set("border-radius", "8px")
                    .set("padding", "0.75rem 0.9rem")
                    .set("color", "#142B49");
            Span label = new Span("Beskrevet utbedringsoppdrag: ");
            label.getStyle().set("font-weight", "700");
            oppdragsBoks.add(label, new Span(a.oppdragsbeskrivelse()));
            rot.add(oppdragsBoks);
        }

        Paragraph beskr = new Paragraph(a.beskrivelse());
        beskr.getStyle().set("margin", "0.25rem 0").set("white-space", "pre-wrap");
        rot.add(beskr);

        // Bilder og dokumenter (END-01)
        rot.add(lagVedleggSeksjon(dialog, rot, detalj));

        boolean kanPrioritere = security.harTilgang(Handling.ENDRE_PRIORITET_OG_TILDEL);
        boolean kanOppdatereStatus = security.harTilgang(Handling.OPPDATER_ARBEIDSSTATUS);
        boolean kanLukke = security.harTilgang(Handling.LUKK_AVVIK);
        boolean kanArkivere = security.harTilgang(Handling.ARKIVER_AVVIK);

        if ((kanPrioritere || kanOppdatereStatus || kanArkivere) && a.status() != AvvikStatus.LUKKET) {
            rot.add(lagOppdateringsSeksjon(dialog, rot, a, kanPrioritere, kanOppdatereStatus, kanLukke, kanArkivere));
        } else if (kanArkivere && a.status() == AvvikStatus.LUKKET) {
            Button arkiverBtn = new Button("Arkiver feilregistrering", e -> bekreftArkivering(dialog, a.id()));
            arkiverBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            rot.add(arkiverBtn);
        }

        rot.add(lagVurderingsSeksjon(dialog, rot, detalj));
        rot.add(lagHistorikkSeksjon(detalj.historikk()));
    }

    private Div lagVedleggSeksjon(Dialog dialog, VerticalLayout rot, AvvikDetalj detalj) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        H3 overskrift = new H3("Bilder og dokumenter (" + detalj.vedlegg().size() + ")");
        overskrift.getStyle().set("margin", "0 0 0.6rem 0").set("font-size", "1rem");
        kort.add(overskrift);

        if (detalj.vedlegg().isEmpty()) {
            Paragraph ingen = new Paragraph("Ingen bilder eller PDF-dokumenter knyttet til dette avviket ennå.");
            ingen.getStyle().set("color", "#465466").set("font-size", "0.9rem").set("margin", "0 0 0.5rem 0");
            kort.add(ingen);
        } else {
            FlexLayout gridVedlegg = new FlexLayout();
            gridVedlegg.setFlexWrap(FlexLayout.FlexWrap.WRAP);
            gridVedlegg.getStyle().set("gap", "0.75rem").set("margin-bottom", "0.75rem");

            for (VedleggInfo v : detalj.vedlegg()) {
                String url = "/api/avvik/" + detalj.avvik().id() + "/vedlegg/" + v.id();
                Anchor kortLenke = new Anchor(url, "");
                kortLenke.setTarget("_blank");
                kortLenke.getElement().setAttribute("rel", "noopener noreferrer");
                kortLenke.getStyle()
                        .set("display", "flex")
                        .set("flex-direction", "column")
                        .set("width", "175px")
                        .set("padding", "0.5rem")
                        .set("border", "1px solid #D5DCE4")
                        .set("border-radius", "8px")
                        .set("background", "#F8FAFC")
                        .set("text-decoration", "none")
                        .set("color", "#142B49");

                if (v.erBilde()) {
                    Image img = new Image(url, v.filnavn());
                    img.getStyle()
                            .set("width", "100%")
                            .set("height", "90px")
                            .set("object-fit", "cover")
                            .set("border-radius", "6px")
                            .set("border", "1px solid #D5DCE4");
                    kortLenke.add(img);
                } else {
                    Div docBox = new Div(new Span("PDF-dokument"));
                    docBox.getStyle()
                            .set("height", "90px")
                            .set("border-radius", "6px")
                            .set("background", "#142B49")
                            .set("color", "#FFFFFF")
                            .set("display", "flex")
                            .set("align-items", "center")
                            .set("justify-content", "center")
                            .set("font-weight", "700")
                            .set("font-size", "0.9rem");
                    kortLenke.add(docBox);
                }

                Span navn = new Span(v.filnavn());
                navn.getStyle()
                        .set("font-size", "0.82rem")
                        .set("font-weight", "600")
                        .set("margin-top", "0.35rem")
                        .set("word-break", "break-word");
                Span meta = new Span(formaterBytes(v.storrelseBytes()) + " · " + v.opplastetAvNavn());
                meta.getStyle().set("font-size", "0.75rem").set("color", "#465466");
                kortLenke.add(navn, meta);
                gridVedlegg.add(kortLenke);
            }
            kort.add(gridVedlegg);
        }

        if (security.harTilgang(Handling.LAST_OPP_VEDLEGG)) {
            BrukerInfo aktor = security.krevBruker();
            long avvikId = detalj.avvik().id();
            AtomicReference<String> sisteFeil = new AtomicReference<>();

            Upload upload = new Upload(UploadHandler.inMemory((metadata, bytes) -> {
                try {
                    service.lastOppVedlegg(aktor, avvikId, metadata.fileName(), metadata.contentType(), bytes);
                    sisteFeil.set(null);
                } catch (DomeneUnntak ex) {
                    sisteFeil.set(ex.getMessage());
                }
            }));
            upload.setAcceptedMimeTypes("image/jpeg", "image/png", "image/webp", "application/pdf");
            upload.setAcceptedFileExtensions(".jpg", ".jpeg", ".png", ".webp", ".pdf");
            upload.setMaxFileSize(AvvikService.MAKS_VEDLEGG_BYTES);
            upload.setMaxFiles(1);
            upload.setUploadButton(new Button("Last opp bilde eller PDF (maks 5 MB)"));
            upload.setDropLabel(new Span("Slipp JPG, PNG, WebP eller PDF her"));
            upload.addFileRejectedListener(ev -> visFeil("Fil avvist: " + ev.getErrorMessage()));
            upload.addAllFinishedListener(ev -> {
                String feil = sisteFeil.getAndSet(null);
                if (feil != null) {
                    visFeil(feil);
                } else {
                    oppdaterListe();
                    byggDetaljInnhold(dialog, rot, avvikId);
                    visSuksess("Vedlegg ble lastet opp.");
                }
            });
            kort.add(upload);
        }

        return kort;
    }

    private Div lagOppdateringsSeksjon(
            Dialog dialog,
            VerticalLayout rot,
            AvvikOversikt a,
            boolean kanPrioritere,
            boolean kanOppdatereStatus,
            boolean kanLukke,
            boolean kanArkivere) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        H3 overskrift = new H3("Oppfølging, oppdragsbeskrivelse og statusendring");
        overskrift.getStyle().set("margin", "0 0 0.6rem 0").set("font-size", "1rem");

        ComboBox<AvvikStatus> statusValg = new ComboBox<>("Neste lovlige status");
        List<AvvikStatus> lovlige = new ArrayList<>();
        Set<AvvikStatus> neste = a.status().lovligeNeste();
        for (AvvikStatus s : AvvikStatus.values()) {
            if (neste.contains(s) && (s != AvvikStatus.LUKKET || kanLukke)) {
                lovlige.add(s);
            }
        }
        statusValg.setItems(lovlige);
        statusValg.setItemLabelGenerator(AvvikStatus::dbVerdi);
        statusValg.setPlaceholder("Behold: " + a.status().dbVerdi());
        statusValg.setClearButtonVisible(true);
        statusValg.setVisible(kanOppdatereStatus && !lovlige.isEmpty());

        ComboBox<Alvorlighetsgrad> alvorValg = new ComboBox<>("Alvorlighetsgrad");
        alvorValg.setItems(Alvorlighetsgrad.values());
        alvorValg.setItemLabelGenerator(Alvorlighetsgrad::etikettMedSymbol);
        alvorValg.setValue(a.alvorlighetsgrad());
        alvorValg.setVisible(kanPrioritere);

        ComboBox<BrukerInfo> ansvarligValg = new ComboBox<>("Tildel oppdrag til ansvarlig");
        ansvarligValg.setItems(brukere);
        ansvarligValg.setItemLabelGenerator(b -> b.navn() + " (" + b.rolle().visningsnavn() + ")");
        ansvarligValg.setClearButtonVisible(true);
        if (a.ansvarligId() != null) {
            brukere.stream().filter(b -> b.id() == a.ansvarligId()).findFirst().ifPresent(ansvarligValg::setValue);
        }
        ansvarligValg.setVisible(kanPrioritere);

        TextArea oppdragsbeskrivelseFelt = new TextArea("Oppdragsbeskrivelse (påkrevd ved tildeling til Felttekniker)");
        oppdragsbeskrivelseFelt.setWidthFull();
        oppdragsbeskrivelseFelt.setPlaceholder("Beskriv tydelig hva felttekniker skal utføre, måle og dokumentere på komponenten...");
        if (a.oppdragsbeskrivelse() != null) {
            oppdragsbeskrivelseFelt.setValue(a.oppdragsbeskrivelse());
        }
        oppdragsbeskrivelseFelt.setVisible(kanPrioritere);

        TextField kommentarFelt = new TextField("Kommentar til endringslogg (valgfritt)");
        kommentarFelt.setWidthFull();
        kommentarFelt.setPlaceholder("F.eks. Tildelt etter befaring eller verifisert i felt");

        Button lagreEndring = new Button("Lagre endring", e -> {
            try {
                String nyStatus = statusValg.getValue() == null ? null : statusValg.getValue().dbVerdi();
                String nyAlvor = (kanPrioritere && alvorValg.getValue() != null
                        && alvorValg.getValue() != a.alvorlighetsgrad())
                        ? alvorValg.getValue().dbVerdi() : null;
                Long nyAnsvId = null;
                Boolean fjernAnsv = null;
                if (kanPrioritere) {
                    Long valgtId = ansvarligValg.getValue() == null ? null : ansvarligValg.getValue().id();
                    if (valgtId != null && !valgtId.equals(a.ansvarligId())) {
                        nyAnsvId = valgtId;
                    } else if (valgtId == null && a.ansvarligId() != null) {
                        fjernAnsv = Boolean.TRUE;
                    }
                }
                String nyOppdrag = null;
                if (kanPrioritere) {
                    String gammel = a.oppdragsbeskrivelse() == null ? "" : a.oppdragsbeskrivelse().trim();
                    String inn = oppdragsbeskrivelseFelt.getValue() == null ? "" : oppdragsbeskrivelseFelt.getValue().trim();
                    if (!gammel.equals(inn)) {
                        nyOppdrag = inn;
                    }
                }
                service.oppdaterAvvik(security.krevBruker(), a.id(),
                        new OppdaterAvvikKommando(nyStatus, nyAlvor, nyAnsvId, fjernAnsv, nyOppdrag, kommentarFelt.getValue()));
                oppdaterListe();
                if (security.krevBruker().rolle() == Rolle.DRIFTSKOORDINATOR) {
                    oppdaterKoordinatorStripe();
                }
                byggDetaljInnhold(dialog, rot, a.id());
                visSuksess("Avvik #" + a.id() + " ble oppdatert.");
            } catch (DomeneUnntak ex) {
                visFeil(ex.getMessage());
            }
        });
        lagreEndring.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout feltRad = new HorizontalLayout(statusValg, alvorValg, ansvarligValg);
        feltRad.setWidthFull();

        HorizontalLayout knapper = new HorizontalLayout(lagreEndring);
        if (kanArkivere) {
            Button arkiverBtn = new Button("Arkiver avvik", e -> bekreftArkivering(dialog, a.id()));
            arkiverBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            knapper.add(arkiverBtn);
        }

        kort.add(overskrift, feltRad, oppdragsbeskrivelseFelt, kommentarFelt, knapper);
        return kort;
    }

    private void bekreftArkivering(Dialog forelder, long avvikId) {
        Dialog bekreft = new Dialog();
        bekreft.setHeaderTitle("Arkiver avvik #" + avvikId + "?");
        Paragraph p = new Paragraph("Avviket skjules fra aktiv liste, men all historikk bevares i databasen (myk arkivering).");
        TextField grunn = new TextField("Begrunnelse");
        grunn.setWidthFull();
        grunn.setValue("Arkivert som feilregistrering");
        bekreft.add(p, grunn);

        Button avbryt = new Button("Avbryt", e -> bekreft.close());
        Button bekreftBtn = new Button("Arkiver", e -> {
            try {
                service.arkiverAvvik(security.krevBruker(), avvikId, grunn.getValue());
                bekreft.close();
                forelder.close();
                oppdaterListe();
                if (security.krevBruker().rolle() == Rolle.DRIFTSKOORDINATOR) {
                    oppdaterKoordinatorStripe();
                }
                visSuksess("Avvik #" + avvikId + " ble arkivert.");
            } catch (DomeneUnntak ex) {
                visFeil(ex.getMessage());
            }
        });
        bekreftBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        bekreft.getFooter().add(avbryt, bekreftBtn);
        bekreft.open();
    }

    private Div lagVurderingsSeksjon(Dialog dialog, VerticalLayout rot, AvvikDetalj detalj) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        H3 overskrift = new H3("Tverrfaglige vurderinger og utførte tiltak (" + detalj.vurderinger().size() + ")");
        overskrift.getStyle().set("margin", "0 0 0.6rem 0").set("font-size", "1rem");
        kort.add(overskrift);

        if (detalj.vurderinger().isEmpty()) {
            Paragraph ingen = new Paragraph("Ingen faglige vurderinger lagt inn ennå.");
            ingen.getStyle().set("color", "#465466").set("font-size", "0.9rem");
            kort.add(ingen);
        } else {
            for (FagligVurdering v : detalj.vurderinger()) {
                Div item = new Div();
                item.getStyle()
                        .set("border-left", "3px solid #005EB8")
                        .set("padding", "0.5rem 0.75rem")
                        .set("margin-bottom", "0.5rem")
                        .set("background", "#F8FAFC")
                        .set("border-radius", "4px");

                Span meta = new Span(v.vurderingstype().dbVerdi() + " — " + v.forfatterNavn()
                        + " (" + v.forfatterRolle().visningsnavn() + ") • " + SecurityHelper.formaterTid(v.opprettetTid()));
                meta.getStyle().set("font-size", "0.82rem").set("font-weight", "600").set("color", "#142B49");

                Paragraph tekst = new Paragraph(v.innhold());
                tekst.getStyle().set("margin", "0.25rem 0 0 0").set("font-size", "0.92rem");

                item.add(meta, tekst);
                kort.add(item);
            }
        }

        if (security.harTilgang(Handling.LEGG_TIL_VURDERING)) {
            ComboBox<Vurderingstype> typeFelt = new ComboBox<>("Vurderingstype");
            typeFelt.setItems(Vurderingstype.values());
            typeFelt.setItemLabelGenerator(Vurderingstype::dbVerdi);
            typeFelt.setValue(standardVurderingForRolle(security.krevBruker().rolle()));

            TextArea innholdFelt = new TextArea("Ny faglig vurdering / dokumentasjon");
            innholdFelt.setWidthFull();
            innholdFelt.setPlaceholder("Dokumenter vurdering, risikobilde, utført arbeid eller kvalitetskontroll...");

            Button leggTil = new Button("Legg til vurdering", e -> {
                try {
                    service.leggTilVurdering(security.krevBruker(), detalj.avvik().id(),
                            new OpprettVurderingKommando(
                                    typeFelt.getValue() == null ? null : typeFelt.getValue().dbVerdi(),
                                    innholdFelt.getValue()));
                    byggDetaljInnhold(dialog, rot, detalj.avvik().id());
                    visSuksess("Faglig vurdering ble lagret.");
                } catch (DomeneUnntak ex) {
                    visFeil(ex.getMessage());
                }
            });
            leggTil.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

            kort.add(typeFelt, innholdFelt, leggTil);
        }

        return kort;
    }

    private Div lagHistorikkSeksjon(List<HistorikkInnslag> historikk) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();

        Div innhold = new Div();
        for (HistorikkInnslag h : historikk) {
            Div rad = new Div();
            rad.getStyle()
                    .set("padding", "0.35rem 0")
                    .set("border-bottom", "1px solid #E6EBF1")
                    .set("font-size", "0.85rem");

            String endring = h.gammelVerdi() == null
                    ? h.felt() + ": " + h.nyVerdi()
                    : h.felt() + ": " + h.gammelVerdi() + " → " + h.nyVerdi();
            String komm = (h.kommentar() == null || h.kommentar().isBlank()) ? "" : " — «" + h.kommentar() + "»";

            rad.setText(SecurityHelper.formaterTid(h.endretTid()) + " · " + h.endretAvNavn() + " · " + endring + komm);
            innhold.add(rad);
        }

        Details detaljer = new Details("Sporbar endringshistorikk (" + historikk.size() + " innslag)", innhold);
        detaljer.setOpened(false);
        detaljer.setWidthFull();
        kort.add(detaljer);
        return kort;
    }

    private static String formaterBytes(int bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return String.format(java.util.Locale.forLanguageTag("nb-NO"), "%.1f KB", bytes / 1024.0);
        }
        return String.format(java.util.Locale.forLanguageTag("nb-NO"), "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static Vurderingstype standardVurderingForRolle(Rolle rolle) {
        return switch (rolle) {
            case GEOLOG -> Vurderingstype.GEOLOGISK_RISIKO;
            case KVALITETSINGENIOR -> Vurderingstype.KVALITETSKONTROLL;
            case FELTTEKNIKER -> Vurderingstype.UTFORT_ARBEID;
            case DRIFTSKOORDINATOR -> Vurderingstype.KOORDINERING;
            default -> Vurderingstype.TEKNISK_TILTAK;
        };
    }

    private static void visSuksess(String melding) {
        Notification n = Notification.show(melding, 3500, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private static void visFeil(String melding) {
        Notification n = Notification.show(melding, 4500, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
