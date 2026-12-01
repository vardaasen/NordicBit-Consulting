package no.nordicbit.railtrack;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.aura.Aura;

@StyleSheet(Aura.STYLESHEET)
@StyleSheet("styles.css")
public class AppShell implements AppShellConfigurator {

    @Override
    public void configurePage(AppShellSettings settings) {
        settings.setPageTitle("RailTrack — Bane NOR Teknisk avvikshåndtering");
        settings.addMetaTag("description", "RailTrack — Digitalt system for teknisk avvikshåndtering (NordicBit Consulting)");
    }
}
