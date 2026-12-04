package no.nordicbit.railtrack.web.komponenter;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import no.nordicbit.railtrack.avvik.Alvorlighetsgrad;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikDetalj;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikOversikt;
import no.nordicbit.railtrack.avvik.AvvikModeller.FagligVurdering;
import no.nordicbit.railtrack.avvik.AvvikModeller.HistorikkInnslag;
import no.nordicbit.railtrack.avvik.AvvikModeller.OppdaterAvvikKommando;
import no.nordicbit.railtrack.avvik.AvvikModeller.OpprettVurderingKommando;
import no.nordicbit.railtrack.avvik.AvvikStatus;
import no.nordicbit.railtrack.avvik.AvvikTjeneste;
import no.nordicbit.railtrack.avvik.Statusovergang;
import no.nordicbit.railtrack.avvik.Vurderingstype;
import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.Handling;
import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.felles.DomeneUnntak;
import no.nordicbit.railtrack.vedlegg.VedleggTjeneste;
import no.nordicbit.railtrack.web.SecurityHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Sidestilt detaljpanel (Master-Detail — ADR-008) slik at koordinator og fagpersoner
 * beholder full oversikt over Flyttavla/køen mens de behandler et avvik.
 */
public class AvvikDetaljPanel extends Div {

    private final AvvikTjeneste avvikTjeneste;
    private final VedleggTjeneste vedleggTjeneste;
    private final SecurityHelper security;
    private final List<BrukerInfo> brukere;
    private final Runnable vedEndring;
    private Long valgtId;

    public AvvikDetaljPanel(
            AvvikTjeneste avvikTjeneste,
            VedleggTjeneste vedleggTjeneste,
            SecurityHelper security,
            List<BrukerInfo> brukere,
            Runnable vedEndring) {
        this.avvikTjeneste = avvikTjeneste;
        this.vedleggTjeneste = vedleggTjeneste;
        this.security = security;
        this.brukere = brukere;
        this.vedEndring = vedEndring;

        addClassName("rt-card");
        addClassName("rt-detail-pane");
        visTomTilstand();
    }

    public Long valgtId() {
        return valgtId;
    }

    public void visTomTilstand() {
        valgtId = null;
        removeAll();
        H3 h = new H3("Velg et avvik");
        h.getStyle().set("margin", "0 0 0.4rem 0").set("color", "#142B49");
        Paragraph p = new Paragraph("Klikk på et kort i Flyttavla eller en rad i tabellen for å se komponentdata, bilder/PDF, oppdragsbeskrivelse, vurderinger og historikk her — uten å miste oversikten.");
        p.getStyle().set("color", "#465466").set("font-size", "0.88rem").set("margin", "0");
        add(h, p);
    }

