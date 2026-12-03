package no.nordicbit.railtrack.avvik;

import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikDetalj;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikFilter;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikOversikt;
import no.nordicbit.railtrack.avvik.AvvikModeller.DuplikatTreff;
import no.nordicbit.railtrack.avvik.AvvikModeller.FagligVurdering;
import no.nordicbit.railtrack.avvik.AvvikModeller.HistorikkInnslag;
import no.nordicbit.railtrack.avvik.AvvikModeller.OppdaterAvvikKommando;
import no.nordicbit.railtrack.avvik.AvvikModeller.OpprettAvvikKommando;
import no.nordicbit.railtrack.avvik.AvvikModeller.OpprettVurderingKommando;
import no.nordicbit.railtrack.avvik.AvvikModeller.StedForslag;
import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.BrukerRepository;
import no.nordicbit.railtrack.bruker.Handling;
import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.bruker.TilgangsKontroll;
import no.nordicbit.railtrack.felles.DomeneUnntak.IkkeFunnetException;
import no.nordicbit.railtrack.felles.DomeneUnntak.TilgangNektetException;
import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;
import no.nordicbit.railtrack.felles.TekstValidering;
import no.nordicbit.railtrack.inspeksjon.InspeksjonRepository;
import no.nordicbit.railtrack.inspeksjon.InspeksjonStatus;
import no.nordicbit.railtrack.inspeksjon.Inspeksjonsoppdrag;
import no.nordicbit.railtrack.inspeksjon.Oppdragsbeskrivelse;
import no.nordicbit.railtrack.komponent.Komponent;
import no.nordicbit.railtrack.komponent.KomponentRepository;
import no.nordicbit.railtrack.vedlegg.VedleggLagring;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Fokusert domenetjeneste for avviks-livssyklus (ADR-008):
 * Bruker verditypene {@link Tildeling}, {@link Oppdragsbeskrivelse} og domeneregelen {@link Statusovergang}.
 * Vedlegg, inspeksjonsoppdrag og statistikk ligger i egne feature-tjenester.
 */
@Service
public class AvvikTjeneste {

    private final AvvikLager avvikLager;
    private final KomponentRepository komponentRepository;
    private final InspeksjonRepository inspeksjonRepository;
    private final BrukerRepository brukerRepository;
    private final VedleggLagring vedleggLagring;
    private final TilgangsKontroll tilgang;

    public AvvikTjeneste(
            AvvikLager avvikLager,
            KomponentRepository komponentRepository,
            InspeksjonRepository inspeksjonRepository,
            BrukerRepository brukerRepository,
            VedleggLagring vedleggLagring,
            TilgangsKontroll tilgang) {
        this.avvikLager = avvikLager;
        this.komponentRepository = komponentRepository;
        this.inspeksjonRepository = inspeksjonRepository;
        this.brukerRepository = brukerRepository;
        this.vedleggLagring = vedleggLagring;
        this.tilgang = tilgang;
    }

    public Map<Long, List<String>> hentKjenteStederPerOmrade() {
        Map<Long, List<String>> resultat = new LinkedHashMap<>();
        for (StedForslag s : avvikLager.hentKjenteSteder()) {
            resultat.computeIfAbsent(s.omradeId(), k -> new ArrayList<>()).add(s.sted());
        }
        return resultat;
    }

