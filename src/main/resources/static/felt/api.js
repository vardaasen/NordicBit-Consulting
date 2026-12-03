/**
 * Felles API-klient, domeneetiketter og deterministisk prioritetslogikk for RailTrack Mobil-PWA.
 * Ingen eksterne avhengigheter — snakker direkte mot samme REST API som Vaadin-webflaten.
 */

export const STATUS_LABEL = {
  REGISTRERT: 'Registrert',
  TILDELT: 'Tildelt',
  UNDER_VURDERING: 'Under vurdering',
  UNDER_UTBEDRING: 'Under utbedring',
  TIL_KONTROLL: 'Til kontroll',
  LUKKET: 'Lukket'
};

export const INSP_STATUS_LABEL = {
  PLANLAGT: 'Planlagt',
  PAGAAR: 'Pågår',
  FULLFORT: 'Fullført'
};

export const ALVOR_META = {
  KRITISK: { label: '■ Kritisk', db: 'Kritisk', rang: 1 },
  HOY:     { label: '▲ Høy',     db: 'Høy',     rang: 2 },
  MIDDELS: { label: '◆ Middels', db: 'Middels', rang: 3 },
  LAV:     { label: '● Lav',     db: 'Lav',     rang: 4 }
};

export const ROLLE_LABEL = {
  FELTTEKNIKER: 'Felttekniker',
  DRIFTSKOORDINATOR: 'Driftskoordinator',
  FELTINGENIOR: 'Feltingeniør',
  GEOLOG: 'Geolog',
  KVALITETSINGENIOR: 'Kvalitetsingeniør',
  LEDELSE: 'Ledelse'
};

export const VURD_LABEL = {
  GEOLOGISK_RISIKO: 'Geologisk risiko',
  TEKNISK_TILTAK: 'Teknisk tiltak',
  KVALITETSKONTROLL: 'Kvalitetskontroll',
  UTFORT_ARBEID: 'Utført arbeid',
  KOORDINERING: 'Koordinering'
};

export async function apiFetch(url, options = {}) {
  const isFormData = options.body instanceof FormData;
  const headers = isFormData ? { ...(options.headers || {}) } : { 'Content-Type': 'application/json', ...(options.headers || {}) };
  const res = await fetch(url, {
    credentials: 'same-origin',
    ...options,
    headers
  });
  if (res.status === 204) return null;
  const text = await res.text();
  const data = text ? safeJson(text) : null;
  if (!res.ok) {
    throw new Error(data?.feil || `Forespørsel feilet (${res.status})`);
  }
  return data;
}

function safeJson(text) {
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}

export async function lastOppVedlegg(avvikId, file) {
  const fd = new FormData();
  fd.append('fil', file);
  return apiFetch(`/api/avvik/${avvikId}/vedlegg`, { method: 'POST', body: fd });
}

export function formatDate(iso) {
  if (!iso) return '—';
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return d.toLocaleString('nb-NO', {
    day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit'
  });
}

