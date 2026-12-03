package no.nordicbit.railtrack.vedlegg;

import no.nordicbit.railtrack.bruker.RailTrackBrukerPrincipal;
import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/avvik/{avvikId}/vedlegg")
public class VedleggRestController {

    private final VedleggTjeneste tjeneste;

    public VedleggRestController(VedleggTjeneste tjeneste) {
        this.tjeneste = tjeneste;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VedleggInfo> lastOpp(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long avvikId,
            @RequestParam("fil") MultipartFile fil) {
        if (fil == null || fil.isEmpty()) {
            throw new ValideringsException("Velg en fil (JPG, PNG, WebP eller PDF) før opplasting.");
        }
        try {
            VedleggInfo lagret = tjeneste.lastOpp(
                    principal.tilBrukerInfo(),
                    avvikId,
                    fil.getOriginalFilename(),
                    fil.getContentType(),
                    fil.getBytes());
            return ResponseEntity.status(HttpStatus.CREATED).body(lagret);
        } catch (IOException ex) {
            throw new ValideringsException("Kunne ikke lese opplastet fil.");
        }
    }

    @GetMapping("/{vedleggId}")
    public ResponseEntity<byte[]> hent(
            @AuthenticationPrincipal RailTrackBrukerPrincipal principal,
            @PathVariable long avvikId,
            @PathVariable long vedleggId) {
        VedleggInnhold innhold = tjeneste.hentInnhold(principal.tilBrukerInfo(), avvikId, vedleggId);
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
}
