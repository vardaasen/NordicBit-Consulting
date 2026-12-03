package no.nordicbit.railtrack.inspeksjon;

import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.BrukerRepository;
import no.nordicbit.railtrack.bruker.Handling;
import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.bruker.TilgangsKontroll;
import no.nordicbit.railtrack.felles.DomeneUnntak.IkkeFunnetException;
import no.nordicbit.railtrack.felles.DomeneUnntak.TilgangNektetException;
import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;
import no.nordicbit.railtrack.felles.TekstValidering;
import no.nordicbit.railtrack.inspeksjon.InspeksjonKommandoer.OppdaterInspeksjonsoppdragKommando;
import no.nordicbit.railtrack.inspeksjon.InspeksjonKommandoer.OpprettInspeksjonsoppdragKommando;
import no.nordicbit.railtrack.komponent.KomponentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class InspeksjonTjeneste {

    private final InspeksjonRepository inspeksjonRepository;
    private final KomponentRepository komponentRepository;
    private final BrukerRepository brukerRepository;
    private final TilgangsKontroll tilgang;

    public InspeksjonTjeneste(
            InspeksjonRepository inspeksjonRepository,
            KomponentRepository komponentRepository,
            BrukerRepository brukerRepository,
            TilgangsKontroll tilgang) {
        this.inspeksjonRepository = inspeksjonRepository;
        this.komponentRepository = komponentRepository;
        this.brukerRepository = brukerRepository;
        this.tilgang = tilgang;
    }

    public List<Inspeksjonsoppdrag> hentOppdrag(BrukerInfo aktor, String statusTekst) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_AVVIK);
        InspeksjonStatus status = (statusTekst == null || statusTekst.isBlank())
                ? null : InspeksjonStatus.fraTekst(statusTekst);
        Long kunForBruker = aktor.rolle() == Rolle.FELTTEKNIKER ? aktor.id() : null;
        return inspeksjonRepository.finnOppdrag(kunForBruker, status);
    }

    @Transactional
    public Inspeksjonsoppdrag opprett(BrukerInfo aktor, OpprettInspeksjonsoppdragKommando cmd) {
        tilgang.krevTilgang(aktor.rolle(), Handling.OPPRETT_INSPEKSJONSOPPDRAG);
        if (cmd == null) {
            throw new ValideringsException("Mangler data for inspeksjonsoppdrag.");
        }
        if (cmd.komponentId() == null || komponentRepository.finnKomponent(cmd.komponentId()).isEmpty()) {
            throw new ValideringsException("Gyldig komponent må velges for inspeksjonsoppdraget.");
        }
        if (cmd.tildeltTilId() == null || brukerRepository.finnMedId(cmd.tildeltTilId()).isEmpty()) {
            throw new ValideringsException("Gyldig ansvarlig må velges for inspeksjonsoppdraget.");
        }
        String tittel = TekstValidering.krevTekst(cmd.tittel(), "Oppdragstittel", 3, 140);
        Oppdragsbeskrivelse beskrivelse = Oppdragsbeskrivelse.fra(cmd.beskrivelse());

        LocalDate planlagtDato = LocalDate.now();
        if (cmd.planlagtDato() != null && !cmd.planlagtDato().isBlank()) {
            try {
                planlagtDato = LocalDate.parse(cmd.planlagtDato().trim());
            } catch (DateTimeParseException ex) {
                throw new ValideringsException("Ugyldig datoformat for planlagt dato (bruk ÅÅÅÅ-MM-DD).");
            }
        }

        long nyId = inspeksjonRepository.opprett(
                cmd.komponentId(), cmd.tildeltTilId(), aktor.id(), tittel, beskrivelse, planlagtDato);
        return inspeksjonRepository.finnMedId(nyId).orElseThrow();
    }

    @Transactional
    public Inspeksjonsoppdrag oppdaterStatus(BrukerInfo aktor, long oppdragId, OppdaterInspeksjonsoppdragKommando cmd) {
        if (!tilgang.harTilgang(aktor.rolle(), Handling.OPPDATER_UTBEDRINGSSTATUS)
                && !tilgang.harTilgang(aktor.rolle(), Handling.OPPRETT_INSPEKSJONSOPPDRAG)) {
            throw new TilgangNektetException("Rollen " + aktor.rolle().visningsnavn() + " kan ikke endre inspeksjonsstatus.");
        }
        if (cmd == null || cmd.status() == null || cmd.status().isBlank()) {
            throw new ValideringsException("Ny status må oppgis.");
        }
        Inspeksjonsoppdrag eksisterende = inspeksjonRepository.finnMedId(oppdragId)
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke inspeksjonsoppdrag med ID " + oppdragId + "."));
        if (aktor.rolle() == Rolle.FELTTEKNIKER && eksisterende.tildeltTilId() != aktor.id()) {
            throw new TilgangNektetException("Du kan kun oppdatere status på egne tildelte inspeksjonsoppdrag.");
        }
        inspeksjonRepository.oppdaterStatus(oppdragId, InspeksjonStatus.fraTekst(cmd.status()));
        return inspeksjonRepository.finnMedId(oppdragId).orElseThrow();
    }
}
