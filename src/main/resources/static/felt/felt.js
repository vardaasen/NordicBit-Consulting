import {
  ALVOR_META,
  ROLLE_LABEL,
  STATUS_LABEL,
  VURD_LABEL,
  apiFetch,
  formatDate,
  lastOppVedlegg,
  lovligeNesteStatuser,
  renderVedleggElement,
  tillatteVurderingstyper
} from './api.js';
import { opprettFokusVisning } from './fokuskort.js';
import { opprettKomponentVisning } from './komponentView.js';

const el = (id) => document.getElementById(id);

const state = {
  user: null,
  metadata: null,
  oppdrag: [],
  avvik: [],
  valgtAvvikId: null
};

let toastTimer = null;

function visToast(melding, erFeil = false) {
  const t = el('toast');
  t.textContent = melding;
  t.style.background = erFeil ? '#A50E0E' : '#0D652D';
  t.classList.remove('hidden');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.add('hidden'), 3600);
}

const fokusVisning = opprettFokusVisning({
  statusTekstEl: el('koeStatusTekst'),
  fokusHolderEl: el('fokusKortHolder'),
  nesteKoeBoksEl: el('nesteKoeBoks'),
  nesteKoeSummaryEl: el('nesteKoeSummary'),
  nesteKoeListeEl: el('nesteKoeListe'),
  andreAvvikBoksEl: el('andreAvvikBoks'),
  andreAvvikSummaryEl: el('andreAvvikSummary'),
  andreAvvikListeEl: el('andreAvvikListe'),
  onMeldFraInspeksjon: (oppdrag) => {
    komponentVisning.settInspeksjonKontekst(oppdrag);
    visFane('komponent');
  },
  onAapneAvvikDetalj: (avvikId) => aapneDetalj(avvikId),
  onOppdaterData: () => lastData(),
  visToast
});

const komponentVisning = opprettKomponentVisning({
  kanIkkeRegistrereEl: el('kanIkkeRegistrere'),
  oppdragBannerEl: el('oppdragKontekstBanner'),
  avbrytInspeksjonBtn: el('avbrytInspeksjonBtn'),
  kompFilterFeltEl: el('kompFilterFelt'),
  kompSelectFeltEl: el('kompSelectFelt'),
  kompOmradeKnapperEl: el('kompOmradeKnapper'),
  nyKomponentEl: el('nyKomponent'),
  komponentInfoBoksEl: el('komponentInfoBoks'),
  duplikatBoksEl: el('duplikatBoks'),
  alvorKnapperEl: el('alvorKnapper'),
  nyTittelEl: el('nyTittel'),
  nyBeskrivelseEl: el('nyBeskrivelse'),
  nyVedleggFilEl: el('nyVedleggFil'),
  opprettErrorEl: el('opprettError'),
  opprettSubmitEl: el('opprettSubmit'),
  opprettFormEl: el('opprettForm'),
  onAvvikOpprettet: async (avvikId, fraOppdrag) => {
    visToast(`Avvik #${avvikId} registrert på komponenten!`);
    if (fraOppdrag) {
      fokusVisning.settAktivFokusKey(`insp-${fraOppdrag.id}`);
    }
    visFane('fokus');
    await lastData();
  },
  onAvbrytInspeksjon: () => visFane('fokus')
});

function visFane(fane) {
  el('fokusSection').classList.toggle('hidden', fane !== 'fokus');
  el('komponentSection').classList.toggle('hidden', fane !== 'komponent');
  el('detaljSection').classList.toggle('hidden', fane !== 'detalj');
  el('tabFokus').classList.toggle('active', fane === 'fokus');
  el('tabKomponent').classList.toggle('active', fane === 'komponent');
}

async function lastData() {
  const [oppdrag, avvik] = await Promise.all([
    apiFetch('/api/inspeksjonsoppdrag'),
    apiFetch('/api/avvik?kunAapne=true')
  ]);
  state.oppdrag = oppdrag || [];
  state.avvik = avvik || [];
  await fokusVisning.render({
    user: state.user,
    oppdrag: state.oppdrag,
    avvik: state.avvik,
    komponenter: state.metadata?.komponenter || []
  });
}

