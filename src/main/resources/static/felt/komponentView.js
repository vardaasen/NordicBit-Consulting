import { ALVOR_META, STATUS_LABEL, apiFetch, lastOppVedlegg } from './api.js';

/**
 * Sekundærfane for komponentregister og innmelding av avvik (END-02, END-03).
 * Støtter både frittstående komponent-innmelding og kontekstlåst innmelding fra inspeksjonsoppdrag.
 */
export function opprettKomponentVisning({
  kanIkkeRegistrereEl,
  oppdragBannerEl,
  avbrytInspeksjonBtn,
  kompFilterFeltEl,
  kompSelectFeltEl,
  kompOmradeKnapperEl,
  nyKomponentEl,
  komponentInfoBoksEl,
  duplikatBoksEl,
  alvorKnapperEl,
  nyTittelEl,
  nyBeskrivelseEl,
  nyVedleggFilEl,
  opprettErrorEl,
  opprettSubmitEl,
  opprettFormEl,
  onAvvikOpprettet,
  onAvbrytInspeksjon
}) {
  let metadata = null;
  let valgtOmradeFilter = null;
  let valgtAlvor = 'Middels';
  let aktivtOppdrag = null;

  const ALVOR_VALG = [
    { key: 'KRITISK', db: 'Kritisk', label: '■ Kritisk' },
    { key: 'HOY',     db: 'Høy',     label: '▲ Høy' },
    { key: 'MIDDELS', db: 'Middels', label: '◆ Middels' },
    { key: 'LAV',     db: 'Lav',     label: '● Lav' }
  ];

  function init(meta, user) {
    metadata = meta;
    const kanReg = user.rolle !== 'LEDELSE';
    kanIkkeRegistrereEl.classList.toggle('hidden', kanReg);
    opprettFormEl.classList.toggle('hidden', !kanReg);

    byggOmradeChips();
    byggAlvorChips();
    fyllKomponentSelect();
  }

  function settInspeksjonKontekst(oppdrag) {
    aktivtOppdrag = oppdrag;
    if (oppdrag) {
      oppdragBannerEl.classList.remove('hidden');
      oppdragBannerEl.innerHTML = '';
      const strong = document.createElement('strong');
      strong.textContent = `Låst til oppdrag #${oppdrag.id} · ${oppdrag.komponentKode} — ${oppdrag.komponentNavn} (${oppdrag.omradeNavn} · ${oppdrag.kategoriNavn})`;
      const tekst = document.createElement('div');
      tekst.style.marginTop = '0.2rem';
      tekst.textContent = oppdrag.beskrivelse;
      oppdragBannerEl.append(strong, tekst);

      avbrytInspeksjonBtn.classList.remove('hidden');
      kompFilterFeltEl.classList.add('hidden');
      if (kompSelectFeltEl) kompSelectFeltEl.classList.add('hidden');
      valgtOmradeFilter = null;
      fyllKomponentSelect(oppdrag.komponentId);
      nyKomponentEl.disabled = true;
    } else {
      oppdragBannerEl.classList.add('hidden');
      avbrytInspeksjonBtn.classList.add('hidden');
      kompFilterFeltEl.classList.remove('hidden');
      if (kompSelectFeltEl) kompSelectFeltEl.classList.remove('hidden');
      nyKomponentEl.disabled = false;
      fyllKomponentSelect();
    }
    oppdaterKomponentInfoOgDuplikater();
  }

  function byggOmradeChips() {
    kompOmradeKnapperEl.innerHTML = '';
    const valg = [{ id: null, navn: 'Alle områder' }, ...(metadata?.omrader || [])];
    for (const o of valg) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `chip${valgtOmradeFilter === o.id ? ' selected' : ''}`;
      btn.textContent = o.navn;
      btn.addEventListener('click', () => {
        valgtOmradeFilter = o.id;
        byggOmradeChips();
        fyllKomponentSelect();
      });
      kompOmradeKnapperEl.appendChild(btn);
    }
  }

  function byggAlvorChips() {
    alvorKnapperEl.innerHTML = '';
    for (const a of ALVOR_VALG) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `chip${valgtAlvor === a.db ? ' selected' : ''}`;
      btn.textContent = a.label;
      btn.addEventListener('click', () => {
        valgtAlvor = a.db;
        byggAlvorChips();
      });
      alvorKnapperEl.appendChild(btn);
    }
  }

  function fyllKomponentSelect(forhandsvalgtId = null) {
    const komponenter = (metadata?.komponenter || []).filter(
      (k) => valgtOmradeFilter == null || k.omradeId === valgtOmradeFilter
    );
    nyKomponentEl.innerHTML = '';
    for (const k of komponenter) {
      const opt = document.createElement('option');
      opt.value = String(k.id);
      opt.textContent = `${k.kode} — ${k.navn} (${k.omradeNavn})`;
      nyKomponentEl.appendChild(opt);
    }
    if (forhandsvalgtId != null) {
      nyKomponentEl.value = String(forhandsvalgtId);
    }
    oppdaterKomponentInfoOgDuplikater();
  }

  async function oppdaterKomponentInfoOgDuplikater() {
    const kompId = Number(nyKomponentEl.value);
    const komp = (metadata?.komponenter || []).find((k) => k.id === kompId);
    if (!komp) {
      komponentInfoBoksEl.classList.add('hidden');
      duplikatBoksEl.classList.add('hidden');
      return;
    }

    if (aktivtOppdrag) {
      // Unngå dobbel innramming når oppdragsbanneret allerede viser låst komponent
      komponentInfoBoksEl.classList.add('hidden');
    } else {
      komponentInfoBoksEl.classList.remove('hidden');
      komponentInfoBoksEl.innerHTML = '';
      const t = document.createElement('strong');
      t.textContent = `${komp.kode} · ${komp.omradeNavn} · ${komp.kategoriNavn} · ${komp.sted}`;
      const d = document.createElement('div');
      d.textContent = komp.beskrivelse;
      komponentInfoBoksEl.append(t, d);
    }

    try {
      const treff = await apiFetch(`/api/avvik/duplikater?komponentId=${komp.id}`);
      if (treff && treff.length > 0) {
        duplikatBoksEl.classList.remove('hidden');
        duplikatBoksEl.innerHTML = '';
        const h = document.createElement('strong');
        h.textContent = `Eksisterende åpne avvik på ${komp.kode} (${treff.length}):`;
        duplikatBoksEl.appendChild(h);
        for (const r of treff) {
          const rad = document.createElement('div');
          rad.textContent = `• #${r.id} ${r.tittel} (${STATUS_LABEL[r.status] || r.status}, ${ALVOR_META[r.alvorlighetsgrad]?.db || r.alvorlighetsgrad})`;
          duplikatBoksEl.appendChild(rad);
        }
      } else {
        duplikatBoksEl.classList.add('hidden');
      }
    } catch {
      duplikatBoksEl.classList.add('hidden');
    }
  }

  nyKomponentEl.addEventListener('change', oppdaterKomponentInfoOgDuplikater);
  avbrytInspeksjonBtn.addEventListener('click', () => {
    settInspeksjonKontekst(null);
    onAvbrytInspeksjon();
  });

  opprettFormEl.addEventListener('submit', async (ev) => {
    ev.preventDefault();
    opprettErrorEl.classList.add('hidden');
    opprettSubmitEl.disabled = true;

    const kompId = Number(nyKomponentEl.value);
    const fil = nyVedleggFilEl.files?.[0] || null;
    const fraOppdrag = aktivtOppdrag;

    try {
      const opprettet = await apiFetch('/api/avvik', {
        method: 'POST',
        body: JSON.stringify({
          komponentId: kompId,
          inspeksjonsoppdragId: fraOppdrag ? fraOppdrag.id : null,
          tittel: nyTittelEl.value.trim(),
          beskrivelse: nyBeskrivelseEl.value.trim(),
          alvorlighetsgrad: valgtAlvor
        })
      });

      if (fil && opprettet?.avvik?.id) {
        await lastOppVedlegg(opprettet.avvik.id, fil);
      }

      nyTittelEl.value = '';
      nyBeskrivelseEl.value = '';
      nyVedleggFilEl.value = '';
      settInspeksjonKontekst(null);
      await onAvvikOpprettet(opprettet.avvik.id, fraOppdrag);
    } catch (err) {
      opprettErrorEl.textContent = err.message;
      opprettErrorEl.classList.remove('hidden');
    } finally {
      opprettSubmitEl.disabled = false;
    }
  });

  return { init, settInspeksjonKontekst };
}