    public List<AvvikOversikt> sokAvvik(BrukerInfo aktor, AvvikFilter filter) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_AVVIK);
        AvvikFilter effektivt = filter == null ? AvvikFilter.tomt() : filter;
        // Serverside dataminimering (UJ-01): Felttekniker ser kun egne ÅPNE innmeldinger og tildelte utbedringsoppdrag.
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
        return avvikLager.sok(effektivt);
    }

    public static void krevInnsyn(BrukerInfo aktor, AvvikOversikt avvik) {
        if (aktor.rolle() == Rolle.FELTTEKNIKER
                && avvik.innmelderId() != aktor.id()
                && !Objects.equals(avvik.ansvarligId(), aktor.id())) {
            throw new TilgangNektetException("Felttekniker har kun tilgang til egne innmeldte og tildelte avvik.");
        }
    }

    public AvvikDetalj hentDetalj(BrukerInfo aktor, long avvikId) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_AVVIK);
        AvvikOversikt avvik = avvikLager.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));
        krevInnsyn(aktor, avvik);
        return new AvvikDetalj(
                avvik,
                avvikLager.hentVurderinger(avvikId),
                avvikLager.hentHistorikk(avvikId),
                vedleggLagring.hentForAvvik(avvikId));
    }

    public List<HistorikkInnslag> hentHistorikk(BrukerInfo aktor, long avvikId) {
        return hentDetalj(aktor, avvikId).historikk();
    }

    public List<DuplikatTreff> sjekkDuplikater(
            BrukerInfo aktor, Long omradeId, Long kategoriId, Long komponentId, String sted) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_AVVIK);
        Long effOmradeId = omradeId;
        Long effKategoriId = kategoriId;
        String effSted = sted;
        if (komponentId != null) {
            Komponent komp = komponentRepository.finnKomponent(komponentId)
                    .orElseThrow(() -> new ValideringsException("Valgt komponent finnes ikke."));
            effOmradeId = komp.omradeId();
            effKategoriId = komp.kategoriId();
            effSted = komp.sted();
        }
        if (effOmradeId == null) {
            throw new ValideringsException("Komponent eller område må velges før duplikatsjekk.");
        }
        return avvikLager.finnMuligeDuplikater(effOmradeId, effKategoriId, komponentId, effSted);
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
            Inspeksjonsoppdrag oppdrag = inspeksjonRepository.finnMedId(inspeksjonsoppdragId)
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
                inspeksjonRepository.oppdaterStatus(oppdrag.id(), InspeksjonStatus.PAGAAR);
            }
        }

        long omradeId;
        long kategoriId;
        String sted;
        String komponentMerknad = "";

        if (komponentId != null) {
            Komponent komp = komponentRepository.finnKomponent(komponentId)
                    .orElseThrow(() -> new ValideringsException("Valgt komponent finnes ikke i komponentregisteret."));
            omradeId = komp.omradeId();
            kategoriId = komp.kategoriId();
            sted = komp.sted();
            komponentMerknad = " på komponent " + komp.kode();
        } else {
            if (cmd.omradeId() == null || !komponentRepository.finnesOmrade(cmd.omradeId())) {
                throw new ValideringsException("Gyldig komponent eller område (Område 1, 2 eller 3) må velges.");
            }
            if (cmd.kategoriId() == null || !komponentRepository.finnesKategori(cmd.kategoriId())) {
                throw new ValideringsException("Gyldig kategori må velges.");
            }
            omradeId = cmd.omradeId();
            kategoriId = cmd.kategoriId();
            sted = TekstValidering.krevTekst(cmd.sted(), "Sted", 2, 140);
        }

        String tittel = TekstValidering.krevTekst(cmd.tittel(), "Tittel", 3, 140);
        String beskrivelse = TekstValidering.krevTekst(cmd.beskrivelse(), "Beskrivelse", 5, 4000);
        Alvorlighetsgrad alvorlighet = Alvorlighetsgrad.fraTekst(cmd.alvorlighetsgrad());
        String vedleggRef = TekstValidering.valgfriTekst(cmd.vedleggRef(), "Vedleggsreferanse", 255);

        long nyId = avvikLager.opprett(
                omradeId, kategoriId, komponentId, inspeksjonsoppdragId, aktor.id(),
                tittel, sted, beskrivelse, alvorlighet, vedleggRef);

        String kommentar = "Registrert av " + aktor.rolle().visningsnavn() + komponentMerknad
                + (inspeksjonsoppdragId != null ? " (inspeksjonsoppdrag #" + inspeksjonsoppdragId + ")" : "");
        avvikLager.leggTilHistorikk(
                nyId, aktor.id(), "opprettet", null, AvvikStatus.REGISTRERT.dbVerdi(),
                TekstValidering.kutt(kommentar, 255));

        return hentDetalj(aktor, nyId);
    }

    @Transactional
    public AvvikDetalj oppdaterAvvik(BrukerInfo aktor, long avvikId, OppdaterAvvikKommando cmd) {
        if (cmd == null) {
            throw new ValideringsException("Mangler oppdateringsdata.");
        }
        AvvikOversikt eksisterende = avvikLager.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));
        krevInnsyn(aktor, eksisterende);

        AvvikStatus nyStatus = eksisterende.status();
        Alvorlighetsgrad nyAlvorlighet = eksisterende.alvorlighetsgrad();
        Long nyAnsvarligId = eksisterende.ansvarligId();
        String nyAnsvarligNavn = eksisterende.ansvarligNavn();
        Oppdragsbeskrivelse nyBeskrivelseObj = Oppdragsbeskrivelse.valgfri(eksisterende.oppdragsbeskrivelse());

        boolean endrerAlvorlighet = cmd.alvorlighetsgrad() != null && !cmd.alvorlighetsgrad().isBlank();
        boolean endrerAnsvarlig = cmd.ansvarligId() != null || Boolean.TRUE.equals(cmd.fjernAnsvarlig());
        boolean endrerStatus = cmd.status() != null && !cmd.status().isBlank();
        boolean endrerOppdragsbeskrivelse = cmd.oppdragsbeskrivelse() != null;

        if (!endrerAlvorlighet && !endrerAnsvarlig && !endrerStatus && !endrerOppdragsbeskrivelse) {
            throw new ValideringsException("Ingen endringer oppgitt.");
        }

        if (endrerOppdragsbeskrivelse) {
            tilgang.krevTilgang(aktor.rolle(), Handling.SKRIV_OPPDRAGSBESKRIVELSE);
            nyBeskrivelseObj = Oppdragsbeskrivelse.valgfri(cmd.oppdragsbeskrivelse());
        }

        if (endrerAlvorlighet) {
            tilgang.krevTilgang(aktor.rolle(), Handling.TILDEL_OG_PRIORITER);
            nyAlvorlighet = Alvorlighetsgrad.fraTekst(cmd.alvorlighetsgrad());
        }

        if (endrerAnsvarlig) {
            tilgang.krevTilgang(aktor.rolle(), Handling.TILDEL_OG_PRIORITER);
            if (Boolean.TRUE.equals(cmd.fjernAnsvarlig())) {
                nyAnsvarligId = null;
                nyAnsvarligNavn = "Ikke tildelt";
            } else {
                BrukerInfo nyAnsvarlig = brukerRepository.finnMedId(cmd.ansvarligId())
                        .orElseThrow(() -> new ValideringsException("Valgt ansvarlig bruker finnes ikke."));
                boolean harTekniskTiltak = avvikLager.hentVurderinger(avvikId).stream()
                        .anyMatch(v -> v.vurderingstype() == Vurderingstype.TEKNISK_TILTAK);
                // Type-drevet vern (END-03): Tildeling avviser Felttekniker uten gyldig Oppdragsbeskrivelse
                Tildeling tildeling = Tildeling.til(nyAnsvarlig, nyBeskrivelseObj, harTekniskTiltak);
                nyAnsvarligId = tildeling.ansvarlig().id();
                nyAnsvarligNavn = Rolle.formaterNavnMedStilling(tildeling.ansvarlig().navn(), tildeling.ansvarlig().rolle());
                if (!endrerStatus && eksisterende.status() == AvvikStatus.REGISTRERT) {
                    nyStatus = AvvikStatus.TILDELT;
                }
            }
        }

        if (endrerStatus) {
            AvvikStatus onsket = AvvikStatus.fraTekst(cmd.status());
            nyStatus = Statusovergang.valider(eksisterende.status(), onsket, aktor.rolle(), tilgang);
        }

        String nyOppdragsTekst = nyBeskrivelseObj == null ? null : nyBeskrivelseObj.tekst();
        boolean lukkesNa = eksisterende.status() != AvvikStatus.LUKKET && nyStatus == AvvikStatus.LUKKET;
        String kommentar = TekstValidering.valgfriTekst(cmd.kommentar(), "Kommentar", 255);

        avvikLager.oppdater(avvikId, nyStatus, nyAlvorlighet, nyAnsvarligId, nyOppdragsTekst, lukkesNa);

        if (nyAlvorlighet != eksisterende.alvorlighetsgrad()) {
            avvikLager.leggTilHistorikk(
                    avvikId, aktor.id(), "alvorlighetsgrad",
                    eksisterende.alvorlighetsgrad().dbVerdi(), nyAlvorlighet.dbVerdi(), kommentar);
        }
        if (!Objects.equals(nyOppdragsTekst, eksisterende.oppdragsbeskrivelse())) {
            avvikLager.leggTilHistorikk(
                    avvikId, aktor.id(), "oppdragsbeskrivelse",
                    TekstValidering.kutt(eksisterende.oppdragsbeskrivelse(), 150),
                    nyOppdragsTekst == null ? "(fjernet)" : TekstValidering.kutt(nyOppdragsTekst, 150),
                    kommentar);
        }
        if (!Objects.equals(nyAnsvarligId, eksisterende.ansvarligId())) {
            String gammelNavn = eksisterende.ansvarligNavn() == null ? "Ikke tildelt" : eksisterende.ansvarligNavn();
            avvikLager.leggTilHistorikk(
                    avvikId, aktor.id(), "ansvarlig",
                    gammelNavn, nyAnsvarligNavn == null ? "Ikke tildelt" : nyAnsvarligNavn, kommentar);
        }
        if (nyStatus != eksisterende.status()) {
            avvikLager.leggTilHistorikk(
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
        AvvikOversikt avvik = avvikLager.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));
        krevInnsyn(aktor, avvik);

        Vurderingstype type = Vurderingstype.fraTekst(cmd.vurderingstype());
        if (!type.erTillattFor(aktor.rolle())) {
            throw new TilgangNektetException(
                    "Rollen " + aktor.rolle().visningsnavn()
                            + " kan ikke registrere vurderingstypen «" + type.dbVerdi() + "».");
        }
        String innhold = TekstValidering.krevTekst(cmd.innhold(), "Vurderingstekst", 3, 4000);
        long nyId = avvikLager.leggTilVurdering(avvikId, aktor.id(), type, innhold);

        return avvikLager.hentVurderinger(avvikId).stream()
                .filter(v -> v.id() == nyId)
                .findFirst()
                .orElseThrow();
    }

    @Transactional
    public void arkiverAvvik(BrukerInfo aktor, long avvikId, String kommentar) {
        tilgang.krevTilgang(aktor.rolle(), Handling.ARKIVER_AVVIK);
        avvikLager.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));
        avvikLager.arkiver(avvikId);
        String renKommentar = TekstValidering.valgfriTekst(kommentar, "Kommentar", 255);
        avvikLager.leggTilHistorikk(
                avvikId, aktor.id(), "arkivert", "false", "true",
                renKommentar == null ? "Arkivert som feilregistrering" : renKommentar);
    }
}
