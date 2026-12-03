package no.nordicbit.railtrack.api;

import no.nordicbit.railtrack.domain.DomeneUnntak.IkkeFunnetException;
import no.nordicbit.railtrack.domain.DomeneUnntak.TilgangNektetException;
import no.nordicbit.railtrack.domain.DomeneUnntak.ValideringsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.Map;

/**
 * Sentralisert feilhåndtering for REST API — returnerer tydelig JSON uten å eksponere stack traces.
 */
@RestControllerAdvice(basePackages = "no.nordicbit.railtrack.api")
public class ApiExceptionHandler {

    @ExceptionHandler(ValideringsException.class)
    public ResponseEntity<Map<String, String>> handleValidering(ValideringsException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("feil", ex.getMessage()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<Map<String, String>> handleUgyldigForesporsel() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("feil", "Ugyldig eller mangelfull forespørsel."));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleForStorFil() {
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE)
                .body(Map.of("feil", "Filen er for stor. Maksimal tillatt filstørrelse er 5 MB."));
    }

    @ExceptionHandler(TilgangNektetException.class)
    public ResponseEntity<Map<String, String>> handleTilgang(TilgangNektetException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("feil", ex.getMessage()));
    }

    @ExceptionHandler(IkkeFunnetException.class)
    public ResponseEntity<Map<String, String>> handleIkkeFunnet(IkkeFunnetException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("feil", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUventet() {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("feil", "Det oppsto en intern serverfeil. Prøv igjen senere."));
    }
}
