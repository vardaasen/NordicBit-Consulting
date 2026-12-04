package no.nordicbit.railtrack.statistikk;

import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.Handling;
import no.nordicbit.railtrack.bruker.TilgangsKontroll;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.OmradeStatistikk;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.StatistikkOversikt;
import org.springframework.stereotype.Service;

@Service
public class StatistikkTjeneste {

    private final StatistikkRepository repository;
    private final TilgangsKontroll tilgang;

    public StatistikkTjeneste(StatistikkRepository repository, TilgangsKontroll tilgang) {
        this.repository = repository;
        this.tilgang = tilgang;
    }

    public StatistikkOversikt hentStatistikk(BrukerInfo aktor) {
        tilgang.krevTilgang(aktor.rolle(), Handling.SE_STATISTIKK);
        var perOmrade = repository.hentStatistikkPerOmrade();
        long aapne = perOmrade.stream().mapToLong(OmradeStatistikk::aapne).sum();
        long kritiske = perOmrade.stream().mapToLong(OmradeStatistikk::kritiskeAapne).sum();
        long lukkede = perOmrade.stream().mapToLong(OmradeStatistikk::lukkede).sum();
        return new StatistikkOversikt(
                aapne,
                kritiske,
                lukkede,
                repository.hentIkkeTildelteAapne(),
                repository.hentTilKontroll(),
                perOmrade,
                repository.hentStatistikkPerStatus(),
                repository.hentStatistikkPerKategori(),
                repository.hentTrendSiste7Dager(),
                repository.hentTrendSiste4Uker(),
                repository.hentTrendSiste12Maaneder(),
                repository.hentSesongPerKategori(),
                repository.hentPeriodeSammenligning());
    }
}
