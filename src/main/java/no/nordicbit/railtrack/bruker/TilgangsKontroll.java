package no.nordicbit.railtrack.bruker;

import no.nordicbit.railtrack.felles.DomeneUnntak.TilgangNektetException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Sentralisert serverside RBAC-matrise (O(1)-oppslag) styrt av valgt {@link Driftsmodell}.
 * Alle lag (REST API, domenetjenester og Vaadin UI) spør denne policyen — aldri hardkodede rollesjekker.
 */
@Component
public class TilgangsKontroll {

    private final Driftsmodell driftsmodell;
    private final Map<Rolle, Set<Handling>> rettigheter = new EnumMap<>(Rolle.class);

    public TilgangsKontroll(
            @Value("${railtrack.driftsmodell:KOORDINATOR_STYRT}") Driftsmodell driftsmodell) {
        this.driftsmodell = driftsmodell == null ? Driftsmodell.KOORDINATOR_STYRT : driftsmodell;

        rettigheter.put(Rolle.FELTTEKNIKER, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.REGISTRER_AVVIK,
                Handling.LAST_OPP_VEDLEGG,
                Handling.LEGG_TIL_VURDERING,
                Handling.OPPDATER_UTBEDRINGSSTATUS
        ));

        EnumSet<Handling> feltingenior = EnumSet.of(
                Handling.SE_AVVIK,
                Handling.REGISTRER_AVVIK,
                Handling.LAST_OPP_VEDLEGG,
                Handling.LEGG_TIL_VURDERING,
                Handling.SKRIV_OPPDRAGSBESKRIVELSE,
                Handling.OPPDATER_VURDERINGSSTATUS,
                Handling.OPPDATER_UTBEDRINGSSTATUS
        );
        if (this.driftsmodell == Driftsmodell.FELTINGENIOR_UTVIDET) {
            feltingenior.add(Handling.OPPRETT_INSPEKSJONSOPPDRAG);
            feltingenior.add(Handling.TILDEL_OG_PRIORITER);
            feltingenior.add(Handling.LUKK_AVVIK);
        }
        rettigheter.put(Rolle.FELTINGENIOR, feltingenior);

        rettigheter.put(Rolle.GEOLOG, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.REGISTRER_AVVIK,
                Handling.LAST_OPP_VEDLEGG,
                Handling.LEGG_TIL_VURDERING,
                Handling.OPPDATER_VURDERINGSSTATUS
        ));

        rettigheter.put(Rolle.KVALITETSINGENIOR, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.REGISTRER_AVVIK,
                Handling.LAST_OPP_VEDLEGG,
                Handling.LEGG_TIL_VURDERING,
                Handling.RETURNER_FRA_KONTROLL,
                Handling.SE_STATISTIKK
        ));

        rettigheter.put(Rolle.DRIFTSKOORDINATOR, EnumSet.allOf(Handling.class));

        rettigheter.put(Rolle.LEDELSE, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.SE_STATISTIKK
        ));
    }

    public Driftsmodell driftsmodell() {
        return driftsmodell;
    }

    public boolean harTilgang(Rolle rolle, Handling handling) {
        return rolle != null && rettigheter.getOrDefault(rolle, Set.of()).contains(handling);
    }

    public void krevTilgang(Rolle rolle, Handling handling) {
        if (!harTilgang(rolle, handling)) {
            throw new TilgangNektetException(
                    "Rollen " + (rolle != null ? rolle.visningsnavn() : "ukjent")
                            + " har ikke tilgang til denne handlingen.");
        }
    }
}
