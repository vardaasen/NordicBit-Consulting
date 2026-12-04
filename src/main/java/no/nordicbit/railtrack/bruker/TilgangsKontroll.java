package no.nordicbit.railtrack.bruker;

import no.nordicbit.railtrack.felles.DomeneUnntak.TilgangNektetException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Sentralisert serverside RBAC-matrise (O(1)-oppslag) styrt av valgt {@link Driftsmodell} (Strategy Pattern).
 * Begge strategiene er forhåndskonfigurert og kan byttes via miljøvariabelen {@code RAILTRACK_DRIFTSMODELL}
 * eller live av Driftskoordinator uten kodeendring.
 */
@Component
public class TilgangsKontroll {

    private volatile Driftsmodell driftsmodell;
    private final Map<Driftsmodell, Map<Rolle, Set<Handling>>> strategier = new EnumMap<>(Driftsmodell.class);

    public TilgangsKontroll(
            @Value("${railtrack.driftsmodell:KOORDINATOR_STYRT}") Driftsmodell driftsmodell) {
        this.driftsmodell = driftsmodell == null ? Driftsmodell.KOORDINATOR_STYRT : driftsmodell;
        strategier.put(Driftsmodell.KOORDINATOR_STYRT, byggMatrise(Driftsmodell.KOORDINATOR_STYRT));
        strategier.put(Driftsmodell.FELTINGENIOR_UTVIDET, byggMatrise(Driftsmodell.FELTINGENIOR_UTVIDET));
    }

    private static Map<Rolle, Set<Handling>> byggMatrise(Driftsmodell modell) {
        Map<Rolle, Set<Handling>> map = new EnumMap<>(Rolle.class);

        map.put(Rolle.FELTTEKNIKER, EnumSet.of(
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
        if (modell == Driftsmodell.FELTINGENIOR_UTVIDET) {
            feltingenior.add(Handling.OPPRETT_INSPEKSJONSOPPDRAG);
            feltingenior.add(Handling.TILDEL_OG_PRIORITER);
            feltingenior.add(Handling.LUKK_AVVIK);
        }
        map.put(Rolle.FELTINGENIOR, feltingenior);

        map.put(Rolle.GEOLOG, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.REGISTRER_AVVIK,
                Handling.LAST_OPP_VEDLEGG,
                Handling.LEGG_TIL_VURDERING,
                Handling.OPPDATER_VURDERINGSSTATUS
        ));

        map.put(Rolle.KVALITETSINGENIOR, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.REGISTRER_AVVIK,
                Handling.LAST_OPP_VEDLEGG,
                Handling.LEGG_TIL_VURDERING,
                Handling.RETURNER_FRA_KONTROLL,
                Handling.SE_STATISTIKK
        ));

        map.put(Rolle.DRIFTSKOORDINATOR, EnumSet.allOf(Handling.class));

        map.put(Rolle.LEDELSE, EnumSet.of(
                Handling.SE_AVVIK,
                Handling.SE_STATISTIKK
        ));

        return map;
    }

    public Driftsmodell driftsmodell() {
        return driftsmodell;
    }

    /**
     * Lar Driftskoordinator bytte mellom driftsmodellene uten omstart eller kodeendring (demo & drift).
     */
    public void byttDriftsmodell(BrukerInfo aktor, Driftsmodell nyModell) {
        if (aktor == null || aktor.rolle() != Rolle.DRIFTSKOORDINATOR) {
            throw new TilgangNektetException("Kun Driftskoordinator kan endre aktiv driftsmodell.");
        }
        if (nyModell != null) {
            this.driftsmodell = nyModell;
        }
    }

    public boolean harTilgang(Rolle rolle, Handling handling) {
        if (rolle == null) {
            return false;
        }
        Map<Rolle, Set<Handling>> aktiv = strategier.get(driftsmodell);
        return aktiv != null && aktiv.getOrDefault(rolle, Set.of()).contains(handling);
    }

    public void krevTilgang(Rolle rolle, Handling handling) {
        if (!harTilgang(rolle, handling)) {
            throw new TilgangNektetException(
                    "Rollen " + (rolle != null ? rolle.visningsnavn() : "ukjent")
                            + " har ikke tilgang til denne handlingen.");
        }
    }
}
