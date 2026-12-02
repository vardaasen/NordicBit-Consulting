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
  selectedOmradeId: null,
  selectedAlvor: 'Middels',
  filterOmradeId: null,
  activeAvvikId: null,
  dupTimer: null
};

const $ = (id) => document.getElementById(id);

async function apiFetch(url, options = {}) {
  const res = await fetch(url, {
    credentials: 'same-origin',
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options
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
  t._timer = setTimeout(() => t.classList.add('hidden'), 3500);
}

function formatDate(iso) {
  if (!iso) return '—';
  return new Date(iso).toLocaleString('nb-NO', {
    day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit'
  });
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
  $('tabListe').textContent = erFelttekniker ? 'Mine oppdrag' : 'Aktive avvik';
  $('listeOverskrift').textContent = erFelttekniker
    ? 'Mine oppdrag og innmeldinger'
    : 'Aktive avvik på tvers av områder';
  $('listeUndertekst').textContent = erFelttekniker
    ? 'Viser kun oppdrag tildelt deg og avvik du selv har meldt inn. Bruk «Registrer avvik» for å sjekke steds- og duplikatkontekst.'
    : 'Filtrer per område eller søk i åpne og aktive avvik.';

  if (!kanRegistrere) {
    switchTab('liste');
  } else {
    switchTab('ny');
  }
}

function switchTab(tab) {
  $('detaljSection').classList.add('hidden');
  $('nySection').classList.toggle('hidden', tab !== 'ny');
  $('listeSection').classList.toggle('hidden', tab !== 'liste');
  $('tabNy').classList.toggle('active', tab === 'ny');
  $('tabListe').classList.toggle('active', tab === 'liste');
  if (tab === 'liste') {
    lastAvvikListe();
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
  const omrContainer = $('omradeKnapper');
  omrContainer.textContent = '';
  state.metadata.omrader.forEach((o, idx) => {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'chip' + (idx === 0 ? ' selected' : '');
    btn.textContent = o.navn;
    if (idx === 0) state.selectedOmradeId = o.id;
    btn.addEventListener('click', () => {
      state.selectedOmradeId = o.id;
      omrContainer.querySelectorAll('.chip').forEach((c) => c.classList.remove('selected'));
      btn.classList.add('selected');
      oppdaterStedForslag();
      planleggDuplikatSjekk();
    });
    omrContainer.appendChild(btn);
  });
  oppdaterStedForslag();

  const katSelect = $('nyKategori');
  katSelect.textContent = '';
  state.metadata.kategorier.forEach((k) => {
    const opt = document.createElement('option');
    opt.value = String(k.id);
    opt.textContent = k.navn;
    katSelect.appendChild(opt);
  });

  const alvContainer = $('alvorKnapper');
  alvContainer.textContent = '';
  Object.entries(ALVOR_META).forEach(([key, meta]) => {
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
    lastAvvikListe();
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
      lastAvvikListe();
    });
    container.appendChild(btn);
  });
}

function oppdaterStedForslag() {
  const list = $('kjenteSteder');
  if (!list || !state.metadata || !state.metadata.stederPerOmrade) return;
  list.textContent = '';
  const steder = state.metadata.stederPerOmrade[String(state.selectedOmradeId)] || [];
  steder.forEach((s) => {
    const opt = document.createElement('option');
    opt.value = s;
    list.appendChild(opt);
  });
}

function planleggDuplikatSjekk() {
  clearTimeout(state.dupTimer);
  state.dupTimer = setTimeout(kjorDuplikatSjekk, 250);
}

async function kjorDuplikatSjekk() {
  const boks = $('duplikatBoks');
  const sted = $('nySted').value.trim();
  if (!state.selectedOmradeId || sted.length < 3) {
    boks.classList.add('hidden');
    return;
  }
  const valgtKatId = Number($('nyKategori').value);
  const params = new URLSearchParams({
    omradeId: String(state.selectedOmradeId),
    kategoriId: String(valgtKatId),
    sted
  });
  try {
    const treff = await apiFetch(`/api/avvik/duplikater?${params}`);
    if (!treff.length) {
      boks.classList.add('hidden');
      return;
    }
    boks.textContent = '';
    const title = document.createElement('strong');
    title.textContent = `Eksisterende åpne avvik på dette stedet/området (${treff.length}) — sjekk for duplikat eller sammenheng:`;
    boks.appendChild(title);

    treff.forEach((d) => {
      const card = document.createElement('div');
      card.style.marginTop = '0.6rem';
      card.style.paddingTop = '0.5rem';
      card.style.borderTop = '1px solid rgba(92,51,0,0.2)';

      const tag = document.createElement('span');
      tag.className = 'badge pill-status';
      tag.textContent = d.kategoriId === valgtKatId
        ? `Mulig duplikat (${d.kategoriNavn})`
        : `Relatert på samme sted (${d.kategoriNavn})`;

      const head = document.createElement('div');
      head.style.fontWeight = '700';
      head.style.marginTop = '0.25rem';
      head.textContent = `#${d.id} ${d.tittel} — ${d.sted} (${STATUS_LABEL[d.status] || d.status})`;

      const utdrag = document.createElement('div');
      utdrag.style.fontSize = '0.82rem';
      utdrag.style.marginTop = '0.2rem';
      const rawBeskr = d.beskrivelse || '';
      utdrag.textContent = rawBeskr.length > 130 ? rawBeskr.slice(0, 130) + '…' : rawBeskr;

      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'btn-secondary';
      btn.style.marginTop = '0.4rem';
      btn.textContent = `Åpne #${d.id} og legg til observasjon`;
      btn.addEventListener('click', () => apneDetalj(d.id));

      card.append(tag, head, utdrag, btn);
      boks.appendChild(card);
    });
    boks.classList.remove('hidden');
  } catch {
    boks.classList.add('hidden');
  }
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

  const omr = document.createElement('span');
  omr.className = 'badge pill-status';
  omr.textContent = `${a.omradeNavn} • ${a.kategoriNavn}`;

  badges.append(sev, st, omr);

  const t = document.createElement('strong');
  t.textContent = `#${a.id} ${a.tittel}`;

  const meta = document.createElement('span');
  meta.className = 'muted';
  meta.style.margin = '0';
  meta.textContent = `${a.sted} • Ansvarlig: ${a.ansvarligNavn || 'Ikke tildelt'}`;

  btn.append(badges, t, meta);
  btn.addEventListener('click', () => apneDetalj(a.id));
  return btn;
}

async function lastAvvikListe() {
  const liste = $('avvikListe');
  liste.textContent = 'Laster avvik...';
  const params = new URLSearchParams({ sortering: 'alvorlighet' });
  if (state.filterOmradeId) params.set('omradeId', String(state.filterOmradeId));
  const sok = $('sokInput').value.trim();
  if (sok) params.set('sok', sok);

  try {
    const avvik = await apiFetch(`/api/avvik?${params}`);
    liste.textContent = '';
    if (!avvik.length) {
      const empty = document.createElement('div');
      empty.className = 'info-banner';
      empty.textContent = state.user.rolle === 'FELTTEKNIKER'
        ? 'Du har ingen tildelte oppdrag eller innmeldte avvik for valgt filter.'
        : 'Ingen aktive avvik funnet for valgt filter.';
      liste.appendChild(empty);
      return;
    }

    if (state.user.rolle === 'FELTTEKNIKER') {
      const oppdragAaUtfore = avvik.filter((a) =>
        a.ansvarligId === state.user.id && a.status !== 'LUKKET' && a.status !== 'TIL_KONTROLL');
      const venterKontrollEllerAndre = avvik.filter((a) => !oppdragAaUtfore.includes(a));

      const h1 = document.createElement('h3');
      h1.textContent = `Tildelt meg — oppdrag å utføre (${oppdragAaUtfore.length})`;
      liste.appendChild(h1);

      if (!oppdragAaUtfore.length) {
        const ingen = document.createElement('div');
        ingen.className = 'info-banner';
        ingen.textContent = 'Ingen åpne oppdrag venter på utførelse fra deg akkurat nå.';
        liste.appendChild(ingen);
      } else {
        oppdragAaUtfore.forEach((a) => liste.appendChild(lagAvvikKort(a)));
      }

      if (venterKontrollEllerAndre.length) {
        const det = document.createElement('details');
        det.style.marginTop = '0.75rem';
        const sum = document.createElement('summary');
        sum.style.cursor = 'pointer';
        sum.style.fontWeight = '600';
        sum.style.color = '#465466';
        sum.textContent = `Mine øvrige åpne innmeldinger / til kontroll (${venterKontrollEllerAndre.length})`;
        det.appendChild(sum);

        const wrap = document.createElement('div');
        wrap.className = 'stack-sm';
        wrap.style.marginTop = '0.5rem';
        venterKontrollEllerAndre.forEach((a) => wrap.appendChild(lagAvvikKort(a)));
        det.appendChild(wrap);
        liste.appendChild(det);
      }
      return;
    }

    avvik.forEach((a) => liste.appendChild(lagAvvikKort(a)));
  } catch (err) {
    liste.textContent = '';
    const eDiv = document.createElement('div');
    eDiv.className = 'alert-error';
    eDiv.textContent = err.message;
    liste.appendChild(eDiv);
  }
}

async function apneDetalj(id) {
  state.activeAvvikId = id;
  $('nySection').classList.add('hidden');
  $('listeSection').classList.add('hidden');
  $('detaljSection').classList.remove('hidden');

  try {
    const d = await apiFetch(`/api/avvik/${id}`);
    const a = d.avvik;
    const kort = $('detaljKort');
    kort.textContent = '';

    const badges = document.createElement('div');
    badges.className = 'badge-row';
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

    const beskr = document.createElement('p');
    beskr.textContent = a.beskrivelse;
    kort.append(badges, h2, fakta, beskr);

    if (a.vedleggRef) {
      const ved = document.createElement('p');
      ved.className = 'muted';
      ved.textContent = `Vedleggsreferanse: ${a.vedleggRef}`;
      kort.appendChild(ved);
    }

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

    // Eksisterende vurderinger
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
    switchTab('liste');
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
  showLogin();
});

$('tabNy').addEventListener('click', () => switchTab('ny'));
$('tabListe').addEventListener('click', () => switchTab('liste'));
$('refreshBtn').addEventListener('click', lastAvvikListe);
$('tilbakeBtn').addEventListener('click', () => switchTab('liste'));
$('sokInput').addEventListener('input', () => {
  clearTimeout(state.sokTimer);
  state.sokTimer = setTimeout(lastAvvikListe, 250);
});
$('nyKategori').addEventListener('change', planleggDuplikatSjekk);
$('nySted').addEventListener('input', planleggDuplikatSjekk);

$('opprettForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const errBox = $('opprettError');
  errBox.classList.add('hidden');
  try {
    const res = await apiFetch('/api/avvik', {
      method: 'POST',
      body: JSON.stringify({
        omradeId: state.selectedOmradeId,
        kategoriId: Number($('nyKategori').value),
        tittel: $('nyTittel').value,
        sted: $('nySted').value,
        beskrivelse: $('nyBeskrivelse').value,
        alvorlighetsgrad: state.selectedAlvor,
        vedleggRef: null
      })
    });
    // Tøm feltene kun ved suksess (bevarer skjemadata ved nettverksfeil — NFR-4)
    $('nyTittel').value = '';
    $('nySted').value = '';
    $('nyBeskrivelse').value = '';
    $('duplikatBoks').classList.add('hidden');
    showToast(`Avvik #${res.avvik.id} ble registrert!`);
    apneDetalj(res.avvik.id);
  } catch (err) {
    errBox.textContent = err.message;
    errBox.classList.remove('hidden');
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
