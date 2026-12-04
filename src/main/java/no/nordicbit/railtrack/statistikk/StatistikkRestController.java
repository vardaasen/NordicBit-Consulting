package no.nordicbit.railtrack.statistikk;

import no.nordicbit.railtrack.bruker.RailTrackBrukerPrincipal;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.StatistikkOversikt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistikk")
public class StatistikkRestController {

    private final StatistikkTjeneste tjeneste;

    public StatistikkRestController(StatistikkTjeneste tjeneste) {
        this.tjeneste = tjeneste;
    }

    @GetMapping
    public StatistikkOversikt hent(@AuthenticationPrincipal RailTrackBrukerPrincipal principal) {
        return tjeneste.hentStatistikk(principal.tilBrukerInfo());
    }
}
