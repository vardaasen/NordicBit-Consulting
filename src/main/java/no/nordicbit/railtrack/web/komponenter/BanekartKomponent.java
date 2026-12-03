package no.nordicbit.railtrack.web.komponenter;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.ClientCallable;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import no.nordicbit.railtrack.avvik.Alvorlighetsgrad;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikOversikt;
import no.nordicbit.railtrack.inspeksjon.InspeksjonStatus;
import no.nordicbit.railtrack.inspeksjon.Inspeksjonsoppdrag;
import no.nordicbit.railtrack.komponent.Komponent;
import no.nordicbit.railtrack.komponent.Omrade;
import tools.jackson.databind.json.JsonMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Domenenært Banekart for Driftskoordinator (og øvrige web-roller):
 * Viser samtlige 15 beskrevne anleggskomponenter på Kartverket Topografisk (NLOD),
 * med tydelig merking for utildelte avvik (!), ansvarlig mannskap og aktive inspeksjonsoppdrag.
 */
public class BanekartKomponent extends Div {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final Consumer<Long> vedKomponentValg;
    private final Consumer<Long> vedOmradeZoom;
    private final FlexLayout zoomBar = new FlexLayout();
    private final Div kartBeholder = new Div();
    private final List<Omrade> omrader;

    private Long aktivtOmradeId = null;
    private String sistePayloadJson = "[]";

    public record KartPunkt(
            long komponentId,
            String kode,
            String navn,
            long omradeId,
            String omradeNavn,
            String kategoriNavn,
            double breddegrad,
            double lengdegrad,
            double kmPosisjon,
            String kmTekst,
            int aapneAvvik,
            int utildelteAvvik,
            int aktiveInspeksjoner,
            String ansvarligeTekst,
            String inspeksjonTekst,
            String versteAlvorlighet,
            String versteEtikett,
            boolean erValgt
    ) {}

    public BanekartKomponent(
            List<Omrade> omrader,
            Consumer<Long> vedKomponentValg,
            Consumer<Long> vedOmradeZoom) {
        this.omrader = omrader;
        this.vedKomponentValg = vedKomponentValg;
        this.vedOmradeZoom = vedOmradeZoom;

        setWidthFull();
        addClassName("rt-banekart-wrap");

        zoomBar.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        zoomBar.addClassName("rt-map-zoombar");
        byggZoomBar();

        kartBeholder.addClassName("rt-map-canvas");
        kartBeholder.setWidthFull();

        add(zoomBar, kartBeholder, lagLegend());
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        UI ui = attachEvent.getUI();
        ui.getPage().addStyleSheet("/vendor/leaflet/leaflet.css");
        ui.getPage().addJavaScript("/vendor/leaflet/leaflet.js");
        ui.getPage().addJavaScript("/vendor/railtrack-map.js");
        sendTilKlient();
    }

    public void oppdater(
            List<Komponent> komponenter,
            List<AvvikOversikt> aapneAvvik,
            List<Inspeksjonsoppdrag> oppdrag,
            Long valgtKomponentId,
            Long filterOmradeId) {
        this.aktivtOmradeId = filterOmradeId;
        byggZoomBar();

        List<Komponent> synlige = komponenter.stream()
                .filter(k -> filterOmradeId == null || k.omradeId() == filterOmradeId)
                .toList();

        List<KartPunkt> punkter = synlige.stream().map(k -> {
            List<AvvikOversikt> kompAvvik = aapneAvvik.stream()
                    .filter(a -> Objects.equals(a.komponentId(), k.id()))
                    .toList();

            int utildelte = (int) kompAvvik.stream()
                    .filter(a -> a.ansvarligId() == null)
                    .count();

            String ansvarlige = kompAvvik.stream()
                    .map(AvvikOversikt::ansvarligNavn)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.joining(", "));

            List<Inspeksjonsoppdrag> aktiveInsp = oppdrag.stream()
                    .filter(o -> o.komponentId() == k.id() && o.status() != InspeksjonStatus.FULLFORT)
                    .toList();

            String inspTekst = aktiveInsp.stream()
                    .map(o -> o.tildeltTilNavn() + " (" + o.status().dbVerdi() + ")")
                    .distinct()
                    .collect(Collectors.joining(", "));

            Alvorlighetsgrad verste = kompAvvik.stream()
                    .map(AvvikOversikt::alvorlighetsgrad)
                    .min(Comparator.comparingInt(Alvorlighetsgrad::prioritetsRang))
                    .orElse(null);

            String alvorKey = verste == null ? "FRISK" : verste.name();
            String alvorEtikett = verste == null ? "Frisk" : verste.dbVerdi();
            String kmTekst = String.format(Locale.forLanguageTag("nb-NO"), "%.1f", k.kmPosisjon());

            return new KartPunkt(
                    k.id(),
                    k.kode(),
                    k.navn(),
                    k.omradeId(),
                    k.omradeNavn(),
                    k.kategoriNavn(),
                    k.breddegrad(),
                    k.lengdegrad(),
                    k.kmPosisjon(),
                    kmTekst,
                    kompAvvik.size(),
                    utildelte,
                    aktiveInsp.size(),
                    ansvarlige,
                    inspTekst,
                    alvorKey,
                    alvorEtikett,
                    Objects.equals(k.id(), valgtKomponentId)
            );
        }).toList();

