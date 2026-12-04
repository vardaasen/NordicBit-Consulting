package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.AccessDeniedException;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.HasErrorParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.ParentLayout;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import jakarta.servlet.http.HttpServletResponse;
import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.Rolle;

/**
 * Handlingsrettet norsk feilside ved manglende rolletilgang (HTTP 403).
 * Erstatter Vaadins tekniske utvikler-feilside med tydelig forklaring på hvem
 * man er innlogget som, samt 1-klikks «Logg ut og bytt bruker» og «Tilbake».
 */
@ParentLayout(MainLayout.class)
@PageTitle("Ingen tilgang | RailTrack")
@AnonymousAllowed
public class TilgangNektetView extends VerticalLayout implements HasErrorParameter<AccessDeniedException> {

    private final SecurityHelper security;

    public TilgangNektetView(SecurityHelper security) {
        this.security = security;
        setWidthFull();
        setAlignItems(Alignment.CENTER);
        setPadding(true);
    }

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<AccessDeniedException> parameter) {
        removeAll();
        String sti = event.getLocation().getPath();
        BrukerInfo bruker = security.innloggetBruker().orElse(null);

        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.getStyle()
                .set("max-width", "600px")
                .set("width", "100%")
                .set("margin-top", "2rem")
                .set("border-top", "4px solid #C5221F");

        Span merke = new Span("Tilgang begrenset (rolle)");
        merke.getStyle()
                .set("display", "inline-block")
                .set("font-size", "0.78rem")
                .set("font-weight", "700")
                .set("color", "#A50E0E")
                .set("background", "#FCE8E6")
                .set("padding", "0.2rem 0.6rem")
                .set("border-radius", "999px");

        H2 tittel = new H2("Du har ikke tilgang til denne visningen med nåværende rolle");
        tittel.getStyle().set("margin", "0.6rem 0 0.5rem 0").set("font-size", "1.25rem").set("color", "#142B49");

        String rolleForklaring = bruker == null
                ? "Du er ikke innlogget. Logg inn med en konto som har tilgang."
                : "Du er innlogget som " + bruker.navn() + " (" + bruker.rolle().visningsnavn() + ").";

        String kravTekst = "ledelse".equalsIgnoreCase(sti)
                ? "Ledelsesoversikten (/web/ledelse) krever rollen Ledelse, Driftskoordinator eller Kvalitetsingeniør."
                : "Siden «/web/" + sti + "» krever en annen rolle enn den som er aktiv i nettleseren.";

        Paragraph p1 = new Paragraph(rolleForklaring + " " + kravTekst);
        p1.getStyle().set("margin", "0 0 0.5rem 0").set("color", "#202B38").set("line-height", "1.5");

        Paragraph tips = new Paragraph("Tips: Mobil-PWA (/felt/) og Web (/web/) deler innlogging i samme nettleser. Klikk «Logg ut og bytt bruker» for å logge inn med en annen rolle.");
        tips.getStyle()
                .set("margin", "0 0 1rem 0")
                .set("font-size", "0.86rem")
                .set("color", "#465466")
                .set("background", "#F4F8FD")
                .set("padding", "0.6rem 0.75rem")
                .set("border-radius", "8px");

        Button byttBruker = new Button("Logg ut og bytt bruker →", e -> security.loggUt());
        byttBruker.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        String tilbakeTekst = (bruker != null && bruker.rolle() == Rolle.FELTTEKNIKER)
                ? "← Tilbake til Mobil-PWA (/felt/)"
                : "← Tilbake til din startside";
        Button tilbake = new Button(tilbakeTekst, e -> {
            if (bruker != null && bruker.rolle() == Rolle.FELTTEKNIKER) {
                getUI().ifPresent(ui -> ui.getPage().setLocation("/felt/"));
            } else {
                getUI().ifPresent(ui -> ui.navigate(AvvikOversiktView.class));
            }
        });
        tilbake.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        HorizontalLayout knapper = new HorizontalLayout(byttBruker, tilbake);
        knapper.getStyle().set("flex-wrap", "wrap");

        kort.add(merke, tittel, p1, tips, knapper);
        add(kort);
        return HttpServletResponse.SC_FORBIDDEN;
    }
}
