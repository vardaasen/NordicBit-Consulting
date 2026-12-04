package no.nordicbit.railtrack;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataAccessException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class RailTrackIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    no.nordicbit.railtrack.avvik.AvvikTjeneste avvikTjeneste;

    @Autowired
    no.nordicbit.railtrack.inspeksjon.InspeksjonTjeneste inspeksjonTjeneste;

    @Autowired
    no.nordicbit.railtrack.vedlegg.VedleggTjeneste vedleggTjeneste;

    @Autowired
    no.nordicbit.railtrack.statistikk.StatistikkTjeneste statistikkTjeneste;

    @Autowired
    no.nordicbit.railtrack.komponent.KomponentRepository komponentRepository;

    @Autowired
    no.nordicbit.railtrack.bruker.BrukerRepository brukerRepository;

    @Autowired
    no.nordicbit.railtrack.bruker.TilgangsKontroll tilgangsKontroll;

    private MockHttpSession loggInnSom(String epost) throws Exception {
        MvcResult result = mvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"epost\":\"" + epost + "\",\"passord\":\"railtrack2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.epost").value(epost))
                .andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(session).isNotNull();
        return session;
    }

    private long ekstraherAvvikId(String json) {
        Matcher m = Pattern.compile("\"avvik\"\\s*:\\s*\\{\\s*\"id\"\\s*:\\s*(\\d+)").matcher(json);
        assertThat(m.find()).as("Fant avvik.id i svar: " + json).isTrue();
        return Long.parseLong(m.group(1));
    }

    @Test
    void tc01_uautentisertForesporselOgFeilPassordGir401Json() throws Exception {
        mvc.perform(get("/api/avvik"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.feil").exists());

        mvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"epost\":\"koordinator@railtrack.example\",\"passord\":\"feil-passord\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.feil").exists());
    }

    @Test
    void tc02_metadataInneholderTreOmraderFemKategorierOgSeksBrukereUtenPassordHash() throws Exception {
        MockHttpSession session = loggInnSom("felttekniker@railtrack.example");

        mvc.perform(get("/api/metadata").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.omrader", hasSize(3)))
                .andExpect(jsonPath("$.kategorier", hasSize(5)))
                .andExpect(jsonPath("$.brukere", hasSize(6)))
                .andExpect(content().string(not(containsString("passordHash"))))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void tc03_opprettAvvikValideringOgInitialHistorikk() throws Exception {
        MockHttpSession session = loggInnSom("felttekniker@railtrack.example");

        // Ugyldig forespørsel -> 400 uten stacktrace
        mvc.perform(post("/api/avvik")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "omradeId": 999,
                                  "kategoriId": 1,
                                  "tittel": "AB",
                                  "sted": "X",
                                  "beskrivelse": "Kort",
                                  "alvorlighetsgrad": "Høy"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.feil").exists())
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("java.lang"))));

        // Gyldig opprettelse -> 201 med opprettet-historikk
        mvc.perform(post("/api/avvik")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "omradeId": 1,
                                  "kategoriId": 1,
                                  "tittel": "Skjev skinneskjøt ved bru nord",
                                  "sted": "Testbru km 55",
                                  "beskrivelse": "Observert merkbar ujevnhet ved inspeksjon på morgenskift.",
                                  "alvorlighetsgrad": "Høy",
                                  "vedleggRef": "bilde-km55.jpg"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.avvik.status").value("REGISTRERT"))
                .andExpect(jsonPath("$.avvik.omradeNavn").value("Område 1"))
                .andExpect(jsonPath("$.avvik.alvorlighetsgrad").value("HOY"))
                .andExpect(jsonPath("$.historikk", hasSize(1)))
                .andExpect(jsonPath("$.historikk[0].felt").value("opprettet"));
    }

    @Test
    void tc04_filtreringPrioriteringOgSqlInjeksjonsVern() throws Exception {
        MockHttpSession session = loggInnSom("koordinator@railtrack.example");

        // Standard sortering: Kritisk først (SQL CASE i 3NF)
        mvc.perform(get("/api/avvik").param("sortering", "alvorlighet").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].alvorlighetsgrad").value("KRITISK"));

        // Filtrering på Område 2
        mvc.perform(get("/api/avvik").param("omradeId", "2").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].omradeNavn").value("Område 2"));

        // SQL-injeksjonsforsøk i fritekstsøk skal behandles som ren parameterisert tekst (0 treff, ikke alle rader)
        mvc.perform(get("/api/avvik").param("sok", "' OR '1'='1").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void tc05_duplikatvarselFinnerEksisterendeAapentAvvikISammeOmradeOgSted() throws Exception {
        MockHttpSession session = loggInnSom("felttekniker@railtrack.example");

        mvc.perform(get("/api/avvik/duplikater")
                        .param("omradeId", "2")
                        .param("kategoriId", "4")
                        .param("sted", "km 142")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].omradeNavn").value("Område 2"));
    }

    @Test
    void tc06_rbacBlokkererUautoriserteHandlingerMed403() throws Exception {
        MockHttpSession tekniker = loggInnSom("felttekniker@railtrack.example");
        MockHttpSession ledelse = loggInnSom("ledelse@railtrack.example");

        // Felttekniker kan ikke endre alvorlighetsgrad
        mvc.perform(patch("/api/avvik/3")
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alvorlighetsgrad\":\"Kritisk\"}"))
                .andExpect(status().isForbidden());

        // Felttekniker kan ikke lukke avvik
        mvc.perform(patch("/api/avvik/4")
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Lukket\"}"))
                .andExpect(status().isForbidden());

        // Felttekniker kan ikke arkivere avvik
        mvc.perform(delete("/api/avvik/3").session(tekniker))
                .andExpect(status().isForbidden());

        // Felttekniker kan ikke lese ledelsesstatistikk
        mvc.perform(get("/api/statistikk").session(tekniker))
                .andExpect(status().isForbidden());

        // Ledelse kan ikke opprette avvik, men kan lese statistikk
        mvc.perform(post("/api/avvik")
                        .session(ledelse)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "omradeId": 1,
                                  "kategoriId": 1,
                                  "tittel": "Skal avvises",
                                  "sted": "Teststed",
                                  "beskrivelse": "Ledelse har kun lesetilgang.",
                                  "alvorlighetsgrad": "Lav"
                                }
                                """))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/statistikk").session(ledelse))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perOmrade", hasSize(3)));
    }

    @Test
    void tc07_og_tc08_lovligLivssyklusTverrfagligeVurderingerOgUlovligOvergang() throws Exception {
        MockHttpSession tekniker = loggInnSom("felttekniker@railtrack.example");
        MockHttpSession koordinator = loggInnSom("koordinator@railtrack.example");
        MockHttpSession geolog = loggInnSom("geolog@railtrack.example");
        MockHttpSession kvalitet = loggInnSom("kvalitet@railtrack.example");

        // 1. Felttekniker registrerer nytt avvik
        String opprettetJson = mvc.perform(post("/api/avvik")
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "omradeId": 3,
                                  "kategoriId": 4,
                                  "tittel": "Vannsig i stikkrenne km 301",
                                  "sted": "Strekning Nord km 301",
                                  "beskrivelse": "Tett stikkrenne med vannansamling inntil ballast.",
                                  "alvorlighetsgrad": "Middels"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ekstraherAvvikId(opprettetJson);

        // Ulovlig snarvei Registrert -> Lukket må avvises med 400
        mvc.perform(patch("/api/avvik/" + id)
                        .session(koordinator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Lukket\"}"))
                .andExpect(status().isBadRequest());

        // 2. Koordinator prioriterer til Høy og tildeler Felttekniker med påkrevd oppdragsbeskrivelse (FR-4, END-03)
        mvc.perform(patch("/api/avvik/" + id)
                        .session(koordinator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "alvorlighetsgrad":"Høy",
                                  "ansvarligId":1,
                                  "oppdragsbeskrivelse":"Spyl og rens tett stikkrenne ved km 301 og dokumenter med foto.",
                                  "kommentar":"Prioritert etter regn"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avvik.status").value("TILDELT"))
                .andExpect(jsonPath("$.avvik.alvorlighetsgrad").value("HOY"));

        // 3. Geolog legger inn faglig vurdering på samme avvik og setter Under vurdering
        mvc.perform(post("/api/avvik/" + id + "/vurderinger")
                        .session(geolog)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vurderingstype\":\"Geologisk risiko\",\"innhold\":\"Middels utglidningsfare ved vedvarende nedbør.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.forfatterRolle").value("GEOLOG"));

        mvc.perform(patch("/api/avvik/" + id)
                        .session(geolog)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Under vurdering\"}"))
                .andExpect(status().isOk());

        // 4. Felttekniker dokumenterer utført arbeid -> Under utbedring -> Til kontroll
        mvc.perform(patch("/api/avvik/" + id)
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Under utbedring\"}"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/avvik/" + id + "/vurderinger")
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vurderingstype\":\"Utført arbeid\",\"innhold\":\"Stikkrenne spylt og drenert.\"}"))
                .andExpect(status().isCreated());

        mvc.perform(patch("/api/avvik/" + id)
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Til kontroll\"}"))
                .andExpect(status().isOk());

        // 5. Kvalitetsingeniør legger inn kvalitetskontroll, koordinator lukker
        mvc.perform(post("/api/avvik/" + id + "/vurderinger")
                        .session(kvalitet)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vurderingstype\":\"Kvalitetskontroll\",\"innhold\":\"Dokumentasjon godkjent.\"}"))
                .andExpect(status().isCreated());

        mvc.perform(patch("/api/avvik/" + id)
                        .session(koordinator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Lukket\",\"kommentar\":\"Verifisert og lukket\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avvik.status").value("LUKKET"))
                .andExpect(jsonPath("$.avvik.lukketTid").isNotEmpty())
                .andExpect(jsonPath("$.vurderinger", hasSize(3)));

        // Verifiser at historikken er komplett og uforanderlig
        mvc.perform(get("/api/avvik/" + id + "/historikk").session(koordinator))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(6))));
    }

    @Test
    void tc09_mykArkiveringSkjulerAvvikMenBevarerHistorikkIDatabasen() throws Exception {
        MockHttpSession koordinator = loggInnSom("koordinator@railtrack.example");

        String opprettetJson = mvc.perform(post("/api/avvik")
                        .session(koordinator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "omradeId": 1,
                                  "kategoriId": 5,
                                  "tittel": "Feilregistrering for arkivtest",
                                  "sted": "Teststasjon",
                                  "beskrivelse": "Opprettet for å verifisere myk arkivering.",
                                  "alvorlighetsgrad": "Lav"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ekstraherAvvikId(opprettetJson);

        mvc.perform(delete("/api/avvik/" + id)
                        .param("kommentar", "Test av myk arkivering")
                        .session(koordinator))
                .andExpect(status().isNoContent());

        // Skjult fra API-oppslag
        mvc.perform(get("/api/avvik/" + id).session(koordinator))
                .andExpect(status().isNotFound());

        // Ikke-eksisterende ID gir 404
        mvc.perform(delete("/api/avvik/999999").session(koordinator))
                .andExpect(status().isNotFound());

        // Men uforanderlig historikk ligger trygt bevart i PostgreSQL (ON DELETE RESTRICT)
        long historikkAntall = jdbc.sql("SELECT COUNT(*) FROM avvik_historikk WHERE avvik_id = :id")
                .param("id", id)
                .query(Long.class)
                .single();
        assertThat(historikkAntall).isGreaterThanOrEqualTo(2L);
    }

    @Test
    void tc10_ledelsesstatistikkOppdateresDynamiskEtterNyttKritiskAvvik() throws Exception {
        MockHttpSession koordinator = loggInnSom("koordinator@railtrack.example");

        String forJson = mvc.perform(get("/api/statistikk").session(koordinator))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Matcher mFor = Pattern.compile("\"totaltKritiskeAapne\"\\s*:\\s*(\\d+)").matcher(forJson);
        assertThat(mFor.find()).isTrue();
        long kritiskeFor = Long.parseLong(mFor.group(1));

        mvc.perform(post("/api/avvik")
                        .session(koordinator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "omradeId": 2,
                                  "kategoriId": 1,
                                  "tittel": "Solsyng i spor ved km 188",
                                  "sted": "Fjellstrekning km 188",
                                  "beskrivelse": "Akutt sporfeil som krever umiddelbar oppfølging.",
                                  "alvorlighetsgrad": "Kritisk"
                                }
                                """))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/statistikk").session(koordinator))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totaltKritiskeAapne").value(kritiskeFor + 1));
    }

    @Test
    void tc11_mobilPwaOgRotRedirectErTilgjengelige() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "/web/"));

        mvc.perform(get("/felt/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("RailTrack Felt")));

        mvc.perform(get("/felt/manifest.webmanifest"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("RailTrack Felt")));
    }

    @Test
    void tc12_sikkerhetOgDataintegritet_sesjonsrotasjonLengdevalideringOgHistorikkTrigger() throws Exception {
        // 1. Sesjons-ID roteres ved innlogging (session fixation-vern)
        MockHttpSession forrige = new MockHttpSession();
        String gammelSessionId = forrige.getId();
        MvcResult loginRes = mvc.perform(post("/api/login")
                        .session(forrige)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"epost\":\"felttekniker@railtrack.example\",\"passord\":\"railtrack2026\"}"))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(loginRes.getRequest().getSession(false).getId()).isNotEqualTo(gammelSessionId);

        // 2. For lang vedleggRef (> 255 tegn) avvises med 400 (ikke 500 fra databasen)
        String forLangRef = "a".repeat(260);
        mvc.perform(post("/api/avvik")
                        .session((MockHttpSession) loginRes.getRequest().getSession(false))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "omradeId": 1,
                                  "kategoriId": 1,
                                  "tittel": "Test av maks lengde",
                                  "sted": "Teststed km 10",
                                  "beskrivelse": "Verifiserer at for lang vedleggsreferanse gir 400.",
                                  "alvorlighetsgrad": "Lav",
                                  "vedleggRef": "%s"
                                }
                                """.formatted(forLangRef)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.feil").exists());

        // 3. PostgreSQL-trigger blokkerer UPDATE og DELETE på avvik_historikk
        assertThatThrownBy(() -> jdbc.sql("UPDATE avvik_historikk SET ny_verdi = 'manipulert' WHERE historikk_id = 1").update())
                .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("DELETE FROM avvik_historikk WHERE historikk_id = 1").update())
                .isInstanceOf(DataAccessException.class);

        // 4. Alle Vaadin-layout- og view-klasser har eksplisitt sikkerhetsannotasjon (Vaadin 25 parent-layout-sjekk)
        assertThat(no.nordicbit.railtrack.web.MainLayout.class.isAnnotationPresent(jakarta.annotation.security.PermitAll.class)).isTrue();
        assertThat(no.nordicbit.railtrack.web.AvvikOversiktView.class.isAnnotationPresent(jakarta.annotation.security.PermitAll.class)).isTrue();
        assertThat(no.nordicbit.railtrack.web.InspeksjonView.class.isAnnotationPresent(jakarta.annotation.security.PermitAll.class)).isTrue();
        assertThat(no.nordicbit.railtrack.web.LedelseDashboardView.class.isAnnotationPresent(jakarta.annotation.security.RolesAllowed.class)).isTrue();
        assertThat(no.nordicbit.railtrack.web.LoginView.class.isAnnotationPresent(com.vaadin.flow.server.auth.AnonymousAllowed.class)).isTrue();
        assertThat(no.nordicbit.railtrack.web.TilgangNektetView.class.isAnnotationPresent(com.vaadin.flow.server.auth.AnonymousAllowed.class)).isTrue();

        // 5. Hvert eneste avvik i databasen har minst ett sporingsinnslag i avvik_historikk (V6)
        long utenHistorikk = jdbc.sql("""
                SELECT COUNT(*) FROM avvik a
                WHERE NOT EXISTS (SELECT 1 FROM avvik_historikk h WHERE h.avvik_id = a.avvik_id)
                """).query(Long.class).single();
        assertThat(utenHistorikk).isZero();
    }

    @Test
    void tc13_rolletilpasning_feltteknikerDataminimeringStedsforslagOgLedelseTrend() throws Exception {
        MockHttpSession koordinator = loggInnSom("koordinator@railtrack.example");
        MockHttpSession tekniker = loggInnSom("felttekniker@railtrack.example");
        MockHttpSession ledelse = loggInnSom("ledelse@railtrack.example");

        // 1. Koordinator oppretter et avvik (ikke tildelt felttekniker)
        String opprettetJson = mvc.perform(post("/api/avvik")
                        .session(koordinator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "omradeId": 1,
                                  "kategoriId": 2,
                                  "tittel": "Skjult for annen felttekniker inntil tildelt",
                                  "sted": "Kontorstasjon km 12",
                                  "beskrivelse": "Verifiserer serverside dataminimering for Felttekniker.",
                                  "alvorlighetsgrad": "Middels"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ekstraherAvvikId(opprettetJson);

        // Felttekniker skal IKKE se dette avviket i sin liste, og heller ikke via direkte ID-oppslag (IDOR-vern)
        mvc.perform(get("/api/avvik").param("sok", "Kontorstasjon km 12").session(tekniker))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(get("/api/avvik/" + id).session(tekniker))
                .andExpect(status().isForbidden());

        mvc.perform(patch("/api/avvik/" + id)
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Til kontroll\"}"))
                .andExpect(status().isForbidden());

        // Så snart koordinator tildeler oppdraget (med oppdragsbeskrivelse, END-03) til Henrik (bruker_id = 1), vises det i «Mine oppdrag»
        mvc.perform(patch("/api/avvik/" + id)
                        .session(koordinator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ansvarligId":1,
                                  "oppdragsbeskrivelse":"Kontroller signalskap ved Kontorstasjon km 12 og dokumenter måling.",
                                  "kommentar":"Tildelt felttekniker"
                                }
                                """))
                .andExpect(status().isOk());

        mvc.perform(get("/api/avvik").param("sok", "Kontorstasjon km 12").session(tekniker))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].ansvarligId").value(1));

        // 2. Metadata inneholder kjente steder per område for stedsforslag
        mvc.perform(get("/api/metadata").session(tekniker))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stederPerOmrade.1").isArray())
                .andExpect(jsonPath("$.stederPerOmrade.2").isArray());

        // 3. Ledelsesstatistikk inneholder 12-måneders sesongtrend (uten kartesisk duplisering), år-over-år sammenligning og triage-tellere
        mvc.perform(get("/api/statistikk").session(ledelse))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trendSiste7Dager", hasSize(7)))
                .andExpect(jsonPath("$.trendSiste4Uker", hasSize(4)))
                .andExpect(jsonPath("$.trendSiste12Maaneder", hasSize(12)))
                .andExpect(jsonPath("$.sesongPerKategori", hasSize(60)))
                .andExpect(jsonPath("$.trendSiste12Maaneder[10].innmeldte").value(org.hamcrest.Matchers.lessThan(50)))
                .andExpect(jsonPath("$.periodeSammenligning.innmeldteNaa30d").isNumber())
                .andExpect(jsonPath("$.periodeSammenligning.innmeldteFjor30d").isNumber())
                .andExpect(jsonPath("$.ikkeTildelteAapne").isNumber())
                .andExpect(jsonPath("$.tilKontroll").isNumber());
    }

    @Test
    void tc14_end01_bilderOgDokumenterOpplastingNedlastingOgSikkerhet() throws Exception {
        MockHttpSession tekniker = loggInnSom("felttekniker@railtrack.example");
        MockHttpSession ledelse = loggInnSom("ledelse@railtrack.example");

        // 1. Demovedlegg (PNG + PDF) finnes på avvik #2 og kan lastes ned med trygge sikkerhetsheadere
        mvc.perform(get("/api/avvik/2").session(tekniker))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vedlegg", hasSize(greaterThanOrEqualTo(2))));

        mvc.perform(get("/api/avvik/2/vedlegg/1").session(tekniker))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().contentType("image/png"));

        // 2. Uautentisert nedlasting av vedlegg må avvises med 401
        mvc.perform(get("/api/avvik/2/vedlegg/1"))
                .andExpect(status().isUnauthorized());

        // 3. Gyldig PNG-opplasting fra felttekniker -> 201 Created + logget i historikk
        byte[] gyldigPng = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAHgAAABICAIAAACyfKYoAAAArklEQVR4nO3QQQ2DUBQAwSeiLlBSE+isJM6ce8DFp10mWQGbmdf21oLm9oOHBBp0K9CgW4EG3Qo06FagQbcCDboVaNCt5ji/WhBo0K1Ag24FGnQr0KBbgf4H6Nk/Tws06FagQbcCDboVaNCtQINuBRp0K9CgW4EG3Qo06FagQbe6B1qgfy7QoFuBBt0KNOhWoEG3Ag26FWjQrUCDbgUadCvQoFuBBt0KNOhWoBd1AfNF0J+AT6kZAAAAAElFTkSuQmCC");
        MockMultipartFile pngFil = new MockMultipartFile("fil", "../feltfoto-spv14.png", "image/png", gyldigPng);
        mvc.perform(multipart("/api/avvik/2/vedlegg").file(pngFil).session(tekniker))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.filnavn").value("feltfoto-spv14.png"))
                .andExpect(jsonPath("$.innholdstype").value("image/png"));

        // 4. Gyldig PDF-dokument -> 201 Created
        byte[] gyldigPdf = "%PDF-1.4\n1 0 obj <<>> endobj\n%%EOF\n".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile pdfFil = new MockMultipartFile("fil", "maaleskjema.pdf", "application/pdf", gyldigPdf);
        mvc.perform(multipart("/api/avvik/2/vedlegg").file(pdfFil).session(tekniker))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.innholdstype").value("application/pdf"));

        // 5. Ulovlig MIME-type (HTML/XSS) -> 400 Bad Request
        MockMultipartFile htmlFil = new MockMultipartFile("fil", "ond.html", "text/html",
                "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));
        mvc.perform(multipart("/api/avvik/2/vedlegg").file(htmlFil).session(tekniker))
                .andExpect(status().isBadRequest());

        // 6. Forfalsket PNG (feil magic bytes) -> 400 Bad Request
        MockMultipartFile falskPng = new MockMultipartFile("fil", "falsk.png", "image/png",
                "ikke-en-ekte-png".getBytes(StandardCharsets.UTF_8));
        mvc.perform(multipart("/api/avvik/2/vedlegg").file(falskPng).session(tekniker))
                .andExpect(status().isBadRequest());

        // 7. Skrivebeskyttet ledelse får 403 ved forsøk på opplasting
        mvc.perform(multipart("/api/avvik/2/vedlegg").file(pngFil).session(ledelse))
                .andExpect(status().isForbidden());
    }

    @Test
    void tc15_end02_komponentregisterArverOmradeKategoriStedOgEksaktDuplikat() throws Exception {
        MockHttpSession tekniker = loggInnSom("felttekniker@railtrack.example");

        // 1. Metadata inneholder 15 beskrevne komponenter med kartkoordinater på tvers av Område 1-3
        mvc.perform(get("/api/metadata").session(tekniker))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.komponenter", hasSize(15)))
                .andExpect(jsonPath("$.komponenter[0].breddegrad").isNumber())
                .andExpect(jsonPath("$.komponenter[0].lengdegrad").isNumber())
                .andExpect(jsonPath("$.komponenter[0].kmPosisjon").isNumber());

        // Banekartets statiske ressurser (vendoret Leaflet + RailTrackMap) er tilgjengelige
        mvc.perform(get("/vendor/leaflet/leaflet.js")).andExpect(status().isOk());
        mvc.perform(get("/vendor/railtrack-map.js")).andExpect(status().isOk());

        // 2. Alle eksisterende migrerte/seedede avvik fra V1-V7 er koblet til en beskrevet komponent
        long utenKomponent = jdbc.sql("SELECT COUNT(*) FROM avvik WHERE avvik_id <= 58 AND komponent_id IS NULL")
                .query(Long.class).single();
        assertThat(utenKomponent).isZero();

        // 3. Opprettelse med KUN komponentId (uten område/kategori/sted i payload) arver disse fra komponenten
        long spv104Id = jdbc.sql("SELECT komponent_id FROM komponenter WHERE kode = 'SPV-104'")
                .query(Long.class).single();

        mvc.perform(post("/api/avvik")
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "komponentId": %d,
                                  "tittel": "Slark i tungespiss på SPV-104",
                                  "beskrivelse": "Avdekket 2 mm slark ved visuell inspeksjon av sporveksel 14.",
                                  "alvorlighetsgrad": "Høy"
                                }
                                """.formatted(spv104Id)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.avvik.komponentKode").value("SPV-104"))
                .andExpect(jsonPath("$.avvik.omradeNavn").value("Område 1"))
                .andExpect(jsonPath("$.avvik.kategoriNavn").value("Spor"))
                .andExpect(jsonPath("$.avvik.sted").value("Stasjon Øst — sporveksel 14"));

        // 4. Duplikatsjekk på eksakt komponentId returnerer treff på SPV-104 øverst
        mvc.perform(get("/api/avvik/duplikater")
                        .param("komponentId", String.valueOf(spv104Id))
                        .session(tekniker))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].komponentKode").value("SPV-104"));
    }

    @Test
    void tc16_end03_beskrevneInspeksjonsoppdragOgPaakrevdOppdragsbeskrivelse() throws Exception {
        MockHttpSession koordinator = loggInnSom("koordinator@railtrack.example");
        MockHttpSession tekniker = loggInnSom("felttekniker@railtrack.example");

        long kl309Id = jdbc.sql("SELECT komponent_id FROM komponenter WHERE kode = 'KL-309'")
                .query(Long.class).single();

        // 1. Koordinator kan IKKE opprette ubeskrevet inspeksjonsoppdrag -> 400
        mvc.perform(post("/api/inspeksjonsoppdrag")
                        .session(koordinator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "komponentId": %d,
                                  "tildeltTilId": 1,
                                  "tittel": "Ubeskrevet oppdrag",
                                  "beskrivelse": "  "
                                }
                                """.formatted(kl309Id)))
                .andExpect(status().isBadRequest());

        // 2. Felttekniker kan IKKE opprette inspeksjonsoppdrag -> 403
        mvc.perform(post("/api/inspeksjonsoppdrag")
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "komponentId": %d,
                                  "tildeltTilId": 1,
                                  "tittel": "Ikke tillatt",
                                  "beskrivelse": "Felttekniker kan ikke opprette egne inspeksjonsoppdrag."
                                }
                                """.formatted(kl309Id)))
                .andExpect(status().isForbidden());

        // 3. Koordinator oppretter beskrevet inspeksjonsoppdrag -> 201 Created
        String oppdragJson = mvc.perform(post("/api/inspeksjonsoppdrag")
                        .session(koordinator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "komponentId": %d,
                                  "tildeltTilId": 1,
                                  "tittel": "Kontroll av isolatorer på KL-309",
                                  "beskrivelse": "Inspiser samtlige isolatorer og strammefester på KL-309 og meld avvik ved sprekkdannelse.",
                                  "planlagtDato": "2026-12-03"
                                }
                                """.formatted(kl309Id)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.komponentKode").value("KL-309"))
                .andExpect(jsonPath("$.status").value("PLANLAGT"))
                .andReturn().getResponse().getContentAsString();
        Matcher mOpp = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(oppdragJson);
        assertThat(mOpp.find()).isTrue();
        long oppdragId = Long.parseLong(mOpp.group(1));

        // 4. Felttekniker melder avvik direkte fra inspeksjonsoppdraget (arver komponent automatisk)
        String avvikFraInsp = mvc.perform(post("/api/avvik")
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "inspeksjonsoppdragId": %d,
                                  "tittel": "Sprekk i porselensisolator på KL-309",
                                  "beskrivelse": "Observert synlig sprekk på øvre isolator under planlagt inspeksjon.",
                                  "alvorlighetsgrad": "Høy"
                                }
                                """.formatted(oppdragId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.avvik.komponentKode").value("KL-309"))
                .andExpect(jsonPath("$.avvik.inspeksjonsoppdragId").value(oppdragId))
                .andReturn().getResponse().getContentAsString();
        long avvikId = ekstraherAvvikId(avvikFraInsp);

        // 5. Koordinator kan IKKE tildele dette avviket til Felttekniker uten oppdragsbeskrivelse -> 400
        mvc.perform(patch("/api/avvik/" + avvikId)
                        .session(koordinator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ansvarligId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.feil", containsString("oppdragsbeskrivelse")));

        // 6. Med tydelig oppdragsbeskrivelse lykkes tildeling -> 200 OK + logget i historikk
        mvc.perform(patch("/api/avvik/" + avvikId)
                        .session(koordinator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ansvarligId": 1,
                                  "oppdragsbeskrivelse": "Skift øvre porselensisolator på KL-309 etter spenningsutkobling og dokumenter med bilde."
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avvik.status").value("TILDELT"))
                .andExpect(jsonPath("$.avvik.oppdragsbeskrivelse", containsString("porselensisolator")));

        // 7. Felttekniker kan fullføre inspeksjonsoppdraget
        mvc.perform(patch("/api/inspeksjonsoppdrag/" + oppdragId)
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Fullført\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FULLFORT"));
    }

    @Test
    void tc20_v2_godkjentAvKvalitetDriftsmodellOgRolleavgrensning() throws Exception {
        MockHttpSession koordinator = loggInnSom("koordinator@railtrack.example");
        MockHttpSession feltingenior = loggInnSom("feltingenior@railtrack.example");
        MockHttpSession geolog = loggInnSom("geolog@railtrack.example");

        // 1. /api/me og /api/metadata eksponerer aktiv driftsmodell (standard KOORDINATOR_STYRT)
        mvc.perform(get("/api/me").session(koordinator))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driftsmodell").value("KOORDINATOR_STYRT"));

        mvc.perform(get("/api/metadata").session(koordinator))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driftsmodell").value("KOORDINATOR_STYRT"));

        // 2. Avvik #4 (Til kontroll med Kvalitetskontroll-vurdering i V2 seed) returnerer godkjentAvKvalitet = true
        mvc.perform(get("/api/avvik/4").session(koordinator))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avvik.status").value("TIL_KONTROLL"))
                .andExpect(jsonPath("$.avvik.godkjentAvKvalitet").value(true));

        // 3. Geolog kan IKKE sette status til «Til kontroll» (403 — kun «Under vurdering» er tillatt)
        mvc.perform(patch("/api/avvik/3")
                        .session(geolog)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Til kontroll\"}"))
                .andExpect(status().isForbidden());

        // 4. Feltingeniør kan skrive teknisk oppdragsbeskrivelse, men blokkeres (403) fra å tildele eller lukke i KOORDINATOR_STYRT
        mvc.perform(patch("/api/avvik/3")
                        .session(feltingenior)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oppdragsbeskrivelse\":\"Skift skadet hengestag i mast 42 og mål linjehøyde etter montasje.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avvik.oppdragsbeskrivelse", containsString("hengestag")));

        mvc.perform(patch("/api/avvik/3")
                        .session(feltingenior)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ansvarligId\":1}"))
                .andExpect(status().isForbidden());

        mvc.perform(patch("/api/avvik/4")
                        .session(feltingenior)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Lukket\"}"))
                .andExpect(status().isForbidden());

        // 5. Ingen andre enn Kvalitetsingeniør kan forfalske «Kvalitetskontroll», og Felttekniker kan ikke skrive «Teknisk tiltak»
        MockHttpSession tekniker = loggInnSom("felttekniker@railtrack.example");
        mvc.perform(post("/api/avvik/2/vurderinger")
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vurderingstype\":\"Kvalitetskontroll\",\"innhold\":\"Forsøk på å forfalske godkjenning\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/avvik/2/vurderinger")
                        .session(tekniker)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vurderingstype\":\"Teknisk tiltak\",\"innhold\":\"Forsøk på å omgå oppdragsbeskrivelse\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/avvik/3/vurderinger")
                        .session(geolog)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vurderingstype\":\"Kvalitetskontroll\",\"innhold\":\"Geolog skal ikke kunne godkjenne kvalitet\"}"))
                .andExpect(status().isForbidden());

        // 6. Ugyldig sti-parameter (/api/avvik/abc) gir ren 400 Bad Request, ikke 500
        mvc.perform(get("/api/avvik/abc").session(koordinator))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.feil").exists());

        // 7. Regresjonstest: AvvikOversiktView konstrueres feilfritt for samtlige 6 roller (inkl. Geolog & Kvalitetsingeniør)
        for (var bruker : brukerRepository.hentAlleAktive()) {
            var fakeSec = new no.nordicbit.railtrack.web.SecurityHelper(null, tilgangsKontroll) {
                @Override
                public java.util.Optional<no.nordicbit.railtrack.bruker.BrukerInfo> innloggetBruker() {
                    return java.util.Optional.of(bruker);
                }
            };
            var view = new no.nordicbit.railtrack.web.AvvikOversiktView(
                    avvikTjeneste, inspeksjonTjeneste, vedleggTjeneste,
                    statistikkTjeneste, komponentRepository, brukerRepository, fakeSec);
            assertThat(view).as("AvvikOversiktView skal instansieres feilfritt for " + bruker.rolle()).isNotNull();
            if (bruker.rolle() == no.nordicbit.railtrack.bruker.Rolle.LEDELSE
                    || bruker.rolle() == no.nordicbit.railtrack.bruker.Rolle.DRIFTSKOORDINATOR
                    || bruker.rolle() == no.nordicbit.railtrack.bruker.Rolle.KVALITETSINGENIOR) {
                var ledView = new no.nordicbit.railtrack.web.LedelseDashboardView(
                        statistikkTjeneste, avvikTjeneste, inspeksjonTjeneste, komponentRepository, fakeSec);
                assertThat(ledView).as("LedelseDashboardView skal instansieres feilfritt for " + bruker.rolle()).isNotNull();
            }
        }
    }
}
