package no.nordicbit.railtrack.web.komponenter;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.AntallRad;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.MaanedKategoriRad;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.StatistikkOversikt;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Interaktiv 12-måneders sesong- og fagkategorigraf (inline SVG) med klikkbare fag-chips
 * og stiplet årsnormal. Skilt ut som egen gjenbrukbar komponent i web/komponenter/.
 */
public class SesongGrafKomponent extends Div {

    private static final Map<String, String> KATEGORI_FARGER = Map.of(
            "Spor", "#142B49",
            "Signal", "#005EB8",
            "Kontaktledning", "#0D652D",
            "Grunnforhold og ras", "#B06000",
            "Sikkerhet og anlegg", "#6E7B8B"
    );

    private final StatistikkOversikt stats;
    private String valgtKategori = null; // null = Alle fagområder (stablet)
    private final Div sesongGrafHolder = new Div();
    private final FlexLayout filterChips = new FlexLayout();
    private final Paragraph sesongForklaring = new Paragraph();

    public SesongGrafKomponent(StatistikkOversikt stats) {
        this.stats = stats;
        addClassName("rt-card");
        setWidthFull();

        H3 h = new H3("Sesongutvikling siste 12 måneder fordelt på fagområde");
        h.getStyle().set("margin", "0 0 0.25rem 0").set("font-size", "1.08rem");

        sesongForklaring.getStyle().set("margin", "0 0 0.75rem 0").set("font-size", "0.86rem").set("color", "#465466");

        filterChips.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        filterChips.getStyle().set("gap", "0.45rem").set("margin-bottom", "0.85rem");

        sesongGrafHolder.setWidthFull();

        oppdaterVisning();
        add(h, sesongForklaring, filterChips, sesongGrafHolder);
    }