    public void visAvvik(long avvikId) {
        this.valgtId = avvikId;
        removeAll();

        BrukerInfo aktor = security.krevBruker();
        AvvikDetalj detalj;
        try {
            detalj = avvikTjeneste.hentDetalj(aktor, avvikId);
        } catch (DomeneUnntak ex) {
            visTomTilstand();
            return;
        }

        AvvikOversikt a = detalj.avvik();
        VerticalLayout innhold = new VerticalLayout();
        innhold.setPadding(false);
        innhold.setSpacing(true);

        HorizontalLayout toppRad = new HorizontalLayout();
        toppRad.setWidthFull();
        toppRad.setJustifyContentMode(HorizontalLayout.JustifyContentMode.BETWEEN);
        H3 tittel = new H3("#" + a.id() + " " + a.tittel());
        tittel.getStyle().set("margin", "0").set("color", "#142B49").set("font-size", "1.05rem");
        Button lukkPanel = new Button("✕", e -> visTomTilstand());
        lukkPanel.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
        lukkPanel.setAriaLabel("Lukk detaljpanel");
        toppRad.add(tittel, lukkPanel);

        FlexLayout badges = new FlexLayout();
        badges.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        badges.getStyle().set("gap", "0.35rem");
        if (a.komponentKode() != null) {
            Span kp = new Span(a.komponentKode() + " — " + a.komponentNavn());
            kp.addClassName("rt-komp-pill");
            badges.add(kp);
        }
        Span sev = new Span(a.alvorlighetsgrad().etikettMedSymbol());
        sev.setClassName(SecurityHelper.alvorlighetCssKlasse(a.alvorlighetsgrad()));
        Span st = new Span(a.status().dbVerdi());
        st.setClassName("rt-badge rt-status-pill");
        badges.add(sev, st);
        if (a.status() == AvvikStatus.TIL_KONTROLL && a.godkjentAvKvalitet()) {
            Span ok = new Span("✓ Godkjent av kvalitet");
            ok.addClassName("rt-godkjent-badge");
            badges.add(ok);
        }

        boolean erUtildeltTildelingsModus = a.status() != AvvikStatus.LUKKET
                && a.ansvarligId() == null
                && security.harTilgang(Handling.TILDEL_OG_PRIORITER);

        Div fakta = new Div();
        fakta.addClassName("rt-info-banner");
        fakta.setWidthFull();
        fakta.getStyle().set("font-size", "0.84rem");
        fakta.add(
                new Div(new Span(a.omradeNavn() + " · " + a.kategoriNavn() + " · " + a.sted())),
                new Div(new Span("Innmelder: " + a.innmelderNavn() + " · Ansvarlig: "
                        + (a.ansvarligNavn() == null ? "Ikke tildelt" : a.ansvarligNavn()))),
                lagInvolverteFagRad(detalj),
                new Div(new Span("Opprettet: " + SecurityHelper.formaterTid(a.opprettetTid())))
        );

        Paragraph beskr = new Paragraph(a.beskrivelse());
        beskr.getStyle().set("margin", "0").set("font-size", "0.9rem").set("white-space", "pre-wrap");

        if (erUtildeltTildelingsModus) {
            // Fokusert tildelingsvisning: vis kun hva som er meldt + tildelingsguide; skjul sekundær støy bak Details
            Span kortKontekst = new Span(a.omradeNavn() + " · " + a.kategoriNavn() + " · " + a.sted()
                    + " · Meldt av " + a.innmelderNavn());
            kortKontekst.getStyle().set("font-size", "0.82rem").set("color", "#465466");

            innhold.add(toppRad, badges, kortKontekst, beskr, lagHurtigTildelKort(a, aktor));

            VerticalLayout ekstra = new VerticalLayout();
            ekstra.setPadding(false);
            ekstra.setSpacing(true);
            ekstra.add(
                    fakta,
                    new VedleggPanel(
                            a.id(), detalj.vedlegg(),
                            security.harTilgang(Handling.LAST_OPP_VEDLEGG),
                            aktor, vedleggTjeneste,
                            () -> {
                                visAvvik(a.id());
                                vedEndring.run();
                            }),
                    lagVurderinger(detalj, aktor),
                    lagHistorikk(detalj.historikk())
            );
            Div oppd = lagOppdateringsSeksjon(a, aktor);
            if (oppd != null) {
                ekstra.add(oppd);
            }
            Details merInfo = new Details("Vis vedlegg (" + detalj.vedlegg().size()
                    + "), historikk (" + detalj.historikk().size() + ") og avanserte felter", ekstra);
            merInfo.setOpened(false);
            merInfo.setWidthFull();
            innhold.add(merInfo);
            add(innhold);
            return;
        }

        innhold.add(toppRad, badges, fakta);

        if (a.status() == AvvikStatus.TIL_KONTROLL && a.godkjentAvKvalitet() && security.harTilgang(Handling.LUKK_AVVIK)) {
            innhold.add(lagHurtigLukkKort(a, aktor));
        } else if (aktor.rolle() == Rolle.KVALITETSINGENIOR
                && a.status() == AvvikStatus.TIL_KONTROLL
                && !a.godkjentAvKvalitet()) {
            innhold.add(lagHurtigKvalitetsKort(a, aktor));
        }

        if (a.oppdragsbeskrivelse() != null && !a.oppdragsbeskrivelse().isBlank()) {
            Div ob = new Div();
            ob.setWidthFull();
            ob.getStyle()
                    .set("background", "#EDF5FF").set("border", "1px solid #B7D4F4")
                    .set("border-left", "4px solid #142B49").set("border-radius", "8px")
                    .set("padding", "0.65rem 0.8rem").set("font-size", "0.86rem").set("color", "#142B49");
            Span lab = new Span("Oppdragsbeskrivelse: ");
            lab.getStyle().set("font-weight", "700");
            ob.add(lab, new Span(a.oppdragsbeskrivelse()));
            innhold.add(ob);
        }

        innhold.add(beskr);

        innhold.add(new VedleggPanel(
                a.id(), detalj.vedlegg(),
                security.harTilgang(Handling.LAST_OPP_VEDLEGG),
                aktor, vedleggTjeneste,
                () -> {
                    visAvvik(a.id());
                    vedEndring.run();
                }));

        if (a.status() != AvvikStatus.LUKKET) {
            Div oppd = lagOppdateringsSeksjon(a, aktor);
            if (oppd != null) {
                innhold.add(oppd);
            }
        } else if (security.harTilgang(Handling.ARKIVER_AVVIK)) {
            Button ark = new Button("Arkiver feilregistrering", e -> bekreftArkivering(a.id()));
            ark.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            innhold.add(ark);
        }

        innhold.add(lagVurderinger(detalj, aktor));
        innhold.add(lagHistorikk(detalj.historikk()));
        add(innhold);
    }

