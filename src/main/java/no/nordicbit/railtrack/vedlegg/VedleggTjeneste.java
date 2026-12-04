package no.nordicbit.railtrack.vedlegg;

import no.nordicbit.railtrack.avvik.AvvikLager;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikOversikt;
import no.nordicbit.railtrack.avvik.AvvikTjeneste;
import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.Handling;
import no.nordicbit.railtrack.bruker.TilgangsKontroll;
import no.nordicbit.railtrack.felles.DomeneUnntak.IkkeFunnetException;
import no.nordicbit.railtrack.felles.TekstValidering;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VedleggTjeneste {

    private final VedleggLagring lagring;
    private final AvvikLager avvikLager;
    private final TilgangsKontroll tilgang;

    public VedleggTjeneste(VedleggLagring lagring, AvvikLager avvikLager, TilgangsKontroll tilgang) {
        this.lagring = lagring;
        this.avvikLager = avvikLager;
        this.tilgang = tilgang;
    }

    @Transactional
    public VedleggInfo lastOpp(
            BrukerInfo aktor, long avvikId, String originalFilnavn, String innholdstype, byte[] data) {
        tilgang.krevTilgang(aktor.rolle(), Handling.LAST_OPP_VEDLEGG);
        AvvikOversikt avvik = avvikLager.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));
        AvvikTjeneste.krevInnsyn(aktor, avvik);

        VedleggFil fil = VedleggFil.parse(originalFilnavn, innholdstype, data);
        long vedleggId = lagring.lagre(avvikId, aktor.id(), fil);
        avvikLager.leggTilHistorikk(
                avvikId, aktor.id(), "vedlegg", null, TekstValidering.kutt(fil.filnavn(), 150),
                "Lastet opp " + (fil.erPdf() ? "dokument" : "bilde"));

        return lagring.hentForAvvik(avvikId).stream()
                .filter(v -> v.id() == vedleggId)
                .findFirst()
                .orElseThrow();
    }

    public VedleggInnhold hentInnhold(BrukerInfo aktor, long avvikId, long vedleggId) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_AVVIK);
        AvvikOversikt avvik = avvikLager.finnMedId(avvikId)
                .filter(a -> !a.arkivert())
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke avvik med ID " + avvikId + "."));
        AvvikTjeneste.krevInnsyn(aktor, avvik);
        return lagring.hentInnhold(avvikId, vedleggId)
                .orElseThrow(() -> new IkkeFunnetException("Fant ikke vedlegg med ID " + vedleggId + "."));
    }
}
