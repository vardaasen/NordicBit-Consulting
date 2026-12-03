package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import jakarta.annotation.security.PermitAll;
import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.Driftsmodell;
import no.nordicbit.railtrack.bruker.Handling;
import no.nordicbit.railtrack.bruker.Rolle;

@PermitAll
public class MainLayout extends AppLayout {

    public MainLayout(SecurityHelper security) {
        BrukerInfo bruker = security.innloggetBruker().orElse(null);

        DrawerToggle toggle = new DrawerToggle();
        toggle.getStyle().set("color", "#FFFFFF");

        H1 logo = new H1("RailTrack · Bane NOR");
        logo.getStyle().set("font-size", "1.15rem").set("margin", "0").set("color", "#FFFFFF");

        HorizontalLayout venstre = new HorizontalLayout(toggle, logo);
        venstre.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout hoyre = new HorizontalLayout();
        hoyre.setAlignItems(FlexComponent.Alignment.CENTER);
        if (bruker != null) {
            Span rolleMerke = new Span(bruker.navn() + " (" + bruker.rolle().visningsnavn() + ")");
            rolleMerke.getStyle()
                    .set("background-color", "#005EB8")
                    .set("color", "#FFFFFF")
                    .set("padding", "0.25rem 0.7rem")
                    .set("border-radius", "999px")
                    .set("font-size", "0.84rem")
                    .set("font-weight", "600");

            Button loggUt = new Button("Logg ut", e -> security.loggUt());
            loggUt.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            loggUt.getStyle().set("color", "#E8F2FC").set("cursor", "pointer");
            hoyre.add(rolleMerke, loggUt);
        }

        HorizontalLayout header = new HorizontalLayout(venstre, hoyre);
        header.addClassName("rt-header");
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        addToNavbar(header);

        VerticalLayout meny = new VerticalLayout();
        meny.setPadding(true);
        meny.setSpacing(true);

        if (bruker != null && bruker.rolle() == Rolle.LEDELSE) {
            RouterLink ledelseLenke = new RouterLink("Ledelsesoversikt", LedelseDashboardView.class);
            ledelseLenke.getStyle().set("font-weight", "600").set("color", "#142B49");
            meny.add(ledelseLenke);

            Anchor alleLese = new Anchor("/web/?vis=alle", "Enkeltavvik (lesemodus)");
            alleLese.getStyle().set("font-weight", "600").set("color", "#465466");
            meny.add(alleLese);
        } else {
            String arbeidsTekst = bruker == null ? "Avviksoversikt" : switch (bruker.rolle()) {
                case DRIFTSKOORDINATOR -> "Banekart & koordinering";
                case FELTINGENIOR -> "Teknisk fagkø";
                case GEOLOG -> "Geologisk fagkø";
                case KVALITETSINGENIOR -> "Kontrollkø";
                case FELTTEKNIKER -> "Mine oppdrag";
                default -> "Avviksoversikt";
            };
            RouterLink oversikt = new RouterLink(arbeidsTekst, AvvikOversiktView.class);
            oversikt.getStyle().set("font-weight", "600").set("color", "#142B49");
            meny.add(oversikt);

            RouterLink inspeksjoner = new RouterLink("Inspeksjonsoppdrag", InspeksjonView.class);
            inspeksjoner.getStyle().set("font-weight", "600").set("color", "#142B49");
            meny.add(inspeksjoner);

            if (security.harTilgang(Handling.SE_STATISTIKK)) {
                RouterLink ledelse = new RouterLink("Ledelsesoversikt", LedelseDashboardView.class);
                ledelse.getStyle().set("font-weight", "600").set("color", "#142B49");
                meny.add(ledelse);
            }
        }

        Anchor mobilPwa = new Anchor("/felt/", "Mobil-PWA (/felt/)");
        mobilPwa.getStyle().set("font-weight", "600").set("color", "#005EB8");
        meny.add(mobilPwa);

        if (bruker != null && bruker.rolle() == Rolle.DRIFTSKOORDINATOR) {
            ComboBox<Driftsmodell> modellVelger = new ComboBox<>("Driftsmodell (live)");
            modellVelger.setItems(Driftsmodell.values());
            modellVelger.setItemLabelGenerator(m -> m == Driftsmodell.KOORDINATOR_STYRT
                    ? "Koordinatorstyrt"
                    : "Delt m/ Feltingeniør");
            modellVelger.setValue(security.driftsmodell());
            modellVelger.setWidthFull();
            modellVelger.getStyle().set("margin-top", "1rem");
            modellVelger.addValueChangeListener(ev -> {
                if (ev.isFromClient() && ev.getValue() != null) {
                    security.tilgangsKontroll().byttDriftsmodell(bruker, ev.getValue());
                    Notification n = Notification.show(
                            "Driftsmodell byttet til: " + (ev.getValue() == Driftsmodell.KOORDINATOR_STYRT
                                    ? "Koordinatorstyrt (kun koordinator tildeler/lukker)"
                                    : "Delt ansvar (Feltingeniør kan også tildele, bestille inspeksjon og lukke)"),
                            4000, Notification.Position.TOP_END);
                    n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                }
            });
            meny.add(modellVelger);
        } else {
            Span modellInfo = new Span("Driftsmodell: " + (security.driftsmodell() == Driftsmodell.KOORDINATOR_STYRT
                    ? "Koordinatorstyrt" : "Delt m/ Feltingeniør"));
            modellInfo.getStyle().set("font-size", "0.74rem").set("color", "#64748B").set("margin-top", "1rem");
            meny.add(modellInfo);
        }

        addToDrawer(meny);
    }
}
