package no.nordicbit.railtrack;

import no.nordicbit.railtrack.avvik.AvvikStatus;
import no.nordicbit.railtrack.avvik.Statusovergang;
import no.nordicbit.railtrack.avvik.Tildeling;
import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.Driftsmodell;
import no.nordicbit.railtrack.bruker.Handling;
import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.bruker.TilgangsKontroll;
import no.nordicbit.railtrack.felles.DomeneUnntak.TilgangNektetException;
import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;
import no.nordicbit.railtrack.inspeksjon.Oppdragsbeskrivelse;
import no.nordicbit.railtrack.komponent.KomponentKode;
import no.nordicbit.railtrack.vedlegg.VedleggFil;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Raske, Spring- og databasefrie domene-enhetstester (TC-17..TC-19, ADR-008):
 * Verifiserer verdityper (Parse, Don't Validate), Tildeling, Statusovergang og begge Driftsmodeller.
 */
class DomeneEnhetsTest {

    private static final byte[] GYLDIG_PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAHgAAABICAIAAACyfKYoAAAArklEQVR4nO3QQQ2DUBQAwSeiLlBSE+isJM6ce8DFp10mWQGbmdf21oLm9oOHBBp0K9CgW4EG3Qo06FagQbcCDboVaNCt5ji/WhBo0K1Ag24FGnQr0KBbgf4H6Nk/Tws06FagQbcCDboVaNCtQINuBRp0K9CgW4EG3Qo06FagQbe6B1qgfy7QoFuBBt0KNOhWoEG3Ag26FWjQrUCDbgUadCvQoFuBBt0KNOhWoBd1AfNF0J+AT6kZAAAAAElFTkSuQmCC");

    @Test
    void tc17_verdityperParseDontValidate_komponentKodeOppdragsbeskrivelseOgVedleggFil() {
        // KomponentKode normaliserer til store bokstaver og avviser ugyldig format
        assertThat(KomponentKode.fra(" spv-104 ").verdi()).isEqualTo("SPV-104");
        assertThatThrownBy(() -> KomponentKode.fra("!")).isInstanceOf(ValideringsException.class);

        // Oppdragsbeskrivelse krever >= 5 tegn
        assertThat(Oppdragsbeskrivelse.fra("Bytt relékort 14B").tekst()).isEqualTo("Bytt relékort 14B");
        assertThatThrownBy(() -> Oppdragsbeskrivelse.fra("kort")).isInstanceOf(ValideringsException.class);
        assertThat(Oppdragsbeskrivelse.valgfri("   ")).isNull();

        // VedleggFil validerer MIME, magic bytes, størrelse <= 5 MB og saniterer path traversal
        VedleggFil png = VedleggFil.parse("../../felt/foto 1.png", "image/png", GYLDIG_PNG);
        assertThat(png.filnavn()).isEqualTo("foto_1.png");
        assertThat(png.erPdf()).isFalse();

        VedleggFil pdf = VedleggFil.parse("skjema.pdf", "application/pdf", "%PDF-1.4\n%%EOF".getBytes(StandardCharsets.UTF_8));
        assertThat(pdf.erPdf()).isTrue();

        assertThatThrownBy(() -> VedleggFil.parse("ond.html", "text/html", "<html>".getBytes(StandardCharsets.UTF_8)))
                .isInstanceOf(ValideringsException.class);
        assertThatThrownBy(() -> VedleggFil.parse("falsk.png", "image/png", "ikke-png".getBytes(StandardCharsets.UTF_8)))
                .isInstanceOf(ValideringsException.class);
        assertThatThrownBy(() -> VedleggFil.parse("stor.pdf", "application/pdf", new byte[VedleggFil.MAKS_BYTES + 1]))
                .isInstanceOf(ValideringsException.class);
    }

    @Test
    void tc18_tildelingOgKonfigurerbarDriftsmodell_beggeLoepVerifisert() {
        BrukerInfo tekniker = new BrukerInfo(1, "Henrik", "felttekniker@railtrack.example", Rolle.FELTTEKNIKER);
        BrukerInfo geolog = new BrukerInfo(3, "Mads", "geolog@railtrack.example", Rolle.GEOLOG);

        // Felttekniker kan aldri tildeles uten Oppdragsbeskrivelse (med mindre Teknisk tiltak foreligger)
        assertThatThrownBy(() -> Tildeling.til(tekniker, null, false))
                .isInstanceOf(ValideringsException.class)
                .hasMessageContaining("oppdragsbeskrivelse");

        Tildeling gyldigFelt = Tildeling.til(tekniker, Oppdragsbeskrivelse.fra("Kontroller og skift isolator"), false);
        assertThat(gyldigFelt.ansvarlig().id()).isEqualTo(1);

        // Geolog kan tildeles uten felt-oppdragsbeskrivelse
        assertThat(Tildeling.til(geolog, null, false).ansvarlig().rolle()).isEqualTo(Rolle.GEOLOG);

        // Strategy 1: KOORDINATOR_STYRT (anbefalt standard) — kun Driftskoordinator tildeler, oppretter inspeksjon og lukker
        TilgangsKontroll stram = new TilgangsKontroll(Driftsmodell.KOORDINATOR_STYRT);
        assertThat(stram.harTilgang(Rolle.FELTINGENIOR, Handling.SKRIV_OPPDRAGSBESKRIVELSE)).isTrue();
        assertThat(stram.harTilgang(Rolle.FELTINGENIOR, Handling.TILDEL_OG_PRIORITER)).isFalse();
        assertThat(stram.harTilgang(Rolle.FELTINGENIOR, Handling.OPPRETT_INSPEKSJONSOPPDRAG)).isFalse();
        assertThat(stram.harTilgang(Rolle.FELTINGENIOR, Handling.LUKK_AVVIK)).isFalse();
        assertThat(stram.harTilgang(Rolle.DRIFTSKOORDINATOR, Handling.LUKK_AVVIK)).isTrue();

        // Strategy 2: FELTINGENIOR_UTVIDET — Feltingeniør får utsendelse og lukking uten kodeendring
        TilgangsKontroll utvidet = new TilgangsKontroll(Driftsmodell.FELTINGENIOR_UTVIDET);
        assertThat(utvidet.harTilgang(Rolle.FELTINGENIOR, Handling.TILDEL_OG_PRIORITER)).isTrue();
        assertThat(utvidet.harTilgang(Rolle.FELTINGENIOR, Handling.OPPRETT_INSPEKSJONSOPPDRAG)).isTrue();
        assertThat(utvidet.harTilgang(Rolle.FELTINGENIOR, Handling.LUKK_AVVIK)).isTrue();
    }

    @Test
    void tc19_statusovergang_geologKanIkkeSetteTilKontrollOgKvalitetKanReturnere() {
        TilgangsKontroll tilgang = new TilgangsKontroll(Driftsmodell.KOORDINATOR_STYRT);

        // Geolog kan sette Under vurdering, men IKKE Til kontroll
        assertThat(Statusovergang.valider(AvvikStatus.TILDELT, AvvikStatus.UNDER_VURDERING, Rolle.GEOLOG, tilgang))
                .isEqualTo(AvvikStatus.UNDER_VURDERING);
        assertThatThrownBy(() -> Statusovergang.valider(AvvikStatus.UNDER_VURDERING, AvvikStatus.TIL_KONTROLL, Rolle.GEOLOG, tilgang))
                .isInstanceOf(TilgangNektetException.class);

        // Kvalitetsingeniør kan returnere Til kontroll -> Under utbedring, men ikke lukke
        assertThat(Statusovergang.valider(AvvikStatus.TIL_KONTROLL, AvvikStatus.UNDER_UTBEDRING, Rolle.KVALITETSINGENIOR, tilgang))
                .isEqualTo(AvvikStatus.UNDER_UTBEDRING);
        assertThatThrownBy(() -> Statusovergang.valider(AvvikStatus.TIL_KONTROLL, AvvikStatus.LUKKET, Rolle.KVALITETSINGENIOR, tilgang))
                .isInstanceOf(TilgangNektetException.class);

        // Ulovlig snarvei Registrert -> Lukket avvises selv for Driftskoordinator
        assertThatThrownBy(() -> Statusovergang.valider(AvvikStatus.REGISTRERT, AvvikStatus.LUKKET, Rolle.DRIFTSKOORDINATOR, tilgang))
                .isInstanceOf(ValideringsException.class);
    }
}
