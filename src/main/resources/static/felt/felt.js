const ALVOR_META = {
  LAV:     { label: '● Lav',     db: 'Lav' },
  MIDDELS: { label: '◆ Middels', db: 'Middels' },
  HOY:     { label: '▲ Høy',     db: 'Høy' },
  KRITISK: { label: '■ Kritisk', db: 'Kritisk' }
};

const STATUS_LABEL = {
  REGISTRERT: 'Registrert',
  TILDELT: 'Tildelt',
  UNDER_VURDERING: 'Under vurdering',
  UNDER_UTBEDRING: 'Under utbedring',
  TIL_KONTROLL: 'Til kontroll',
  LUKKET: 'Lukket'
};

const INSP_STATUS_LABEL = {
  PLANLAGT: 'Planlagt',
  PAGAAR: 'Pågår',
  FULLFORT: 'Fullført'
};

const LOVLIGE_OVERGANGER = {
  REGISTRERT: ['TILDELT', 'UNDER_VURDERING'],
  TILDELT: ['UNDER_VURDERING', 'UNDER_UTBEDRING'],
  UNDER_VURDERING: ['UNDER_UTBEDRING', 'TIL_KONTROLL'],
  UNDER_UTBEDRING: ['UNDER_VURDERING', 'TIL_KONTROLL'],
  TIL_KONTROLL: ['UNDER_UTBEDRING', 'LUKKET'],
  LUKKET: []
};

const ROLLE_LABEL = {
  FELTTEKNIKER: 'Felttekniker',
  FELTINGENIOR: 'Feltingeniør',
  GEOLOG: 'Geolog',
  KVALITETSINGENIOR: 'Kvalitetsingeniør',
  DRIFTSKOORDINATOR: 'Driftskoordinator',
  LEDELSE: 'Ledelse'
};

const VURD_LABEL = {
  TEKNISK_TILTAK: 'Teknisk tiltak',
  GEOLOGISK_RISIKO: 'Geologisk risiko',
  KVALITETSKONTROLL: 'Kvalitetskontroll',
  UTFORT_ARBEID: 'Utført arbeid',
  KOORDINERING: 'Koordinering'
};

const state = {
  user: null,
  metadata: null,
  kompFilterOmradeId: null,
  selectedKomponentId: null,
  aktivtInspeksjonsoppdrag: null,
  selectedAlvor: 'Middels',
  filterOmradeId: null,
  activeAvvikId: null,
  sokTimer: null
};

const $ = (id) => document.getElementById(id);

async function apiFetch(url, options = {}) {
  const isFormData = options.body instanceof FormData;
  const headers = isFormData
    ? { ...(options.headers || {}) }
    : { 'Content-Type': 'application/json', ...(options.headers || {}) };

  const res = await fetch(url, {
    credentials: 'same-origin',
    ...options,
    headers
  });
  if (res.status === 204) return null;
  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch { data = { feil: text }; }
  if (!res.ok) {
    throw new Error((data && data.feil) || `Feil fra tjener (HTTP ${res.status})`);
  }
  return data;
}

function showToast(msg) {
  const t = $('toast');
  t.textContent = msg;
  t.classList.remove('hidden');
  clearTimeout(t._timer);
  t._timer = setTimeout(() => t.classList.add('hidden'), 3800);
}

function formatDate(iso) {
  if (!iso) return '—';
  return new Date(iso).toLocaleString('nb-NO', {
    day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit'
  });
}

