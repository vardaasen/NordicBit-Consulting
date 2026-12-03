package no.nordicbit.railtrack.security;

import no.nordicbit.railtrack.domain.DomeneUnntak;
import no.nordicbit.railtrack.domain.Handling;
import no.nordicbit.railtrack.domain.Rolle;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Sentralisert serverside RBAC-matrise (O(1)-oppslag) for alle 6 faggrupper i RailTrack.
 */
@Component
public class TilgangsKontroll {

    private final Map<Rolle, Set<Handling>> rettigheter = new EnumMap<>(Rolle.class);

    public TilgangsKontroll() {
        rettigheter.put(Rolle.FELTTEKNIKER, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.REGISTRER_AVVIK,
                Handling.LAST_OPP_VEDLEGG,
                Handling.LEGG_TIL_VURDERING,
                Handling.OPPDATER_ARBEIDSSTATUS
        ));
        rettigheter.put(Rolle.FELTINGENIOR, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.REGISTRER_AVVIK,
                Handling.LAST_OPP_VEDLEGG,
                Handling.OPPRETT_INSPEKSJONSOPPDRAG,
                Handling.LEGG_TIL_VURDERING,
                Handling.OPPDATER_ARBEIDSSTATUS,
                Handling.LUKK_AVVIK
        ));
        rettigheter.put(Rolle.GEOLOG, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.REGISTRER_AVVIK,
                Handling.LAST_OPP_VEDLEGG,
                Handling.LEGG_TIL_VURDERING,
                Handling.OPPDATER_ARBEIDSSTATUS
        ));
        rettigheter.put(Rolle.KVALITETSINGENIOR, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.REGISTRER_AVVIK,
                Handling.LAST_OPP_VEDLEGG,
                Handling.LEGG_TIL_VURDERING,
                Handling.OPPDATER_ARBEIDSSTATUS,
                Handling.SE_STATISTIKK
        ));
        rettigheter.put(Rolle.DRIFTSKOORDINATOR, EnumSet.allOf(Handling.class));
        rettigheter.put(Rolle.LEDELSE, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.SE_STATISTIKK
        ));
    }

    public boolean harTilgang(Rolle rolle, Handling handling) {
        return rolle != null && rettigheter.getOrDefault(rolle, Set.of()).contains(handling);
    }

    public void krevTilgang(Rolle rolle, Handling handling) {
        if (!harTilgang(rolle, handling)) {
            throw new DomeneUnntak.TilgangNektetException(
                    "Rollen " + (rolle != null ? rolle.visningsnavn() : "ukjent")
                            + " har ikke tilgang til denne handlingen (" + handling + ").");
        }
    }
}
