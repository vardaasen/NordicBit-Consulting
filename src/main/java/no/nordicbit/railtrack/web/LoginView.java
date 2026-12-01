package no.nordicbit.railtrack.web;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Logg inn | RailTrack")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm loginForm = new LoginForm();

    public LoginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle().set("padding", "1.5rem");

        Div headerCard = new Div();
        headerCard.addClassName("rt-header");
        headerCard.getStyle()
                .set("max-width", "540px")
                .set("border-radius", "10px 10px 0 0")
                .set("text-align", "center");

        H1 title = new H1("RailTrack");
        title.getStyle().set("margin", "0").set("font-size", "1.8rem");
        Span subtitle = new Span("Teknisk avvikshåndtering — Bane NOR (fiktiv driftsavdeling)");
        subtitle.getStyle().set("font-size", "0.95rem").set("opacity", "0.9");
        headerCard.add(title, subtitle);

        Div formCard = new Div();
        formCard.addClassName("rt-card");
        formCard.getStyle()
                .set("max-width", "540px")
                .set("width", "100%")
                .set("box-sizing", "border-box")
                .set("border-radius", "0 0 10px 10px")
                .set("border-top", "none");

        loginForm.setI18n(lagNorskI18n());
        loginForm.setForgotPasswordButtonVisible(false);
        loginForm.setAction("/web/login");

        Anchor mobilLenke = new Anchor("/felt/", "Åpne Mobil-PWA for felttekniker (/felt/) →");
        mobilLenke.getStyle()
                .set("display", "inline-block")
                .set("margin-top", "0.5rem")
                .set("color", "#005EB8")
                .set("font-weight", "600");

        Div demoBoks = lagDemoKontoOversikt();

        formCard.add(loginForm, mobilLenke, demoBoks);

        VerticalLayout wrapper = new VerticalLayout(headerCard, formCard);
        wrapper.setPadding(false);
        wrapper.setSpacing(false);
        wrapper.setAlignItems(Alignment.STRETCH);
        wrapper.setWidthFull();
        wrapper.setMaxWidth("540px");

        add(wrapper);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            loginForm.setError(true);
        }
    }

    private static LoginI18n lagNorskI18n() {
        LoginI18n i18n = LoginI18n.createDefault();
        LoginI18n.Form form = i18n.getForm();
        form.setTitle("Logg inn i arbeidsflaten");
        form.setUsername("E-postadresse");
        form.setPassword("Passord");
        form.setSubmit("Logg inn");
        i18n.setForm(form);

        LoginI18n.ErrorMessage err = i18n.getErrorMessage();
        err.setTitle("Innlogging feilet");
        err.setMessage("Ugyldig e-post eller passord. Kontroller opplysningene og prøv igjen.");
        i18n.setErrorMessage(err);
        return i18n;
    }

    private static Div lagDemoKontoOversikt() {
        Div boks = new Div();
        boks.addClassName("rt-info-banner");
        boks.getStyle().set("margin-top", "1rem").set("font-size", "0.86rem");

        H2 heading = new H2("Syntetiske demokontoer (fiktive data)");
        heading.getStyle().set("font-size", "0.95rem").set("margin", "0 0 0.4rem 0");

        Paragraph passInfo = new Paragraph("Felles demopassord for alle roller: railtrack2026");
        passInfo.getStyle().set("margin", "0 0 0.4rem 0").set("font-weight", "600");

        Div liste = new Div();
        String[][] kontoer = {
                {"Driftskoordinator", "koordinator@railtrack.example"},
                {"Felttekniker", "felttekniker@railtrack.example"},
                {"Feltingeniør", "feltingenior@railtrack.example"},
                {"Geolog", "geolog@railtrack.example"},
                {"Kvalitetsingeniør", "kvalitet@railtrack.example"},
                {"Ledelse", "ledelse@railtrack.example"}
        };
        for (String[] rad : kontoer) {
            Div linje = new Div();
            linje.setText(rad[0] + ": " + rad[1]);
            linje.getStyle().set("font-family", "ui-monospace, SFMono-Regular, Menlo, monospace")
                    .set("font-size", "0.8rem");
            liste.add(linje);
        }

        boks.add(heading, passInfo, liste);
        return boks;
    }
}
