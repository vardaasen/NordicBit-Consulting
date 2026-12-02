package no.nordicbit.railtrack.service;

import no.nordicbit.railtrack.domain.Alvorlighetsgrad;
import no.nordicbit.railtrack.domain.AvvikStatus;
import no.nordicbit.railtrack.domain.DomeneUnntak.IkkeFunnetException;
import no.nordicbit.railtrack.domain.DomeneUnntak.ValideringsException;
import no.nordicbit.railtrack.domain.Handling;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikDetalj;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikFilter;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikOversikt;
import no.nordicbit.railtrack.domain.RailTrackModels.BrukerInfo;
import no.nordicbit.railtrack.domain.RailTrackModels.DuplikatTreff;
import no.nordicbit.railtrack.domain.RailTrackModels.FagligVurdering;
import no.nordicbit.railtrack.domain.RailTrackModels.HistorikkInnslag;
import no.nordicbit.railtrack.domain.RailTrackModels.Kategori;
import no.nordicbit.railtrack.domain.RailTrackModels.Omrade;
import no.nordicbit.railtrack.domain.RailTrackModels.OppdaterAvvikKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OpprettAvvikKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OpprettVurderingKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.StatistikkOversikt;
import no.nordicbit.railtrack.domain.RailTrackModels.StedForslag;
import no.nordicbit.railtrack.domain.Rolle;
import no.nordicbit.railtrack.domain.Vurderingstype;
import no.nordicbit.railtrack.repository.AvvikRepository;
import no.nordicbit.railtrack.repository.BrukerRepository;
import no.nordicbit.railtrack.repository.OppslagRepository;
import no.nordicbit.railtrack.security.TilgangsKontroll;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Dyp domenekjerne for RailTrack: all validering, statusoverganger, RBAC,
 * duplikatsjekk og transaksjonell historikklogging ligger samlet her.
 */
@Service
public class AvvikService {

    private final AvvikRepository avvikRepository;
    private final OppslagRepository oppslagRepository;
    private final BrukerRepository brukerRepository;
    private final TilgangsKontroll tilgang;

    public AvvikService(
            AvvikRepository avvikRepository,
            OppslagRepository oppslagRepository,
            BrukerRepository brukerRepository,
            TilgangsKontroll tilgang) {
        this.avvikRepository = avvikRepository;
        this.oppslagRepository = oppslagRepository;
        this.brukerRepository = brukerRepository;
        this.tilgang = tilgang;
    }

    public List<Omrade> hentOmrader() {
        return oppslagRepository.hentOmrader();
    }

    public List<Kategori> hentKategorier() {
        return oppslagRepository.hentKategorier();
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
        // Serverside dataminimering (UJ-01): Felttekniker ser kun egne ÅPNE innmeldte og tildelte oppdrag (ikke gammelt lukket arkiv).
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
                avvikRepository.hentHistorikk(avvikId));
    }

    public List<HistorikkInnslag> hentHistorikk(BrukerInfo aktor, long avvikId) {
        return hentDetalj(aktor, avvikId).historikk();
    }

    public List<DuplikatTreff> sjekkDuplikater(BrukerInfo aktor, Long omradeId, Long kategoriId, String sted) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_AVVIK);
        if (omradeId == null) {
            throw new ValideringsException("Område må velges før duplikatsjekk.");
        }
        return avvikRepository.finnMuligeDuplikater(omradeId, kategoriId, sted);
    }

    @Transactional
    public AvvikDetalj opprettAvvik(BrukerInfo aktor, OpprettAvvikKommando cmd) {
        tilgang.krevTilgang(aktor.rolle(), Handling.REGISTRER_AVVIK);
        if (cmd == null) {
            throw new ValideringsException("Mangler avviksdata.");
        }
        if (cmd.omradeId() == null || !oppslagRepository.finnesOmrade(cmd.omradeId())) {
            throw new ValideringsException("Gyldig område (Område 1, 2 eller 3) må velges.");
        }
        if (cmd.kategoriId() == null || !oppslagRepository.finnesKategori(cmd.kategoriId())) {
            throw new ValideringsException("Gyldig kategori må velges.");
        }
        String tittel = validerTekst(cmd.tittel(), "Tittel", 3, 140);
        String sted = validerTekst(cmd.sted(), "Sted", 2, 140);
        String beskrivelse = validerTekst(cmd.beskrivelse(), "Beskrivelse", 5, 4000);
        Alvorlighetsgrad alvorlighet = Alvorlighetsgrad.fraTekst(cmd.alvorlighetsgrad());
        String vedleggRef = validerValgfriTekst(cmd.vedleggRef(), "Vedleggsreferanse", 255);

        long nyId = avvikRepository.opprett(
                cmd.omradeId(), cmd.kategoriId(), aktor.id(), tittel, sted, beskrivelse, alvorlighet, vedleggRef);
        avvikRepository.leggTilHistorikk(
                nyId, aktor.id(), "opprettet", null, AvvikStatus.REGISTRERT.dbVerdi(), "Registrert av " + aktor.rolle().visningsnavn());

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

        boolean endrerAlvorlighet = cmd.alvorlighetsgrad() != null && !cmd.alvorlighetsgrad().isBlank();
        boolean endrerAnsvarlig = cmd.ansvarligId() != null || Boolean.TRUE.equals(cmd.fjernAnsvarlig());
        boolean endrerStatus = cmd.status() != null && !cmd.status().isBlank();

        if (!endrerAlvorlighet && !endrerAnsvarlig && !endrerStatus) {
            throw new ValideringsException("Ingen endringer oppgitt.");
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

        avvikRepository.oppdater(avvikId, nyStatus, nyAlvorlighet, nyAnsvarligId, lukkesNa);

        if (nyAlvorlighet != eksisterende.alvorlighetsgrad()) {
            avvikRepository.leggTilHistorikk(
                    avvikId, aktor.id(), "alvorlighetsgrad",
                    eksisterende.alvorlighetsgrad().dbVerdi(), nyAlvorlighet.dbVerdi(), kommentar);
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

    @Transactional
    public void arkiverAvvik(BrukerInfo aktor, long avvikId, String kommentar) {
        tilgang.krevTilgang(aktor.rolle(), Handling.ARKIVER_AVVIK);
        AvvikOversikt eksisterende = avvikRepository.finnMedId(avvikId)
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
