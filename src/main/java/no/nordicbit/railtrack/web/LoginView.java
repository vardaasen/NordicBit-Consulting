package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Logg inn | RailTrack (Bane NOR)")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm loginForm = new LoginForm();

    public LoginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle().set("background-color", "#F3F5F7");

        Div kort = new Div();
        kort.addClassName("rt-card");
        kort.setWidth("min(460px, 92vw)");

        H1 tittel = new H1("RailTrack — Bane NOR");
        tittel.getStyle().set("color", "#142B49").set("margin", "0 0 0.25rem 0").set("font-size", "1.6rem");

        Paragraph undertittel = new Paragraph("Digital avvikshåndtering for Område 1, 2 og 3 (100 % fiktive demodata)");
        undertittel.getStyle().set("color", "#465466").set("margin", "0 0 1rem 0");

        LoginI18n i18n = new LoginI18n();
        LoginI18n.Form form = new LoginI18n.Form();
        form.setTitle("Logg inn på arbeidsflaten");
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

        Div demoBoks = new Div();
        demoBoks.addClassName("rt-info-banner");
        demoBoks.getStyle().set("margin-top", "1rem").set("font-size", "0.86rem");
        demoBoks.add(
                new Paragraph("Syntetiske demokontoer (passord for alle: railtrack2026):"),
                new Paragraph("• Driftskoordinator: koordinator@railtrack.example"),
                new Paragraph("• Felttekniker: felttekniker@railtrack.example"),
                new Paragraph("• Feltingeniør: feltingenior@railtrack.example"),
                new Paragraph("• Geolog: geolog@railtrack.example"),
                new Paragraph("• Kvalitetsingeniør: kvalitet@railtrack.example"),
                new Paragraph("• Ledelse: ledelse@railtrack.example")
        );
        demoBoks.getChildren().forEach(c -> c.getElement().getStyle().set("margin", "0.2rem 0"));

        Anchor feltLenke = new Anchor("/felt/", "Gå til Mobil-PWA for feltteknikere (/felt/) →");
        feltLenke.getStyle().set("display", "inline-block").set("margin-top", "1rem").set("font-weight", "600").set("color", "#005EB8");

        kort.add(tittel, undertittel, loginForm, demoBoks, feltLenke);
        add(kort);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            loginForm.setError(true);
        }
    }
}
