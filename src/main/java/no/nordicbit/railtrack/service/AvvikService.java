package no.nordicbit.railtrack.service;

import no.nordicbit.railtrack.domain.Alvorlighetsgrad;
import no.nordicbit.railtrack.domain.AvvikStatus;
import no.nordicbit.railtrack.domain.DomeneUnntak.IkkeFunnetException;
import no.nordicbit.railtrack.domain.DomeneUnntak.TilgangNektetException;
import no.nordicbit.railtrack.domain.DomeneUnntak.ValideringsException;
import no.nordicbit.railtrack.domain.Handling;
import no.nordicbit.railtrack.domain.InspeksjonStatus;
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
import no.nordicbit.railtrack.domain.RailTrackModels.OppdaterInspeksjonsoppdragKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OpprettAvvikKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OpprettInspeksjonsoppdragKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OpprettVurderingKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.StatistikkOversikt;
import no.nordicbit.railtrack.domain.RailTrackModels.StedForslag;
import no.nordicbit.railtrack.domain.RailTrackModels.VedleggInfo;
import no.nordicbit.railtrack.domain.RailTrackModels.VedleggInnhold;
import no.nordicbit.railtrack.domain.Rolle;
import no.nordicbit.railtrack.domain.Vurderingstype;
import no.nordicbit.railtrack.repository.AvvikRepository;
import no.nordicbit.railtrack.repository.BrukerRepository;
import no.nordicbit.railtrack.repository.InspeksjonsoppdragRepository;
import no.nordicbit.railtrack.repository.OppslagRepository;
import no.nordicbit.railtrack.repository.VedleggRepository;
import no.nordicbit.railtrack.security.TilgangsKontroll;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Dyp domenekjerne for RailTrack: validering, komponentkobling (END-02),
 * oppdragsbeskrivelse- og inspeksjonsflyt (END-03), sikker vedleggshåndtering (END-01),
 * RBAC, duplikatsjekk og transaksjonell historikklogging.
 */
@Service
public class AvvikService {