    private static Div lagInvolverteFagRad(AvvikDetalj detalj) {
        java.util.Set<String> stillinger = new java.util.LinkedHashSet<>();
        hentStillingFraNavn(detalj.avvik().innmelderNavn(), stillinger);
        hentStillingFraNavn(detalj.avvik().ansvarligNavn(), stillinger);
        for (FagligVurdering v : detalj.vurderinger()) {
            if (v.forfatterRolle() != null) {
                stillinger.add(v.forfatterRolle().visningsnavn());
            }
        }
        for (HistorikkInnslag h : detalj.historikk()) {
            hentStillingFraNavn(h.endretAvNavn(), stillinger);
        }

        Div rad = new Div();
        rad.getStyle()
                .set("display", "flex")
                .set("flex-wrap", "wrap")
                .set("align-items", "center")
                .set("gap", "0.3rem")
                .set("margin", "0.25rem 0");

        Span lbl = new Span("Jobbet på avviket:");
        lbl.getStyle().set("font-weight", "700").set("color", "#142B49").set("font-size", "0.78rem");
        rad.add(lbl);

        for (String st : stillinger) {
            Span chip = new Span(st);
            chip.getStyle()
                    .set("background", "#FFFFFF")
                    .set("color", "#005EB8")
                    .set("border", "1px solid #B7D4F4")
                    .set("border-radius", "999px")
                    .set("padding", "0.08rem 0.5rem")
                    .set("font-size", "0.74rem")
                    .set("font-weight", "700");
            rad.add(chip);
        }
        return rad;
    }

    private static void hentStillingFraNavn(String navnMedStilling, java.util.Set<String> maal) {
        if (navnMedStilling == null) return;
        int start = navnMedStilling.lastIndexOf('(');
        int slutt = navnMedStilling.lastIndexOf(')');
        if (start >= 0 && slutt > start + 1) {
            maal.add(navnMedStilling.substring(start + 1, slutt).trim());
        }
    }

