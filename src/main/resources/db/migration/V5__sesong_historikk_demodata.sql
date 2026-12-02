-- V5: Fiktive historiske sesongdata (13 måneder bakover) for år-over-år og sesonggraf i ledelsesoversikten.
-- Speiler kjente norske jernbanesesonger (vinter: sporveksel/is, vår: snøsmelting/ras, sommer: solslyng/torden, høst: storm/løvfall/regn).
-- 100 % fiktive data; kun lukkede historiske avvik (> 30 dager tilbake) slik at aktive avvik og tester er uendret.

INSERT INTO avvik (omrade_id, kategori_id, innmelder_id, ansvarlig_id, tittel, sted, beskrivelse, alvorlighetsgrad, status, opprettet_tid, oppdatert_tid, lukket_tid) VALUES
    -- Samme måned i fjor (~12 mnd siden — vinter-referanse)
    (1, 2, 1, 2, 'Ising i sporvekselvarme 4 (fjorår)',       'Stasjon Øst — sporveksel 4',   'Fiktivt fjorårsavvik; vintervedlikehold utført.',               'Høy',     'Lukket', NOW() - INTERVAL '368 days', NOW() - INTERVAL '366 days', NOW() - INTERVAL '366 days'),
    (2, 3, 1, 1, 'Istapper ved tunnelportal B (fjorår)',      'Fjelltunnel vest — portal B',  'Fiktivt fjorårsavvik; is fjernet og klaring målt.',              'Høy',     'Lukket', NOW() - INTERVAL '364 days', NOW() - INTERVAL '362 days', NOW() - INTERVAL '362 days'),
    (3, 1, 1, 1, 'Telehiv ved overgang km 214 (fjorår)',      'Nordlig strekning km 214',     'Fiktivt fjorårsavvik; midlertidig utbedret.',                    'Middels', 'Lukket', NOW() - INTERVAL '360 days', NOW() - INTERVAL '358 days', NOW() - INTERVAL '358 days'),
    (2, 4, 1, 3, 'Frossen stikkrenne km 142 (fjorår)',        'Skjæring km 142,8',            'Fiktivt fjorårsavvik; tining og drenering utført.',              'Middels', 'Lukket', NOW() - INTERVAL '355 days', NOW() - INTERVAL '352 days', NOW() - INTERVAL '352 days'),
    (1, 5, 1, 1, 'Snøskade på gjerde planovergang 7 (fjorår)','Planovergang 7 — sørside',     'Fiktivt fjorårsavvik; stolpe rettet.',                           'Lav',     'Lukket', NOW() - INTERVAL '350 days', NOW() - INTERVAL '348 days', NOW() - INTERVAL '348 days'),

    -- 11–10 mnd siden (høyvinter: januar–februar)
    (1, 2, 1, 2, 'Sporveksel 14 treg i sterk kulde',          'Stasjon Øst — sporveksel 14',  'Vinteravvik; varmeelement skiftet.',                             'Kritisk', 'Lukket', NOW() - INTERVAL '325 days', NOW() - INTERVAL '323 days', NOW() - INTERVAL '323 days'),
    (2, 3, 1, 1, 'Rimfrost på isolator mast 44',              'Fjellstrekning mast 44',       'Vinteravvik; rengjort og kontrollert.',                          'Høy',     'Lukket', NOW() - INTERVAL '318 days', NOW() - INTERVAL '316 days', NOW() - INTERVAL '316 days'),
    (3, 1, 1, 2, 'Kuldebrudd i laskebolt km 221',             'Elvebru nord km 221',          'Vinteravvik; bolt skiftet samme døgn.',                          'Kritisk', 'Lukket', NOW() - INTERVAL '310 days', NOW() - INTERVAL '309 days', NOW() - INTERVAL '309 days'),
    (2, 1, 1, 1, 'Snøpakking ved sidespor 2',                 'Fjellstasjon — spor 2',        'Vinteravvik; ryddet og kontrollert.',                            'Middels', 'Lukket', NOW() - INTERVAL '295 days', NOW() - INTERVAL '293 days', NOW() - INTERVAL '293 days'),
    (1, 3, 1, 2, 'Spenningsfall i matekabel øst',             'Østlig hovedstrekning km 44',  'Vinteravvik; kobling etterstrammet.',                            'Høy',     'Lukket', NOW() - INTERVAL '288 days', NOW() - INTERVAL '286 days', NOW() - INTERVAL '286 days'),

    -- 9–7 mnd siden (vårsmelting og teleløsning: mars–mai — topp på Grunnforhold og ras)
    (2, 4, 1, 3, 'Vårflom i dreneringsgrøft km 141',          'Skjæring km 141,5',            'Vårsmelting; grøft renset etter geologisk befaring.',            'Kritisk', 'Lukket', NOW() - INTERVAL '260 days', NOW() - INTERVAL '257 days', NOW() - INTERVAL '257 days'),
    (2, 4, 1, 3, 'Utglidning i løsmasser km 143',             'Skjæring km 143,1',            'Teleløsning; midlertidig hastighet og sikring utført.',          'Kritisk', 'Lukket', NOW() - INTERVAL '245 days', NOW() - INTERVAL '241 days', NOW() - INTERVAL '241 days'),
    (3, 4, 1, 3, 'Høy vannstand ved brukar km 218',           'Elvebru nord km 218',          'Vårsmelting; erosjonssikring kontrollert.',                      'Høy',     'Lukket', NOW() - INTERVAL '235 days', NOW() - INTERVAL '232 days', NOW() - INTERVAL '232 days'),
    (2, 4, 1, 3, 'Tett kulvert etter snøsmelting',            'Kulvert km 144,0',             'Våravvik; spylt og verifisert av geolog.',                       'Høy',     'Lukket', NOW() - INTERVAL '225 days', NOW() - INTERVAL '222 days', NOW() - INTERVAL '222 days'),
    (1, 1, 1, 1, 'Setningsskade etter teleløsning km 50',     'Østlig hovedstrekning km 50',  'Våravvik; pakkemaskin rettet spor.',                             'Middels', 'Lukket', NOW() - INTERVAL '215 days', NOW() - INTERVAL '212 days', NOW() - INTERVAL '212 days'),
    (2, 4, 1, 3, 'Løs stein i fjellskjæring km 138',          'Skjæring km 138,4',            'Våravvik; rensket og boltet.',                                   'Høy',     'Lukket', NOW() - INTERVAL '205 days', NOW() - INTERVAL '201 days', NOW() - INTERVAL '201 days'),

    -- 6–4 mnd siden (sommer: juni–august — solslyng og tordenvær/signal)
    (1, 1, 1, 2, 'Solslyng-varsel i kurve km 48',             'Østlig hovedstrekning km 48',  'Sommervarme; nøytralisert og målt.',                             'Kritisk', 'Lukket', NOW() - INTERVAL '175 days', NOW() - INTERVAL '173 days', NOW() - INTERVAL '173 days'),
    (3, 2, 1, 2, 'Lynnedslag slo ut signalskap nord',         'Stasjon Nord — sporfelt 9',    'Tordenvær; overspenningsvern og kort byttet.',                   'Kritisk', 'Lukket', NOW() - INTERVAL '162 days', NOW() - INTERVAL '160 days', NOW() - INTERVAL '160 days'),
    (1, 2, 1, 2, 'Feilmelding på planovergangslys etter lyn', 'Planovergang 4 — nord',        'Tordenvær; relé byttet og testkjørt.',                           'Høy',     'Lukket', NOW() - INTERVAL '145 days', NOW() - INTERVAL '144 days', NOW() - INTERVAL '144 days'),
    (2, 1, 1, 1, 'Varmeutvidelse ved brufeste km 150',        'Fjellstrekning km 150,2',      'Sommeravvik; ekspansjonsfuge kontrollert.',                      'Middels', 'Lukket', NOW() - INTERVAL '128 days', NOW() - INTERVAL '126 days', NOW() - INTERVAL '126 days'),

    -- 3–1,5 mnd siden (høst: september–oktober — høststorm, løvfall, regn/ras)
    (2, 3, 1, 1, 'Nedblåst tre i kontaktledning',             'Fjellstrekning km 147,5',      'Høststorm; tre fjernet og bæreline reparert.',                   'Kritisk', 'Lukket', NOW() - INTERVAL '95 days',  NOW() - INTERVAL '94 days',  NOW() - INTERVAL '94 days'),
    (1, 2, 1, 2, 'Løvfall ga falskt belagt sporfelt',         'Stasjon Øst — spor 2',         'Høstsesong; skinnehoder rengjort og kalibrert.',                 'Middels', 'Lukket', NOW() - INTERVAL '82 days',  NOW() - INTERVAL '81 days',  NOW() - INTERVAL '81 days'),
    (2, 4, 1, 3, 'Kraftig høstregn — vannsig km 142',         'Skjæring km 142,8',            'Høstregn; stikkrenne åpnet og overvåket.',                       'Høy',     'Lukket', NOW() - INTERVAL '70 days',  NOW() - INTERVAL '67 days',  NOW() - INTERVAL '67 days'),
    (3, 5, 1, 1, 'Vindskade på gjerde ved brufeste',          'Elvebru nord km 218',          'Høststorm; gjerdefelt sikret og reparert.',                      'Lav',     'Lukket', NOW() - INTERVAL '58 days',  NOW() - INTERVAL '56 days',  NOW() - INTERVAL '56 days'),
    (1, 2, 1, 2, 'Fuktighet i signalskap etter regnvær',      'Stasjon Øst — sporveksel 11',  'Høstregn; skap tettet og tørket.',                               'Middels', 'Lukket', NOW() - INTERVAL '48 days',  NOW() - INTERVAL '46 days',  NOW() - INTERVAL '46 days'),
    (2, 4, 1, 3, 'Mindre utglidning ved kulvert km 146',      'Kulvert km 146,1',             'Høstregn; masser ryddet og skråning sikret.',                    'Høy',     'Lukket', NOW() - INTERVAL '38 days',  NOW() - INTERVAL '35 days',  NOW() - INTERVAL '35 days');
