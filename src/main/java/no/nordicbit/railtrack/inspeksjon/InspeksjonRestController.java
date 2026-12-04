package no.nordicbit.railtrack.inspeksjon;

import no.nordicbit.railtrack.bruker.RailTrackBrukerPrincipal;
import no.nordicbit.railtrack.inspeksjon.InspeksjonKommandoer.OppdaterInspeksjonsoppdragKommando;
import no.nordicbit.railtrack.inspeksjon.InspeksjonKommandoer.OpprettInspeksjonsoppdragKommando;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inspeksjonsoppdrag")
public class InspeksjonRestController {

    private final InspeksjonTjeneste tjeneste;

    public InspeksjonRestController(InspeksjonTjeneste tjeneste) {
        this.tjeneste = tjeneste;
    }

    @GetMapping
    public List<Inspeksjonsoppdrag> list(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @RequestParam(required = false) String status) {
        return tjeneste.hentOppdrag(principal.tilBrukerInfo(), status);
    }

    @PostMapping
    public ResponseEntity<Inspeksjonsoppdrag> opprett(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @RequestBody OpprettInspeksjonsoppdragKommando cmd) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tjeneste.opprett(principal.tilBrukerInfo(), cmd));
    }

    @PatchMapping("/{id}")
    public Inspeksjonsoppdrag oppdater(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long id,
            @RequestBody OppdaterInspeksjonsoppdragKommando cmd) {
        return tjeneste.oppdaterStatus(principal.tilBrukerInfo(), id, cmd);
    }
}