    private Div lagHurtigTildelKort(AvvikOversikt a, BrukerInfo aktor) {
        Div kort = new Div();
        kort.addClassName("rt-hurtig-kort");

        Span h = new Span("! Mangler ansvarlig — tildelingsguide");
        h.getStyle().set("font-weight", "700").set("color", "#92400E").set("font-size", "0.9rem").set("display", "block");

        ComboBox<BrukerInfo> ansvValg = new ComboBox<>("Tildel til");
        ansvValg.setItems(brukere.stream().filter(b -> b.rolle() != Rolle.LEDELSE).toList());
        ansvValg.setItemLabelGenerator(b -> b.navn() + " (" + b.rolle().visningsnavn() + ")");
        ansvValg.setPlaceholder("Velg faggruppe / ansvarlig...");
        ansvValg.setWidthFull();

        // Faggruppe-guide utledet direkte fra avvikets kategori
        Rolle anbefaltRolle = anbefaltRolleForKategori(a.kategoriNavn(), a.alvorlighetsgrad());
        String guideBegrunnelse = switch (anbefaltRolle) {
            case GEOLOG -> "Fagkategori «" + a.kategoriNavn() + "» krever geologisk vurdering først.";
            case FELTINGENIOR -> "Teknisk/kritisk avvik i «" + a.kategoriNavn() + "» — bør vurderes av Feltingeniør (eller sendes rett til Felttekniker med tydelig instruks).";
            default -> "Avvik i «" + a.kategoriNavn() + "» — kan tildeles Felttekniker for utførelse i felt (husk oppdragsbeskrivelse).";
        };
        Div guideBoks = new Div();
        guideBoks.getStyle()
                .set("background", "#FFFFFF")
                .set("border", "1px solid #F59E0B")
                .set("border-radius", "8px")
                .set("padding", "0.55rem 0.65rem")
                .set("margin", "0.45rem 0");
        Span guideTittel = new Span("Anbefalt faggruppe: " + anbefaltRolle.visningsnavn());
        guideTittel.getStyle().set("font-weight", "700").set("font-size", "0.82rem").set("color", "#142B49").set("display", "block");
        Span guideTekst = new Span(guideBegrunnelse);
        guideTekst.getStyle().set("font-size", "0.78rem").set("color", "#465466").set("display", "block").set("margin-bottom", "0.35rem");

        FlexLayout hurtigValg = new FlexLayout();
        hurtigValg.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        hurtigValg.getStyle().set("gap", "0.35rem");
        brukere.stream()
                .filter(b -> b.rolle() == anbefaltRolle || b.rolle() == Rolle.FELTTEKNIKER || b.rolle() == Rolle.FELTINGENIOR)
                .sorted((b1, b2) -> Boolean.compare(b2.rolle() == anbefaltRolle, b1.rolle() == anbefaltRolle))
                .forEach(b -> {
                    boolean erAnb = b.rolle() == anbefaltRolle;
                    Button chip = new Button((erAnb ? "★ " : "") + b.rolle().visningsnavn() + ": " + b.navn(),
                            ev -> ansvValg.setValue(b));
                    chip.addThemeVariants(ButtonVariant.LUMO_SMALL,
                            erAnb ? ButtonVariant.LUMO_PRIMARY : ButtonVariant.LUMO_TERTIARY);
                    hurtigValg.add(chip);
                });
        guideBoks.add(guideTittel, guideTekst, hurtigValg);

        TextArea beskrFelt = new TextArea("Oppdragsbeskrivelse / føringer (valgfritt for fagrolle)");
        beskrFelt.setWidthFull();
        beskrFelt.setValueChangeMode(com.vaadin.flow.data.value.ValueChangeMode.EAGER);
        beskrFelt.setPlaceholder("Beskriv tiltak, kontrollpunkt og dokumentasjonskrav...");
        if (a.oppdragsbeskrivelse() != null) {
            beskrFelt.setValue(a.oppdragsbeskrivelse());
        }

        // 3-stegs deterministisk kvalitetsindikator + malbrikker vises kun ved tildeling til Felttekniker (END-03)
        FlexLayout kvalitetsDiagram = new FlexLayout();
        kvalitetsDiagram.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        kvalitetsDiagram.getStyle().set("gap", "0.35rem").set("margin", "0.25rem 0").set("align-items", "center");
        String kompRef = a.komponentKode() != null ? a.komponentKode() : a.sted();
        Runnable oppdaterKvalitet = () -> oppdaterInstruksjonsDiagram(kvalitetsDiagram, beskrFelt.getValue(), kompRef);
        beskrFelt.addValueChangeListener(ev -> oppdaterKvalitet.run());
        oppdaterKvalitet.run();

        FlexLayout maler = new FlexLayout();
        maler.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        maler.getStyle().set("gap", "0.3rem").set("margin", "0.2rem 0 0.35rem 0");
        maler.add(
                lagMalChip("+ Kontroll & foto", () -> beskrFelt.setValue(
                        "Inspiser " + kompRef + ", mål avvik mot toleranse og last opp foto før status settes til Til kontroll.")),
                lagMalChip("+ Utbedre & test", () -> beskrFelt.setValue(
                        "Utbedre/skift skadet del på " + kompRef + ", gjennomfør funksjonstest og dokumenter resultat med bilde.")),
                lagMalChip("+ Midlertidig sikring", () -> beskrFelt.setValue(
                        "Etabler midlertidig sikring ved " + kompRef + ", vurder trafikkpåvirkning og dokumenter med foto."))
        );

        Runnable oppdaterFeltHjelp = () -> {
            boolean erFelt = ansvValg.getValue() != null && ansvValg.getValue().rolle() == Rolle.FELTTEKNIKER;
            beskrFelt.setLabel(erFelt
                    ? "Oppdragsbeskrivelse (påkrevd for Felttekniker) *"
                    : "Oppdragsbeskrivelse / føringer (valgfritt for fagrolle)");
            kvalitetsDiagram.setVisible(erFelt);
            maler.setVisible(erFelt);
        };
        ansvValg.addValueChangeListener(ev -> oppdaterFeltHjelp.run());
        oppdaterFeltHjelp.run();

        Button tildelKnapp = new Button("Tildel nå →", e -> {
            if (ansvValg.getValue() == null) {
                visFeil("Velg hvem som skal tildeles oppdraget.");
                return;
            }
            try {
                String tekst = beskrFelt.getValue() == null || beskrFelt.getValue().isBlank()
                        ? null : beskrFelt.getValue().trim();
                avvikTjeneste.oppdaterAvvik(aktor, a.id(),
                        new OppdaterAvvikKommando(null, null, ansvValg.getValue().id(), null, tekst, "Hurtigtildelt fra arbeidsflate"));
                visSuksess("Avvik #" + a.id() + " tildelt " + ansvValg.getValue().navn() + ".");
                visAvvik(a.id());
                vedEndring.run();
            } catch (DomeneUnntak ex) {
                visFeil(ex.getMessage());
            }
        });
        tildelKnapp.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        tildelKnapp.setWidthFull();
        tildelKnapp.getStyle().set("margin-top", "0.35rem");

        kort.add(h, guideBoks, ansvValg, beskrFelt, kvalitetsDiagram, maler, tildelKnapp);
        return kort;
    }