async function aapneDetalj(avvikId) {
  state.valgtAvvikId = avvikId;
  const detalj = await apiFetch(`/api/avvik/${avvikId}`);
  const a = detalj.avvik;

  const kort = el('detaljKort');
  kort.innerHTML = '';

  const badges = document.createElement('div');
  badges.className = 'badge-row';
  const alv = document.createElement('span');
  alv.className = `badge sev-${a.alvorlighetsgrad}`;
  alv.textContent = ALVOR_META[a.alvorlighetsgrad]?.label || a.alvorlighetsgrad;
  const st = document.createElement('span');
  st.className = 'badge pill-status';
  st.textContent = STATUS_LABEL[a.status] || a.status;
  badges.append(alv, st);
  if (a.komponentKode) {
    const kp = document.createElement('span');
    kp.className = 'badge pill-komp';
    kp.textContent = a.komponentKode;
    badges.appendChild(kp);
  }
  if (a.godkjentAvKvalitet) {
    const ok = document.createElement('span');
    ok.className = 'badge pill-godkjent';
    ok.textContent = '✓ Godkjent av kvalitet';
    badges.appendChild(ok);
  }

  const h2 = document.createElement('h2');
  h2.textContent = `#${a.id} ${a.tittel}`;
  const meta = document.createElement('p');
  meta.className = 'muted';
  meta.textContent = `${a.omradeNavn} · ${a.kategoriNavn} · ${a.sted} · Ansvarlig: ${a.ansvarligNavn || 'Ikke tildelt'}`;

  const beskr = document.createElement('p');
  beskr.style.margin = '0';
  beskr.textContent = a.beskrivelse;

  kort.append(badges, h2, meta, beskr);
  if (a.oppdragsbeskrivelse) {
    const ob = document.createElement('div');
    ob.className = 'oppdrag-callout';
    const ot = document.createElement('strong');
    ot.textContent = 'Oppdragsbeskrivelse:';
    const op = document.createElement('div');
    op.textContent = a.oppdragsbeskrivelse;
    ob.append(ot, op);
    kort.appendChild(ob);
  }

  // Vedlegg
  const vedleggHolder = el('vedleggListe');
  vedleggHolder.innerHTML = '';
  vedleggHolder.appendChild(renderVedleggElement(detalj.vedlegg, a.id));
  el('vedleggForm').classList.toggle('hidden', state.user.rolle === 'LEDELSE');

  // Statusoppdatering
  const lovlige = lovligeNesteStatuser(a.status, state.user.rolle, state.user.driftsmodell);
  const statusSelect = el('nyStatusSelect');
  statusSelect.innerHTML = '';
  for (const s of lovlige) {
    const opt = document.createElement('option');
    opt.value = s;
    opt.textContent = s;
    statusSelect.appendChild(opt);
  }
  el('statusKort').classList.toggle('hidden', lovlige.length === 0);

  // Vurdering
  const typer = tillatteVurderingstyper(state.user.rolle);
  const vSelect = el('vurderingType');
  vSelect.innerHTML = '';
  for (const t of typer) {
    const opt = document.createElement('option');
    opt.value = t;
    opt.textContent = t;
    vSelect.appendChild(opt);
  }
  el('vurderingKort').classList.toggle('hidden', typer.length === 0);

  // Vurderinger liste
  const vListe = el('vurderingerListe');
  vListe.innerHTML = '';
  if (!detalj.vurderinger.length) {
    const tom = document.createElement('p');
    tom.className = 'muted';
    tom.textContent = 'Ingen faglige vurderinger registrert ennå.';
    vListe.appendChild(tom);
  } else {
    for (const v of detalj.vurderinger) {
      const item = document.createElement('div');
      item.className = 'vurdering-item';
      const vh = document.createElement('strong');
      vh.textContent = `${VURD_LABEL[v.vurderingstype] || v.vurderingstype} · ${v.forfatterNavn} (${formatDate(v.opprettetTid)})`;
      const vp = document.createElement('div');
      vp.textContent = v.innhold;
      item.append(vh, vp);
      vListe.appendChild(item);
    }
  }

  // Historikk
  const hListe = el('historikkListe');
  hListe.innerHTML = '';
  for (const h of detalj.historikk) {
    const rad = document.createElement('div');
    rad.className = 'hist-item';
    rad.textContent = `${formatDate(h.endretTid)} · ${h.endretAvNavn}: ${h.felt} (${h.gammelVerdi || '—'} → ${h.nyVerdi || '—'})${h.kommentar ? ` — ${h.kommentar}` : ''}`;
    hListe.appendChild(rad);
  }

  visFane('detalj');
}

