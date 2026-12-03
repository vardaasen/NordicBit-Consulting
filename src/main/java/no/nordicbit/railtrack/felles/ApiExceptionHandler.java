package no.nordicbit.railtrack.felles;

import no.nordicbit.railtrack.felles.DomeneUnntak.IkkeFunnetException;
import no.nordicbit.railtrack.felles.DomeneUnntak.TilgangNektetException;
import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.Map;

/**
 * Sentralisert feilhåndtering for alle REST-kontrollere — returnerer tydelig JSON uten stack traces.
 */
@RestControllerAdvice(basePackages = "no.nordicbit.railtrack")
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ValideringsException.class)
    public ResponseEntity<Map<String, String>> handleValidering(ValideringsException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("feil", ex.getMessage()));
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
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
    public ResponseEntity<Map<String, String>> handleUventet(Exception ex) {
        log.error("Uventet feil i REST API", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("feil", "Det oppsto en intern serverfeil. Prøv igjen senere."));
    }
}
