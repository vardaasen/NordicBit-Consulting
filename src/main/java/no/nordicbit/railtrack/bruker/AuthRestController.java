package no.nordicbit.railtrack.bruker;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository contextRepository;
    private final TilgangsKontroll tilgang;

    public AuthRestController(
            AuthenticationManager authenticationManager,
            SecurityContextRepository contextRepository,
            TilgangsKontroll tilgang) {
        this.authenticationManager = authenticationManager;
        this.contextRepository = contextRepository;
        this.tilgang = tilgang;
    }

    public record LoginRequest(String epost, String passord) {}

    public record InnloggetBrukerSvar(
            long id,
            String navn,
            String epost,
            Rolle rolle,
            Driftsmodell driftsmodell
    ) {
        static InnloggetBrukerSvar fra(BrukerInfo info, Driftsmodell modell) {
            return new InnloggetBrukerSvar(info.id(), info.navn(), info.epost(), info.rolle(), modell);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest req,
            HttpServletRequest request,
            HttpServletResponse response) {
        if (req == null || req.epost() == null || req.passord() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("feil", "E-post og passord må fylles ut."));
        }
        try {
            Authentication auth = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(req.epost().trim(), req.passord()));
            // Roter sesjons-ID ved innlogging for å hindre session fixation (NFR-1)
            request.getSession(true);
            request.changeSessionId();

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
            contextRepository.saveContext(context, request, response);

            RailTrackBrukerPrincipal principal = (RailTrackBrukerPrincipal) auth.getPrincipal();
            return ResponseEntity.ok(InnloggetBrukerSvar.fra(principal.tilBrukerInfo(), tilgang.driftsmodell()));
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
    public InnloggetBrukerSvar me(@AuthenticationPrincipal RailTrackBrukerPrincipal principal) {
        return InnloggetBrukerSvar.fra(principal.tilBrukerInfo(), tilgang.driftsmodell());
    }
}
