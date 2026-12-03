import {
  ALVOR_META,
  INSP_STATUS_LABEL,
  STATUS_LABEL,
  VURD_LABEL,
  apiFetch,
  byggFokusKoe,
  formatDate,
  lastOppVedlegg,
  renderVedleggElement
} from './api.js';

/**
 * Koordinatorstyrt Fokuskort (WIP = 1 visningsregel) + sammenleggbar kø for Mobil-PWA.
 */
export function opprettFokusVisning({
  statusTekstEl,
  fokusHolderEl,
  nesteKoeBoksEl,
  nesteKoeSummaryEl,
  nesteKoeListeEl,
  andreAvvikBoksEl,
  andreAvvikSummaryEl,
  andreAvvikListeEl,
  onMeldFraInspeksjon,
  onAapneAvvikDetalj,
  onOppdaterData,
  visToast
}) {
  let valgtFokusKey = null;

  function settAktivFokusKey(key) {
    valgtFokusKey = key;
  }

  async function render({ user, oppdrag, avvik, komponenter = [] }) {
    const koe = byggFokusKoe(oppdrag, avvik, user);
    const finnKomponent = (kompId) => komponenter.find((k) => k.id === kompId) || null;

    if (koe.length === 0) {
      valgtFokusKey = null;
      statusTekstEl.textContent = user.rolle === 'FELTTEKNIKER'
        ? 'Ingen aktive oppdrag i køen akkurat nå'
        : 'Ingen direkte tildelte oppdrag for din rolle';
      fokusHolderEl.innerHTML = '';
      const tom = document.createElement('div');
      tom.className = 'card stack-sm';
      const h = document.createElement('h2');
      h.textContent = user.rolle === 'FELTTEKNIKER'
        ? 'Du er ajour med tildelte oppdrag'
        : 'Ingen personlig tildelte felt-oppdrag';
      const p = document.createElement('p');
      p.className = 'muted';
      p.textContent = user.rolle === 'FELTTEKNIKER'
        ? 'Bruk fanen «Komponenter» hvis du oppdager et nytt avvik på en anleggskomponent under befaring.'
        : 'Se oversikten nedenfor eller bruk webflaten (/web/) for flyttavle og fagkø.';
      tom.append(h, p);
      fokusHolderEl.appendChild(tom);
      nesteKoeBoksEl.classList.add('hidden');
    } else {
      let aktivIdx = koe.findIndex((item) => item.key === valgtFokusKey);
      if (aktivIdx < 0) {
        aktivIdx = 0;
        valgtFokusKey = koe[0].key;
      }
      const aktiv = koe[aktivIdx];
      const resten = koe.filter((_, idx) => idx !== aktivIdx);

      statusTekstEl.textContent = `Aktivt oppdrag 1 av ${koe.length} · Koordinatorstyrt prioritet`;
      fokusHolderEl.innerHTML = '';
      if (aktiv.type === 'UTBEDRING') {
        await renderUtbedringFokus(aktiv.data, user, resten.length > 0 ? resten[0].key : null, finnKomponent(aktiv.data.komponentId));
      } else {
        renderInspeksjonFokus(aktiv.data, resten.length > 0 ? resten[0].key : null, finnKomponent(aktiv.data.komponentId));
      }

      if (resten.length > 0) {
        nesteKoeBoksEl.classList.remove('hidden');
        nesteKoeSummaryEl.textContent = `Neste i køen (${resten.length})`;
        nesteKoeListeEl.innerHTML = '';
        for (const item of resten) {
          nesteKoeListeEl.appendChild(lagKoeRad(item, () => {
            valgtFokusKey = item.key;
            render({ user, oppdrag, avvik, komponenter });
          }));
        }
      } else {
        nesteKoeBoksEl.classList.add('hidden');
      }
    }

    // Sekundær sammenleggbar liste for avvik som venter kontroll / andre åpne
    const aktiveUtbIds = new Set(koe.filter((k) => k.type === 'UTBEDRING').map((k) => k.id));
    const andreAvvik = (avvik || []).filter((a) => !aktiveUtbIds.has(a.id));
    if (andreAvvik.length > 0) {
      andreAvvikBoksEl.classList.remove('hidden');
      andreAvvikSummaryEl.textContent = user.rolle === 'FELTTEKNIKER'
        ? `Andre avvik (til kontroll / innmeldt: ${andreAvvik.length})`
        : `Aktive avvik i systemet (${andreAvvik.length})`;
      andreAvvikListeEl.innerHTML = '';
      for (const a of andreAvvik.slice(0, 25)) {
        andreAvvikListeEl.appendChild(lagAvvikRad(a, () => onAapneAvvikDetalj(a.id)));
      }
    } else {
      andreAvvikBoksEl.classList.add('hidden');
    }
  }

  function lagFeltMiniKart(komp, alvorFarge) {
    if (!komp || typeof komp.breddegrad !== 'number' || typeof komp.lengdegrad !== 'number') {
      return null;
    }
    const wrap = document.createElement('div');
    wrap.className = 'felt-kart-kort';

    const kartDiv = document.createElement('div');
    kartDiv.className = 'felt-minikart';

    const meta = document.createElement('div');
    meta.className = 'felt-kart-meta';
    const kmStr = typeof komp.kmPosisjon === 'number' ? komp.kmPosisjon.toFixed(1).replace('.', ',') : '—';
    const pos = document.createElement('span');
    pos.textContent = `${komp.kode} · km ${kmStr} (${komp.breddegrad.toFixed(4)}°N, ${komp.lengdegrad.toFixed(4)}°Ø)`;

    const veiLenke = document.createElement('a');
    veiLenke.className = 'link';
    veiLenke.href = `https://www.openstreetmap.org/?mlat=${encodeURIComponent(komp.breddegrad)}&mlon=${encodeURIComponent(komp.lengdegrad)}#map=14/${encodeURIComponent(komp.breddegrad)}/${encodeURIComponent(komp.lengdegrad)}`;
    veiLenke.target = '_blank';
    veiLenke.rel = 'noopener';
    veiLenke.textContent = 'Åpne i kart ↗';
    meta.append(pos, veiLenke);

    wrap.append(kartDiv, meta);

    const initMap = () => {
      if (typeof window.L === 'undefined' || !kartDiv.isConnected) return;
      const map = window.L.map(kartDiv, {
        center: [komp.breddegrad, komp.lengdegrad],
        zoom: 12,
        zoomControl: true,
        attributionControl: true
      });
      map.attributionControl.setPrefix(false);
      window.L.tileLayer(
        'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
        { maxZoom: 19, attribution: '&copy; OpenStreetMap' }
      ).addTo(map);
      window.L.circleMarker([komp.breddegrad, komp.lengdegrad], {
        radius: 10,
        color: '#FFFFFF',
        weight: 3,
        fillColor: alvorFarge || '#005EB8',
        fillOpacity: 1
      }).addTo(map);
      setTimeout(() => map.invalidateSize(), 80);
    };

    if (typeof window.L !== 'undefined') {
      requestAnimationFrame(initMap);
    } else {
      let tries = 0;
      const timer = setInterval(() => {
        tries += 1;
        if (typeof window.L !== 'undefined') {
          clearInterval(timer);
          initMap();
        } else if (tries > 40) {
          clearInterval(timer);
        }
      }, 100);
    }
    return wrap;
  }

  async function renderUtbedringFokus(avvikRad, user, nesteKey, komp) {
    const kort = document.createElement('article');
    kort.className = 'fokus-kort';

    const topp = document.createElement('div');
    topp.className = 'fokus-topp';
    const typePill = document.createElement('span');
    typePill.className = 'fokus-type-pill';
    typePill.textContent = `Utbedringsoppdrag #${avvikRad.id}`;

    const badges = document.createElement('div');
    badges.className = 'badge-row';
    const alv = document.createElement('span');
    alv.className = `badge sev-${avvikRad.alvorlighetsgrad}`;
    alv.textContent = ALVOR_META[avvikRad.alvorlighetsgrad]?.label || avvikRad.alvorlighetsgrad;
    const st = document.createElement('span');
    st.className = 'badge pill-status';
    st.textContent = STATUS_LABEL[avvikRad.status] || avvikRad.status;
    badges.append(alv, st);
    if (avvikRad.komponentKode) {
      const kp = document.createElement('span');
      kp.className = 'badge pill-komp';
      kp.textContent = avvikRad.komponentKode;
      badges.appendChild(kp);
    }
    topp.append(typePill, badges);

    const tittel = document.createElement('h2');
    tittel.style.margin = '0';
    tittel.textContent = avvikRad.tittel;

    const sted = document.createElement('div');
    sted.className = 'muted';
    sted.style.margin = '0';
    sted.textContent = `${avvikRad.omradeNavn} · ${avvikRad.kategoriNavn} · ${avvikRad.komponentNavn ? `${avvikRad.komponentNavn} (${avvikRad.sted})` : avvikRad.sted}`;

    const oppdragBoks = document.createElement('div');
    oppdragBoks.className = 'oppdrag-callout';
    const oppdragTittel = document.createElement('strong');
    oppdragTittel.textContent = 'Oppdragsbeskrivelse fra koordinator / fag:';
    const oppdragTekst = document.createElement('div');
    oppdragTekst.style.marginTop = '0.25rem';
    oppdragTekst.textContent = avvikRad.oppdragsbeskrivelse || avvikRad.beskrivelse;
    oppdragBoks.append(oppdragTittel, oppdragTekst);

    // Hent detaljer (vedlegg + tidligere faglige vurderinger) direkte inn i fokuskortet
    const detaljHolder = document.createElement('div');
    detaljHolder.className = 'stack-sm';
    const laster = document.createElement('p');
    laster.className = 'muted';
    laster.textContent = 'Henter bilder og dokumentasjon...';
    detaljHolder.appendChild(laster);

    const handlingSeksjon = document.createElement('div');
    handlingSeksjon.className = 'stack-sm';

    if (avvikRad.status === 'TILDELT') {
      const startBtn = document.createElement('button');
      startBtn.type = 'button';
      startBtn.className = 'btn-primary btn-block';
      startBtn.textContent = 'Start utbedring →';
      startBtn.addEventListener('click', async () => {
        startBtn.disabled = true;
        try {
          await apiFetch(`/api/avvik/${avvikRad.id}`, {
            method: 'PATCH',
            body: JSON.stringify({ status: 'Under utbedring', kommentar: 'Utbedring startet i felt' })
          });
          visToast(`Utbedring #${avvikRad.id} er satt til «Under utbedring».`);
          await onOppdaterData();
        } catch (err) {
          visToast(err.message, true);
          startBtn.disabled = false;
        }
      });
      handlingSeksjon.appendChild(startBtn);
    } else if (avvikRad.status === 'UNDER_UTBEDRING') {
      const form = document.createElement('form');
      form.className = 'stack-sm';

      const felt = document.createElement('label');
      felt.className = 'field';
      const lbl = document.createElement('span');
      lbl.textContent = 'Dokumenter utført arbeid og målinger *';
      const textarea = document.createElement('textarea');
      textarea.rows = 3;
      textarea.required = true;
      textarea.minLength = 3;
      textarea.placeholder = 'Beskriv hva som ble utbedret, deler skiftet og kontrollmåling...';
      felt.append(lbl, textarea);

      const filFelt = document.createElement('label');
      filFelt.className = 'field';
      const filLbl = document.createElement('span');
      filLbl.textContent = 'Etter-bilde eller dokument (valgfritt — JPG/PNG/WebP/PDF, maks 5 MB)';
      const filInput = document.createElement('input');
      filInput.type = 'file';
      filInput.accept = 'image/jpeg,image/png,image/webp,application/pdf';
      filFelt.append(filLbl, filInput);

      const ferdigBtn = document.createElement('button');
      ferdigBtn.type = 'submit';
      ferdigBtn.className = 'btn-success btn-block';
      ferdigBtn.textContent = 'Dokumenter utført og send til kontroll ✓';

      form.addEventListener('submit', async (ev) => {
        ev.preventDefault();
        ferdigBtn.disabled = true;
        try {
          if (filInput.files && filInput.files[0]) {
            await lastOppVedlegg(avvikRad.id, filInput.files[0]);
          }
          await apiFetch(`/api/avvik/${avvikRad.id}/vurderinger`, {
            method: 'POST',
            body: JSON.stringify({ vurderingstype: 'Utført arbeid', innhold: textarea.value.trim() })
          });
          await apiFetch(`/api/avvik/${avvikRad.id}`, {
            method: 'PATCH',
            body: JSON.stringify({ status: 'Til kontroll', kommentar: 'Utbedring utført og dokumentert i felt' })
          });
          valgtFokusKey = nesteKey;
          visToast(`Avvik #${avvikRad.id} sendt til kontroll!`);
          await onOppdaterData();
        } catch (err) {
          visToast(err.message, true);
          ferdigBtn.disabled = false;
        }
      });

      form.append(felt, filFelt, ferdigBtn);
      handlingSeksjon.appendChild(form);
    }

    const detaljerBtn = document.createElement('button');
    detaljerBtn.type = 'button';
    detaljerBtn.className = 'btn-secondary';
    detaljerBtn.textContent = 'Se full historikk og detaljer';
    detaljerBtn.addEventListener('click', () => onAapneAvvikDetalj(avvikRad.id));

    kort.append(topp, tittel, sted);
    const alvorFarge = avvikRad.alvorlighetsgrad === 'KRITISK' ? '#C5221F'
      : avvikRad.alvorlighetsgrad === 'HOY' ? '#E37400'
      : avvikRad.alvorlighetsgrad === 'LAV' ? '#1E8E3E' : '#005EB8';
    const miniKart = lagFeltMiniKart(komp, alvorFarge);
    if (miniKart) {
      kort.appendChild(miniKart);
    }
    kort.append(oppdragBoks, detaljHolder, handlingSeksjon, detaljerBtn);
    fokusHolderEl.appendChild(kort);

    // Last inn bilder/PDF og siste vurdering asynkront
    try {
      const detalj = await apiFetch(`/api/avvik/${avvikRad.id}`);
      detaljHolder.innerHTML = '';

      const vedleggOverskrift = document.createElement('strong');
      vedleggOverskrift.style.fontSize = '0.88rem';
      vedleggOverskrift.textContent = `Bilder og dokumenter (${detalj.vedlegg.length})`;
      detaljHolder.append(vedleggOverskrift, renderVedleggElement(detalj.vedlegg, avvikRad.id));

      if (detalj.vurderinger.length > 0) {
        const siste = detalj.vurderinger[detalj.vurderinger.length - 1];
        const vBoks = document.createElement('div');
        vBoks.className = 'vurdering-item';
        const vh = document.createElement('strong');
        vh.textContent = `Siste fagnotat (${VURD_LABEL[siste.vurderingstype] || siste.vurderingstype} — ${siste.forfatterNavn}):`;
        const vp = document.createElement('div');
        vp.textContent = siste.innhold;
        vBoks.append(vh, vp);
        detaljHolder.appendChild(vBoks);
      }

      // Hurtigopplasting når status fortsatt er TILDELT
      if (avvikRad.status === 'TILDELT' && user.rolle !== 'LEDELSE') {
        const uploadRow = document.createElement('form');
        uploadRow.className = 'row-actions';
        const fInput = document.createElement('input');
        fInput.type = 'file';
        fInput.accept = 'image/jpeg,image/png,image/webp,application/pdf';
        fInput.required = true;
        const uBtn = document.createElement('button');
        uBtn.type = 'submit';
        uBtn.className = 'btn-secondary';
        uBtn.textContent = 'Last opp bilde/PDF';
        uploadRow.append(fInput, uBtn);
        uploadRow.addEventListener('submit', async (ev) => {
          ev.preventDefault();
          if (!fInput.files?.[0]) return;
          uBtn.disabled = true;
          try {
            await lastOppVedlegg(avvikRad.id, fInput.files[0]);
            visToast('Vedlegg lastet opp.');
            await onOppdaterData();
          } catch (err) {
            visToast(err.message, true);
            uBtn.disabled = false;
          }
        });
        detaljHolder.appendChild(uploadRow);
      }
    } catch {
      detaljHolder.innerHTML = '';
    }
  }

  function renderInspeksjonFokus(o, nesteKey, kompObj) {
    const kort = document.createElement('article');
    kort.className = 'fokus-kort';

    const topp = document.createElement('div');
    topp.className = 'fokus-topp';
    const typePill = document.createElement('span');
    typePill.className = 'fokus-type-pill insp';
    typePill.textContent = `Inspeksjonsoppdrag #${o.id}`;

    const badges = document.createElement('div');
    badges.className = 'badge-row';
    const komp = document.createElement('span');
    komp.className = 'badge pill-komp';
    komp.textContent = o.komponentKode;
    const st = document.createElement('span');
    st.className = `badge pill-insp-${o.status}`;
    st.textContent = INSP_STATUS_LABEL[o.status] || o.status;
    badges.append(komp, st);
    if (o.planlagtDato) {
      const dato = document.createElement('span');
      dato.className = 'badge pill-status';
      dato.textContent = `Planlagt ${o.planlagtDato}`;
      badges.appendChild(dato);
    }
    topp.append(typePill, badges);

    const tittel = document.createElement('h2');
    tittel.style.margin = '0';
    tittel.textContent = o.tittel;

    const sted = document.createElement('div');
    sted.className = 'muted';
    sted.style.margin = '0';
    sted.textContent = `${o.komponentNavn} · ${o.omradeNavn} · ${o.kategoriNavn} · ${o.sted} · ${o.antallAvvik} innmeldte avvik`;

    const beskr = document.createElement('div');
    beskr.className = 'oppdrag-callout';
    const bt = document.createElement('strong');
    bt.textContent = 'Beskrevet inspeksjonsoppdrag:';
    const bp = document.createElement('div');
    bp.style.marginTop = '0.25rem';
    bp.textContent = o.beskrivelse;
    beskr.append(bt, bp);

    const handlinger = document.createElement('div');
    handlinger.className = 'stack-sm';

    if (o.status === 'PLANLAGT') {
      const startBtn = document.createElement('button');
      startBtn.type = 'button';
      startBtn.className = 'btn-primary btn-block';
      startBtn.textContent = 'Start inspeksjon →';
      startBtn.addEventListener('click', async () => {
        startBtn.disabled = true;
        try {
          await apiFetch(`/api/inspeksjonsoppdrag/${o.id}`, {
            method: 'PATCH',
            body: JSON.stringify({ status: 'Pågår' })
          });
          visToast(`Inspeksjon #${o.id} er startet.`);
          await onOppdaterData();
        } catch (err) {
          visToast(err.message, true);
          startBtn.disabled = false;
        }
      });
      handlinger.appendChild(startBtn);
    }

    const meldBtn = document.createElement('button');
    meldBtn.type = 'button';
    meldBtn.className = o.status === 'PAGAAR' ? 'btn-primary btn-block' : 'btn-secondary btn-block';
    meldBtn.textContent = `+ Meld avvik på ${o.komponentKode}`;
    meldBtn.addEventListener('click', () => onMeldFraInspeksjon(o));

    const fullforBtn = document.createElement('button');
    fullforBtn.type = 'button';
    fullforBtn.className = 'btn-success btn-block';
    fullforBtn.textContent = 'Fullfør inspeksjon ✓';
    fullforBtn.addEventListener('click', async () => {
      fullforBtn.disabled = true;
      try {
        await apiFetch(`/api/inspeksjonsoppdrag/${o.id}`, {
          method: 'PATCH',
          body: JSON.stringify({ status: 'Fullført' })
        });
        valgtFokusKey = nesteKey;
        visToast(`Inspeksjon #${o.id} merket som fullført.`);
        await onOppdaterData();
      } catch (err) {
        visToast(err.message, true);
        fullforBtn.disabled = false;
      }
    });

    handlinger.append(meldBtn, fullforBtn);
    kort.append(topp, tittel, sted);
    const miniKart = lagFeltMiniKart(kompObj, '#005EB8');
    if (miniKart) {
      kort.appendChild(miniKart);
    }
    kort.append(beskr, handlinger);
    fokusHolderEl.appendChild(kort);
  }

  function lagKoeRad(item, onVelg) {
    const rad = document.createElement('div');
    rad.className = 'koe-rad';

    const info = document.createElement('div');
    info.className = 'stack-xs';
    info.style.flex = '1';

    const badges = document.createElement('div');
    badges.className = 'badge-row';

    if (item.type === 'UTBEDRING') {
      const a = item.data;
      const alv = document.createElement('span');
      alv.className = `badge sev-${a.alvorlighetsgrad}`;
      alv.textContent = ALVOR_META[a.alvorlighetsgrad]?.label || a.alvorlighetsgrad;
      const kp = document.createElement('span');
      kp.className = 'badge pill-komp';
      kp.textContent = a.komponentKode || `#${a.id}`;
      badges.append(alv, kp);

      const t = document.createElement('strong');
      t.textContent = `Utbedring: ${a.tittel}`;
      const sub = document.createElement('span');
      sub.className = 'muted';
      sub.style.margin = '0';
      sub.textContent = `${a.omradeNavn} · ${STATUS_LABEL[a.status] || a.status}`;
      info.append(badges, t, sub);
    } else {
      const o = item.data;
      const kp = document.createElement('span');
      kp.className = 'badge pill-komp';
      kp.textContent = o.komponentKode;
      const st = document.createElement('span');
      st.className = `badge pill-insp-${o.status}`;
      st.textContent = INSP_STATUS_LABEL[o.status] || o.status;
      badges.append(kp, st);

      const t = document.createElement('strong');
      t.textContent = `Inspeksjon: ${o.tittel}`;
      const sub = document.createElement('span');
      sub.className = 'muted';
      sub.style.margin = '0';
      sub.textContent = `${o.omradeNavn} · Planlagt ${o.planlagtDato || '—'}`;
      info.append(badges, t, sub);
    }

    const byttBtn = document.createElement('button');
    byttBtn.type = 'button';
    byttBtn.className = 'btn-secondary';
    byttBtn.textContent = 'Velg som aktiv';
    byttBtn.addEventListener('click', onVelg);

    rad.append(info, byttBtn);
    return rad;
  }

  function lagAvvikRad(a, onKlikk) {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'avvik-card';
    btn.addEventListener('click', onKlikk);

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

    const t = document.createElement('strong');
    t.textContent = `#${a.id} ${a.tittel}`;
    const meta = document.createElement('span');
    meta.className = 'muted';
    meta.style.margin = '0';
    meta.textContent = `${a.omradeNavn} · ${a.sted} · ${formatDate(a.opprettetTid)}`;

    btn.append(badges, t, meta);
    return btn;
  }

  return { render, settAktivFokusKey };
}