function formatBytes(bytes) {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

function finnKomponent(id) {
  if (!state.metadata || !state.metadata.komponenter) return null;
  return state.metadata.komponenter.find((k) => k.id === Number(id)) || null;
}

function showLogin() {
  $('loginSection').classList.remove('hidden');
  $('appSection').classList.add('hidden');
  $('userControls').classList.add('hidden');
}

function showApp() {
  $('loginSection').classList.add('hidden');
  $('appSection').classList.remove('hidden');
  $('userControls').classList.remove('hidden');
  $('userBadge').textContent = `${state.user.navn} • ${ROLLE_LABEL[state.user.rolle] || state.user.rolle}`;

  const kanRegistrere = state.user.rolle !== 'LEDELSE';
  $('opprettForm').classList.toggle('hidden', !kanRegistrere);
  $('kanIkkeRegistrere').classList.toggle('hidden', kanRegistrere);

  const erFelttekniker = state.user.rolle === 'FELTTEKNIKER';
  $('tabOppdrag').textContent = erFelttekniker ? 'Mine oppdrag' : 'Oppdrag & avvik';
  $('listeOverskrift').textContent = erFelttekniker
    ? 'Mine beskrevne oppdrag'
    : 'Inspeksjonsoppdrag og aktive avvik';
  $('listeUndertekst').textContent = erFelttekniker
    ? 'Du sendes kun på beskrevne oppdrag. Meld avvik direkte fra et inspeksjonsoppdrag, eller dokumenter utført utbedring med bilder og dokumenter.'
    : 'Oversikt over planlagte inspeksjonsoppdrag og åpne avvik på tvers av Område 1–3.';

  // Starter alltid i «Mine oppdrag» — aldri i et tomt ad-hoc-skjema (END-02, END-03)
  switchTab('oppdrag');
}

function switchTab(tab) {
  $('detaljSection').classList.add('hidden');
  $('oppdragSection').classList.toggle('hidden', tab !== 'oppdrag');
  $('komponentSection').classList.toggle('hidden', tab !== 'komponent');
  $('tabOppdrag').classList.toggle('active', tab === 'oppdrag');
  $('tabKomponent').classList.toggle('active', tab === 'komponent');

  if (tab === 'oppdrag') {
    lastMineOppdrag();
  } else if (tab === 'komponent') {
    oppdaterKomponentValgKontekst();
  }
}

async function initSession() {
  try {
    state.user = await apiFetch('/api/me');
    await lastMetadata();
    showApp();
  } catch {
    showLogin();
  }
}

async function lastMetadata() {
  state.metadata = await apiFetch('/api/metadata');
  renderSkjemaValg();
  renderFilterOmrader();
}

function renderSkjemaValg() {
  // Områdefilter for komponentregisteret
  const omrWrap = $('kompOmradeKnapper');
  omrWrap.textContent = '';

  const leggTilChip = (label, omradeId) => {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'chip' + (state.kompFilterOmradeId === omradeId ? ' selected' : '');
    btn.textContent = label;
    btn.addEventListener('click', () => {
      state.kompFilterOmradeId = omradeId;
      omrWrap.querySelectorAll('.chip').forEach((c) => c.classList.remove('selected'));
      btn.classList.add('selected');
      fyllKomponentSelect();
    });
    omrWrap.appendChild(btn);
  };

  leggTilChip('Alle områder', null);
  state.metadata.omrader.forEach((o) => leggTilChip(o.navn, o.id));
  fyllKomponentSelect();

  const alvContainer = $('alvorKnapper');
  alvContainer.textContent = '';
  Object.entries(ALVOR_META).forEach(([, meta]) => {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'chip' + (meta.db === state.selectedAlvor ? ' selected' : '');
    btn.textContent = meta.label;
    btn.addEventListener('click', () => {
      state.selectedAlvor = meta.db;
      alvContainer.querySelectorAll('.chip').forEach((c) => c.classList.remove('selected'));
      btn.classList.add('selected');
    });
    alvContainer.appendChild(btn);
  });

  const vurdSelect = $('vurderingType');
  vurdSelect.textContent = '';
  state.metadata.vurderingstyper.forEach((v) => {
    const opt = document.createElement('option');
    opt.value = v;
    opt.textContent = v;
    vurdSelect.appendChild(opt);
  });
  if (state.user.rolle === 'FELTTEKNIKER') vurdSelect.value = 'Utført arbeid';
  else if (state.user.rolle === 'GEOLOG') vurdSelect.value = 'Geologisk risiko';
  else if (state.user.rolle === 'KVALITETSINGENIOR') vurdSelect.value = 'Kvalitetskontroll';
}

function fyllKomponentSelect() {
  const select = $('nyKomponent');
  const forrige = state.selectedKomponentId;
  select.textContent = '';

  const filtrerte = (state.metadata.komponenter || []).filter(
    (k) => state.kompFilterOmradeId === null || k.omradeId === state.kompFilterOmradeId
  );

  filtrerte.forEach((k) => {
    const opt = document.createElement('option');
    opt.value = String(k.id);
    opt.textContent = `${k.kode} — ${k.navn} (${k.omradeNavn})`;
    select.appendChild(opt);
  });

  if (forrige && filtrerte.some((k) => k.id === Number(forrige))) {
    select.value = String(forrige);
  } else if (filtrerte.length > 0) {
    state.selectedKomponentId = filtrerte[0].id;
    select.value = String(filtrerte[0].id);
  }
  oppdaterKomponentInfoOgDuplikater();
}

function oppdaterKomponentValgKontekst() {
  const banner = $('oppdragKontekstBanner');
  const select = $('nyKomponent');
  const omrWrap = $('kompOmradeKnapper');

  if (state.aktivtInspeksjonsoppdrag) {
    const opp = state.aktivtInspeksjonsoppdrag;
    state.kompFilterOmradeId = null;
    fyllKomponentSelect();
    state.selectedKomponentId = opp.komponentId;
    select.value = String(opp.komponentId);
    select.disabled = true;
    omrWrap.classList.add('hidden');

    banner.textContent = '';
    const t = document.createElement('strong');
    t.textContent = `Melder avvik fra inspeksjonsoppdrag #${opp.id}: ${opp.tittel}`;
    const b = document.createElement('div');
    b.style.marginTop = '0.25rem';
    b.textContent = `Komponent: ${opp.komponentKode} — ${opp.komponentNavn} (${opp.sted})`;
    const frigi = document.createElement('button');
    frigi.type = 'button';
    frigi.className = 'btn-secondary';
    frigi.style.marginTop = '0.45rem';
    frigi.textContent = 'Velg annen komponent i stedet';
    frigi.addEventListener('click', () => {
      state.aktivtInspeksjonsoppdrag = null;
      oppdaterKomponentValgKontekst();
    });
    banner.append(t, b, frigi);
    banner.classList.remove('hidden');
  } else {
    select.disabled = false;
    omrWrap.classList.remove('hidden');
    banner.classList.add('hidden');
  }
  oppdaterKomponentInfoOgDuplikater();
}

async function oppdaterKomponentInfoOgDuplikater() {
  const select = $('nyKomponent');
  const kompId = Number(select.value);
  state.selectedKomponentId = kompId || null;
  const komp = finnKomponent(kompId);
  const infoBoks = $('komponentInfoBoks');

  if (!komp) {
    infoBoks.classList.add('hidden');
    $('duplikatBoks').classList.add('hidden');
    return;
  }

  infoBoks.textContent = '';
  const rad1 = document.createElement('div');
  rad1.style.fontWeight = '700';
  rad1.textContent = `${komp.kode} — ${komp.navn}`;
  const rad2 = document.createElement('div');
  rad2.textContent = `${komp.omradeNavn} • ${komp.kategoriNavn} • Lokasjon (fast på komponent): ${komp.sted}`;
  const rad3 = document.createElement('div');
  rad3.style.marginTop = '0.25rem';
  rad3.style.fontSize = '0.84rem';
  rad3.textContent = komp.beskrivelse;
  infoBoks.append(rad1, rad2, rad3);
  infoBoks.classList.remove('hidden');

  await kjorDuplikatSjekk(komp);
}

async function kjorDuplikatSjekk(komp) {
  const boks = $('duplikatBoks');
  try {
    const params = new URLSearchParams({ komponentId: String(komp.id) });
    const treff = await apiFetch(`/api/avvik/duplikater?${params}`);
    if (!treff.length) {
      boks.classList.add('hidden');
      return;
    }
    boks.textContent = '';
    const title = document.createElement('strong');
    title.textContent = `Eksisterende åpne avvik for ${komp.kode} / området (${treff.length}) — sjekk for duplikat før ny registrering:`;
    boks.appendChild(title);

    treff.forEach((d) => {
      const card = document.createElement('div');
      card.style.marginTop = '0.55rem';
      card.style.paddingTop = '0.5rem';
      card.style.borderTop = '1px solid rgba(92,51,0,0.2)';

      const tag = document.createElement('span');
      tag.className = 'badge pill-status';
      tag.textContent = d.komponentId === komp.id
        ? `Eksakt komponenttreff (${komp.kode})`
        : `Relatert i ${d.omradeNavn} (${d.kategoriNavn})`;

      const head = document.createElement('div');
      head.style.fontWeight = '700';
      head.style.marginTop = '0.2rem';
      head.textContent = `#${d.id} ${d.tittel} (${STATUS_LABEL[d.status] || d.status})`;

      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'btn-secondary';
      btn.style.marginTop = '0.35rem';
      btn.textContent = `Åpne #${d.id} og legg til bilde/observasjon`;
      btn.addEventListener('click', () => apneDetalj(d.id));

      card.append(tag, head, btn);
      boks.appendChild(card);
    });
    boks.classList.remove('hidden');
  } catch {
    boks.classList.add('hidden');
  }
}

function renderFilterOmrader() {
  const container = $('filterOmrader');
  container.textContent = '';
  const alleBtn = document.createElement('button');
  alleBtn.type = 'button';
  alleBtn.className = 'chip selected';
  alleBtn.textContent = 'Alle områder';
  alleBtn.addEventListener('click', () => {
    state.filterOmradeId = null;
    container.querySelectorAll('.chip').forEach((c) => c.classList.remove('selected'));
    alleBtn.classList.add('selected');
    lastMineOppdrag();
  });
  container.appendChild(alleBtn);

  state.metadata.omrader.forEach((o) => {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'chip';
    btn.textContent = o.navn;
    btn.addEventListener('click', () => {
      state.filterOmradeId = o.id;
      container.querySelectorAll('.chip').forEach((c) => c.classList.remove('selected'));
      btn.classList.add('selected');
      lastMineOppdrag();
    });
    container.appendChild(btn);
  });
}

function lagInspeksjonKort(opp) {
  const card = document.createElement('div');
  card.className = 'oppdrag-card';

  const badges = document.createElement('div');
  badges.className = 'badge-row';

  const kompPill = document.createElement('span');
  kompPill.className = 'badge pill-komp';
  kompPill.textContent = `${opp.komponentKode} • ${opp.komponentNavn}`;

  const stPill = document.createElement('span');
  stPill.className = `badge pill-insp-${opp.status}`;
  stPill.textContent = INSP_STATUS_LABEL[opp.status] || opp.status;

  const omrPill = document.createElement('span');
  omrPill.className = 'badge pill-status';
  omrPill.textContent = `${opp.omradeNavn} • ${opp.planlagtDato}`;

  badges.append(kompPill, stPill, omrPill);

  const t = document.createElement('strong');
  t.textContent = `Inspeksjon #${opp.id}: ${opp.tittel}`;

  const beskr = document.createElement('div');
  beskr.className = 'oppdrag-callout';
  beskr.textContent = opp.beskrivelse;

  const meta = document.createElement('div');
  meta.className = 'muted';
  meta.style.margin = '0';
  meta.textContent = `Sted: ${opp.sted} • Bestilt av: ${opp.opprettetAvNavn}`
    + (opp.antallAvvik > 0 ? ` • ${opp.antallAvvik} avvik registrert` : '');

  card.append(badges, t, beskr, meta);

  if (state.user.rolle !== 'LEDELSE' && opp.status !== 'FULLFORT') {
    const actions = document.createElement('div');
    actions.className = 'row-actions';

    const meldBtn = document.createElement('button');
    meldBtn.type = 'button';
    meldBtn.className = 'btn-primary';
    meldBtn.textContent = '+ Meld avvik på komponenten';
    meldBtn.addEventListener('click', () => {
      state.aktivtInspeksjonsoppdrag = opp;
      switchTab('komponent');
    });
    actions.appendChild(meldBtn);

    if (opp.status === 'PLANLAGT') {
      const startBtn = document.createElement('button');
      startBtn.type = 'button';
      startBtn.className = 'btn-secondary';
      startBtn.textContent = 'Start inspeksjon';
      startBtn.addEventListener('click', async () => {
        try {
          await apiFetch(`/api/inspeksjonsoppdrag/${opp.id}`, {
            method: 'PATCH',
            body: JSON.stringify({ status: 'Pågår' })
          });
          showToast(`Inspeksjon #${opp.id} er satt til Pågår.`);
          lastMineOppdrag();
        } catch (err) {
          showToast(err.message);
        }
      });
      actions.appendChild(startBtn);
    }

    const fullforBtn = document.createElement('button');
    fullforBtn.type = 'button';
    fullforBtn.className = 'btn-secondary';
    fullforBtn.textContent = opp.antallAvvik > 0 ? 'Fullfør inspeksjon' : 'Fullfør uten funn';
    fullforBtn.addEventListener('click', async () => {
      try {
        await apiFetch(`/api/inspeksjonsoppdrag/${opp.id}`, {
          method: 'PATCH',
          body: JSON.stringify({ status: 'Fullført' })
        });
        showToast(`Inspeksjon #${opp.id} markert som Fullført.`);
        lastMineOppdrag();
      } catch (err) {
        showToast(err.message);
      }
    });
    actions.appendChild(fullforBtn);

    card.appendChild(actions);
  }

  return card;
}

function lagAvvikKort(a) {
  const btn = document.createElement('button');
  btn.type = 'button';
  btn.className = 'avvik-card';

  const badges = document.createElement('div');
  badges.className = 'badge-row';

  const sev = document.createElement('span');
  sev.className = `badge sev-${a.alvorlighetsgrad}`;
  sev.textContent = (ALVOR_META[a.alvorlighetsgrad] || {}).label || a.alvorlighetsgrad;

  const st = document.createElement('span');
  st.className = 'badge pill-status';
  st.textContent = STATUS_LABEL[a.status] || a.status;

  if (a.komponentKode) {
    const kp = document.createElement('span');
    kp.className = 'badge pill-komp';
    kp.textContent = a.komponentKode;
    badges.appendChild(kp);
  }
  badges.append(sev, st);

  if (a.antallVedlegg > 0) {
    const vp = document.createElement('span');
    vp.className = 'badge pill-status';
    vp.textContent = `${a.antallVedlegg} vedlegg`;
    badges.appendChild(vp);
  }

  const t = document.createElement('strong');
  t.textContent = `#${a.id} ${a.tittel}`;

  const meta = document.createElement('span');
  meta.className = 'muted';
  meta.style.margin = '0';
  meta.textContent = `${a.komponentNavn ? a.komponentNavn + ' • ' : ''}${a.sted} • ${a.omradeNavn}`;

  btn.append(badges, t, meta);

  if (a.oppdragsbeskrivelse) {
    const ob = document.createElement('div');
    ob.className = 'oppdrag-callout';
    ob.textContent = `Oppdrag: ${a.oppdragsbeskrivelse}`;
    btn.appendChild(ob);
  }

  btn.addEventListener('click', () => apneDetalj(a.id));
  return btn;
}

async function lastMineOppdrag() {
  const inspContainer = $('inspeksjonListe');
  const liste = $('avvikListe');
  inspContainer.textContent = '';
  liste.textContent = 'Laster oppdrag...';

  const params = new URLSearchParams({ sortering: 'alvorlighet' });
  if (state.filterOmradeId) params.set('omradeId', String(state.filterOmradeId));
  const sok = $('sokInput').value.trim();
  if (sok) params.set('sok', sok);

  try {
    const [oppdragAlle, avvik] = await Promise.all([
      apiFetch('/api/inspeksjonsoppdrag'),
      apiFetch(`/api/avvik?${params}`)
    ]);

    // Filtrer inspeksjonsoppdrag på område og søk lokalt
    const sokLav = sok.toLowerCase();
    const oppdrag = oppdragAlle.filter((o) => {
      if (state.filterOmradeId && o.omradeId !== state.filterOmradeId) return false;
      if (sokLav) {
        const tekst = `${o.komponentKode} ${o.komponentNavn} ${o.tittel} ${o.beskrivelse} ${o.sted}`.toLowerCase();
        if (!tekst.includes(sokLav)) return false;
      }
      return true;
    });

    const aktiveInsp = oppdrag.filter((o) => o.status !== 'FULLFORT');
    const fullforteInsp = oppdrag.filter((o) => o.status === 'FULLFORT');

    const hInsp = document.createElement('h3');
    hInsp.textContent = `1. Beskrevne inspeksjonsoppdrag (${aktiveInsp.length})`;
    inspContainer.appendChild(hInsp);

    if (!aktiveInsp.length) {
      const tom = document.createElement('div');
      tom.className = 'info-banner';
      tom.textContent = 'Ingen åpne inspeksjonsoppdrag for valgt filter.';
      inspContainer.appendChild(tom);
    } else {
      aktiveInsp.forEach((o) => inspContainer.appendChild(lagInspeksjonKort(o)));
    }

    if (fullforteInsp.length) {
      const det = document.createElement('details');
      const sum = document.createElement('summary');
      sum.className = 'summary-title';
      sum.textContent = `Fullførte inspeksjonsoppdrag (${fullforteInsp.length})`;
      det.appendChild(sum);
      const wrap = document.createElement('div');
      wrap.className = 'stack-sm mt-sm';
      fullforteInsp.forEach((o) => wrap.appendChild(lagInspeksjonKort(o)));
      det.appendChild(wrap);
      inspContainer.appendChild(det);
    }

    // 2. Utbedringsoppdrag / avvik
    liste.textContent = '';
    if (state.user.rolle === 'FELTTEKNIKER') {
      const oppdragAaUtfore = avvik.filter(
        (a) => a.ansvarligId === state.user.id && a.status !== 'LUKKET' && a.status !== 'TIL_KONTROLL'
      );
      const ovrige = avvik.filter((a) => !oppdragAaUtfore.includes(a));

      const hUtb = document.createElement('h3');
      hUtb.textContent = `2. Utbedringsoppdrag tildelt meg (${oppdragAaUtfore.length})`;
      liste.appendChild(hUtb);

      if (!oppdragAaUtfore.length) {
        const ingen = document.createElement('div');
        ingen.className = 'info-banner';
        ingen.textContent = 'Ingen tildelte utbedringsoppdrag venter på deg akkurat nå.';
        liste.appendChild(ingen);
      } else {
        oppdragAaUtfore.forEach((a) => liste.appendChild(lagAvvikKort(a)));
      }

      if (ovrige.length) {
        const det = document.createElement('details');
        det.style.marginTop = '0.5rem';
        const sum = document.createElement('summary');
        sum.className = 'summary-title';
        sum.textContent = `Mine øvrige åpne innmeldinger / til kontroll (${ovrige.length})`;
        det.appendChild(sum);
        const wrap = document.createElement('div');
        wrap.className = 'stack-sm mt-sm';
        ovrige.forEach((a) => wrap.appendChild(lagAvvikKort(a)));
        det.appendChild(wrap);
        liste.appendChild(det);
      }
    } else {
      const hAvv = document.createElement('h3');
      hAvv.textContent = `2. Aktive avvik (${avvik.length})`;
      liste.appendChild(hAvv);
      if (!avvik.length) {
        const empty = document.createElement('div');
        empty.className = 'info-banner';
        empty.textContent = 'Ingen aktive avvik funnet for valgt filter.';
        liste.appendChild(empty);
      } else {
        avvik.forEach((a) => liste.appendChild(lagAvvikKort(a)));
      }
    }
  } catch (err) {
    liste.textContent = '';
    const eDiv = document.createElement('div');
    eDiv.className = 'alert-error';
    eDiv.textContent = err.message;
    liste.appendChild(eDiv);
  }
}

function renderVedleggListe(avvikId, vedlegg) {
  const container = $('vedleggListe');
  container.textContent = '';
  if (!vedlegg || !vedlegg.length) {
    const ingen = document.createElement('p');
    ingen.className = 'muted';
    ingen.style.margin = '0';
    ingen.textContent = 'Ingen bilder eller dokumenter lastet opp ennå.';
    container.appendChild(ingen);
    return;
  }

  vedlegg.forEach((v) => {
    const link = document.createElement('a');
    link.className = 'vedlegg-item';
    link.href = `/api/avvik/${avvikId}/vedlegg/${v.id}`;
    link.target = '_blank';
    link.rel = 'noopener noreferrer';

    if (v.innholdstype && v.innholdstype.startsWith('image/')) {
      const img = document.createElement('img');
      img.className = 'vedlegg-thumb';
      img.src = `/api/avvik/${avvikId}/vedlegg/${v.id}`;
      img.alt = v.filnavn;
      link.appendChild(img);
    } else {
      const doc = document.createElement('div');
      doc.className = 'vedlegg-doc-icon';
      doc.textContent = 'PDF-dokument';
      link.appendChild(doc);
    }

    const name = document.createElement('div');
    name.className = 'vedlegg-name';
    name.textContent = v.filnavn;

    const meta = document.createElement('div');
    meta.className = 'vedlegg-meta';
    meta.textContent = `${formatBytes(v.storrelseBytes)} • ${v.opplastetAvNavn}`;

    link.append(name, meta);
    container.appendChild(link);
  });
}

async function apneDetalj(id) {
  state.activeAvvikId = id;
  $('oppdragSection').classList.add('hidden');
  $('komponentSection').classList.add('hidden');
  $('detaljSection').classList.remove('hidden');

  try {
    const d = await apiFetch(`/api/avvik/${id}`);
    const a = d.avvik;
    const kort = $('detaljKort');
    kort.textContent = '';

    const badges = document.createElement('div');
    badges.className = 'badge-row';
    if (a.komponentKode) {
      const kp = document.createElement('span');
      kp.className = 'badge pill-komp';
      kp.textContent = `${a.komponentKode} — ${a.komponentNavn}`;
      badges.appendChild(kp);
    }
    const sev = document.createElement('span');
    sev.className = `badge sev-${a.alvorlighetsgrad}`;
    sev.textContent = (ALVOR_META[a.alvorlighetsgrad] || {}).label || a.alvorlighetsgrad;
    const st = document.createElement('span');
    st.className = 'badge pill-status';
    st.textContent = STATUS_LABEL[a.status] || a.status;
    badges.append(sev, st);

    const h2 = document.createElement('h2');
    h2.textContent = `#${a.id} ${a.tittel}`;

    const fakta = document.createElement('div');
    fakta.className = 'info-banner';
    fakta.textContent = `${a.omradeNavn} • ${a.kategoriNavn} • Sted: ${a.sted} • Ansvarlig: ${a.ansvarligNavn || 'Ikke tildelt'} • Opprettet: ${formatDate(a.opprettetTid)}`;

    kort.append(badges, h2, fakta);

    if (a.oppdragsbeskrivelse) {
      const ob = document.createElement('div');
      ob.className = 'oppdrag-callout';
      const lab = document.createElement('strong');
      lab.textContent = 'Beskrevet utbedringsoppdrag: ';
      const txt = document.createElement('span');
      txt.textContent = a.oppdragsbeskrivelse;
      ob.append(lab, txt);
      kort.appendChild(ob);
    }

    const beskr = document.createElement('p');
    beskr.style.margin = '0.2rem 0 0 0';
    beskr.textContent = a.beskrivelse;
    kort.appendChild(beskr);

    // Vedlegg (END-01)
    renderVedleggListe(a.id, d.vedlegg);
    $('vedleggForm').classList.toggle('hidden', state.user.rolle === 'LEDELSE');

    // Statusskjema
    const kanLukke = state.user.rolle === 'DRIFTSKOORDINATOR' || state.user.rolle === 'FELTINGENIOR';
    const kanOppdStatus = state.user.rolle !== 'LEDELSE';
    const lovlige = (LOVLIGE_OVERGANGER[a.status] || []).filter((s) => s !== 'LUKKET' || kanLukke);
    const statusKort = $('statusKort');
    if (kanOppdStatus && lovlige.length > 0) {
      const sel = $('nyStatusSelect');
      sel.textContent = '';
      lovlige.forEach((s) => {
        const opt = document.createElement('option');
        opt.value = STATUS_LABEL[s];
        opt.textContent = STATUS_LABEL[s];
        sel.appendChild(opt);
      });
      $('statusKommentar').value = '';
      statusKort.classList.remove('hidden');
    } else {
      statusKort.classList.add('hidden');
    }

    // Vurderingsskjema
    $('vurderingKort').classList.toggle('hidden', state.user.rolle === 'LEDELSE');

    // Vurderinger
    const vListe = $('vurderingerListe');
    vListe.textContent = '';
    if (!d.vurderinger.length) {
      const ingen = document.createElement('p');
      ingen.className = 'muted';
      ingen.textContent = 'Ingen faglige vurderinger registrert ennå.';
      vListe.appendChild(ingen);
    } else {
      d.vurderinger.forEach((v) => {
        const item = document.createElement('div');
        item.className = 'vurdering-item';
        const head = document.createElement('strong');
        head.textContent = `${VURD_LABEL[v.vurderingstype] || v.vurderingstype} — ${v.forfatterNavn} (${ROLLE_LABEL[v.forfatterRolle] || v.forfatterRolle}) • ${formatDate(v.opprettetTid)}`;
        const body = document.createElement('p');
        body.style.margin = '0.3rem 0 0 0';
        body.textContent = v.innhold;
        item.append(head, body);
        vListe.appendChild(item);
      });
    }

    // Historikk
    const hListe = $('historikkListe');
    hListe.textContent = '';
    d.historikk.forEach((h) => {
      const row = document.createElement('div');
      row.className = 'hist-item';
      const endr = h.gammelVerdi ? `${h.felt}: ${h.gammelVerdi} → ${h.nyVerdi}` : `${h.felt}: ${h.nyVerdi}`;
      const komm = h.kommentar ? ` — «${h.kommentar}»` : '';
      row.textContent = `${formatDate(h.endretTid)} | ${h.endretAvNavn} | ${endr}${komm}`;
      hListe.appendChild(row);
    });
  } catch (err) {
    showToast(err.message);
    switchTab('oppdrag');
  }
}

// Event-håndterere
$('loginForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  $('loginError').classList.add('hidden');
  try {
    state.user = await apiFetch('/api/login', {
      method: 'POST',
      body: JSON.stringify({
        epost: $('loginEmail').value.trim(),
        passord: $('loginPassword').value
      })
    });
    await lastMetadata();
    showApp();
  } catch (err) {
    $('loginError').textContent = err.message;
    $('loginError').classList.remove('hidden');
  }
});