async function startInnlogget(user) {
  state.user = user;
  el('loginSection').classList.add('hidden');
  el('appSection').classList.remove('hidden');
  el('userControls').classList.remove('hidden');
  el('userBadge').textContent = `${user.navn} (${ROLLE_LABEL[user.rolle] || user.rolle})`;

  state.metadata = await apiFetch('/api/metadata');
  // Felttekniker arbeider kun på beskrevne, tildelte oppdrag (satt i stein — ingen fri komponent-fane)
  el('tabKomponent').classList.toggle('hidden', user.rolle === 'FELTTEKNIKER');
  komponentVisning.init(state.metadata, user);
  visFane('fokus');
  await lastData();
}

function visInnlogging() {
  state.user = null;
  el('loginSection').classList.remove('hidden');
  el('appSection').classList.add('hidden');
  el('userControls').classList.add('hidden');
}

el('loginForm').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  el('loginError').classList.add('hidden');
  try {
    const user = await apiFetch('/api/login', {
      method: 'POST',
      body: JSON.stringify({
        epost: el('loginEmail').value.trim(),
        passord: el('loginPassword').value
      })
    });
    await startInnlogget(user);
  } catch (err) {
    el('loginError').textContent = err.message;
    el('loginError').classList.remove('hidden');
  }
});

el('logoutBtn').addEventListener('click', async () => {
  try {
    await apiFetch('/api/logout', { method: 'POST' });
  } finally {
    visInnlogging();
  }
});

el('tabFokus').addEventListener('click', () => {
  komponentVisning.settInspeksjonKontekst(null);
  visFane('fokus');
});

el('tabKomponent').addEventListener('click', () => {
  komponentVisning.settInspeksjonKontekst(null);
  visFane('komponent');
});

el('refreshBtn').addEventListener('click', async () => {
  await lastData();
  visToast('Oppdatert fra server.');
});

el('tilbakeBtn').addEventListener('click', async () => {
  visFane('fokus');
  await lastData();
});

el('vedleggForm').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  const fil = el('detaljVedleggFil').files?.[0];
  if (!fil || !state.valgtAvvikId) return;
  try {
    await lastOppVedlegg(state.valgtAvvikId, fil);
    el('detaljVedleggFil').value = '';
    visToast('Vedlegg lastet opp.');
    await aapneDetalj(state.valgtAvvikId);
  } catch (err) {
    visToast(err.message, true);
  }
});

el('statusForm').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  if (!state.valgtAvvikId) return;
  try {
    await apiFetch(`/api/avvik/${state.valgtAvvikId}`, {
      method: 'PATCH',
      body: JSON.stringify({
        status: el('nyStatusSelect').value,
        kommentar: el('statusKommentar').value.trim() || null
      })
    });
    el('statusKommentar').value = '';
    visToast('Status oppdatert.');
    await aapneDetalj(state.valgtAvvikId);
  } catch (err) {
    visToast(err.message, true);
  }
});

el('vurderingForm').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  if (!state.valgtAvvikId) return;
  try {
    await apiFetch(`/api/avvik/${state.valgtAvvikId}/vurderinger`, {
      method: 'POST',
      body: JSON.stringify({
        vurderingstype: el('vurderingType').value,
        innhold: el('vurderingTekst').value.trim()
      })
    });
    el('vurderingTekst').value = '';
    visToast('Faglig vurdering lagret.');
    await aapneDetalj(state.valgtAvvikId);
  } catch (err) {
    visToast(err.message, true);
  }
});

async function bootstrap() {
  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('/felt/sw.js').catch(() => {});
  }
  try {
    const me = await apiFetch('/api/me');
    if (me) {
      await startInnlogget(me);
      return;
    }
  } catch {
    // Ikke innlogget
  }
  visInnlogging();
}

bootstrap();
