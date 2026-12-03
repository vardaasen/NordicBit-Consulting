package no.nordicbit.railtrack;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Ende-til-ende integrasjonstest (TC-21) for konfigurerbar Driftsmodell = FELTINGENIOR_UTVIDET (ADR-008).
 * Beviser at skifte av miljøvariabelen RAILTRACK_DRIFTSMODELL gir Feltingeniør utsendelse og lukking
 * uten én eneste kodeendring.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@TestPropertySource(properties = "railtrack.driftsmodell=FELTINGENIOR_UTVIDET")
class DriftsmodellUtvidetIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Test
    void tc21_driftsmodellUtvidet_feltingeniorKanTildeleOppretteInspeksjonOgLukke() throws Exception {
        MvcResult login = mvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"epost\":\"feltingenior@railtrack.example\",\"passord\":\"railtrack2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driftsmodell").value("FELTINGENIOR_UTVIDET"))
                .andReturn();
        MockHttpSession feltingenior = (MockHttpSession) login.getRequest().getSession(false);
        assertThat(feltingenior).isNotNull();

        mvc.perform(get("/api/me").session(feltingenior))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driftsmodell").value("FELTINGENIOR_UTVIDET"));

        // Feltingeniør kan tildele med påkrevd oppdragsbeskrivelse
        mvc.perform(patch("/api/avvik/3")
                        .session(feltingenior)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ansvarligId": 1,
                                  "oppdragsbeskrivelse": "Skift skadet hengestag i mast 42 og mål linjehøyde etter montasje."
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avvik.ansvarligId").value(1));

        // Feltingeniør kan opprette beskrevet inspeksjonsoppdrag
        long spvId = jdbc.sql("SELECT komponent_id FROM komponenter WHERE kode = 'SPV-104'")
                .query(Long.class).single();
        mvc.perform(post("/api/inspeksjonsoppdrag")
                        .session(feltingenior)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "komponentId": %d,
                                  "tildeltTilId": 1,
                                  "tittel": "Kontroll av sporvekselvarme SPV-104",
                                  "beskrivelse": "Kontroller termostat og varmeelement før frost.",
                                  "planlagtDato": "2026-12-04"
                                }
                                """.formatted(spvId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.komponentKode").value("SPV-104"));

        // Feltingeniør kan lukke kvalitetskontrollert avvik (#4)
        mvc.perform(patch("/api/avvik/4")
                        .session(feltingenior)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Lukket\",\"kommentar\":\"Lukket under utvidet driftsmodell\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avvik.status").value("LUKKET"));
    }
}