    private static Rolle anbefaltRolleForKategori(String kategoriNavn, Alvorlighetsgrad alvor) {
        String k = kategoriNavn == null ? "" : kategoriNavn.toLowerCase(java.util.Locale.ROOT);
        if (k.contains("grunnforhold") || k.contains("ras")) {
            return Rolle.GEOLOG;
        }
        if (alvor == Alvorlighetsgrad.KRITISK || k.contains("signal") || k.contains("kontaktledning")) {
            return Rolle.FELTINGENIOR;
        }
        return Rolle.FELTTEKNIKER;
    }

    private static void oppdaterInstruksjonsDiagram(FlexLayout beholder, String tekst, String kompKode) {
        beholder.removeAll();
        String norm = tekst == null ? "" : tekst.toLowerCase(java.util.Locale.ROOT);
        boolean harHandling = norm.matches(".*\\b(inspiser|kontroller|mål|skift|bytt|rens|spyl|sikr|utbedr|stram|kalibrer|sjekk|reparer|etabler|fjern|vurder)\\w*.*");
        boolean harKomponent = (kompKode != null && !kompKode.isBlank() && norm.contains(kompKode.toLowerCase(java.util.Locale.ROOT)))
                || norm.matches(".*\\b(sporveksel|signal|mast|bru|skjæring|gjerde|stikkrenne|kabel|skinne|bom|tunnel|komponent|km)\\w*.*");
        boolean harDokumentasjon = norm.matches(".*\\b(foto|bilde|dokumenter|rapport|test|måling|kontroll|verifiser|logg)\\w*.*");

        beholder.add(
                lagDiagramNode("1. Handling", harHandling),
                new Span("→"),
                lagDiagramNode("2. Komponent", harKomponent),
                new Span("→"),
                lagDiagramNode("3. Dokumentasjon", harDokumentasjon)
        );
    }

    private static Span lagDiagramNode(String etikett, boolean oppfylt) {
        Span node = new Span((oppfylt ? "✓ " : "○ ") + etikett);
        node.getStyle()
                .set("font-size", "0.73rem")
                .set("font-weight", "700")
                .set("padding", "0.14rem 0.48rem")
                .set("border-radius", "999px")
                .set("background", oppfylt ? "#E6F4EA" : "#F3F5F7")
                .set("color", oppfylt ? "#0D652D" : "#465466")
                .set("border", oppfylt ? "1px solid #34A853" : "1px solid #C5D0DC");
        return node;
    }

    private static Button lagMalChip(String etikett, Runnable klikk) {
        Button b = new Button(etikett, e -> klikk.run());
        b.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        b.getStyle().set("font-size", "0.75rem").set("background", "#FFFFFF").set("border", "1px solid #D5DCE4");
        return b;
    }

    private Div lagHurtigLukkKort(AvvikOversikt a, BrukerInfo aktor) {
        Div kort = new Div();
        kort.addClassName("rt-lukk-kort");

        Span h = new Span("✓ Godkjent av kvalitetsingeniør — klar for lukking");
        h.getStyle().set("font-weight", "700").set("color", "#0D652D").set("font-size", "0.88rem").set("display", "block");

        Button lukkKnapp = new Button("Lukk avvik #" + a.id() + " nå ✓", e -> {
            try {
                avvikTjeneste.oppdaterAvvik(aktor, a.id(),
                        new OppdaterAvvikKommando(AvvikStatus.LUKKET.dbVerdi(), null, null, null, null, "Lukket etter godkjent kvalitetskontroll"));
                visSuksess("Avvik #" + a.id() + " er lukket.");
                visAvvik(a.id());
                vedEndring.run();
            } catch (DomeneUnntak ex) {
                visFeil(ex.getMessage());
            }
        });
        lukkKnapp.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        lukkKnapp.setWidthFull();
        lukkKnapp.getStyle().set("margin-top", "0.45rem");

        kort.add(h, lukkKnapp);
        return kort;
    }

