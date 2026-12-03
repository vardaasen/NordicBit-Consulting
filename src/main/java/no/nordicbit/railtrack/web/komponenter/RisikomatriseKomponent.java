package no.nordicbit.railtrack.web.komponenter;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import no.nordicbit.railtrack.avvik.Alvorlighetsgrad;

import java.util.EnumMap;
import java.util.Map;

/**
 * 3×3 risikomatrise (Konsekvens for sikkerhet/togdrift × Sannsynlighet) som
 * forklarer og forankrer skillet mellom Kritisk, Høy, Middels og Lav.
 * Kan vises både som referansekort med live telling i Ledelsesoversikten og
 * kompakt inne i vurderings-/innmeldingsflater.
 */
public class RisikomatriseKomponent extends Div {

    public RisikomatriseKomponent(Map<Alvorlighetsgrad, Long> antallPerGrad, boolean kompakt) {
        setWidthFull();
        getStyle().set("box-sizing", "border-box");

        if (!kompakt) {
            addClassName("rt-card");
            H3 h = new H3("Risikomatrise — kriterier for alvorlighetsgrad");
            h.getStyle().set("margin", "0 0 0.2rem 0").set("font-size", "1.05rem").set("color", "#142B49");

            Paragraph p = new Paragraph("Alvorlighetsgrad avgjøres av kombinasjonen mellom konsekvens for sikkerhet/togdrift og sannsynlighet for feil eller forverring.");
            p.getStyle().set("margin", "0 0 0.75rem 0").set("font-size", "0.84rem").set("color", "#465466");
            add(h, p);
        }

        // 3×3 matrise-rutenett (4 kolonner: akse-etikett + 3 sannsynlighetsnivåer)
        Div grid = new Div();
        grid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "minmax(108px, 1.15fr) repeat(3, 1fr)")
                .set("gap", "4px")
                .set("width", "100%")
                .set("font-size", kompakt ? "0.75rem" : "0.79rem");

        grid.add(
                lagAkseHjørne("Konsekvens ↓ / Sannsynlighet →"),
                lagKolonneHode("Lav sannsynlighet"),
                lagKolonneHode("Middels sannsynlighet"),
                lagKolonneHode("Høy sannsynlighet")
        );

        // Rad 1: Alvorlig konsekvens
        grid.add(
                lagRadHode("Alvorlig", "Liv/helse, avsporing, trafikkstans"),
                lagCelle(Alvorlighetsgrad.HOY, "▲ Høy", "#FEF3E0", "#9A4D00", "#E37400"),
                lagCelle(Alvorlighetsgrad.KRITISK, "■ Kritisk", "#FCE8E6", "#A50E0E", "#C5221F"),
                lagCelle(Alvorlighetsgrad.KRITISK, "■ Kritisk", "#FCE8E6", "#A50E0E", "#C5221F")
        );

        // Rad 2: Moderat konsekvens
        grid.add(
                lagRadHode("Moderat", "Redusert sikkerhetsmargin / forsinkelse"),
                lagCelle(Alvorlighetsgrad.MIDDELS, "◆ Middels", "#E8F2FC", "#00468B", "#005EB8"),
                lagCelle(Alvorlighetsgrad.HOY, "▲ Høy", "#FEF3E0", "#9A4D00", "#E37400"),
                lagCelle(Alvorlighetsgrad.KRITISK, "■ Kritisk", "#FCE8E6", "#A50E0E", "#C5221F")
        );

        // Rad 3: Begrenset konsekvens
        grid.add(
                lagRadHode("Begrenset", "Lokal slitasje uten trafikkfare"),
                lagCelle(Alvorlighetsgrad.LAV, "● Lav", "#E6F4EA", "#0D652D", "#1E8E3E"),
                lagCelle(Alvorlighetsgrad.MIDDELS, "◆ Middels", "#E8F2FC", "#00468B", "#005EB8"),
                lagCelle(Alvorlighetsgrad.HOY, "▲ Høy", "#FEF3E0", "#9A4D00", "#E37400")
        );

        add(grid);

        // 4 presise definisjoner (viser eksakt forskjell på Kritisk vs Høy og Middels vs Lav)
        Map<Alvorlighetsgrad, Long> telling = antallPerGrad != null
                ? antallPerGrad
                : new EnumMap<>(Alvorlighetsgrad.class);

        Div nokkel = new Div();
        nokkel.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", kompakt ? "1fr" : "repeat(auto-fit, minmax(220px, 1fr))")
                .set("gap", "0.4rem")
                .set("margin-top", "0.7rem");

