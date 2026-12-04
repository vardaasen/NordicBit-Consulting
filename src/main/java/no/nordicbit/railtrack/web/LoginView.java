package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Splittet Bane NOR driftsportal for innlogging (v2.0):
 * Venstre side viser operativ identitet og stilisert banekorridor;
 * høyre side viser ren innlogging med sammenleggbar rolle-velger for syntetisk demo.
 */
@Route("login")
@PageTitle("Logg inn | RailTrack (Bane NOR)")
@AnonymousAllowed
public class LoginView extends Div implements BeforeEnterObserver {

    private final LoginForm loginForm = new LoginForm();

    public LoginView() {
        addClassName("rt-login-shell");
        add(lagHeroPanel(), lagInnloggingsPanel());
    }

    private Div lagHeroPanel() {
        Div hero = new Div();
        hero.addClassName("rt-login-hero");

        Div topp = new Div();
        Span merke = new Span("BANE NOR · DRIFT OG VEDLIKEHOLD");
        merke.getStyle()
                .set("display", "inline-block")
                .set("font-size", "0.74rem")
                .set("font-weight", "700")
                .set("letter-spacing", "0.1em")
                .set("color", "#8CC4FF")
                .set("background", "rgba(0, 94, 184, 0.25)")
                .set("border", "1px solid rgba(140, 196, 255, 0.35)")
                .set("padding", "0.28rem 0.7rem")
                .set("border-radius", "999px");

        H1 tittel = new H1("RailTrack");
        tittel.getStyle()
                .set("color", "#FFFFFF")
                .set("font-size", "2.45rem")
                .set("line-height", "1.1")
                .set("margin", "1rem 0 0.5rem 0");

        Paragraph ingress = new Paragraph(
                "Samlet plattform for kartfestet avvikshåndtering, beskrevne oppdrag og tverrfaglig samspill på tvers av Område 1, 2 og 3.");
        ingress.getStyle()
                .set("color", "#D6E6F7")
                .set("font-size", "1.02rem")
                .set("line-height", "1.55")
                .set("max-width", "44ch")
                .set("margin", "0");

        topp.add(merke, tittel, ingress);

        // Stilisert SVG-jernbanekorridor (ren dekorativ grafikk)
        Html sporGrafikk = new Html("""
                <svg viewBox="0 0 420 120" width="100%" style="max-width:420px;display:block;opacity:0.95;" role="img" aria-label="Skjematisk banekorridor med anleggskomponenter">
                  <line x1="16" y1="68" x2="404" y2="68" stroke="#4F89C9" stroke-width="3" stroke-linecap="round"/>
                  <line x1="16" y1="78" x2="404" y2="78" stroke="#4F89C9" stroke-width="3" stroke-linecap="round"/>
                  <path d="M135 68 C165 68, 175 34, 210 34 L340 34" fill="none" stroke="#8CC4FF" stroke-width="2.5" stroke-dasharray="6 4"/>
                  <circle cx="58" cy="73" r="9" fill="#0D652D" stroke="#FFFFFF" stroke-width="2.5"/>
                  <text x="58" y="102" text-anchor="middle" fill="#B8D4F0" font-size="10" font-weight="700">SPV-104</text>
                  <circle cx="155" cy="73" r="10" fill="#E37400" stroke="#FFFFFF" stroke-width="2.5"/>
                  <text x="155" y="102" text-anchor="middle" fill="#FFE0B2" font-size="10" font-weight="700">SIG-102</text>
                  <circle cx="245" cy="34" r="11" fill="#C5221F" stroke="#FFFFFF" stroke-width="2.5"/>
                  <text x="245" y="16" text-anchor="middle" fill="#FFC9C6" font-size="10" font-weight="700">SKJ-204</text>
                  <circle cx="350" cy="73" r="9" fill="#005EB8" stroke="#FFFFFF" stroke-width="2.5"/>
                  <text x="350" y="102" text-anchor="middle" fill="#B8D4F0" font-size="10" font-weight="700">BRU-318</text>
                </svg>
                """);

        VerticalLayout punkter = new VerticalLayout();
        punkter.setPadding(false);
        punkter.setSpacing(false);
        punkter.getStyle().set("gap", "0.55rem");
        punkter.add(
                lagPunkt("Banekart i sanntid", "OpenStreetMap + Kartverket (NLOD) med områdegrenser og 15 anleggskomponenter."),
                lagPunkt("Koordinatorstyrt feltflyt", "Felttekniker møter ett fokusert oppdrag av gangen på mobil (/felt/)."),
                lagPunkt("Full revisjonssporbarhet", "Bilder, PDF, fagvurderinger og uforanderlig historikk i PostgreSQL 17.")
        );

        Div bunn = new Div();
        Anchor feltLenke = new Anchor("/felt/", "Ute i sporet? Gå direkte til Mobil-PWA (/felt/) →");
        feltLenke.getStyle()
                .set("color", "#FFFFFF")
                .set("font-weight", "600")
                .set("text-decoration", "underline")
                .set("font-size", "0.92rem");
        Span fotnote = new Span("NordicBit Consulting · Syntetisk demomiljø (RFC 2606)");
        fotnote.getStyle().set("display", "block").set("margin-top", "0.55rem").set("font-size", "0.78rem").set("color", "#8FA8C4");
        bunn.add(feltLenke, fotnote);

        hero.add(topp, sporGrafikk, punkter, bunn);
        return hero;
    }