    private Div lagHurtigKvalitetsKort(AvvikOversikt a, BrukerInfo aktor) {
        Div kort = new Div();
        kort.addClassName("rt-hurtig-kort");

        Span h = new Span("Dokumentasjonskontroll før lukking");
        h.getStyle().set("font-weight", "700").set("color", "#142B49").set("font-size", "0.9rem").set("display", "block");

        TextField kommentarFelt = new TextField("Kontrollnotat / begrunnelse");
        kommentarFelt.setWidthFull();
        kommentarFelt.setPlaceholder("F.eks. Foto og målinger verifisert — klar for lukking (påkrevd ved retur)");

        Button godkjenn = new Button("✓ Godkjenn dokumentasjon", e -> {
            String tekst = kommentarFelt.getValue() == null || kommentarFelt.getValue().isBlank()
                    ? "Dokumentasjon og vedlegg kontrollert — godkjent for lukking."
                    : kommentarFelt.getValue().trim();
            try {
                avvikTjeneste.leggTilVurdering(aktor, a.id(),
                        new OpprettVurderingKommando(Vurderingstype.KVALITETSKONTROLL.dbVerdi(), tekst));
                visSuksess("Avvik #" + a.id() + " er godkjent av kvalitet og klart for lukking.");
                visAvvik(a.id());
                vedEndring.run();
            } catch (DomeneUnntak ex) {
                visFeil(ex.getMessage());
            }
        });
        godkjenn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);

        Button returner = new Button("↩ Returner til utbedring", e -> {
            String begrunnelse = kommentarFelt.getValue() == null ? "" : kommentarFelt.getValue().trim();
            if (begrunnelse.length() < 3) {
                visFeil("Oppgi kort begrunnelse for hva som mangler før retur til utbedring.");
                return;
            }
            try {
                avvikTjeneste.oppdaterAvvik(aktor, a.id(),
                        new OppdaterAvvikKommando(AvvikStatus.UNDER_UTBEDRING.dbVerdi(), null, null, null, null, begrunnelse));
                visSuksess("Avvik #" + a.id() + " returnert til Under utbedring.");
                visAvvik(a.id());
                vedEndring.run();
            } catch (DomeneUnntak ex) {
                visFeil(ex.getMessage());
            }
        });
        returner.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout knapper = new HorizontalLayout(godkjenn, returner);
        knapper.getStyle().set("flex-wrap", "wrap").set("margin-top", "0.35rem");

