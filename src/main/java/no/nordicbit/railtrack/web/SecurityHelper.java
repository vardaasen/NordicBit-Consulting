package no.nordicbit.railtrack.web;

import com.vaadin.flow.spring.security.AuthenticationContext;
import no.nordicbit.railtrack.avvik.Alvorlighetsgrad;
import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.Driftsmodell;
import no.nordicbit.railtrack.bruker.Handling;
import no.nordicbit.railtrack.bruker.RailTrackBrukerPrincipal;
import no.nordicbit.railtrack.bruker.TilgangsKontroll;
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

    public Optional<BrukerInfo> innloggetBruker() {
        return authContext.getAuthenticatedUser(RailTrackBrukerPrincipal.class)
                .map(RailTrackBrukerPrincipal::tilBrukerInfo);
    }

    public BrukerInfo krevBruker() {
        return innloggetBruker().orElseThrow(() -> new IllegalStateException("Ingen innlogget bruker."));
    }

    public boolean harTilgang(Handling handling) {
        return innloggetBruker()
                .map(b -> tilgang.harTilgang(b.rolle(), handling))
                .orElse(false);
    }

    public TilgangsKontroll tilgangsKontroll() {
        return tilgang;
    }

    public Driftsmodell driftsmodell() {
        return tilgang.driftsmodell();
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
        long minutter = Math.max(0, d.toMinutes());
        if (minutter < 60) {
            return minutter <= 1 ? "nå nettopp" : minutter + " min siden";
        }
        long timer = d.toHours();
        if (timer < 24) {
            return timer + " t siden";
        }
        long dager = d.toDays();
        if (dager < 14) {
            return dager + (dager == 1 ? " dag siden" : " dager siden");
        }
        return TID_FORMAT.format(tid);
    }

    public static String alvorlighetCssKlasse(Alvorlighetsgrad grad) {
        return switch (grad) {
            case KRITISK -> "rt-badge rt-sev-kritisk";
            case HOY -> "rt-badge rt-sev-hoy";
            case MIDDELS -> "rt-badge rt-sev-middels";
            case LAV -> "rt-badge rt-sev-lav";
        };
    }

    public static String formaterBytes(int bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return String.format(java.util.Locale.forLanguageTag("nb-NO"), "%.1f KB", bytes / 1024.0);
        }
        return String.format(java.util.Locale.forLanguageTag("nb-NO"), "%.1f MB", bytes / (1024.0 * 1024.0));
    }
}