$('logoutBtn').addEventListener('click', async () => {
  await apiFetch('/api/logout', { method: 'POST' });
  state.user = null;
  state.aktivtInspeksjonsoppdrag = null;
  showLogin();
});

$('tabOppdrag').addEventListener('click', () => {
  state.aktivtInspeksjonsoppdrag = null;
  switchTab('oppdrag');
});
$('tabKomponent').addEventListener('click', () => switchTab('komponent'));
$('refreshBtn').addEventListener('click', lastMineOppdrag);
$('tilbakeBtn').addEventListener('click', () => switchTab('oppdrag'));
$('nyKomponent').addEventListener('change', oppdaterKomponentInfoOgDuplikater);
$('sokInput').addEventListener('input', () => {
  clearTimeout(state.sokTimer);
  state.sokTimer = setTimeout(lastMineOppdrag, 250);
});

$('opprettForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const errBox = $('opprettError');
  errBox.classList.add('hidden');
  const kompId = Number($('nyKomponent').value);
  if (!kompId) {
    errBox.textContent = 'Velg komponenten som inspiseres.';
    errBox.classList.remove('hidden');
    return;
  }

  try {
    const res = await apiFetch('/api/avvik', {
      method: 'POST',
      body: JSON.stringify({
        komponentId: kompId,
        inspeksjonsoppdragId: state.aktivtInspeksjonsoppdrag ? state.aktivtInspeksjonsoppdrag.id : null,
        tittel: $('nyTittel').value,
        beskrivelse: $('nyBeskrivelse').value,
        alvorlighetsgrad: state.selectedAlvor
      })
    });

    const filInput = $('nyVedleggFil');
    if (filInput.files && filInput.files.length > 0) {
      const formData = new FormData();
      formData.append('fil', filInput.files[0]);
      try {
        await apiFetch(`/api/avvik/${res.avvik.id}/vedlegg`, {
          method: 'POST',
          body: formData
        });
      } catch (uploadErr) {
        showToast(`Avvik #${res.avvik.id} lagret, men vedlegg feilet: ${uploadErr.message}`);
      }
    }

    $('nyTittel').value = '';
    $('nyBeskrivelse').value = '';
    filInput.value = '';
    state.aktivtInspeksjonsoppdrag = null;
    $('duplikatBoks').classList.add('hidden');
    showToast(`Avvik #${res.avvik.id} ble registrert på komponenten!`);
    apneDetalj(res.avvik.id);
  } catch (err) {
    errBox.textContent = err.message;
    errBox.classList.remove('hidden');
  }
});

