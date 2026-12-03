package no.nordicbit.railtrack.web.komponenter;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikOversikt;
import no.nordicbit.railtrack.avvik.AvvikStatus;
import no.nordicbit.railtrack.web.SecurityHelper;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Visuell 5-kolonners Flyttavle (inspirert av Lean/Kanban — ADR-008).
 * Viser antall og eldste alder som køsignal per kolonne, samt «✓ Godkjent av kvalitet» i Til kontroll.
 */
public class FlyttavleKomponent extends Div {

    private static final List<AvvikStatus> AKTIVE_KOLONNER = List.of(
            AvvikStatus.REGISTRERT,
            AvvikStatus.TILDELT,
            AvvikStatus.UNDER_VURDERING,
            AvvikStatus.UNDER_UTBEDRING,
            AvvikStatus.TIL_KONTROLL
    );

    private final Consumer<Long> vedValg;

    public FlyttavleKomponent(Consumer<Long> vedValg) {
        this.vedValg = vedValg;
        addClassName("rt-flyttavle");
    }

    public void oppdater(List<AvvikOversikt> avvik, Long valgtAvvikId) {
        removeAll();
        for (AvvikStatus status : AKTIVE_KOLONNER) {
            List<AvvikOversikt> iKolonne = avvik.stream()
                    .filter(a -> a.status() == status)
                    .toList();

            Div kol = new Div();
            kol.addClassName("rt-kolonne");

            Div head = new Div();
            head.addClassName("rt-kolonne-head");

            Span tittel = new Span(status.dbVerdi() + " (" + iKolonne.size() + ")");
            tittel.getStyle().set("font-weight", "700").set("color", "#142B49").set("font-size", "0.9rem").set("display", "block");
            head.add(tittel);

            if (!iKolonne.isEmpty()) {
                OffsetDateTime eldste = iKolonne.stream()
                        .map(AvvikOversikt::opprettetTid)
                        .filter(Objects::nonNull)
                        .min(Comparator.naturalOrder())
                        .orElse(null);
                Span alder = new Span("Eldst: " + SecurityHelper.formaterRelativTid(eldste));
                alder.getStyle().set("font-size", "0.75rem").set("color", "#465466");
                head.add(alder);
            }
            kol.add(head);

            if (iKolonne.isEmpty()) {
                Span tom = new Span("Ingen avvik i kø");
                tom.getStyle().set("font-size", "0.8rem").set("color", "#7A8798").set("padding", "0.4rem 0");
                kol.add(tom);
            } else {
                for (AvvikOversikt a : iKolonne) {
                    kol.add(lagKort(a, Objects.equals(a.id(), valgtAvvikId)));
                }
            }
            add(kol);
        }
    }

    private Div lagKort(AvvikOversikt a, boolean erValgt) {
        Div kort = new Div();
        kort.addClassName("rt-kort");
        if (erValgt) {
            kort.addClassName("rt-kort-valgt");
        }

        FlexLayout topp = new FlexLayout();
        topp.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        topp.getStyle().set("gap", "0.25rem").set("align-items", "center");

        Span sev = new Span(a.alvorlighetsgrad().etikettMedSymbol());
        sev.setClassName(SecurityHelper.alvorlighetCssKlasse(a.alvorlighetsgrad()));
        sev.getStyle().set("font-size", "0.72rem").set("padding", "0.1rem 0.45rem");
        topp.add(sev);

        if (a.komponentKode() != null) {
            Span kp = new Span(a.komponentKode());
            kp.addClassName("rt-komp-pill");
            topp.add(kp);
        }

        if (a.status() == AvvikStatus.TIL_KONTROLL && a.godkjentAvKvalitet()) {
            Span ok = new Span("✓ Godkjent av kvalitet");
            ok.addClassName("rt-godkjent-badge");
            topp.add(ok);
        }

        Span tittel = new Span(a.tittel());
        tittel.getStyle().set("font-weight", "600").set("color", "#142B49").set("font-size", "0.86rem").set("line-height", "1.3");

        String ansv = a.ansvarligNavn() == null ? "Ikke tildelt" : a.ansvarligNavn();
        String ved = a.antallVedlegg() > 0 ? " · " + a.antallVedlegg() + " vedlegg" : "";
        Span meta = new Span(a.omradeNavn() + " · " + ansv + ved + " · " + SecurityHelper.formaterRelativTid(a.opprettetTid()));
        meta.getStyle().set("font-size", "0.75rem").set("color", "#465466");

        kort.add(topp, tittel, meta);
        kort.addClickListener(e -> vedValg.accept(a.id()));
        return kort;
    }
}
