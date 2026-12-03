package no.nordicbit.railtrack.api;

import no.nordicbit.railtrack.domain.Alvorlighetsgrad;
import no.nordicbit.railtrack.domain.AvvikStatus;
import no.nordicbit.railtrack.domain.DomeneUnntak.ValideringsException;
import no.nordicbit.railtrack.domain.InspeksjonStatus;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikDetalj;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikFilter;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikOversikt;
import no.nordicbit.railtrack.domain.RailTrackModels.DuplikatTreff;
import no.nordicbit.railtrack.domain.RailTrackModels.FagligVurdering;
import no.nordicbit.railtrack.domain.RailTrackModels.HistorikkInnslag;
import no.nordicbit.railtrack.domain.RailTrackModels.Inspeksjonsoppdrag;
import no.nordicbit.railtrack.domain.RailTrackModels.OppdaterAvvikKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OppdaterInspeksjonsoppdragKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OpprettAvvikKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OpprettInspeksjonsoppdragKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.OpprettVurderingKommando;
import no.nordicbit.railtrack.domain.RailTrackModels.StatistikkOversikt;
import no.nordicbit.railtrack.domain.RailTrackModels.VedleggInfo;
import no.nordicbit.railtrack.domain.RailTrackModels.VedleggInnhold;
import no.nordicbit.railtrack.domain.Vurderingstype;
import no.nordicbit.railtrack.security.RailTrackBrukerPrincipal;
import no.nordicbit.railtrack.service.AvvikService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AvvikRestController {

    private final AvvikService service;

    public AvvikRestController(AvvikService service) {
        this.service = service;
    }

    @GetMapping("/metadata")
    public Map<String, Object> metadata() {
        return Map.of(
                "omrader", service.hentOmrader(),
                "kategorier", service.hentKategorier(),
                "komponenter", service.hentKomponenter(),
                "brukere", service.hentAktiveBrukere(),
                "stederPerOmrade", service.hentKjenteStederPerOmrade(),
                "alvorlighetsgrader", Arrays.stream(Alvorlighetsgrad.values()).map(Alvorlighetsgrad::dbVerdi).toList(),
                "statuser", Arrays.stream(AvvikStatus.values()).map(AvvikStatus::dbVerdi).toList(),
                "inspeksjonStatuser", Arrays.stream(InspeksjonStatus.values()).map(InspeksjonStatus::dbVerdi).toList(),
                "vurderingstyper", Arrays.stream(Vurderingstype.values()).map(Vurderingstype::dbVerdi).toList()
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
        return service.sokAvvik(principal.tilBrukerInfo(),
                new AvvikFilter(omradeId, kategoriId, statusEnum, alvEnum, sok, sortering, null, kunAapne, kunUtildelte));
    }

    @GetMapping("/avvik/duplikater")
    public List<DuplikatTreff> duplikater(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @RequestParam(required = false) Long omradeId,
            @RequestParam(required = false) Long kategoriId,
            @RequestParam(required = false) Long komponentId,
            @RequestParam(required = false) String sted) {
        return service.sjekkDuplikater(principal.tilBrukerInfo(), omradeId, kategoriId, komponentId, sted);
    }

    @GetMapping("/avvik/{id}")
    public AvvikDetalj hentAvvik(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id) {
        return service.hentDetalj(principal.tilBrukerInfo(), id);
    }

    @PostMapping("/avvik")
    public ResponseEntity<AvvikDetalj> opprettAvvik(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @RequestBody OpprettAvvikKommando cmd) {
        AvvikDetalj opprettet = service.opprettAvvik(principal.tilBrukerInfo(), cmd);
        return ResponseEntity.status(HttpStatus.CREATED).body(opprettet);
    }

    @PatchMapping("/avvik/{id}")
    public AvvikDetalj oppdaterAvvik(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id,
            @RequestBody OppdaterAvvikKommando cmd) {
        return service.oppdaterAvvik(principal.tilBrukerInfo(), id, cmd);
    }

    @DeleteMapping("/avvik/{id}")
    public ResponseEntity<Void> arkiverAvvik(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id,
            @RequestParam(required = false) String kommentar) {
        service.arkiverAvvik(principal.tilBrukerInfo(), id, kommentar);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/avvik/{id}/vurderinger")
    public ResponseEntity<FagligVurdering> leggTilVurdering(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id,
            @RequestBody OpprettVurderingKommando cmd) {
        FagligVurdering lagret = service.leggTilVurdering(principal.tilBrukerInfo(), id, cmd);
        return ResponseEntity.status(HttpStatus.CREATED).body(lagret);
    }

    @PostMapping(value = "/avvik/{id}/vedlegg", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VedleggInfo> lastOppVedlegg(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id,
            @RequestParam("fil") MultipartFile fil) {
        if (fil == null || fil.isEmpty()) {
            throw new ValideringsException("Velg en fil (JPG, PNG, WebP eller PDF) før opplasting.");
        }
        try {
            VedleggInfo lagret = service.lastOppVedlegg(
                    principal.tilBrukerInfo(),
                    id,
                    fil.getOriginalFilename(),
                    fil.getContentType(),
                    fil.getBytes());
            return ResponseEntity.status(HttpStatus.CREATED).body(lagret);
        } catch (IOException ex) {
            throw new ValideringsException("Kunne ikke lese opplastet fil.");
        }
    }

    @GetMapping("/avvik/{id}/vedlegg/{vedleggId}")
    public ResponseEntity<byte[]> hentVedlegg(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id,
            @PathVariable long vedleggId) {
        VedleggInnhold innhold = service.hentVedleggInnhold(principal.tilBrukerInfo(), id, vedleggId);
        ContentDisposition disposition = ContentDisposition.inline()
                .filename(innhold.info().filnavn(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(innhold.info().innholdstype()))
                .contentLength(innhold.data().length)
                .body(innhold.data());
    }

    @GetMapping("/avvik/{id}/historikk")
    public List<HistorikkInnslag> hentHistorikk(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id) {
        return service.hentHistorikk(principal.tilBrukerInfo(), id);
    }

    @GetMapping("/inspeksjonsoppdrag")
    public List<Inspeksjonsoppdrag> listInspeksjonsoppdrag(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @RequestParam(required = false) String status) {
        return service.hentInspeksjonsoppdrag(principal.tilBrukerInfo(), status);
    }

    @PostMapping("/inspeksjonsoppdrag")
    public ResponseEntity<Inspeksjonsoppdrag> opprettInspeksjonsoppdrag(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @RequestBody OpprettInspeksjonsoppdragKommando cmd) {
        Inspeksjonsoppdrag opprettet = service.opprettInspeksjonsoppdrag(principal.tilBrukerInfo(), cmd);
        return ResponseEntity.status(HttpStatus.CREATED).body(opprettet);
    }

    @PatchMapping("/inspeksjonsoppdrag/{id}")
    public Inspeksjonsoppdrag oppdaterInspeksjonsoppdrag(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id,
            @RequestBody OppdaterInspeksjonsoppdragKommando cmd) {
        return service.oppdaterInspeksjonsoppdragStatus(principal.tilBrukerInfo(), id, cmd);
    }

    @GetMapping("/statistikk")
    public StatistikkOversikt statistikk(@AuthenticationPrincipal RailTrackBrukerPrincipal principal) {
        return service.hentStatistikk(principal.tilBrukerInfo());
    }
}
