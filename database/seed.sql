-- RailTrack v2 (Bane NOR) — 100 % syntetiske og fiktive demodata (RFC 2606-domener)
-- Passord for alle fiktive demobrukere (BCrypt): railtrack2026

INSERT INTO omrader (navn, beskrivelse) VALUES
    ('Område 1', 'Fiktivt driftsområde 1 — Østlig hovedstrekning'),
    ('Område 2', 'Fiktivt driftsområde 2 — Fjord- og fjellstrekning'),
    ('Område 3', 'Fiktivt driftsområde 3 — Nordlig banestrekning');

INSERT INTO kategorier (navn) VALUES
    ('Spor'),
    ('Signal'),
    ('Kontaktledning'),
    ('Grunnforhold og ras'),
    ('Sikkerhet og anlegg');

INSERT INTO brukere (navn, epost, passord_hash, rolle) VALUES
    ('Henrik Solberg',  'felttekniker@railtrack.example', '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'FELTTEKNIKER'),
    ('Ingrid Dalen',    'feltingenior@railtrack.example', '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'FELTINGENIOR'),
    ('Mads Fjeld',      'geolog@railtrack.example',       '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'GEOLOG'),
    ('Nora Lindqvist',  'kvalitet@railtrack.example',     '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'KVALITETSINGENIOR'),
    ('Kari Haugen',     'koordinator@railtrack.example',  '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'DRIFTSKOORDINATOR'),
    ('Olav Strand',     'ledelse@railtrack.example',      '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'LEDELSE');

-- END-02: 15 beskrevne fiktive jernbanekomponenter med syntetiske kartkoordinater langs Område 1–3
INSERT INTO komponenter (kode, navn, omrade_id, kategori_id, sted, breddegrad, lengdegrad, km_posisjon, beskrivelse) VALUES
    ('SPV-104', 'Sporveksel 14 — hovedspor',          1, 1, 'Stasjon Øst — sporveksel 14',   59.9560, 11.0450,  21.00, 'Elektrisk drevet sporveksel med vekselvarme på innkjør øst.'),
    ('SIG-102', 'Hovedsignal 14B med signalskap',     1, 2, 'Stasjon Øst — sporveksel 14',   59.9542, 11.0490,  21.20, 'Hovedsignal og tilhørende reléskap 14B ved innkjør Stasjon Øst.'),
    ('KL-112',  'Kontaktledning mast og utligger 112',1, 3, 'Strekning Øst km 48,2',         60.1939, 11.1004,  48.20, 'Kontaktledningsmast med dobbel utligger i kurve.'),
    ('DRN-115', 'Stikkrenne og avskjæringsgrøft 115', 1, 4, 'Skjæring Øst km 52,0',          60.2285, 11.1580,  52.00, 'Overvannsdrenering langs leirskråning på østre linje.'),
    ('SIK-107', 'Sikkerhetsgjerde planovergang 7',    1, 5, 'Planovergang 7 — sørside',      60.0320, 11.0640,  31.00, 'Sikringsgjerde og varselskilt ved gangvei og planovergang 7.'),

    ('SPV-208', 'Sporveksel 8 — Fjordstasjon',        2, 1, 'Fjordstasjon — spor 2',         60.6290,  6.4106, 285.10, 'Hovedsporveksel ved kryssingsspor på Fjordstasjon.'),
    ('SIG-211', 'Akselteller sektor 211',             2, 2, 'Dalstasjon — innkjør vest',     60.6540,  6.8420, 241.00, 'Akselteller og balisegruppe ved vestre innkjør.'),
    ('KL-205',  'Bærelinje tunnelportal B',           2, 3, 'Fjelltunnel vest — portal B',   60.6019,  7.5042, 192.40, 'Oppheng og strammefeste for kontaktledning ved tunnelinnslag.'),
    ('SKJ-204', 'Fjellskjæring km 142,8',             2, 4, 'Skjæring km 142,8',             60.5336,  8.2064, 142.80, 'Boltesikret fjellskjæring med dreneringsgrøft i fjellstrekning.'),
    ('SIK-214', 'Rømningsskilt og tunnelbelysning',   2, 5, 'Fjelltunnel vest — portal A',   60.6048,  7.4790, 194.00, 'Nødbelysning og rømningsskilt ved vestre tunnelportal.'),

    ('BRU-318', 'Skinnefeste Elvebru nord',           3, 1, 'Elvebru nord km 218',           64.4680, 12.3160, 218.00, 'Bruoverbygning med direkte skinnefester og bolteforbindelser.'),
    ('SIG-303', 'Akselteller sidespor 3',             3, 2, 'Stasjon Nord — spor 3',         63.4362, 10.3991,   1.20, 'Akselteller for togdeteksjon ved sidespor 3 på Stasjon Nord.'),
    ('KL-309',  'Strammeanlegg kontaktledning 309',   3, 3, 'Nordbane km 231,5',             64.0148, 11.4954, 231.50, 'Loddstrammeanlegg og isolatorer for kontaktledning i nord.'),
    ('SKJ-312', 'Skråning og rassikringsnett km 240', 3, 4, 'Fjellside nord km 240,4',       64.6520, 12.6480, 240.40, 'Rassikringsnett og fanggjerde mot bratt fjellside.'),
    ('SIK-310', 'Bom og varslingslys planovergang 12',3, 5, 'Planovergang 12 — nord',        63.4680, 10.9230,  34.60, 'Vegsikringsanlegg med helbom og akustisk varsling.');

-- END-03: Beskrevne inspeksjonsoppdrag sendt ut av Driftskoordinator (bruker 5) til Felttekniker (bruker 1)
INSERT INTO inspeksjonsoppdrag (komponent_id, tildelt_til_id, opprettet_av_id, tittel, beskrivelse, status, planlagt_dato) VALUES
    (1,  1, 5, 'Kvartalskontroll av sporveksel 14',
     'Kontroller tungespiss, glidestoler, vekselvarme og låsekraft på SPV-104. Mål sporvidde og ta bilde dersom slitasje eller slark avdekkes.',
     'Planlagt', CURRENT_DATE),
    (13, 1, 5, 'Inspeksjon av strammevekter før frostperiode',
     'Kontroller loddhøyde, trinser og porselensisolatorer på strammeanlegg KL-309. Dokumenter med foto hvis ising eller skjevbelastning observeres.',
     'Pågår', CURRENT_DATE),
    (9,  1, 5, 'Visuell kontroll av drenering ved skjæring km 142,8',
     'Inspiser stikkrenne, vannføring og løsmasser i nedre del av fjellskjæring SKJ-204 etter nedbør. Meld avvik umiddelbart ved ny bevegelse.',
     'Planlagt', CURRENT_DATE + INTERVAL '1 day'),
    (11, 1, 5, 'Rutinekontroll av skinnefester på Elvebru nord',
     'Kontroller samtlige skinnefester og bolteforbindelser på bruoverbygning BRU-318 langs nordre landkar.',
     'Fullført', CURRENT_DATE - INTERVAL '1 day');

-- 6 kjerneavvik (ID 1–6) koblet til beskrevne komponenter og oppdragsbeskrivelser
INSERT INTO avvik (omrade_id, kategori_id, komponent_id, inspeksjonsoppdrag_id, innmelder_id, ansvarlig_id, tittel, sted, beskrivelse, oppdragsbeskrivelse, alvorlighetsgrad, status, opprettet_tid, oppdatert_tid, lukket_tid) VALUES
    (2, 4, 9,  NULL, 1, 2, 'Løse masser ved skjæring km 142', 'Skjæring km 142,8',
     'Registrert vannsig og løs pukk i fjellskjæring etter kraftig regn. Behov for geologisk risikovurdering.',
     NULL, 'Kritisk', 'Under vurdering', NOW() - INTERVAL '18 hours', NOW() - INTERVAL '4 hours', NULL),

    (1, 2, 2,  NULL, 1, 1, 'Ustabilt hovedsignal ved sporveksel 14', 'Stasjon Øst — sporveksel 14',
     'Signal skifter forsinket ved fuktig vær; observert på morgenskift og ettermiddagsskift.',
     'Bytt relékort i signalskap 14B på Hovedsignal 14B, mål isolasjonsmotstand på signalkabel og last opp foto av ferdig kobling før status settes til Til kontroll.',
     'Høy', 'Under utbedring', NOW() - INTERVAL '2 days', NOW() - INTERVAL '5 hours', NULL),

    (3, 1, 11, 4,    1, NULL, 'Slitasje på skinnefeste ved brufeste', 'Elvebru nord km 218',
     'To løse skinnefester observert ved rutinebefaring. Foreløpig ingen sporviddefeil.',
     NULL, 'Middels', 'Registrert', NOW() - INTERVAL '6 hours', NOW() - INTERVAL '6 hours', NULL),

    (2, 3, 8,  NULL, 1, 1, 'Slakk i bærelinje ved tunnelinnslag', 'Fjelltunnel vest — portal B',
     'Mindre avvik på stramming i kontaktledning; utbedring utført og dokumentert klar for kvalitetskontroll.',
     'Etterstram bærelinje ved Fjelltunnel vest — portal B til nominell spenning, kontroller kontakttrådhøyde og dokumenter utførelse før kontroll.',
     'Høy', 'Til kontroll', NOW() - INTERVAL '3 days', NOW() - INTERVAL '2 hours', NULL),

    (1, 5, 5,  NULL, 2, NULL, 'Skadet gjerde langs gangsti ved planovergang', 'Planovergang 7 — sørside',
     'Gjerdestolpe bøyd etter snørydding. Midlertidig sperring satt opp; trenger utbedring og tildeling.',
     NULL, 'Lav', 'Registrert', NOW() - INTERVAL '1 day', NOW() - INTERVAL '12 hours', NULL),

    (3, 2, 12, NULL, 2, 1, 'Feilmelding på akselteller ved sidespor', 'Stasjon Nord — spor 3',
     'Akselteller kalibrert på nytt, testkjørt og verifisert i henhold til prosedyre.',
     'Rekalibrer akselteller på Stasjon Nord spor 3 og gjennomfør testkjøring.',
     'Middels', 'Lukket', NOW() - INTERVAL '5 days', NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day');

-- Utvidede syntetiske demodata (siste 4 uker + 12 måneder sesongprofil for ledelsesoversikten)
INSERT INTO avvik (omrade_id, kategori_id, innmelder_id, ansvarlig_id, tittel, sted, beskrivelse, alvorlighetsgrad, status, opprettet_tid, oppdatert_tid, lukket_tid) VALUES
    -- Siste 4 uker
    (1, 1, 2, 1, 'Løs skinneskjøt ved plattform 2',          'Stasjon Øst — spor 2',         'Fiktivt historisk avvik fra forrige periode; utbedret og verifisert.', 'Middels', 'Lukket', NOW() - INTERVAL '27 days', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days'),
    (2, 4, 3, 3, 'Mindre steinsprang i grøft km 138',        'Skjæring km 138,4',            'Fiktivt historisk avvik; geolog befarte og grøft ble renset.',         'Høy',     'Lukket', NOW() - INTERVAL '26 days', NOW() - INTERVAL '24 days', NOW() - INTERVAL '24 days'),
    (3, 2, 2, 2, 'Periodisk feil på sporfelt 9',             'Stasjon Nord — sporfelt 9',    'Fiktivt historisk signalavvik; kabelskjøt byttet.',                    'Middels', 'Lukket', NOW() - INTERVAL '25 days', NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days'),
    (1, 5, 5, 1, 'Manglende skilt ved planovergang 4',       'Planovergang 4 — nord',        'Fiktivt historisk sikkerhetsavvik; nytt skilt montert.',               'Lav',     'Lukket', NOW() - INTERVAL '24 days', NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days'),
    (2, 3, 2, 2, 'Slitt isolator på mast 44',                'Fjellstrekning mast 44',       'Fiktivt historisk kontaktledningsavvik; isolator skiftet.',            'Middels', 'Lukket', NOW() - INTERVAL '23 days', NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days'),
    (3, 1, 4, 1, 'Ujevn ballast ved sporveksel 3',           'Stasjon Nord — sporveksel 3',  'Fiktivt historisk sporavvik; pakket og kontrollmålt.',                 'Middels', 'Lukket', NOW() - INTERVAL '22 days', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days'),
    (1, 2, 2, 2, 'Svak lampe i dvergsignal 7',               'Stasjon Øst — spor 4',         'Fiktivt historisk signalavvik; LED-modul erstattet.',                  'Lav',     'Lukket', NOW() - INTERVAL '21 days', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days'),
    (2, 4, 3, 3, 'Tett stikkrenne ved kulvert km 146',       'Kulvert km 146,1',             'Fiktivt historisk avvik; spylt og drenert etter regnvær.',             'Høy',     'Lukket', NOW() - INTERVAL '19 days', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days'),
    (3, 5, 5, 1, 'Skadet lås på teknisk bu',                 'Elvebru nord — teknisk bu',    'Fiktivt historisk anleggsavvik; ny låsesylinder montert.',             'Lav',     'Lukket', NOW() - INTERVAL '18 days', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days'),
    (1, 1, 2, 2, 'Sporviddeavvik i kurve km 48',             'Østlig hovedstrekning km 48',  'Fiktivt historisk sporavvik; justert innenfor toleranse.',             'Høy',     'Lukket', NOW() - INTERVAL '17 days', NOW() - INTERVAL '15 days', NOW() - INTERVAL '15 days'),
    (2, 3, 4, 1, 'Løs jordingsleder ved portal A',           'Fjelltunnel vest — portal A',  'Fiktivt historisk kontaktledningsavvik; festet og målt.',              'Middels', 'Lukket', NOW() - INTERVAL '16 days', NOW() - INTERVAL '15 days', NOW() - INTERVAL '15 days'),
    (3, 2, 2, 2, 'Forsinket melding fra akselteller 5',      'Stasjon Nord — spor 1',        'Fiktivt historisk signalavvik; rekalibrert og godkjent.',              'Middels', 'Lukket', NOW() - INTERVAL '16 days', NOW() - INTERVAL '14 days', NOW() - INTERVAL '14 days'),
    (2, 1, 2, 2, 'Begynnende sprekker i svilleparti km 150', 'Fjellstrekning km 150,2',      'Overvåkes fra forrige periode; planlagt utskifting.',                  'Middels', 'Under utbedring', NOW() - INTERVAL '15 days', NOW() - INTERVAL '3 days', NULL),
    (2, 4, 3, 3, 'Vannansamling i skjæring km 141',          'Skjæring km 141,5',            'Økt avrenning etter nedbør; drenert og dokumentert.',                  'Høy',     'Lukket', NOW() - INTERVAL '13 days', NOW() - INTERVAL '11 days', NOW() - INTERVAL '11 days'),
    (1, 2, 2, 2, 'Feilindikasjon i sporvekselvarme 11',      'Stasjon Øst — sporveksel 11',  'Sikring og termostat skiftet og funksjonstestet.',                     'Middels', 'Lukket', NOW() - INTERVAL '12 days', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days'),
    (2, 4, 3, 3, 'Utvasking i skråning ved km 143',          'Skjæring km 143,1',            'Midlertidig sikring utført; geologisk oppfølging avsluttet.',          'Høy',     'Lukket', NOW() - INTERVAL '11 days', NOW() - INTERVAL '8 days',  NOW() - INTERVAL '8 days'),
    (3, 3, 2, 1, 'Isdannelse på utligger ved tunnel',        'Nordlig tunnel — portal sør',  'Fjernet og kontrollert klaring mot strømavtaker.',                     'Middels', 'Lukket', NOW() - INTERVAL '10 days', NOW() - INTERVAL '8 days',  NOW() - INTERVAL '8 days'),
    (1, 1, 4, 1, 'Slitt laskebolt ved overgang km 52',       'Østlig hovedstrekning km 52',  'Bolt byttet og momenttrukket etter prosedyre.',                        'Lav',     'Lukket', NOW() - INTERVAL '9 days',  NOW() - INTERVAL '7 days',  NOW() - INTERVAL '7 days'),
    (2, 4, 3, 3, 'Løs fjellblokk over dreneringsgrøft',      'Skjæring km 142,8',            'Observert sprekkdannelse i øvre del av skjæring; krever rasvurdering.','Kritisk', 'Under vurdering', NOW() - INTERVAL '4 days', NOW() - INTERVAL '1 day', NULL),
    (2, 4, 3, NULL, 'Tett kulvert med overflatevann',        'Kulvert km 144,0',             'Vann renner inn mot sporballast etter kraftig regn.',                  'Høy',     'Registrert', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days', NULL),
    (1, 2, 2, 2, 'Sporfelt 14 blinker periodisk rødt',       'Stasjon Øst — sporveksel 14',  'Feilsøking pågår på isolerte skjøter og kabelinntak.',                 'Høy',     'Under utbedring', NOW() - INTERVAL '3 days', NOW() - INTERVAL '8 hours', NULL),
    (2, 3, 2, 1, 'Slitasje på kontakttråd ved km 147',       'Fjellstrekning km 147,5',      'Målt under varselgrense ved befaring; utbedring utført, klar kontroll.','Middels','Til kontroll', NOW() - INTERVAL '5 days', NOW() - INTERVAL '6 hours', NULL),
    (3, 1, 5, NULL, 'Sigevann ved brukar km 218',            'Elvebru nord km 218',          'Observerte fuktige masser ved nordre brukar; bør vurderes.',           'Middels', 'Registrert', NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day', NULL),
    (1, 5, 5, 1, 'Skadet bomarm på planovergang 7',          'Planovergang 7 — sørside',     'Bomarm rettet og testet; venter på sluttkontroll.',                    'Høy',     'Til kontroll', NOW() - INTERVAL '2 days', NOW() - INTERVAL '4 hours', NULL),
    (2, 2, 2, 2, 'Kommunikasjonsbrudd til signalskap 22',    'Fjelltunnel vest — portal B',  'Reservekobling aktiv; feilsøking på fiberforbindelse pågår.',          'Kritisk', 'Tildelt', NOW() - INTERVAL '10 hours', NOW() - INTERVAL '5 hours', NULL),
    (3, 5, 4, 1, 'Løs håndløper på servicegangvei',          'Stasjon Nord — spor 3',        'Festebolter strammet og verifisert i henhold til HMS-krav.',           'Lav',     'Lukket', NOW() - INTERVAL '6 days', NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days'),

    -- 12-måneders sesonghistorikk (vinter, vårsmelting, sommer, høst)
    (1, 2, 2, 2, 'Ising i sporvekselvarme 4 (fjorår)',       'Stasjon Øst — sporveksel 4',   'Fiktivt fjorårsavvik; vintervedlikehold utført.',               'Høy',     'Lukket', NOW() - INTERVAL '368 days', NOW() - INTERVAL '366 days', NOW() - INTERVAL '366 days'),
    (2, 3, 2, 1, 'Istapper ved tunnelportal B (fjorår)',      'Fjelltunnel vest — portal B',  'Fiktivt fjorårsavvik; is fjernet og klaring målt.',              'Høy',     'Lukket', NOW() - INTERVAL '364 days', NOW() - INTERVAL '362 days', NOW() - INTERVAL '362 days'),
    (3, 1, 5, 1, 'Telehiv ved overgang km 214 (fjorår)',      'Nordlig strekning km 214',     'Fiktivt fjorårsavvik; midlertidig utbedret.',                    'Middels', 'Lukket', NOW() - INTERVAL '360 days', NOW() - INTERVAL '358 days', NOW() - INTERVAL '358 days'),
    (2, 4, 3, 3, 'Frossen stikkrenne km 142 (fjorår)',        'Skjæring km 142,8',            'Fiktivt fjorårsavvik; tining og drenering utført.',              'Middels', 'Lukket', NOW() - INTERVAL '355 days', NOW() - INTERVAL '352 days', NOW() - INTERVAL '352 days'),
    (1, 5, 4, 1, 'Snøskade på gjerde planovergang 7 (fjorår)','Planovergang 7 — sørside',     'Fiktivt fjorårsavvik; stolpe rettet.',                           'Lav',     'Lukket', NOW() - INTERVAL '350 days', NOW() - INTERVAL '348 days', NOW() - INTERVAL '348 days'),
    (1, 2, 2, 2, 'Sporveksel 14 treg i sterk kulde',          'Stasjon Øst — sporveksel 14',  'Vinteravvik; varmeelement skiftet.',                             'Kritisk', 'Lukket', NOW() - INTERVAL '325 days', NOW() - INTERVAL '323 days', NOW() - INTERVAL '323 days'),
    (2, 3, 2, 1, 'Rimfrost på isolator mast 44',              'Fjellstrekning mast 44',       'Vinteravvik; rengjort og kontrollert.',                          'Høy',     'Lukket', NOW() - INTERVAL '318 days', NOW() - INTERVAL '316 days', NOW() - INTERVAL '316 days'),
    (3, 1, 2, 2, 'Kuldebrudd i laskebolt km 221',             'Elvebru nord km 221',          'Vinteravvik; bolt skiftet samme døgn.',                          'Kritisk', 'Lukket', NOW() - INTERVAL '310 days', NOW() - INTERVAL '309 days', NOW() - INTERVAL '309 days'),
    (2, 1, 5, 1, 'Snøpakking ved sidespor 2',                 'Fjellstasjon — spor 2',        'Vinteravvik; ryddet og kontrollert.',                            'Middels', 'Lukket', NOW() - INTERVAL '295 days', NOW() - INTERVAL '293 days', NOW() - INTERVAL '293 days'),
    (1, 3, 2, 2, 'Spenningsfall i matekabel øst',             'Østlig hovedstrekning km 44',  'Vinteravvik; kobling etterstrammet.',                            'Høy',     'Lukket', NOW() - INTERVAL '288 days', NOW() - INTERVAL '286 days', NOW() - INTERVAL '286 days'),
    (2, 4, 3, 3, 'Vårflom i dreneringsgrøft km 141',          'Skjæring km 141,5',            'Vårsmelting; grøft renset etter geologisk befaring.',            'Kritisk', 'Lukket', NOW() - INTERVAL '260 days', NOW() - INTERVAL '257 days', NOW() - INTERVAL '257 days'),
    (2, 4, 3, 3, 'Utglidning i løsmasser km 143',             'Skjæring km 143,1',            'Teleløsning; midlertidig hastighet og sikring utført.',          'Kritisk', 'Lukket', NOW() - INTERVAL '245 days', NOW() - INTERVAL '241 days', NOW() - INTERVAL '241 days'),
    (3, 4, 3, 3, 'Høy vannstand ved brukar km 218',           'Elvebru nord km 218',          'Vårsmelting; erosjonssikring kontrollert.',                      'Høy',     'Lukket', NOW() - INTERVAL '235 days', NOW() - INTERVAL '232 days', NOW() - INTERVAL '232 days'),
    (2, 4, 3, 3, 'Tett kulvert etter snøsmelting',            'Kulvert km 144,0',             'Våravvik; spylt og verifisert av geolog.',                       'Høy',     'Lukket', NOW() - INTERVAL '225 days', NOW() - INTERVAL '222 days', NOW() - INTERVAL '222 days'),
    (1, 1, 2, 1, 'Setningsskade etter teleløsning km 50',     'Østlig hovedstrekning km 50',  'Våravvik; pakkemaskin rettet spor.',                             'Middels', 'Lukket', NOW() - INTERVAL '215 days', NOW() - INTERVAL '212 days', NOW() - INTERVAL '212 days'),
    (2, 4, 3, 3, 'Løs stein i fjellskjæring km 138',          'Skjæring km 138,4',            'Våravvik; rensket og boltet.',                                   'Høy',     'Lukket', NOW() - INTERVAL '205 days', NOW() - INTERVAL '201 days', NOW() - INTERVAL '201 days'),
    (1, 1, 2, 2, 'Solslyng-varsel i kurve km 48',             'Østlig hovedstrekning km 48',  'Sommervarme; nøytralisert og målt.',                             'Kritisk', 'Lukket', NOW() - INTERVAL '175 days', NOW() - INTERVAL '173 days', NOW() - INTERVAL '173 days'),
    (3, 2, 2, 2, 'Lynnedslag slo ut signalskap nord',         'Stasjon Nord — sporfelt 9',    'Tordenvær; overspenningsvern og kort byttet.',                   'Kritisk', 'Lukket', NOW() - INTERVAL '162 days', NOW() - INTERVAL '160 days', NOW() - INTERVAL '160 days'),
    (1, 2, 2, 2, 'Feilmelding på planovergangslys etter lyn', 'Planovergang 4 — nord',        'Tordenvær; relé byttet og testkjørt.',                           'Høy',     'Lukket', NOW() - INTERVAL '145 days', NOW() - INTERVAL '144 days', NOW() - INTERVAL '144 days'),
    (2, 1, 4, 1, 'Varmeutvidelse ved brufeste km 150',        'Fjellstrekning km 150,2',      'Sommeravvik; ekspansjonsfuge kontrollert.',                      'Middels', 'Lukket', NOW() - INTERVAL '128 days', NOW() - INTERVAL '126 days', NOW() - INTERVAL '126 days'),
    (2, 3, 5, 1, 'Nedblåst tre i kontaktledning',             'Fjellstrekning km 147,5',      'Høststorm; tre fjernet og bæreline reparert.',                   'Kritisk', 'Lukket', NOW() - INTERVAL '95 days',  NOW() - INTERVAL '94 days',  NOW() - INTERVAL '94 days'),
    (1, 2, 2, 2, 'Løvfall ga falskt belagt sporfelt',         'Stasjon Øst — spor 2',         'Høstsesong; skinnehoder rengjort og kalibrert.',                 'Middels', 'Lukket', NOW() - INTERVAL '82 days',  NOW() - INTERVAL '81 days',  NOW() - INTERVAL '81 days'),
    (2, 4, 3, 3, 'Kraftig høstregn — vannsig km 142',         'Skjæring km 142,8',            'Høstregn; stikkrenne åpnet og overvåket.',                       'Høy',     'Lukket', NOW() - INTERVAL '70 days',  NOW() - INTERVAL '67 days',  NOW() - INTERVAL '67 days'),
    (3, 5, 4, 1, 'Vindskade på gjerde ved brufeste',          'Elvebru nord km 218',          'Høststorm; gjerdefelt sikret og reparert.',                      'Lav',     'Lukket', NOW() - INTERVAL '58 days',  NOW() - INTERVAL '56 days',  NOW() - INTERVAL '56 days'),
    (1, 2, 2, 2, 'Fuktighet i signalskap etter regnvær',      'Stasjon Øst — sporveksel 11',  'Høstregn; skap tettet og tørket.',                               'Middels', 'Lukket', NOW() - INTERVAL '48 days',  NOW() - INTERVAL '46 days',  NOW() - INTERVAL '46 days'),
    (2, 4, 3, 3, 'Mindre utglidning ved kulvert km 146',      'Kulvert km 146,1',             'Høstregn; masser ryddet og skråning sikret.',                    'Høy',     'Lukket', NOW() - INTERVAL '38 days',  NOW() - INTERVAL '35 days',  NOW() - INTERVAL '35 days');

-- Koble alle øvrige avvik deterministisk til riktig komponent + fyll oppdragsbeskrivelse på Felttekniker-oppdrag
UPDATE avvik a
SET komponent_id = (
    SELECT k.komponent_id
    FROM komponenter k
    WHERE k.omrade_id = a.omrade_id AND k.kategori_id = a.kategori_id
    ORDER BY k.komponent_id ASC LIMIT 1
)
WHERE a.komponent_id IS NULL;

UPDATE avvik
SET oppdragsbeskrivelse = 'Utfør beskrevet kontroll og utbedring på komponenten i henhold til gjeldende prosedyre og dokumenter ferdig arbeid med foto.'
WHERE ansvarlig_id = 1 AND oppdragsbeskrivelse IS NULL;

-- Tverrfaglige vurderinger (inkl. godkjent kvalitetskontroll på avvik #4 så merket «✓ Godkjent av kvalitet» vises i Flyttavla!)
INSERT INTO faglige_vurderinger (avvik_id, forfatter_id, vurderingstype, innhold, opprettet_tid) VALUES
    (1, 2, 'Teknisk tiltak',    'Anbefaler midlertidig hastighetsnedsettelse til 40 km/t inntil geolog har befart skjæringen.', NOW() - INTERVAL '10 hours'),
    (1, 3, 'Geologisk risiko',  'Befart område: overflatevann i dreneringsgrøft øker rasfare. Rensing av stikkrenne og bolting anbefales.', NOW() - INTERVAL '4 hours'),
    (2, 2, 'Teknisk tiltak',    'Bytt relékort i signalskap 14B og mål isolasjonsmotstand på kabel.', NOW() - INTERVAL '1 day'),
    (4, 1, 'Utført arbeid',     'Etterstrammet bærelinje til nominell spenning og verifisert høyde langs hele portalen.', NOW() - INTERVAL '3 hours'),
    (4, 4, 'Kvalitetskontroll', 'Dokumentasjon og spenningsmåling ved Fjelltunnel vest kontrollert og godkjent for lukking.', NOW() - INTERVAL '1 hour'),
    (6, 4, 'Kvalitetskontroll', 'Dokumentasjon, måleverdier og testkjøring kontrollert og godkjent for lukking.', NOW() - INTERVAL '26 hours');

-- Uforanderlig endringshistorikk for kjerneavvik + full tilbakefylling slik at 0 avvik mangler historikk
INSERT INTO avvik_historikk (avvik_id, endret_av_id, felt, gammel_verdi, ny_verdi, kommentar, endret_tid) VALUES
    (1, 1, 'opprettet', NULL, 'Registrert', 'Innmeldte avvik på komponent SKJ-204', NOW() - INTERVAL '18 hours'),
    (1, 5, 'ansvarlig', 'Ikke tildelt', 'Ingrid Dalen', 'Tildelt feltingeniør på tvers av område', NOW() - INTERVAL '14 hours'),
    (1, 5, 'status',    'Registrert', 'Tildelt', 'Koordinator tildelte oppgave', NOW() - INTERVAL '14 hours'),
    (1, 2, 'status',    'Tildelt', 'Under vurdering', 'Geolog koblet på i samme avvik', NOW() - INTERVAL '10 hours'),
    (2, 1, 'opprettet', NULL, 'Registrert', 'Innmeldte avvik på komponent SIG-102', NOW() - INTERVAL '2 days'),
    (2, 5, 'status',    'Registrert', 'Tildelt', 'Prioritert Høy av koordinator med oppdragsbeskrivelse', NOW() - INTERVAL '36 hours'),
    (2, 1, 'status',    'Tildelt', 'Under utbedring', 'Arbeid startet i signalskap 14B', NOW() - INTERVAL '5 hours'),
    (3, 1, 'opprettet', NULL, 'Registrert', 'Avdekket under inspeksjonsoppdrag på BRU-318', NOW() - INTERVAL '6 hours'),
    (4, 1, 'opprettet', NULL, 'Registrert', 'Innmeldte avvik på komponent KL-205', NOW() - INTERVAL '3 days'),
    (4, 1, 'status',    'Under utbedring', 'Til kontroll', 'Utført arbeid sendt til kvalitetsingeniør', NOW() - INTERVAL '2 hours'),
    (5, 2, 'opprettet', NULL, 'Registrert', 'Innmeldte avvik på komponent SIK-107', NOW() - INTERVAL '1 day'),
    (5, 5, 'status',    'Registrert', 'Tildelt', 'Tildelt feltingeniør', NOW() - INTERVAL '12 hours'),
    (6, 2, 'opprettet', NULL, 'Registrert', 'Innmeldte avvik på komponent SIG-303', NOW() - INTERVAL '5 days'),
    (6, 5, 'status',    'Til kontroll', 'Lukket', 'Lukket etter godkjent kvalitetskontroll', NOW() - INTERVAL '1 day');

INSERT INTO avvik_historikk (avvik_id, endret_av_id, felt, gammel_verdi, ny_verdi, kommentar, endret_tid)
SELECT a.avvik_id, a.innmelder_id, 'opprettet', NULL, 'Registrert', 'Registrert avvik i RailTrack', a.opprettet_tid
FROM avvik a
WHERE NOT EXISTS (SELECT 1 FROM avvik_historikk h WHERE h.avvik_id = a.avvik_id);

INSERT INTO avvik_historikk (avvik_id, endret_av_id, felt, gammel_verdi, ny_verdi, kommentar, endret_tid)
SELECT a.avvik_id, 5, 'status', 'Til kontroll', 'Lukket', 'Lukket etter verifisert utbedring', a.lukket_tid
FROM avvik a
WHERE a.status = 'Lukket' AND a.lukket_tid IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM avvik_historikk h WHERE h.avvik_id = a.avvik_id AND h.felt = 'status' AND h.ny_verdi = 'Lukket');

-- END-01: 3 syntetiske, gyldige demovedlegg (ekte PNG-bilder og gyldig PDF-dokument)
INSERT INTO avvik_vedlegg (avvik_id, opplastet_av_id, filnavn, innholdstype, storrelse_bytes, data) VALUES
    (2, 2, 'signalskap-14b-oversikt.png', 'image/png',
     octet_length(decode('iVBORw0KGgoAAAANSUhEUgAAAHgAAABICAIAAACyfKYoAAAArklEQVR4nO3QQQ2DUBQAwSeiLlBSE+isJM6ce8DFp10mWQGbmdf21oLm9oOHBBp0K9CgW4EG3Qo06FagQbcCDboVaNCt5ji/WhBo0K1Ag24FGnQr0KBbgf4H6Nk/Tws06FagQbcCDboVaNCtQINuBRp0K9CgW4EG3Qo06FagQbe6B1qgfy7QoFuBBt0KNOhWoEG3Ag26FWjQrUCDbgUadCvQoFuBBt0KNOhWoBd1AfNF0J+AT6kZAAAAAElFTkSuQmCC', 'base64')),
     decode('iVBORw0KGgoAAAANSUhEUgAAAHgAAABICAIAAACyfKYoAAAArklEQVR4nO3QQQ2DUBQAwSeiLlBSE+isJM6ce8DFp10mWQGbmdf21oLm9oOHBBp0K9CgW4EG3Qo06FagQbcCDboVaNCt5ji/WhBo0K1Ag24FGnQr0KBbgf4H6Nk/Tws06FagQbcCDboVaNCtQINuBRp0K9CgW4EG3Qo06FagQbe6B1qgfy7QoFuBBt0KNOhWoEG3Ag26FWjQrUCDbgUadCvQoFuBBt0KNOhWoBd1AfNF0J+AT6kZAAAAAElFTkSuQmCC', 'base64')),
    (2, 5, 'prosedyre-hovedsignal-14b.pdf', 'application/pdf',
     octet_length(convert_to(E'%PDF-1.4\n1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n4 0 obj << /Length 96 >> stream\nBT /F1 14 Tf 50 760 Td (RailTrack Demo PDF - Prosedyre Hovedsignal 14B - Fiktive data) Tj ET\nendstream endobj\n5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\nxref\n0 6\n0000000000 65535 f \n0000000009 00000 n \n0000000058 00000 n \n0000000115 00000 n \n0000000241 00000 n \n0000000387 00000 n \ntrailer << /Size 6 /Root 1 0 R >>\nstartxref\n455\n%%EOF\n', 'UTF8')),
     convert_to(E'%PDF-1.4\n1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n4 0 obj << /Length 96 >> stream\nBT /F1 14 Tf 50 760 Td (RailTrack Demo PDF - Prosedyre Hovedsignal 14B - Fiktive data) Tj ET\nendstream endobj\n5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\nxref\n0 6\n0000000000 65535 f \n0000000009 00000 n \n0000000058 00000 n \n0000000115 00000 n \n0000000241 00000 n \n0000000387 00000 n \ntrailer << /Size 6 /Root 1 0 R >>\nstartxref\n455\n%%EOF\n', 'UTF8')),
    (1, 3, 'skjaering-km142-befaring.png', 'image/png',
     octet_length(decode('iVBORw0KGgoAAAANSUhEUgAAAHgAAABICAIAAACyfKYoAAAArklEQVR4nO3QQQ2DUBQAwSeiLlBSE+isJM6ce8DFp10mWQGbmdf21oLm9oOHBBp0K9CgW4EG3Qo06FagQbcCDboVaNCt5ji/WhBo0K1Ag24FGnQr0KBbgf4H6Nk/Tws06FagQbcCDboVaNCtQINuBRp0K9CgW4EG3Qo06FagQbe6B1qgfy7QoFuBBt0KNOhWoEG3Ag26FWjQrUCDbgUadCvQoFuBBt0KNOhWoBd1AfNF0J+AT6kZAAAAAElFTkSuQmCC', 'base64')),
     decode('iVBORw0KGgoAAAANSUhEUgAAAHgAAABICAIAAACyfKYoAAAArklEQVR4nO3QQQ2DUBQAwSeiLlBSE+isJM6ce8DFp10mWQGbmdf21oLm9oOHBBp0K9CgW4EG3Qo06FagQbcCDboVaNCt5ji/WhBo0K1Ag24FGnQr0KBbgf4H6Nk/Tws06FagQbcCDboVaNCtQINuBRp0K9CgW4EG3Qo06FagQbe6B1qgfy7QoFuBBt0KNOhWoEG3Ag26FWjQrUCDbgUadCvQoFuBBt0KNOhWoBd1AfNF0J+AT6kZAAAAAElFTkSuQmCC', 'base64'));
