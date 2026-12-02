package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.RouterLink;
import jakarta.annotation.security.PermitAll;
import no.nordicbit.railtrack.domain.Handling;
import no.nordicbit.railtrack.domain.Rolle;

import java.util.Map;

@PermitAll
public class MainLayout extends AppLayout {

    public MainLayout(SecurityHelper securityHelper) {
        setPrimarySection(Section.NAVBAR);
        lagToppbar(securityHelper);
        lagMeny(securityHelper);
    }

    private void lagToppbar(SecurityHelper securityHelper) {
        DrawerToggle toggle = new DrawerToggle();
        toggle.getStyle().set("color", "#FFFFFF");
        toggle.setAriaLabel("Åpne eller lukk navigasjonsmeny");

        H1 merke = new H1("RailTrack");
        merke.getStyle()
                .set("font-size", "1.2rem")
                .set("margin", "0")
                .set("color", "#FFFFFF");

        Span undertittel = new Span("Teknisk avvikshåndtering • Område 1–3");
        undertittel.getStyle()
                .set("font-size", "0.85rem")
                .set("opacity", "0.85")
                .set("color", "#E8F2FC");

        HorizontalLayout venstre = new HorizontalLayout(toggle, merke, undertittel);
        venstre.setAlignItems(FlexComponent.Alignment.CENTER);
        venstre.setSpacing(true);

        HorizontalLayout hoyre = new HorizontalLayout();
        hoyre.setAlignItems(FlexComponent.Alignment.CENTER);
        hoyre.setSpacing(true);

        securityHelper.hentPrincipal().ifPresent(bruker -> {
            Span navn = new Span(bruker.navn());
            navn.getStyle().set("font-weight", "600").set("color", "#FFFFFF");

            Span rolleBadge = new Span(bruker.rolle().visningsnavn());
            rolleBadge.getStyle()
                    .set("background", "#005EB8")
                    .set("color", "#FFFFFF")
                    .set("padding", "0.2rem 0.65rem")
                    .set("border-radius", "999px")
                    .set("font-size", "0.8rem")
                    .set("font-weight", "600");

            Button loggUt = new Button("Logg ut", e -> securityHelper.loggUt());
            loggUt.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            loggUt.getStyle()
                    .set("color", "#FFFFFF")
                    .set("border", "1px solid rgba(255,255,255,0.45)")
                    .set("border-radius", "6px");

            hoyre.add(navn, rolleBadge, loggUt);
        });

        HorizontalLayout header = new HorizontalLayout(venstre, hoyre);
        header.addClassName("rt-header");
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);

        addToNavbar(header);
    }

    private void lagMeny(SecurityHelper securityHelper) {
        VerticalLayout meny = new VerticalLayout();
        meny.setPadding(true);
        meny.setSpacing(true);

        Rolle rolle = securityHelper.hentPrincipal().map(p -> p.rolle()).orElse(null);

        if (rolle == Rolle.LEDELSE) {
            RouterLink ledelseLenke = new RouterLink("Styringsoversikt (nøkkeltall)", LedelseDashboardView.class);
            ledelseLenke.getStyle().set("font-weight", "700").set("color", "#142B49");
            meny.add(ledelseLenke);

            RouterLink nedboring = new RouterLink("Enkeltavvik (lesemodus)", AvvikOversiktView.class);
            nedboring.setQueryParameters(QueryParameters.simple(Map.of("vis", "alle")));
            nedboring.getStyle().set("font-weight", "500").set("color", "#465466");
            meny.add(nedboring);
        } else {
            String arbeidsNavn = switch (rolle) {
                case DRIFTSKOORDINATOR -> "Koordinering & oppdrag";
                case FELTTEKNIKER -> "Mine oppdrag";
                case KVALITETSINGENIOR -> "Kontrollkø";
                case GEOLOG -> "Geologisk fagkø";
                case FELTINGENIOR -> "Teknisk fagkø";
                case null, default -> "Avviksoversikt";
            };
            RouterLink oversiktLenke = new RouterLink(arbeidsNavn, AvvikOversiktView.class);
            oversiktLenke.getStyle().set("font-weight", "700").set("color", "#142B49");
            meny.add(oversiktLenke);

            if (securityHelper.harTilgang(Handling.SE_STATISTIKK)) {
                RouterLink ledelseLenke = new RouterLink("Ledelsesoversikt & trender", LedelseDashboardView.class);
                ledelseLenke.getStyle().set("font-weight", "600").set("color", "#142B49");
                meny.add(ledelseLenke);
            }
        }

        Anchor mobilLenke = new Anchor("/felt/", "Mobil-PWA for felt (/felt/)");
        mobilLenke.setTarget("_blank");
        mobilLenke.getStyle()
                .set("margin-top", "1rem")
                .set("color", "#005EB8")
                .set("font-weight", "600");
        meny.add(mobilLenke);

        Span merknad = new Span("Fiktive driftsdata — NordicBit Consulting");
        merknad.getStyle()
                .set("margin-top", "auto")
                .set("font-size", "0.78rem")
                .set("color", "#465466");
        meny.add(merknad);

        addToDrawer(meny);
    }
}