        nokkel.add(
                lagForklaringRad("■ Kritisk", "#C5221F", "#FCE8E6",
                        "Strakstiltak / trafikkpåvirkning: akutt sikkerhetsrisiko eller stans.",
                        antallPerGrad != null ? telling.getOrDefault(Alvorlighetsgrad.KRITISK, 0L) : null),
                lagForklaringRad("▲ Høy", "#E37400", "#FEF3E0",
                        "Prioritert innen 24–48 t: redusert margin eller alvorlig feil uten akutt fare.",
                        antallPerGrad != null ? telling.getOrDefault(Alvorlighetsgrad.HOY, 0L) : null),
                lagForklaringRad("◆ Middels", "#005EB8", "#E8F2FC",
                        "Planlagt i driftsplan: lokal feil eller slitasje som kan forverres over tid.",
                        antallPerGrad != null ? telling.getOrDefault(Alvorlighetsgrad.MIDDELS, 0L) : null),
                lagForklaringRad("● Lav", "#1E8E3E", "#E6F4EA",
                        "Neste rutinevedlikehold: mindre avvik uten trafikk- eller sikkerhetsfølger.",
                        antallPerGrad != null ? telling.getOrDefault(Alvorlighetsgrad.LAV, 0L) : null)
        );

        add(nokkel);
    }

    private static Div lagAkseHjørne(String tekst) {
        Div d = new Div(new Span(tekst));
        d.getStyle()
                .set("background", "#F1F5F9")
                .set("color", "#465466")
                .set("font-weight", "700")
                .set("font-size", "0.71rem")
                .set("padding", "0.35rem 0.45rem")
                .set("border-radius", "6px")
                .set("display", "flex")
                .set("align-items", "center");
        return d;
    }

    private static Div lagKolonneHode(String tekst) {
        Div d = new Div(new Span(tekst));
        d.getStyle()
                .set("background", "#142B49")
                .set("color", "#FFFFFF")
                .set("font-weight", "700")
                .set("font-size", "0.73rem")
                .set("padding", "0.35rem 0.4rem")
                .set("border-radius", "6px")
                .set("text-align", "center")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center");
        return d;
    }

    private static Div lagRadHode(String tittel, String under) {
        Div d = new Div();
        d.getStyle()
                .set("background", "#F8FAFC")
                .set("border", "1px solid #E2E8F0")
                .set("border-radius", "6px")
                .set("padding", "0.35rem 0.45rem")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("justify-content", "center");
        Span t = new Span(tittel);
        t.getStyle().set("font-weight", "700").set("color", "#142B49").set("line-height", "1.2");
        Span u = new Span(under);
        u.getStyle().set("font-size", "0.69rem").set("color", "#5F6B7A").set("line-height", "1.2");
        d.add(t, u);
        return d;
    }

    private static Div lagCelle(Alvorlighetsgrad grad, String etikett, String bg, String fg, String ramme) {
        Div d = new Div(new Span(etikett));
        d.setTitle(grad.dbVerdi() + " alvorlighetsgrad");
        d.getStyle()
                .set("background", bg)
                .set("color", fg)
                .set("border", "1.5px solid " + ramme)
                .set("border-radius", "6px")
                .set("font-weight", "800")
                .set("padding", "0.45rem 0.35rem")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("text-align", "center");
        return d;
    }

    private static Div lagForklaringRad(String merke, String farge, String bg, String beskrivelse, Long antall) {
        Div rad = new Div();
        rad.getStyle()
                .set("background", "#F8FAFC")
                .set("border", "1px solid #E6EBF1")
                .set("border-left", "4px solid " + farge)
                .set("border-radius", "6px")
                .set("padding", "0.38rem 0.55rem")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "0.15rem");

        Div topp = new Div();
        topp.getStyle()
                .set("display", "flex")
                .set("justify-content", "space-between")
                .set("align-items", "center")
                .set("gap", "0.4rem");

        Span badge = new Span(merke);
        badge.getStyle()
                .set("font-weight", "800")
                .set("font-size", "0.78rem")
                .set("color", farge)
                .set("background", bg)
                .set("padding", "0.1rem 0.45rem")
                .set("border-radius", "999px");
        topp.add(badge);

        if (antall != null) {
            Span count = new Span(antall + " åpne");
            count.getStyle().set("font-size", "0.76rem").set("font-weight", "700").set("color", "#142B49");
            topp.add(count);
        }

        Span desc = new Span(beskrivelse);
        desc.getStyle().set("font-size", "0.76rem").set("color", "#334155").set("line-height", "1.3");

        rad.add(topp, desc);
        return rad;
    }
}