export function formatBytes(bytes) {
  if (!bytes || bytes < 1024) return `${bytes || 0} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

/**
 * Bygger den deterministiske WIP = 1-prioritetskøen for felttekniker (ADR-008):
 * 1) Utbedringsoppdrag tildelt brukeren (status TILDELT eller UNDER_UTBEDRING),
 *    sortert på alvorlighetsgrad (Kritisk -> Lav), påbegynt først, deretter eldste opprettet.
 * 2) Inspeksjonsoppdrag tildelt brukeren (ikke FULLFORT),
 *    sortert på Pågår før Planlagt, deretter tidligste planlagtDato.
 */
export function byggFokusKoe(oppdrag, avvik, user) {
  if (!user) return [];

  const aktiveUtbedringer = (avvik || [])
    .filter((a) => a.ansvarligId === user.id && a.status !== 'LUKKET' && a.status !== 'TIL_KONTROLL')
    .sort((a, b) => {
      const rangDiff = (ALVOR_META[a.alvorlighetsgrad]?.rang ?? 9) - (ALVOR_META[b.alvorlighetsgrad]?.rang ?? 9);
      if (rangDiff !== 0) return rangDiff;
      const aAktiv = a.status === 'UNDER_UTBEDRING' ? 0 : 1;
      const bAktiv = b.status === 'UNDER_UTBEDRING' ? 0 : 1;
      if (aAktiv !== bAktiv) return aAktiv - bAktiv;
      return new Date(a.opprettetTid).getTime() - new Date(b.opprettetTid).getTime();
    })
    .map((a) => ({ key: `utb-${a.id}`, type: 'UTBEDRING', id: a.id, data: a }));

  const aktiveInspeksjoner = (oppdrag || [])
    .filter((o) => o.status !== 'FULLFORT' && (user.rolle !== 'FELTTEKNIKER' || o.tildeltTilId === user.id))
    .sort((a, b) => {
      const aAktiv = a.status === 'PAGAAR' ? 0 : 1;
      const bAktiv = b.status === 'PAGAAR' ? 0 : 1;
      if (aAktiv !== bAktiv) return aAktiv - bAktiv;
      return String(a.planlagtDato || '9999').localeCompare(String(b.planlagtDato || '9999'));
    })
    .map((o) => ({ key: `insp-${o.id}`, type: 'INSPEKSJON', id: o.id, data: o }));

  return [...aktiveUtbedringer, ...aktiveInspeksjoner];
}

export function lovligeNesteStatuser(status, rolle, driftsmodell) {
  const utvidet = rolle === 'FELTINGENIOR' && driftsmodell === 'FELTINGENIOR_UTVIDET';
  if (rolle === 'DRIFTSKOORDINATOR' || utvidet) {
    switch (status) {
      case 'REGISTRERT': return ['Tildelt', 'Under vurdering'];
      case 'TILDELT': return ['Under vurdering', 'Under utbedring'];
      case 'UNDER_VURDERING': return ['Tildelt', 'Under utbedring', 'Til kontroll'];
      case 'UNDER_UTBEDRING': return ['Til kontroll', 'Under vurdering'];
      case 'TIL_KONTROLL': return ['Lukket', 'Under utbedring'];
      default: return [];
    }
  }
  if (rolle === 'FELTTEKNIKER') {
    if (status === 'TILDELT') return ['Under utbedring'];
    if (status === 'UNDER_UTBEDRING') return ['Til kontroll'];
    return [];
  }
  if (rolle === 'FELTINGENIOR') {
    if (status === 'REGISTRERT' || status === 'TILDELT') return ['Under vurdering'];
    if (status === 'UNDER_VURDERING') return ['Under utbedring', 'Til kontroll'];
    if (status === 'UNDER_UTBEDRING') return ['Til kontroll'];
    return [];
  }
  if (rolle === 'GEOLOG') {
    if (status === 'REGISTRERT' || status === 'TILDELT') return ['Under vurdering'];
    return [];
  }
  if (rolle === 'KVALITETSINGENIOR') {
    if (status === 'TIL_KONTROLL') return ['Under utbedring'];
    return [];
  }
  return [];
}

export function tillatteVurderingstyper(rolle) {
  switch (rolle) {
    case 'FELTTEKNIKER': return ['Utført arbeid'];
    case 'GEOLOG': return ['Geologisk risiko', 'Teknisk tiltak'];
    case 'FELTINGENIOR': return ['Teknisk tiltak', 'Utført arbeid'];
    case 'KVALITETSINGENIOR': return ['Kvalitetskontroll'];
    case 'DRIFTSKOORDINATOR': return ['Koordinering', 'Teknisk tiltak', 'Utført arbeid'];
    default: return [];
  }
}

export function renderVedleggElement(vedlegg, avvikId) {
  const grid = document.createElement('div');
  grid.className = 'vedlegg-grid';
  if (!vedlegg || !vedlegg.length) {
    const tom = document.createElement('p');
    tom.className = 'muted';
    tom.style.margin = '0';
    tom.textContent = 'Ingen bilder eller dokumenter lastet opp ennå.';
    grid.appendChild(tom);
    return grid;
  }
  for (const v of vedlegg) {
    const url = `/api/avvik/${avvikId}/vedlegg/${v.id}`;
    const lenke = document.createElement('a');
    lenke.className = 'vedlegg-item';
    lenke.href = url;
    lenke.target = '_blank';
    lenke.rel = 'noopener';

    if (v.innholdstype && v.innholdstype.startsWith('image/')) {
      const img = document.createElement('img');
      img.className = 'vedlegg-thumb';
      img.src = url;
      img.alt = v.filnavn;
      lenke.appendChild(img);
    } else {
      const doc = document.createElement('div');
      doc.className = 'vedlegg-doc-icon';
      doc.textContent = 'PDF';
      lenke.appendChild(doc);
    }

    const navn = document.createElement('span');
    navn.className = 'vedlegg-name';
    navn.textContent = v.filnavn;

    const meta = document.createElement('span');
    meta.className = 'vedlegg-meta';
    meta.textContent = `${formatBytes(v.storrelseBytes)} · ${v.opplastetAvNavn || 'Ukjent'}`;

    lenke.append(navn, meta);
    grid.appendChild(lenke);
  }
  return grid;
}
