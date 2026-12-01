package no.nordicbit.railtrack.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import no.nordicbit.railtrack.domain.DomeneUnntak.ValideringsException;
import no.nordicbit.railtrack.domain.RailTrackModels.BrukerInfo;
import no.nordicbit.railtrack.security.RailTrackBrukerPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthRestController {

    public record LoginForesporsel(String epost, String passord) {}

    private final AuthenticationManager authManager;
    private final SecurityContextRepository contextRepo;

    public AuthRestController(AuthenticationManager authManager, SecurityContextRepository contextRepo) {
        this.authManager = authManager;
        this.contextRepo = contextRepo;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginForesporsel body,
            HttpServletRequest request,
            HttpServletResponse response) {
        if (body == null || body.epost() == null || body.epost().isBlank() || body.passord() == null || body.passord().isBlank()) {
            throw new ValideringsException("E-post og passord er påkrevd.");
        }
        try {
            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(body.epost().trim(), body.passord()));
            // Roter sesjons-ID ved innlogging for å hindre session fixation
            request.getSession(true);
            request.changeSessionId();

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
            contextRepo.saveContext(context, request, response);

            RailTrackBrukerPrincipal principal = (RailTrackBrukerPrincipal) auth.getPrincipal();
            return ResponseEntity.ok(principal.tilBrukerInfo());
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("feil", "Ugyldig e-post eller passord."));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public BrukerInfo me(@AuthenticationPrincipal RailTrackBrukerPrincipal principal) {
        return principal.tilBrukerInfo();
    }
}