        this.sistePayloadJson = JSON.writeValueAsString(punkter);
        sendTilKlient();
    }

    public void oppdaterStorrelse() {
        getElement().executeJs("if (window.RailTrackMap) window.RailTrackMap.invalidate($0);", kartBeholder.getElement());
    }

    private void sendTilKlient() {
        String zoomKey = aktivtOmradeId == null ? "ALLE" : "OMR-" + aktivtOmradeId;
        getElement().executeJs(
                "if (window.RailTrackMap) { window.RailTrackMap.render($0, $1, $2, $3); } "
                        + "else { var c=0, t=setInterval(function(){ c++; if(window.RailTrackMap){ clearInterval(t); window.RailTrackMap.render($0,$1,$2,$3);} else if(c>50){clearInterval(t);} }, 100); }",
                kartBeholder.getElement(), sistePayloadJson, getElement(), zoomKey);
    }

    @ClientCallable
    public void velgKomponent(double komponentIdDouble) {
        long komponentId = Math.round(komponentIdDouble);
        vedKomponentValg.accept(komponentId);
    }

    private void byggZoomBar() {
        zoomBar.removeAll();
        zoomBar.add(lagZoomKnapp("Hele nettet (Område 1–3)", aktivtOmradeId == null, () -> vedOmradeZoom.accept(null)));
        for (Omrade o : omrader) {
            String etikett = switch ((int) o.id()) {
                case 1 -> "Område 1 · Øst";
                case 2 -> "Område 2 · Sør-Vest";
                case 3 -> "Område 3 · Nord";
                default -> o.navn();
            };
            zoomBar.add(lagZoomKnapp(etikett, Objects.equals(aktivtOmradeId, o.id()), () -> vedOmradeZoom.accept(o.id())));
        }
    }

    private static Button lagZoomKnapp(String tekst, boolean aktiv, Runnable klikk) {
        Button b = new Button(tekst, e -> klikk.run());
        b.addThemeVariants(ButtonVariant.LUMO_SMALL, aktiv ? ButtonVariant.LUMO_PRIMARY : ButtonVariant.LUMO_CONTRAST);
        return b;
    }

    private static Div lagLegend() {
        Div bar = new Div();
        bar.addClassName("rt-map-legend");
        bar.add(
                lagLegendPunkt("#C5221F", "#C5221F", "■ Kritisk"),
                lagLegendPunkt("#E37400", "#E37400", "▲ Høy"),
                lagLegendPunkt("#005EB8", "#005EB8", "◆ Middels"),
                lagLegendPunkt("#FFFFFF", "#0D652D", "✓ Frisk"),
                lagLegendPunkt("#F59E0B", "#142B49", "! Må tildeles"),
                lagLegendPunkt("#005EB8", "#FFFFFF", "◎ Aktiv inspeksjon")
        );
        Span kilde = new Span("Kartverket Topografisk (NLOD) · 100 % syntetiske anleggsdata");
        kilde.getStyle().set("margin-left", "auto").set("font-size", "0.74rem").set("color", "#64748B");
        bar.add(kilde);
        return bar;
    }

    private static Span lagLegendPunkt(String fyll, String kant, String tekst) {
        Span wrap = new Span();
        wrap.getStyle().set("display", "inline-flex").set("align-items", "center").set("gap", "0.3rem")
                .set("font-size", "0.78rem").set("color", "#202B38").set("font-weight", "600");
        Span dot = new Span();
        dot.getStyle().set("width", "11px").set("height", "11px").set("border-radius", "50%")
                .set("background", fyll).set("border", "2px solid " + kant).set("display", "inline-block");
        wrap.add(dot, new Span(tekst));
        return wrap;
    }
}
