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
import no.nordicbit.railtrack.bruker.BrukerRepository;
import no.nordicbit.railtrack.bruker.RailTrackBrukerPrincipal;
import no.nordicbit.railtrack.bruker.TilgangsKontroll;
import no.nordicbit.railtrack.inspeksjon.InspeksjonStatus;
import no.nordicbit.railtrack.komponent.KomponentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AvvikRestController {

    private final AvvikTjeneste tjeneste;
    private final KomponentRepository komponentRepository;
    private final BrukerRepository brukerRepository;
    private final TilgangsKontroll tilgang;

    public AvvikRestController(
            AvvikTjeneste tjeneste,
            KomponentRepository komponentRepository,
            BrukerRepository brukerRepository,
            TilgangsKontroll tilgang) {
        this.tjeneste = tjeneste;
        this.komponentRepository = komponentRepository;
        this.brukerRepository = brukerRepository;
        this.tilgang = tilgang;
    }

    @GetMapping("/metadata")
    public Map<String, Object> metadata() {
        return Map.of(
                "omrader", komponentRepository.hentOmrader(),
                "kategorier", komponentRepository.hentKategorier(),
                "komponenter", komponentRepository.hentKomponenter(),
                "brukere", brukerRepository.hentAlleAktive(),
                "stederPerOmrade", tjeneste.hentKjenteStederPerOmrade(),
                "alvorlighetsgrader", Arrays.stream(Alvorlighetsgrad.values()).map(Alvorlighetsgrad::dbVerdi).toList(),
                "statuser", Arrays.stream(AvvikStatus.values()).map(AvvikStatus::dbVerdi).toList(),
                "inspeksjonStatuser", Arrays.stream(InspeksjonStatus.values()).map(InspeksjonStatus::dbVerdi).toList(),
                "vurderingstyper", Arrays.stream(Vurderingstype.values()).map(Vurderingstype::dbVerdi).toList(),
                "driftsmodell", tilgang.driftsmodell().name()
        );
    }

    @GetMapping("/avvik")
    public List<AvvikOversikt> listAvvik(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @RequestParam(required = false) Long omradeId,
            @RequestParam(required = false) Long kategoriId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String alvorlighetsgrad,
            @RequestParam(required = false) String sok,
            @RequestParam(required = false, defaultValue = "alvorlighet") String sortering,
            @RequestParam(required = false) Boolean kunAapne,
            @RequestParam(required = false) Boolean kunUtildelte) {
        AvvikStatus statusEnum = (status == null || status.isBlank()) ? null : AvvikStatus.fraTekst(status);
        Alvorlighetsgrad alvEnum = (alvorlighetsgrad == null || alvorlighetsgrad.isBlank())
                ? null : Alvorlighetsgrad.fraTekst(alvorlighetsgrad);
        return tjeneste.sokAvvik(principal.tilBrukerInfo(),
                new AvvikFilter(omradeId, kategoriId, statusEnum, alvEnum, sok, sortering, null, kunAapne, kunUtildelte));
    }

    @GetMapping("/avvik/duplikater")
    public List<DuplikatTreff> duplikater(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @RequestParam(required = false) Long omradeId,
            @RequestParam(required = false) Long kategoriId,
            @RequestParam(required = false) Long komponentId,
            @RequestParam(required = false) String sted) {
        return tjeneste.sjekkDuplikater(principal.tilBrukerInfo(), omradeId, kategoriId, komponentId, sted);
    }

    @GetMapping("/avvik/{id}")
    public AvvikDetalj hentAvvik(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id) {
        return tjeneste.hentDetalj(principal.tilBrukerInfo(), id);
    }

    @PostMapping("/avvik")
    public ResponseEntity<AvvikDetalj> opprettAvvik(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @RequestBody OpprettAvvikKommando cmd) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tjeneste.opprettAvvik(principal.tilBrukerInfo(), cmd));
    }

    @PatchMapping("/avvik/{id}")
    public AvvikDetalj oppdaterAvvik(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id,
            @RequestBody OppdaterAvvikKommando cmd) {
        return tjeneste.oppdaterAvvik(principal.tilBrukerInfo(), id, cmd);
    }

    @DeleteMapping("/avvik/{id}")
    public ResponseEntity<Void> arkiverAvvik(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id,
            @RequestParam(required = false) String kommentar) {
        tjeneste.arkiverAvvik(principal.tilBrukerInfo(), id, kommentar);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/avvik/{id}/vurderinger")
    public ResponseEntity<FagligVurdering> leggTilVurdering(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id,
            @RequestBody OpprettVurderingKommando cmd) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tjeneste.leggTilVurdering(principal.tilBrukerInfo(), id, cmd));
    }

    @GetMapping("/avvik/{id}/historikk")
    public List<HistorikkInnslag> hentHistorikk(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id) {
        return tjeneste.hentHistorikk(principal.tilBrukerInfo(), id);
    }
}