        kort.add(h, kommentarFelt, knapper);
        return kort;
    }

    private Div lagOppdateringsSeksjon(AvvikOversikt a, BrukerInfo aktor) {
        boolean kanTildele = security.harTilgang(Handling.TILDEL_OG_PRIORITER);
        boolean kanSkriveBeskr = security.harTilgang(Handling.SKRIV_OPPDRAGSBESKRIVELSE);
        boolean kanArkivere = security.harTilgang(Handling.ARKIVER_AVVIK);

        List<AvvikStatus> lovligeStatuser = new ArrayList<>();
        for (AvvikStatus s : AvvikStatus.values()) {
            if (Statusovergang.kanRolleUtfore(a.status(), s, aktor.rolle(), security.tilgangsKontroll())) {
                lovligeStatuser.add(s);
            }
        }
        if (!kanTildele && !kanSkriveBeskr && lovligeStatuser.isEmpty() && !kanArkivere) {
            return null;
        }

        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();
        kort.getStyle().set("padding", "0.9rem");

        H3 h = new H3("Oppfølging og styring");
        h.getStyle().set("margin", "0 0 0.5rem 0").set("font-size", "0.95rem").set("color", "#142B49");

        ComboBox<AvvikStatus> statusValg = new ComboBox<>("Neste lovlige status");
        statusValg.setItems(lovligeStatuser);
        statusValg.setItemLabelGenerator(AvvikStatus::dbVerdi);
        statusValg.setPlaceholder("Behold: " + a.status().dbVerdi());
        statusValg.setClearButtonVisible(true);
        statusValg.setWidthFull();
        statusValg.setVisible(!lovligeStatuser.isEmpty());

        ComboBox<Alvorlighetsgrad> alvorValg = new ComboBox<>("Alvorlighetsgrad");
        alvorValg.setItems(Alvorlighetsgrad.values());
        alvorValg.setItemLabelGenerator(Alvorlighetsgrad::etikettMedSymbol);
        alvorValg.setValue(a.alvorlighetsgrad());
        alvorValg.setWidthFull();
        alvorValg.setVisible(kanTildele);

        ComboBox<BrukerInfo> ansvarligValg = new ComboBox<>("Tildel ansvarlig");
        ansvarligValg.setItems(brukere);
        ansvarligValg.setItemLabelGenerator(b -> b.navn() + " (" + b.rolle().visningsnavn() + ")");
        ansvarligValg.setClearButtonVisible(true);
        ansvarligValg.setWidthFull();
        if (a.ansvarligId() != null) {
            brukere.stream().filter(b -> b.id() == a.ansvarligId()).findFirst().ifPresent(ansvarligValg::setValue);
        }
        ansvarligValg.setVisible(kanTildele);

        TextArea oppdragFelt = new TextArea("Oppdragsbeskrivelse (påkrevd ved tildeling til Felttekniker)");
        oppdragFelt.setWidthFull();
        oppdragFelt.setPlaceholder("Beskriv hva felttekniker skal utføre, måle og fotografere på komponenten...");
        if (a.oppdragsbeskrivelse() != null) {
            oppdragFelt.setValue(a.oppdragsbeskrivelse());
        }
        oppdragFelt.setVisible(kanSkriveBeskr);

        TextField kommentarFelt = new TextField("Kommentar til endringslogg (valgfritt)");
        kommentarFelt.setWidthFull();

        Button lagre = new Button("Lagre endring", e -> {
            try {
                String nyStatus = statusValg.getValue() == null ? null : statusValg.getValue().dbVerdi();
                String nyAlvor = (kanTildele && alvorValg.getValue() != null
                        && alvorValg.getValue() != a.alvorlighetsgrad())
                        ? alvorValg.getValue().dbVerdi() : null;
                Long nyAnsv = null;
                Boolean fjernAnsv = null;
                if (kanTildele) {
                    Long valgt = ansvarligValg.getValue() == null ? null : ansvarligValg.getValue().id();
                    if (valgt != null && !valgt.equals(a.ansvarligId())) {
                        nyAnsv = valgt;
                    } else if (valgt == null && a.ansvarligId() != null) {
                        fjernAnsv = Boolean.TRUE;
                    }
                }
                String nyBeskr = null;
                if (kanSkriveBeskr) {
                    String gammel = a.oppdragsbeskrivelse() == null ? "" : a.oppdragsbeskrivelse().trim();
                    String inn = oppdragFelt.getValue() == null ? "" : oppdragFelt.getValue().trim();
                    if (!gammel.equals(inn)) {
                        nyBeskr = inn;
                    }
                }
                avvikTjeneste.oppdaterAvvik(aktor, a.id(),
                        new OppdaterAvvikKommando(nyStatus, nyAlvor, nyAnsv, fjernAnsv, nyBeskr, kommentarFelt.getValue()));
                visSuksess("Avvik #" + a.id() + " oppdatert.");
                visAvvik(a.id());
                vedEndring.run();
            } catch (DomeneUnntak ex) {
                visFeil(ex.getMessage());
            }
        });
        lagre.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout knapper = new HorizontalLayout(lagre);
        if (kanArkivere) {
            Button ark = new Button("Arkiver", e -> bekreftArkivering(a.id()));
            ark.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            knapper.add(ark);
        }

        Details matriseHjelp = new Details("Risikomatrise: kriterier for Kritisk / Høy / Middels / Lav",
                new RisikomatriseKomponent(null, true));
        matriseHjelp.setOpened(false);
        matriseHjelp.setWidthFull();
        matriseHjelp.setVisible(kanTildele);

        kort.add(h, statusValg, alvorValg, matriseHjelp, ansvarligValg, oppdragFelt, kommentarFelt, knapper);
        return kort;
    }

    private Div lagVurderinger(AvvikDetalj detalj, BrukerInfo aktor) {
        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidthFull();
        kort.getStyle().set("padding", "0.9rem");

        H3 h = new H3("Faglige vurderinger (" + detalj.vurderinger().size() + ")");
        h.getStyle().set("margin", "0 0 0.5rem 0").set("font-size", "0.95rem").set("color", "#142B49");
        kort.add(h);

        for (FagligVurdering v : detalj.vurderinger()) {
            Div item = new Div();
            item.getStyle()
                    .set("border-left", "3px solid #005EB8").set("padding", "0.45rem 0.65rem")
                    .set("margin-bottom", "0.45rem").set("background", "#F8FAFC").set("border-radius", "4px");
            Span meta = new Span(v.vurderingstype().dbVerdi() + " — " + v.forfatterNavn()
                    + " (" + v.forfatterRolle().visningsnavn() + ") · " + SecurityHelper.formaterTid(v.opprettetTid()));
            meta.getStyle().set("font-size", "0.78rem").set("font-weight", "600").set("color", "#142B49");
            Paragraph txt = new Paragraph(v.innhold());
            txt.getStyle().set("margin", "0.2rem 0 0 0").set("font-size", "0.86rem");
            item.add(meta, txt);
            kort.add(item);
        }

        if (security.harTilgang(Handling.LEGG_TIL_VURDERING)) {
            var tillatteTyper = java.util.Arrays.stream(Vurderingstype.values())
                    .filter(v -> v.erTillattFor(aktor.rolle()))
                    .toList();
            ComboBox<Vurderingstype> typeValg = new ComboBox<>("Vurderingstype");
            typeValg.setItems(tillatteTyper);
            typeValg.setItemLabelGenerator(Vurderingstype::dbVerdi);
            Vurderingstype standard = standardVurdering(aktor.rolle());
            typeValg.setValue(tillatteTyper.contains(standard) ? standard : (tillatteTyper.isEmpty() ? null : tillatteTyper.getFirst()));
            typeValg.setWidthFull();

            TextArea tekst = new TextArea("Ny vurdering / dokumentasjon");
            tekst.setWidthFull();
            tekst.setPlaceholder("Dokumenter vurdering, risikobilde, utført arbeid eller kvalitetskontroll...");

            Button leggTil = new Button("Legg til vurdering", e -> {
                try {
                    avvikTjeneste.leggTilVurdering(aktor, detalj.avvik().id(), new OpprettVurderingKommando(
                            typeValg.getValue() == null ? null : typeValg.getValue().dbVerdi(),
                            tekst.getValue()));
                    visSuksess("Vurdering lagret.");
                    visAvvik(detalj.avvik().id());
                    vedEndring.run();
                } catch (DomeneUnntak ex) {
                    visFeil(ex.getMessage());
                }
            });
            leggTil.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            kort.add(typeValg, tekst, leggTil);
        }
        return kort;
    }

    private Div lagHistorikk(List<HistorikkInnslag> historikk) {
        Div innhold = new Div();
        for (HistorikkInnslag h : historikk) {
            Div rad = new Div();
            rad.getStyle().set("padding", "0.3rem 0").set("border-bottom", "1px solid #E6EBF1").set("font-size", "0.8rem");
            String endr = h.gammelVerdi() == null
                    ? h.felt() + ": " + h.nyVerdi()
                    : h.felt() + ": " + h.gammelVerdi() + " → " + h.nyVerdi();
            String komm = (h.kommentar() == null || h.kommentar().isBlank()) ? "" : " — «" + h.kommentar() + "»";
            rad.setText(SecurityHelper.formaterTid(h.endretTid()) + " · " + h.endretAvNavn() + " · " + endr + komm);
            innhold.add(rad);
        }
        Details det = new Details("Sporbar endringshistorikk (" + historikk.size() + ")", innhold);
        det.setOpened(false);
        det.setWidthFull();
        Div wrap = new Div(det);
        wrap.setWidthFull();
        return wrap;
    }

    private void bekreftArkivering(long avvikId) {
        Dialog d = new Dialog();
        d.setHeaderTitle("Arkiver avvik #" + avvikId + "?");
        TextField grunn = new TextField("Begrunnelse");
        grunn.setWidthFull();
        grunn.setValue("Arkivert som feilregistrering");
        d.add(new Paragraph("Avviket skjules fra aktiv kø, men all historikk bevares uforanderlig."), grunn);
        Button avbryt = new Button("Avbryt", e -> d.close());
        Button bekreft = new Button("Arkiver", e -> {
            try {
                avvikTjeneste.arkiverAvvik(security.krevBruker(), avvikId, grunn.getValue());
                d.close();
                visTomTilstand();
                vedEndring.run();
                visSuksess("Avvik #" + avvikId + " ble arkivert.");
            } catch (DomeneUnntak ex) {
                visFeil(ex.getMessage());
            }
        });
        bekreft.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        d.getFooter().add(avbryt, bekreft);
        d.open();
    }

    private static Vurderingstype standardVurdering(Rolle rolle) {
        return switch (rolle) {
            case GEOLOG -> Vurderingstype.GEOLOGISK_RISIKO;
            case KVALITETSINGENIOR -> Vurderingstype.KVALITETSKONTROLL;
            case FELTTEKNIKER -> Vurderingstype.UTFORT_ARBEID;
            case DRIFTSKOORDINATOR -> Vurderingstype.KOORDINERING;
            default -> Vurderingstype.TEKNISK_TILTAK;
        };
    }

    private static void visSuksess(String m) {
        Notification n = Notification.show(m, 3000, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private static void visFeil(String m) {
        Notification n = Notification.show(m, 4500, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
