package no.nordicbit.railtrack.web.komponenter;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikOversikt;
import no.nordicbit.railtrack.avvik.AvvikStatus;
import no.nordicbit.railtrack.web.SecurityHelper;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Sorterbar tabellvisning for avvik (komplement til Flyttavla; inkluderer også lukkede ved behov).
 */
public class AvvikTabellKomponent extends Div {

    private final Grid<AvvikOversikt> grid = new Grid<>(AvvikOversikt.class, false);
    private final Div tomTilstand = new Div();

    public AvvikTabellKomponent(Consumer<Long> vedValg) {
        setWidthFull();

        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setWidthFull();
        grid.setMinHeight("360px");

        grid.addComponentColumn(a -> {
            Span badge = new Span(a.alvorlighetsgrad().etikettMedSymbol());
            badge.setClassName(SecurityHelper.alvorlighetCssKlasse(a.alvorlighetsgrad()));
            return badge;
        }).setHeader("Alvorlighet")
                .setComparator(Comparator.comparingInt(a -> a.alvorlighetsgrad().ordinal()))
                .setSortable(true).setAutoWidth(true).setFlexGrow(0);

        grid.addComponentColumn(a -> {
            Div boks = new Div();
            HorizontalLayout rad = new HorizontalLayout();
            rad.setSpacing(true);
            rad.setPadding(false);
            rad.setAlignItems(FlexComponent.Alignment.CENTER);
            if (a.komponentKode() != null) {
                Span kp = new Span(a.komponentKode());
                kp.addClassName("rt-komp-pill");
                rad.add(kp);
            }
            Span t = new Span(a.tittel());
            t.getStyle().set("font-weight", "600").set("color", "#142B49");
            rad.add(t);
            if (a.antallVedlegg() > 0) {
                Span v = new Span(a.antallVedlegg() + " vedlegg");
                v.setClassName("rt-badge rt-sev-middels");
                v.getStyle().set("font-size", "0.72rem");
                rad.add(v);
            }
            if (a.status() == AvvikStatus.TIL_KONTROLL && a.godkjentAvKvalitet()) {
                Span ok = new Span("✓ Godkjent");
                ok.addClassName("rt-godkjent-badge");
                rad.add(ok);
            }
            String komp = a.komponentNavn() != null ? a.komponentNavn() + " · " : "";
            Span sub = new Span(komp + a.sted() + " · " + a.omradeNavn() + " · " + a.kategoriNavn());
            sub.getStyle().set("font-size", "0.82rem").set("color", "#465466").set("display", "block");
            boks.add(rad, sub);
            return boks;
        }).setHeader("Avvik og komponent")
                .setComparator(Comparator.comparing(AvvikOversikt::tittel, String.CASE_INSENSITIVE_ORDER))
                .setSortable(true).setFlexGrow(2);

        grid.addComponentColumn(a -> {
            Span pill = new Span(a.status().dbVerdi());
            pill.setClassName("rt-badge rt-status-pill");
            return pill;
        }).setHeader("Status")
                .setComparator(Comparator.comparingInt(a -> a.status().ordinal()))
                .setSortable(true).setAutoWidth(true).setFlexGrow(0);

        grid.addColumn(a -> a.ansvarligNavn() == null ? "Ikke tildelt" : a.ansvarligNavn())
                .setHeader("Ansvarlig")
                .setComparator(Comparator.comparing(
                        a -> a.ansvarligNavn() == null ? "" : a.ansvarligNavn(), String.CASE_INSENSITIVE_ORDER))
                .setSortable(true).setAutoWidth(true);

        grid.addColumn(a -> SecurityHelper.formaterRelativTid(a.opprettetTid()))
                .setHeader("Meldt")
                .setComparator(Comparator.comparing(AvvikOversikt::opprettetTid))
                .setSortable(true).setAutoWidth(true);

        grid.addItemClickListener(e -> vedValg.accept(e.getItem().id()));

        tomTilstand.addClassName("rt-info-banner");
        tomTilstand.setText("Ingen avvik samsvarer med gjeldende filter.");
        tomTilstand.setVisible(false);

        add(tomTilstand, grid);
    }

    public void oppdater(List<AvvikOversikt> treff) {
        grid.setItems(treff);
        tomTilstand.setVisible(treff.isEmpty());
        grid.setVisible(!treff.isEmpty());
    }
}
