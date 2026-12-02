package no.nordicbit.railtrack.web;

import com.vaadin.flow.spring.security.AuthenticationContext;
import no.nordicbit.railtrack.domain.Alvorlighetsgrad;
import no.nordicbit.railtrack.domain.Handling;
import no.nordicbit.railtrack.domain.RailTrackModels.BrukerInfo;
import no.nordicbit.railtrack.security.RailTrackBrukerPrincipal;
import no.nordicbit.railtrack.security.TilgangsKontroll;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Component
public class SecurityHelper {

    private static final DateTimeFormatter TID_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.of("Europe/Oslo"));

    private final AuthenticationContext authContext;
    private final TilgangsKontroll tilgang;

    public SecurityHelper(AuthenticationContext authContext, TilgangsKontroll tilgang) {
        this.authContext = authContext;
        this.tilgang = tilgang;
    }

    public Optional<RailTrackBrukerPrincipal> hentPrincipal() {
        return authContext.getAuthenticatedUser(RailTrackBrukerPrincipal.class);
    }

    public BrukerInfo krevBruker() {
        return hentPrincipal()
                .map(RailTrackBrukerPrincipal::tilBrukerInfo)
                .orElseThrow(() -> new IllegalStateException("Ingen innlogget bruker funnet."));
    }

    public boolean harTilgang(Handling handling) {
        return hentPrincipal()
                .map(p -> tilgang.harTilgang(p.rolle(), handling))
                .orElse(false);
    }

    public void loggUt() {
        authContext.logout();
    }

    public static String formaterTid(OffsetDateTime tid) {
        return tid == null ? "—" : TID_FORMAT.format(tid);
    }

    public static String formaterRelativTid(OffsetDateTime tid) {
        if (tid == null) {
            return "—";
        }
        Duration d = Duration.between(tid, OffsetDateTime.now());
        long min = Math.max(0, d.toMinutes());
        if (min < 2) {
            return "Akkurat nå";
        }
        if (min < 60) {
            return min + " min siden";
        }
        long timer = d.toHours();
        if (timer < 24) {
            return timer + " t siden";
        }
        long dager = d.toDays();
        return dager + (dager == 1 ? " dag siden" : " d siden");
    }

    public static String alvorlighetCssKlasse(Alvorlighetsgrad grad) {
        if (grad == null) {
            return "rt-badge rt-status-pill";
        }
        return switch (grad) {
            case KRITISK -> "rt-badge rt-sev-kritisk";
            case HOY -> "rt-badge rt-sev-hoy";
            case MIDDELS -> "rt-badge rt-sev-middels";
            case LAV -> "rt-badge rt-sev-lav";
        };
    }
}