$('vedleggForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const filInput = $('detaljVedleggFil');
  if (!filInput.files || !filInput.files.length) return;
  const formData = new FormData();
  formData.append('fil', filInput.files[0]);
  try {
    await apiFetch(`/api/avvik/${state.activeAvvikId}/vedlegg`, {
      method: 'POST',
      body: formData
    });
    filInput.value = '';
    showToast('Bilde/dokument lastet opp!');
    apneDetalj(state.activeAvvikId);
  } catch (err) {
    showToast(err.message);
  }
});

$('statusForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    await apiFetch(`/api/avvik/${state.activeAvvikId}`, {
      method: 'PATCH',
      body: JSON.stringify({
        status: $('nyStatusSelect').value,
        kommentar: $('statusKommentar').value || null
      })
    });
    showToast('Status oppdatert!');
    apneDetalj(state.activeAvvikId);
  } catch (err) {
    showToast(err.message);
  }
});

$('vurderingForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    await apiFetch(`/api/avvik/${state.activeAvvikId}/vurderinger`, {
      method: 'POST',
      body: JSON.stringify({
        vurderingstype: $('vurderingType').value,
        innhold: $('vurderingTekst').value
      })
    });
    $('vurderingTekst').value = '';
    showToast('Vurdering lagret!');
    apneDetalj(state.activeAvvikId);
  } catch (err) {
    showToast(err.message);
  }
});

if ('serviceWorker' in navigator) {
  navigator.serviceWorker.register('/felt/sw.js').catch(() => {});
}

initSession();