    public static final int MAKS_VEDLEGG_BYTES = 5 * 1024 * 1024;
    private static final Set<String> TILLATTE_MIME = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "application/pdf"
    );

    private final AvvikRepository avvikRepository;
    private final OppslagRepository oppslagRepository;
    private final BrukerRepository brukerRepository;
    private final InspeksjonsoppdragRepository inspeksjonsoppdragRepository;
    private final VedleggRepository vedleggRepository;
    private final TilgangsKontroll tilgang;

    public AvvikService(
            AvvikRepository avvikRepository,
            OppslagRepository oppslagRepository,
            BrukerRepository brukerRepository,
            InspeksjonsoppdragRepository inspeksjonsoppdragRepository,
            VedleggRepository vedleggRepository,
            TilgangsKontroll tilgang) {
        this.avvikRepository = avvikRepository;
        this.oppslagRepository = oppslagRepository;
        this.brukerRepository = brukerRepository;
        this.inspeksjonsoppdragRepository = inspeksjonsoppdragRepository;
        this.vedleggRepository = vedleggRepository;
        this.tilgang = tilgang;
    }

    public List<Omrade> hentOmrader() {
        return oppslagRepository.hentOmrader();
    }

    public List<Kategori> hentKategorier() {
        return oppslagRepository.hentKategorier();
    }

    public List<Komponent> hentKomponenter() {
        return oppslagRepository.hentKomponenter();
    }

    public List<BrukerInfo> hentAktiveBrukere() {
        return brukerRepository.hentAlleAktive();
    }

    public Map<Long, List<String>> hentKjenteStederPerOmrade() {
        Map<Long, List<String>> resultat = new LinkedHashMap<>();
        for (StedForslag s : avvikRepository.hentKjenteSteder()) {
            resultat.computeIfAbsent(s.omradeId(), k -> new ArrayList<>()).add(s.sted());
        }
        return resultat;
    }

    public List<AvvikOversikt> sokAvvik(BrukerInfo aktor, AvvikFilter filter) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_AVVIK);
        AvvikFilter effektivt = filter == null ? AvvikFilter.tomt() : filter;
        // Serverside dataminimering (UJ-01): Felttekniker ser kun egne ÅPNE innmeldte og tildelte oppdrag.
        if (aktor.rolle() == Rolle.FELTTEKNIKER) {
            boolean skjulLukkede = effektivt.status() == null;
            effektivt = new AvvikFilter(
                    effektivt.omradeId(),
                    effektivt.kategoriId(),
                    effektivt.status(),
                    effektivt.alvorlighetsgrad(),
                    effektivt.sok(),
                    effektivt.sortering(),
                    aktor.id(),
                    skjulLukkede ? Boolean.TRUE : effektivt.kunAapne(),
                    effektivt.kunUtildelte());
        }
        return avvikRepository.sok(effektivt);
    }

    public AvvikDetalj hentDetalj(BrukerInfo aktor, long avvikId) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_AVVIK);
        AvvikOversikt avvik = avvikRepository.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));
        return new AvvikDetalj(
                avvik,
                avvikRepository.hentVurderinger(avvikId),
                avvikRepository.hentHistorikk(avvikId),
                vedleggRepository.hentForAvvik(avvikId));
    }

    public List<HistorikkInnslag> hentHistorikk(BrukerInfo aktor, long avvikId) {
        return hentDetalj(aktor, avvikId).historikk();
    }

    public List<DuplikatTreff> sjekkDuplikater(BrukerInfo aktor, Long omradeId, Long kategoriId, String sted) {
        return sjekkDuplikater(aktor, omradeId, kategoriId, null, sted);
    }

    public List<DuplikatTreff> sjekkDuplikater(
            BrukerInfo aktor, Long omradeId, Long kategoriId, Long komponentId, String sted) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_AVVIK);
        Long effOmradeId = omradeId;
        Long effKategoriId = kategoriId;
        String effSted = sted;
        if (komponentId != null) {
            Komponent komp = oppslagRepository.finnKomponent(komponentId)
                    .orElseThrow(() -> new ValideringsException("Valgt komponent finnes ikke."));
            effOmradeId = komp.omradeId();
            effKategoriId = komp.kategoriId();
            effSted = komp.sted();
        }
        if (effOmradeId == null) {
            throw new ValideringsException("Komponent eller område må velges før duplikatsjekk.");
        }
        return avvikRepository.finnMuligeDuplikater(effOmradeId, effKategoriId, komponentId, effSted);
    }

    @Transactional
    public AvvikDetalj opprettAvvik(BrukerInfo aktor, OpprettAvvikKommando cmd) {
        tilgang.krevTilgang(aktor.rolle(), Handling.REGISTRER_AVVIK);
        if (cmd == null) {
            throw new ValideringsException("Mangler avviksdata.");
        }

        Long komponentId = cmd.komponentId();
        Long inspeksjonsoppdragId = cmd.inspeksjonsoppdragId();

        if (inspeksjonsoppdragId != null) {
            Inspeksjonsoppdrag oppdrag = inspeksjonsoppdragRepository.finnMedId(inspeksjonsoppdragId)
                    .orElseThrow(() -> new ValideringsException("Valgt inspeksjonsoppdrag finnes ikke."));
            if (aktor.rolle() == Rolle.FELTTEKNIKER && oppdrag.tildeltTilId() != aktor.id()) {
                throw new TilgangNektetException("Du kan kun melde avvik på egne tildelte inspeksjonsoppdrag.");
            }
            if (komponentId == null) {
                komponentId = oppdrag.komponentId();
            } else if (komponentId != oppdrag.komponentId()) {
                throw new ValideringsException("Komponent må samsvare med valgt inspeksjonsoppdrag.");
            }
            if (oppdrag.status() == InspeksjonStatus.PLANLAGT) {
                inspeksjonsoppdragRepository.oppdaterStatus(oppdrag.id(), InspeksjonStatus.PAGAAR);
            }
        }

        long omradeId;
        long kategoriId;
        String sted;
        String komponentKommentar = "";

        if (komponentId != null) {
            Komponent komp = oppslagRepository.finnKomponent(komponentId)
                    .orElseThrow(() -> new ValideringsException("Valgt komponent finnes ikke i komponentregisteret."));
            omradeId = komp.omradeId();
            kategoriId = komp.kategoriId();
            sted = komp.sted();
            komponentKommentar = " på komponent " + komp.kode();
        } else {
            if (cmd.omradeId() == null || !oppslagRepository.finnesOmrade(cmd.omradeId())) {
                throw new ValideringsException("Gyldig komponent eller område (Område 1, 2 eller 3) må velges.");
            }
            if (cmd.kategoriId() == null || !oppslagRepository.finnesKategori(cmd.kategoriId())) {
                throw new ValideringsException("Gyldig kategori må velges.");
            }
            omradeId = cmd.omradeId();
            kategoriId = cmd.kategoriId();
            sted = validerTekst(cmd.sted(), "Sted", 2, 140);
        }

        String tittel = validerTekst(cmd.tittel(), "Tittel", 3, 140);
        String beskrivelse = validerTekst(cmd.beskrivelse(), "Beskrivelse", 5, 4000);
        Alvorlighetsgrad alvorlighet = Alvorlighetsgrad.fraTekst(cmd.alvorlighetsgrad());
        String vedleggRef = validerValgfriTekst(cmd.vedleggRef(), "Vedleggsreferanse", 255);

        long nyId = avvikRepository.opprett(
                omradeId, kategoriId, komponentId, inspeksjonsoppdragId, aktor.id(),
                tittel, sted, beskrivelse, alvorlighet, vedleggRef);

        String opprKommentar = "Registrert av " + aktor.rolle().visningsnavn() + komponentKommentar
                + (inspeksjonsoppdragId != null ? " (inspeksjonsoppdrag #" + inspeksjonsoppdragId + ")" : "");
        avvikRepository.leggTilHistorikk(
                nyId, aktor.id(), "opprettet", null, AvvikStatus.REGISTRERT.dbVerdi(), kutt(opprKommentar, 255));

        return hentDetalj(aktor, nyId);
    }

    @Transactional
    public AvvikDetalj oppdaterAvvik(BrukerInfo aktor, long avvikId, OppdaterAvvikKommando cmd) {
        if (cmd == null) {
            throw new ValideringsException("Mangler oppdateringsdata.");
        }
        AvvikOversikt eksisterende = avvikRepository.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));

        AvvikStatus nyStatus = eksisterende.status();
        Alvorlighetsgrad nyAlvorlighet = eksisterende.alvorlighetsgrad();
        Long nyAnsvarligId = eksisterende.ansvarligId();
        String nyAnsvarligNavn = eksisterende.ansvarligNavn();
        String nyOppdragsbeskrivelse = eksisterende.oppdragsbeskrivelse();

        boolean endrerAlvorlighet = cmd.alvorlighetsgrad() != null && !cmd.alvorlighetsgrad().isBlank();
        boolean endrerAnsvarlig = cmd.ansvarligId() != null || Boolean.TRUE.equals(cmd.fjernAnsvarlig());
        boolean endrerStatus = cmd.status() != null && !cmd.status().isBlank();
        boolean endrerOppdragsbeskrivelse = cmd.oppdragsbeskrivelse() != null;

        if (!endrerAlvorlighet && !endrerAnsvarlig && !endrerStatus && !endrerOppdragsbeskrivelse) {
            throw new ValideringsException("Ingen endringer oppgitt.");
        }

        if (endrerOppdragsbeskrivelse) {
            tilgang.krevTilgang(aktor.rolle(), Handling.ENDRE_PRIORITET_OG_TILDEL);
            if (cmd.oppdragsbeskrivelse().isBlank()) {
                nyOppdragsbeskrivelse = null;
            } else {
                nyOppdragsbeskrivelse = validerTekst(cmd.oppdragsbeskrivelse(), "Oppdragsbeskrivelse", 5, 2000);
            }
        }

        if (endrerAlvorlighet) {
            tilgang.krevTilgang(aktor.rolle(), Handling.ENDRE_PRIORITET_OG_TILDEL);
            nyAlvorlighet = Alvorlighetsgrad.fraTekst(cmd.alvorlighetsgrad());
        }

        if (endrerAnsvarlig) {
            tilgang.krevTilgang(aktor.rolle(), Handling.ENDRE_PRIORITET_OG_TILDEL);
            if (Boolean.TRUE.equals(cmd.fjernAnsvarlig())) {
                nyAnsvarligId = null;
                nyAnsvarligNavn = "Ikke tildelt";
            } else {
                BrukerInfo nyAnsvarlig = brukerRepository.finnMedId(cmd.ansvarligId())
                        .orElseThrow(() -> new ValideringsException("Valgt ansvarlig bruker finnes ikke."));
                // END-03: Felttekniker sendes aldri ut på et oppdrag som ikke er beskrevet
                if (nyAnsvarlig.rolle() == Rolle.FELTTEKNIKER) {
                    boolean harBeskrivelse = nyOppdragsbeskrivelse != null && !nyOppdragsbeskrivelse.isBlank();
                    boolean harTekniskTiltak = avvikRepository.hentVurderinger(avvikId).stream()
                            .anyMatch(v -> v.vurderingstype() == Vurderingstype.TEKNISK_TILTAK);
                    if (!harBeskrivelse && !harTekniskTiltak) {
                        throw new ValideringsException(
                                "Felttekniker kan ikke tildeles oppdrag uten oppdragsbeskrivelse (END-03). "
                                        + "Beskriv hva som skal utføres på komponenten før tildeling.");
                    }
                }
                nyAnsvarligId = nyAnsvarlig.id();
                nyAnsvarligNavn = nyAnsvarlig.navn();
                // Automatisk overgang Registrert -> Tildelt dersom status ikke er angitt eksplisitt (FR-4)
                if (!endrerStatus && eksisterende.status() == AvvikStatus.REGISTRERT) {
                    nyStatus = AvvikStatus.TILDELT;
                }
            }
        }

        if (endrerStatus) {
            AvvikStatus onsketStatus = AvvikStatus.fraTekst(cmd.status());
            if (onsketStatus == AvvikStatus.LUKKET) {
                tilgang.krevTilgang(aktor.rolle(), Handling.LUKK_AVVIK);
            } else {
                tilgang.krevTilgang(aktor.rolle(), Handling.OPPDATER_ARBEIDSSTATUS);
            }
            if (!eksisterende.status().kanGaTil(onsketStatus)) {
                throw new ValideringsException(
                        "Ulovlig statusovergang fra '" + eksisterende.status().dbVerdi()
                                + "' til '" + onsketStatus.dbVerdi() + "'.");
            }
            nyStatus = onsketStatus;
        }

        boolean lukkesNa = eksisterende.status() != AvvikStatus.LUKKET && nyStatus == AvvikStatus.LUKKET;
        String kommentar = validerValgfriTekst(cmd.kommentar(), "Kommentar", 255);

        avvikRepository.oppdater(avvikId, nyStatus, nyAlvorlighet, nyAnsvarligId, nyOppdragsbeskrivelse, lukkesNa);

        if (nyAlvorlighet != eksisterende.alvorlighetsgrad()) {
            avvikRepository.leggTilHistorikk(
                    avvikId, aktor.id(), "alvorlighetsgrad",
                    eksisterende.alvorlighetsgrad().dbVerdi(), nyAlvorlighet.dbVerdi(), kommentar);
        }
        if (!Objects.equals(nyOppdragsbeskrivelse, eksisterende.oppdragsbeskrivelse())) {
            avvikRepository.leggTilHistorikk(
                    avvikId, aktor.id(), "oppdragsbeskrivelse",
                    kutt(eksisterende.oppdragsbeskrivelse(), 150),
                    nyOppdragsbeskrivelse == null ? "(fjernet)" : kutt(nyOppdragsbeskrivelse, 150),
                    kommentar);
        }
        if (!Objects.equals(nyAnsvarligId, eksisterende.ansvarligId())) {
            String gammelNavn = eksisterende.ansvarligNavn() == null ? "Ikke tildelt" : eksisterende.ansvarligNavn();
            avvikRepository.leggTilHistorikk(
                    avvikId, aktor.id(), "ansvarlig",
                    gammelNavn, nyAnsvarligNavn == null ? "Ikke tildelt" : nyAnsvarligNavn, kommentar);
        }
        if (nyStatus != eksisterende.status()) {
            avvikRepository.leggTilHistorikk(
                    avvikId, aktor.id(), "status",
                    eksisterende.status().dbVerdi(), nyStatus.dbVerdi(), kommentar);
        }

        return hentDetalj(aktor, avvikId);
    }

    @Transactional
    public FagligVurdering leggTilVurdering(BrukerInfo aktor, long avvikId, OpprettVurderingKommando cmd) {
        tilgang.krevTilgang(aktor.rolle(), Handling.LEGG_TIL_VURDERING);
        if (cmd == null) {
            throw new ValideringsException("Mangler vurderingsdata.");
        }
        avvikRepository.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));

        Vurderingstype type = Vurderingstype.fraTekst(cmd.vurderingstype());
        String innhold = validerTekst(cmd.innhold(), "Vurderingstekst", 3, 4000);
        long nyId = avvikRepository.leggTilVurdering(avvikId, aktor.id(), type, innhold);

        return avvikRepository.hentVurderinger(avvikId).stream()
                .filter(v -> v.id() == nyId)
                .findFirst()
                .orElseThrow();
    }

    // --- END-01: Sikker håndtering av bilder og PDF-dokumenter ---

    @Transactional
    public VedleggInfo lastOppVedlegg(
            BrukerInfo aktor, long avvikId, String originalFilnavn, String innholdstype, byte[] data) {
        tilgang.krevTilgang(aktor.rolle(), Handling.LAST_OPP_VEDLEGG);
        avvikRepository.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));

        if (data == null || data.length == 0) {
            throw new ValideringsException("Filen kan ikke være tom.");
        }
        if (data.length > MAKS_VEDLEGG_BYTES) {
            throw new ValideringsException("Filen overstiger maksgrensen på 5 MB.");
        }

        String normalisertMime = innholdstype == null ? "" : innholdstype.toLowerCase(Locale.ROOT).split(";")[0].trim();
        if (!TILLATTE_MIME.contains(normalisertMime)) {
            throw new ValideringsException("Ugyldig filtype. Kun JPG, PNG, WebP og PDF er tillatt.");
        }
        if (!matcherFilsignatur(normalisertMime, data)) {
            throw new ValideringsException("Filinnholdet samsvarer ikke med oppgitt filtype (" + normalisertMime + ").");
        }

        String renFilnavn = saniterFilnavn(originalFilnavn, normalisertMime);
        long vedleggId = vedleggRepository.lagre(avvikId, aktor.id(), renFilnavn, normalisertMime, data);
        avvikRepository.leggTilHistorikk(
                avvikId, aktor.id(), "vedlegg", null, kutt(renFilnavn, 150),
                "Lastet opp " + (normalisertMime.equals("application/pdf") ? "dokument" : "bilde"));

        return vedleggRepository.hentForAvvik(avvikId).stream()
                .filter(v -> v.id() == vedleggId)
                .findFirst()
                .orElseThrow();
    }

    public VedleggInnhold hentVedleggInnhold(BrukerInfo aktor, long avvikId, long vedleggId) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_AVVIK);
        avvikRepository.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));
        return vedleggRepository.hentInnhold(avvikId, vedleggId)
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke vedlegg med ID " + vedleggId + "."));
    }

    // --- END-03: Beskrevne inspeksjonsoppdrag ---

    public List<Inspeksjonsoppdrag> hentInspeksjonsoppdrag(BrukerInfo aktor, String statusTekst) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_AVVIK);
        InspeksjonStatus status = (statusTekst == null || statusTekst.isBlank())
                ? null : InspeksjonStatus.fraTekst(statusTekst);
        Long kunForBruker = aktor.rolle() == Rolle.FELTTEKNIKER ? aktor.id() : null;
        return inspeksjonsoppdragRepository.finnOppdrag(kunForBruker, status);
    }

    @Transactional
    public Inspeksjonsoppdrag opprettInspeksjonsoppdrag(BrukerInfo aktor, OpprettInspeksjonsoppdragKommando cmd) {
        tilgang.krevTilgang(aktor.rolle(), Handling.OPPRETT_INSPEKSJONSOPPDRAG);
        if (cmd == null) {
            throw new ValideringsException("Mangler data for inspeksjonsoppdrag.");
        }
        if (cmd.komponentId() == null || oppslagRepository.finnKomponent(cmd.komponentId()).isEmpty()) {
            throw new ValideringsException("Gyldig komponent må velges for inspeksjonsoppdraget.");
        }
        if (cmd.tildeltTilId() == null || brukerRepository.finnMedId(cmd.tildeltTilId()).isEmpty()) {
            throw new ValideringsException("Gyldig mottaker må velges for inspeksjonsoppdraget.");
        }
        String tittel = validerTekst(cmd.tittel(), "Oppdragstittel", 3, 140);
        String beskrivelse = validerTekst(cmd.beskrivelse(), "Oppdragsbeskrivelse", 5, 2000);

        LocalDate planlagtDato = LocalDate.now();
        if (cmd.planlagtDato() != null && !cmd.planlagtDato().isBlank()) {
            try {
                planlagtDato = LocalDate.parse(cmd.planlagtDato().trim());
            } catch (DateTimeParseException ex) {
                throw new ValideringsException("Ugyldig datoformat for planlagt dato (bruk ÅÅÅÅ-MM-DD).");
            }
        }

        long nyId = inspeksjonsoppdragRepository.opprett(
                cmd.komponentId(), cmd.tildeltTilId(), aktor.id(), tittel, beskrivelse, planlagtDato);
        return inspeksjonsoppdragRepository.finnMedId(nyId).orElseThrow();
    }

    @Transactional
    public Inspeksjonsoppdrag oppdaterInspeksjonsoppdragStatus(
            BrukerInfo aktor, long oppdragId, OppdaterInspeksjonsoppdragKommando cmd) {
        tilgang.krevTilgang(aktor.rolle(), Handling.OPPDATER_ARBEIDSSTATUS);
        if (cmd == null || cmd.status() == null || cmd.status().isBlank()) {
            throw new ValideringsException("Ny status må oppgis.");
        }
        Inspeksjonsoppdrag eksisterende = inspeksjonsoppdragRepository.finnMedId(oppdragId)
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke inspeksjonsoppdrag med ID " + oppdragId + "."));
        if (aktor.rolle() == Rolle.FELTTEKNIKER && eksisterende.tildeltTilId() != aktor.id()) {
            throw new TilgangNektetException("Du kan kun oppdatere status på egne tildelte inspeksjonsoppdrag.");
        }
        InspeksjonStatus nyStatus = InspeksjonStatus.fraTekst(cmd.status());
        inspeksjonsoppdragRepository.oppdaterStatus(oppdragId, nyStatus);
        return inspeksjonsoppdragRepository.finnMedId(oppdragId).orElseThrow();
    }

    @Transactional
    public void arkiverAvvik(BrukerInfo aktor, long avvikId, String kommentar) {
        tilgang.krevTilgang(aktor.rolle(), Handling.ARKIVER_AVVIK);
        avvikRepository.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));
        avvikRepository.arkiver(avvikId);
        String renKommentar = validerValgfriTekst(kommentar, "Kommentar", 255);
        avvikRepository.leggTilHistorikk(
                avvikId, aktor.id(), "arkivert", "false", "true",
                renKommentar == null ? "Arkivert som feilregistrering" : renKommentar);
    }

    public StatistikkOversikt hentStatistikk(BrukerInfo aktor) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_STATISTIKK);
        var perOmrade = avvikRepository.hentStatistikkPerOmrade();
        long aapne = perOmrade.stream().mapToLong(o -> o.aapne()).sum();
        long kritiske = perOmrade.stream().mapToLong(o -> o.kritiskeAapne()).sum();
        long lukkede = perOmrade.stream().mapToLong(o -> o.lukkede()).sum();
        return new StatistikkOversikt(
                aapne,
                kritiske,
                lukkede,
                avvikRepository.hentIkkeTildelteAapne(),
                avvikRepository.hentTilKontroll(),
                perOmrade,
                avvikRepository.hentStatistikkPerStatus(),
                avvikRepository.hentStatistikkPerKategori(),
                avvikRepository.hentTrendSiste7Dager(),
                avvikRepository.hentTrendSiste4Uker(),
                avvikRepository.hentTrendSiste12Maaneder(),
                avvikRepository.hentSesongPerKategori(),
                avvikRepository.hentPeriodeSammenligning());
    }

    private static boolean matcherFilsignatur(String mime, byte[] data) {
        return switch (mime) {
            case "image/png" -> data.length >= 8
                    && (data[0] & 0xFF) == 0x89
                    && data[1] == 0x50 && data[2] == 0x4E && data[3] == 0x47
                    && data[4] == 0x0D && data[5] == 0x0A && data[6] == 0x1A && data[7] == 0x0A;
            case "image/jpeg" -> data.length >= 3
                    && (data[0] & 0xFF) == 0xFF
                    && (data[1] & 0xFF) == 0xD8
                    && (data[2] & 0xFF) == 0xFF;
            case "image/webp" -> data.length >= 12
                    && new String(data, 0, 4, StandardCharsets.US_ASCII).equals("RIFF")
                    && new String(data, 8, 4, StandardCharsets.US_ASCII).equals("WEBP");
            case "application/pdf" -> data.length >= 5
                    && new String(data, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-");
            default -> false;
        };
    }

    private static String saniterFilnavn(String original, String mime) {
        String base = original == null ? "" : original.replace('\\', '/');
        int sisteSlash = base.lastIndexOf('/');
        if (sisteSlash >= 0) {
            base = base.substring(sisteSlash + 1);
        }
        base = base.replaceAll("[^a-zA-Z0-9._æøåÆØÅ-]", "_").trim();
        if (base.isEmpty() || base.equals(".") || base.equals("..")) {
            String ext = switch (mime) {
                case "image/png" -> ".png";
                case "image/jpeg" -> ".jpg";
                case "image/webp" -> ".webp";
                default -> ".pdf";
            };
            base = "vedlegg" + ext;
        }
        return kutt(base, 180);
    }

    private static String kutt(String verdi, int maks) {
        if (verdi == null) {
            return null;
        }
        return verdi.length() <= maks ? verdi : verdi.substring(0, maks - 1) + "…";
    }

    private static String validerTekst(String verdi, String feltnavn, int minLen, int maxLen) {
        if (verdi == null || verdi.trim().length() < minLen) {
            throw new ValideringsException(feltnavn + " må inneholde minst " + minLen + " tegn.");
        }
        String trimmet = verdi.trim();
        if (trimmet.length() > maxLen) {
            throw new ValideringsException(feltnavn + " kan ikke overstige " + maxLen + " tegn.");
        }
        return trimmet;
    }

    private static String validerValgfriTekst(String verdi, String feltnavn, int maxLen) {
        if (verdi == null || verdi.isBlank()) {
            return null;
        }
        String trimmet = verdi.trim();
        if (trimmet.length() > maxLen) {
            throw new ValideringsException(feltnavn + " kan ikke overstige " + maxLen + " tegn.");
        }
        return trimmet;
    }
}