    private Div lagInnloggingsPanel() {
        Div pane = new Div();
        pane.addClassName("rt-login-form-pane");

        Div kort = new Div();
        kort.addClassName("rt-login-card");

        H2 h2 = new H2("Logg inn på driftsportalen");
        h2.getStyle().set("margin", "0 0 0.25rem 0").set("color", "#142B49").set("font-size", "1.35rem");

        Paragraph sub = new Paragraph("Bruk din tildelte driftskonto for web- og kartflaten.");
        sub.getStyle().set("margin", "0 0 0.75rem 0").set("color", "#465466").set("font-size", "0.9rem");

        LoginI18n i18n = new LoginI18n();
        LoginI18n.Form form = new LoginI18n.Form();
        form.setTitle("");
        form.setUsername("E-postadresse");
        form.setPassword("Passord");
        form.setSubmit("Logg inn");
        i18n.setForm(form);

        LoginI18n.ErrorMessage err = new LoginI18n.ErrorMessage();
        err.setTitle("Innlogging feilet");
        err.setMessage("Kontroller e-postadresse og passord.");
        i18n.setErrorMessage(err);
        loginForm.setI18n(i18n);
        loginForm.setForgotPasswordButtonVisible(false);
        loginForm.setAction("/web/login");
        loginForm.getElement().getStyle().set("padding", "0");

        // Sammenleggbar rolle-velger for demo — skjult som standard for rent produktuttrykk
        FlexLayout rolleKnapper = new FlexLayout();
        rolleKnapper.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        rolleKnapper.getStyle().set("gap", "0.4rem").set("margin-top", "0.45rem");
        rolleKnapper.add(
                lagRolleHurtigKnapp("Driftskoordinator", "koordinator@railtrack.example"),
                lagRolleHurtigKnapp("Felttekniker", "felttekniker@railtrack.example"),
                lagRolleHurtigKnapp("Feltingeniør", "feltingenior@railtrack.example"),
                lagRolleHurtigKnapp("Geolog", "geolog@railtrack.example"),
                lagRolleHurtigKnapp("Kvalitetsingeniør", "kvalitet@railtrack.example"),
                lagRolleHurtigKnapp("Ledelse", "ledelse@railtrack.example")
        );

        Span demoHint = new Span("Klikk en rolle for å fylle ut syntetisk demokonto (passord: railtrack2026):");
        demoHint.getStyle().set("font-size", "0.8rem").set("color", "#465466").set("display", "block");

        Div demoInnhold = new Div(demoHint, rolleKnapper);
        Details demoDetaljer = new Details("Demokontoer (syntetisk miljø)", demoInnhold);
        demoDetaljer.setOpened(false);
        demoDetaljer.getStyle()
                .set("margin-top", "1rem")
                .set("padding-top", "0.75rem")
                .set("border-top", "1px solid #E6EBF1");

        kort.add(h2, sub, loginForm, demoDetaljer);
        pane.add(kort);
        return pane;
    }

    private Button lagRolleHurtigKnapp(String rolleNavn, String epost) {
        Button b = new Button(rolleNavn, e -> loginForm.getElement().executeJs(
                "const u = this.querySelector('input[name=\"username\"]');"
                        + "const p = this.querySelector('input[name=\"password\"]');"
                        + "if (u) { u.value = $0; u.dispatchEvent(new Event('input', {bubbles:true})); u.dispatchEvent(new Event('change', {bubbles:true})); }"
                        + "if (p) { p.value = $1; p.dispatchEvent(new Event('input', {bubbles:true})); p.dispatchEvent(new Event('change', {bubbles:true})); }",
                epost, "railtrack2026"));
        b.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST);
        return b;
    }

    private static Div lagPunkt(String tittel, String tekst) {
        Div rad = new Div();
        Span t = new Span("▪ " + tittel + ": ");
        t.getStyle().set("font-weight", "700").set("color", "#FFFFFF").set("font-size", "0.9rem");
        Span d = new Span(tekst);
        d.getStyle().set("color", "#C8DCF2").set("font-size", "0.88rem");
        rad.add(t, d);
        return rad;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            loginForm.setError(true);
        }
    }
}