    private void oppdaterVisning() {
        filterChips.removeAll();
        long sumTotalt = stats.perKategori().stream().mapToLong(AntallRad::antall).sum();
        filterChips.add(lagKategoriChip("Alle fagområder (" + sumTotalt + ")", null, "#142B49"));
        for (AntallRad kat : stats.perKategori()) {
            String farge = KATEGORI_FARGER.getOrDefault(kat.navn(), "#005EB8");
            filterChips.add(lagKategoriChip(kat.navn() + " (" + kat.antall() + ")", kat.navn(), farge));
        }

        List<String> maaneder = new ArrayList<>();
        Map<String, Map<String, Long>> perMaaned = new LinkedHashMap<>();
        for (MaanedKategoriRad rad : stats.sesongPerKategori()) {
            if (!perMaaned.containsKey(rad.maanedEtikett())) {
                maaneder.add(rad.maanedEtikett());
                perMaaned.put(rad.maanedEtikett(), new LinkedHashMap<>());
            }
            if (valgtKategori == null || valgtKategori.equals(rad.kategoriNavn())) {
                perMaaned.get(rad.maanedEtikett()).put(rad.kategoriNavn(), rad.antall());
            }
        }

        List<Long> maanedSummer = maaneder.stream()
                .map(m -> perMaaned.get(m).values().stream().mapToLong(Long::longValue).sum())
                .toList();
        double snitt = maanedSummer.stream().mapToLong(Long::longValue).average().orElse(0.0);
        long maksVal = maanedSummer.stream().mapToLong(Long::longValue).max().orElse(4L);
        long yMax = Math.max(4L, ((maksVal + 3) / 4) * 4);

        if (valgtKategori == null) {
            sesongForklaring.setText("Stablede stolper viser hvilke fagområder som driver sesongtoppene (vinter-is, vårsmelting/ras, sommervarme, høststorm). Klikk på et fagområde for å isolere trenden mot eget årsgjennomsnitt ("
                    + String.format(Locale.ROOT, "%.1f/mnd", snitt) + ").");
        } else {
            sesongForklaring.setText("Isolert 12-måneders sesongprofil for «" + valgtKategori
                    + "» — gjennomsnitt " + String.format(Locale.ROOT, "%.1f avvik/mnd", snitt)
                    + ". Klikk «Alle fagområder» for å se helheten igjen.");
        }

        int width = 920;
        int height = 255;
        int padLeft = 38;
        int padRight = 22;
        int padTop = 28;
        int padBottom = 38;
        int plotW = width - padLeft - padRight;
        int plotH = height - padTop - padBottom;

        StringBuilder svg = new StringBuilder();
        svg.append("<div style='width:100%;overflow-x:auto;'>");
        svg.append("<svg viewBox='0 0 ").append(width).append(" ").append(height)
                .append("' width='100%' height='255' preserveAspectRatio='xMidYMid meet' style='display:block;max-width:100%;' role='img' aria-label='12-måneders sesonggraf fordelt på fagområder'>");

        int steg = (int) Math.max(1, yMax / 4);
        for (int i = 0; i <= yMax; i += steg) {
            int y = padTop + plotH - (int) Math.round((i * 1.0 / yMax) * plotH);
            svg.append("<line x1='").append(padLeft).append("' y1='").append(y)
                    .append("' x2='").append(width - padRight).append("' y2='").append(y)
                    .append("' stroke='#E6EBF1' stroke-width='1'/>");
            svg.append("<text x='").append(padLeft - 8).append("' y='").append(y + 4)
                    .append("' text-anchor='end' font-size='11' fill='#465466'>").append(i).append("</text>");
        }

        int n = Math.max(1, maaneder.size());
        double gruppeBredde = plotW / (double) n;
        int stolpeBredde = Math.min(36, (int) (gruppeBredde * 0.56));

        for (int idx = 0; idx < maaneder.size(); idx++) {
            String mnd = maaneder.get(idx);
            Map<String, Long> katVerdier = perMaaned.get(mnd);
            long totalMnd = maanedSummer.get(idx);
            double senter = padLeft + gruppeBredde * idx + gruppeBredde / 2.0;
            int x = (int) Math.round(senter - stolpeBredde / 2.0);

            int gjeldendeY = padTop + plotH;
            for (var entry : katVerdier.entrySet()) {
                long v = entry.getValue();
                if (v <= 0) continue;
                int segH = Math.max(3, (int) Math.round((v * 1.0 / yMax) * plotH));
                gjeldendeY -= segH;
                String farge = KATEGORI_FARGER.getOrDefault(entry.getKey(), "#005EB8");
                svg.append("<rect x='").append(x).append("' y='").append(gjeldendeY)
                        .append("' width='").append(stolpeBredde).append("' height='").append(segH)
                        .append("' rx='2' fill='").append(farge).append("' stroke='#FFFFFF' stroke-width='1'/>");
            }

            if (totalMnd > 0) {
                svg.append("<text x='").append((int) Math.round(senter)).append("' y='").append(Math.max(padTop - 6, gjeldendeY - 5))
                        .append("' text-anchor='middle' font-size='11' font-weight='700' fill='#142B49'>")
                        .append(totalMnd).append("</text>");
            }

            String sikkerMnd = mnd.replaceAll("[^A-Za-zÆØÅæøå]", "");
            svg.append("<text x='").append((int) Math.round(senter)).append("' y='").append(height - 12)
                    .append("' text-anchor='middle' font-size='12' font-weight='600' fill='#202B38'>")
                    .append(sikkerMnd).append("</text>");
        }

        int ySnitt = padTop + plotH - (int) Math.round((snitt / yMax) * plotH);
        svg.append("<line x1='").append(padLeft).append("' y1='").append(ySnitt)
                .append("' x2='").append(width - padRight).append("' y2='").append(ySnitt)
                .append("' stroke='#A50E0E' stroke-width='2' stroke-dasharray='6 4'/>");
        svg.append("<text x='").append(width - padRight).append("' y='").append(Math.max(padTop + 10, ySnitt - 6))
                .append("' text-anchor='end' font-size='11' font-weight='700' fill='#A50E0E'>Årsnormal (")
                .append(String.format(Locale.ROOT, "%.1f", snitt)).append("/mnd)</text>");

        svg.append("</svg></div>");

        sesongGrafHolder.removeAll();
        sesongGrafHolder.add(new Html(svg.toString()));
    }

    private Button lagKategoriChip(String etikett, String kategoriVerdi, String farge) {
        boolean aktiv = (kategoriVerdi == null && valgtKategori == null)
                || (kategoriVerdi != null && kategoriVerdi.equals(valgtKategori));

        Span prikk = new Span();
        prikk.getStyle()
                .set("display", "inline-block")
                .set("width", "9px")
                .set("height", "9px")
                .set("border-radius", "50%")
                .set("background", aktiv ? "#FFFFFF" : farge)
                .set("margin-right", "0.35rem");

        Button chip = new Button(etikett, prikk, e -> {
            valgtKategori = kategoriVerdi;
            oppdaterVisning();
        });
        chip.addThemeVariants(ButtonVariant.LUMO_SMALL);
        if (aktiv) {
            chip.getStyle()
                    .set("background", farge)
                    .set("color", "#FFFFFF")
                    .set("font-weight", "700")
                    .set("border-radius", "999px");
        } else {
            chip.getStyle()
                    .set("background", "#F3F5F7")
                    .set("color", "#142B49")
                    .set("border", "1px solid #C5D0DC")
                    .set("border-radius", "999px");
        }
        return chip;
    }
}
