package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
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
import no.nordicbit.railtrack.komponent.Kategori;
import no.nordicbit.railtrack.komponent.Komponent;
import no.nordicbit.railtrack.komponent.KomponentRepository;
import no.nordicbit.railtrack.komponent.Omrade;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.StatistikkOversikt;
import no.nordicbit.railtrack.statistikk.StatistikkTjeneste;
import no.nordicbit.railtrack.vedlegg.VedleggTjeneste;
import no.nordicbit.railtrack.web.komponenter.AvvikDetaljPanel;
import no.nordicbit.railtrack.web.komponenter.AvvikTabellKomponent;
import no.nordicbit.railtrack.web.komponenter.FlyttavleKomponent;
import no.nordicbit.railtrack.web.komponenter.OpprettAvvikDialog;

import java.util.List;

/**
 * Slank orkestrator for hovedarbeidsflaten (/web/ — ADR-008):
 * Sammensatt av FlyttavleKomponent, AvvikTabellKomponent, AvvikDetaljPanel og OpprettAvvikDialog.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Arbeidsflate | RailTrack")
@PermitAll
public class AvvikOversiktView extends VerticalLayout implements BeforeEnterObserver {

    private final AvvikTjeneste avvikTjeneste;
    private final StatistikkTjeneste statistikkTjeneste;
    private final SecurityHelper security;

    private final List<Omrade> omrader;
    private final List<Kategori> kategorier;
    private final List<Komponent> komponenter;

    private final TextField sokFelt = new TextField();
    private final ComboBox<Omrade> omradeFilter = new ComboBox<>("Område");
    private final ComboBox<Kategori> kategoriFilter = new ComboBox<>("Kategori");
    private final ComboBox<AvvikStatus> statusFilter = new ComboBox<>("Status");
    private final ComboBox<Alvorlighetsgrad> alvorFilter = new ComboBox<>("Alvorlighetsgrad");
    private final ComboBox<String> sorteringFilter = new ComboBox<>("Sortering");

    private final Div koordinatorStripe = new Div();
    private final Span antallLabel = new Span();
    private final FlyttavleKomponent flyttavle;
    private final AvvikTabellKomponent tabell;
    private final AvvikDetaljPanel detaljPanel;

    private boolean flyttavleModus;
    private boolean kunAapne;
    private boolean kunUtildelte;
    private boolean fokusModus = true;
    private Button modusKnapp;
    private Button fokusKnapp;

    public AvvikOversiktView(
            AvvikTjeneste avvikTjeneste,
            VedleggTjeneste vedleggTjeneste,
            StatistikkTjeneste statistikkTjeneste,
            KomponentRepository komponentRepository,
            BrukerRepository brukerRepository,
            SecurityHelper security) {
        this.avvikTjeneste = avvikTjeneste;
        this.statistikkTjeneste = statistikkTjeneste;
        this.security = security;
        this.omrader = komponentRepository.hentOmrader();
        this.kategorier = komponentRepository.hentKategorier();
        this.komponenter = komponentRepository.hentKomponenter();

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        BrukerInfo bruker = security.krevBruker();
        initRolleStandard(bruker.rolle());

        this.detaljPanel = new AvvikDetaljPanel(
                avvikTjeneste, vedleggTjeneste, security, brukerRepository.hentAlleAktive(), this::oppdaterAlt);
        this.flyttavle = new FlyttavleKomponent(this::velgAvvik);
        this.tabell = new AvvikTabellKomponent(this::velgAvvik);

        add(lagTopp(bruker));
        if (bruker.rolle() == Rolle.DRIFTSKOORDINATOR) {
            add(koordinatorStripe);
        } else if (bruker.rolle() == Rolle.FELTTEKNIKER) {
            add(lagFeltBanner());
        }
        add(lagFilterKort(bruker));

        Div masterPane = new Div();
        masterPane.addClassName("rt-card");
        masterPane.addClassName("rt-master-pane");
        antallLabel.getStyle().set("font-weight", "600").set("color", "#142B49").set("display", "block").set("margin-bottom", "0.6rem");
        masterPane.add(antallLabel, flyttavle, tabell);

        Div masterDetail = new Div(masterPane, detaljPanel);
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
                flyttavleModus = true;
                kunAapne = true;
            }
            case GEOLOG -> {
                flyttavleModus = false;
                kunAapne = true;
                kategorier.stream().filter(k -> k.navn().toLowerCase().contains("grunnforhold"))
                        .findFirst().ifPresent(kategoriFilter::setValue);
            }
            case KVALITETSINGENIOR -> {
                flyttavleModus = false;
                statusFilter.setValue(AvvikStatus.TIL_KONTROLL);
            }
            case FELTINGENIOR -> {
                flyttavleModus = false;
                kunAapne = true;
            }
            case FELTTEKNIKER, LEDELSE -> {
                flyttavleModus = false;
                kunAapne = false;
            }
        }
    }

    private HorizontalLayout lagTopp(BrukerInfo bruker) {
        String overskrift = switch (bruker.rolle()) {
            case DRIFTSKOORDINATOR -> "Driftskoordinering — Flyttavle og full oversikt";
            case FELTINGENIOR -> "Teknisk fagkø — Feltingeniør";
            case GEOLOG -> "Geologisk fagkø — Grunnforhold og ras";
            case KVALITETSINGENIOR -> "Kontrollkø — Kvalitetsingeniør";
            case FELTTEKNIKER -> "Mine oppdrag — Felttekniker";
            case LEDELSE -> "Enkeltavvik (skrivebeskyttet nedboring)";
        };
        H2 h = new H2(overskrift);
        h.getStyle().set("margin", "0").set("color", "#142B49");

        Paragraph sub = new Paragraph(bruker.rolle() == Rolle.DRIFTSKOORDINATOR
                ? "Visuell flyt på tvers av Område 1–3. Klikk et kort for å prioritere, beskrive oppdrag eller lukke i sidepanelet."
                : "Klikk på et avvik for å åpne komplett komponentdata, bilder/PDF, vurderinger og historikk i sidepanelet.");
        sub.getStyle().set("margin", "0.2rem 0 0 0").set("color", "#465466").set("font-size", "0.9rem");

        VerticalLayout venstre = new VerticalLayout(h, sub);
        venstre.setPadding(false);
        venstre.setSpacing(false);

        HorizontalLayout knapper = new HorizontalLayout();
        knapper.setAlignItems(Alignment.CENTER);

        if (bruker.rolle() == Rolle.LEDELSE) {
            Button tilbake = new Button("← Tilbake til styringsoversikt",
                    e -> getUI().ifPresent(ui -> ui.navigate(LedelseDashboardView.class)));
            tilbake.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            knapper.add(tilbake);
        } else {
            modusKnapp = new Button("", e -> {
                flyttavleModus = !flyttavleModus;
                if (flyttavleModus) {
                    kunAapne = true;
                    statusFilter.clear();
                }
                oppdaterVisningsModus();
                oppdaterAlt();
            });
            modusKnapp.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
            knapper.add(modusKnapp);
        }

        if (bruker.rolle() == Rolle.GEOLOG || bruker.rolle() == Rolle.KVALITETSINGENIOR || bruker.rolle() == Rolle.FELTINGENIOR) {
            fokusKnapp = new Button("Vis alle aktive", e -> veksleFokus(bruker.rolle()));
            knapper.add(fokusKnapp);
        }

        if (security.harTilgang(Handling.REGISTRER_AVVIK)) {
            Button nytt = new Button("+ Meld avvik på komponent", e ->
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

    private Div lagFilterKort(BrukerInfo bruker) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();
        kort.getStyle().set("padding", "0.85rem 1.1rem");

        sokFelt.setWidth("min(420px, 100%)");
        sokFelt.setPlaceholder("Søk på komponentkode (SPV-104), tittel eller sted...");
        sokFelt.setClearButtonVisible(true);
        sokFelt.setValueChangeMode(ValueChangeMode.LAZY);
        sokFelt.addValueChangeListener(e -> oppdaterAlt());

        omradeFilter.setItems(omrader);
        omradeFilter.setItemLabelGenerator(Omrade::navn);
        omradeFilter.setClearButtonVisible(true);
        omradeFilter.addValueChangeListener(e -> oppdaterAlt());

        kategoriFilter.setItems(kategorier);
        kategoriFilter.setItemLabelGenerator(Kategori::navn);
        kategoriFilter.setClearButtonVisible(true);
        kategoriFilter.addValueChangeListener(e -> oppdaterAlt());

        statusFilter.setItems(AvvikStatus.values());
        statusFilter.setItemLabelGenerator(AvvikStatus::dbVerdi);
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> oppdaterAlt());

        alvorFilter.setItems(Alvorlighetsgrad.values());
        alvorFilter.setItemLabelGenerator(Alvorlighetsgrad::etikettMedSymbol);
        alvorFilter.setClearButtonVisible(true);
        alvorFilter.addValueChangeListener(e -> oppdaterAlt());

        sorteringFilter.setItems("alvorlighet", "nyeste", "eldste");
        sorteringFilter.setItemLabelGenerator(s -> switch (s) {
            case "nyeste" -> "Nyeste først";
            case "eldste" -> "Eldste først";
            default -> "Alvorlighetsgrad";
        });
        sorteringFilter.setValue("alvorlighet");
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
        bar.getStyle().set("gap", "0.5rem");

        bar.add(
                triageKnapp("Flyttavle — alle åpne (" + stats.totaltAapne() + ")",
                        flyttavleModus && !kunUtildelte && alvorFilter.isEmpty(), () -> {
                    nullstillFiltre();
                    flyttavleModus = true;
                    kunAapne = true;
                    oppdaterVisningsModus();
                    oppdaterAlt();
                }),
                triageKnapp("Ikke tildelt (" + stats.ikkeTildelteAapne() + ")", kunUtildelte, () -> {
                    nullstillFiltre();
                    flyttavleModus = false;
                    kunUtildelte = true;
                    kunAapne = true;
                    oppdaterVisningsModus();
                    oppdaterAlt();
                }),
                triageKnapp("Kritiske åpne (" + stats.totaltKritiskeAapne() + ")",
                        alvorFilter.getValue() == Alvorlighetsgrad.KRITISK && kunAapne, () -> {
                    nullstillFiltre();
                    alvorFilter.setValue(Alvorlighetsgrad.KRITISK);
                    kunAapne = true;
                    oppdaterAlt();
                }),
                triageKnapp("Til kontroll (" + stats.tilKontroll() + ")",
                        statusFilter.getValue() == AvvikStatus.TIL_KONTROLL, () -> {
                    nullstillFiltre();
                    flyttavleModus = false;
                    statusFilter.setValue(AvvikStatus.TIL_KONTROLL);
                    oppdaterVisningsModus();
                    oppdaterAlt();
                }),
                triageKnapp("Alle inkl. lukkede (" + (stats.totaltAapne() + stats.totaltLukkede()) + ")",
                        !flyttavleModus && !kunAapne && !kunUtildelte && statusFilter.isEmpty() && alvorFilter.isEmpty(), () -> {
                    nullstillFiltre();
                    flyttavleModus = false;
                    oppdaterVisningsModus();
                    oppdaterAlt();
                })
        );
        koordinatorStripe.add(bar);
    }

    private static Button triageKnapp(String tekst, boolean aktiv, Runnable r) {
        Button b = new Button(tekst, e -> r.run());
        b.addThemeVariants(aktiv ? ButtonVariant.LUMO_PRIMARY : ButtonVariant.LUMO_CONTRAST);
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
        flyttavle.setVisible(flyttavleModus);
        tabell.setVisible(!flyttavleModus);
        if (modusKnapp != null) {
            modusKnapp.setText(flyttavleModus ? "Bytt til Tabellvisning" : "Bytt til Flyttavle");
        }
    }

    private void velgAvvik(long id) {
        detaljPanel.visAvvik(id);
        if (flyttavleModus) {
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
        List<AvvikOversikt> treff = avvikTjeneste.sokAvvik(security.krevBruker(), new AvvikFilter(
                omradeFilter.getValue() == null ? null : omradeFilter.getValue().id(),
                kategoriFilter.getValue() == null ? null : kategoriFilter.getValue().id(),
                statusFilter.getValue(),
                alvorFilter.getValue(),
                sokFelt.getValue(),
                sorteringFilter.getValue(),
                null,
                (flyttavleModus || kunAapne) ? Boolean.TRUE : null,
                kunUtildelte ? Boolean.TRUE : null
        ));
        antallLabel.setText((flyttavleModus ? "Flyttavle — " : "Tabell — ")
                + treff.size() + (flyttavleModus || kunAapne ? " åpne avvik" : " aktive avvik"));
        if (flyttavleModus) {
            flyttavle.oppdater(treff, detaljPanel.valgtId());
        } else {
            tabell.oppdater(treff);
        }
    }
}
