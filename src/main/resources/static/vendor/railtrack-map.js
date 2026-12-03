/**
 * RailTrack Banekart — interaktiv Leaflet-kartkomponent over OpenStreetMap (standard) og Kartverket (NLOD).
 * 100 % XSS-sikker (all tekst escapes eksplisitt), selvstendig vendoret Leaflet 1.9.4,
 * og sikker resize/re-render ved veksling mellom Banekart, Flyttavle og Tabell i Vaadin.
 */
(function () {
  const OMRADE_FARGER = {
    1: '#142B49',
    2: '#005EB8',
    3: '#0D652D'
  };

  const OMRADE_GRENSER = {
    1: { navn: 'Område 1 · Øst', bounds: [[59.82, 10.65], [60.38, 11.55]] },
    2: { navn: 'Område 2 · Sør-Vest', bounds: [[60.28, 6.05], [60.90, 8.60]] },
    3: { navn: 'Område 3 · Nord', bounds: [[63.20, 9.95], [64.90, 13.10]] }
  };

  const ALVOR_FARGE = {
    KRITISK: '#C5221F',
    HOY:     '#E37400',
    MIDDELS: '#005EB8',
    LAV:     '#1E8E3E',
    FRISK:   '#0D652D'
  };

  function esc(str) {
    return String(str == null ? '' : str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function lagPinHtml(p, erValgt) {
    const farge = ALVOR_FARGE[p.versteAlvorlighet] || ALVOR_FARGE.FRISK;
    const erFrisk = p.versteAlvorlighet === 'FRISK';
    const erKritisk = p.versteAlvorlighet === 'KRITISK';
    const valgtKlasse = erValgt ? ' rt-map-pin-selected' : '';
    const puls = erKritisk ? '<span class="rt-map-pulse"></span>' : '';
    const dotBg = erFrisk ? '#FFFFFF' : farge;
    const dotTxt = erFrisk ? '#0D652D' : '#FFFFFF';
    const antallTekst = erFrisk ? '✓' : String(p.aapneAvvik);
    const utildeltBadge = p.utildelteAvvik > 0
      ? '<span class="rt-map-unassigned-badge" title="Må tildeles">!</span>'
      : '';
    const inspPrikk = p.aktiveInspeksjoner > 0
      ? '<span class="rt-map-insp-dot" title="Aktivt inspeksjonsoppdrag"></span>'
      : '';

    return (
      '<div class="rt-map-pin-wrap' + valgtKlasse + '">' +
        puls +
        '<div class="rt-map-pin-dot" style="background:' + dotBg + ';border-color:' + farge + ';color:' + dotTxt + ';">' +
          esc(antallTekst) +
          utildeltBadge +
          inspPrikk +
        '</div>' +
        '<div class="rt-map-pin-code" style="border-color:' + farge + ';">' + esc(p.kode) + '</div>' +
      '</div>'
    );
  }

  function lagTooltipHtml(p) {
    const statusLinje = p.aapneAvvik > 0
      ? p.aapneAvvik + ' åpne avvik (' + esc(p.versteEtikett) + ')'
      : 'Frisk komponent (0 åpne avvik)';
    const utildeltLinje = p.utildelteAvvik > 0
      ? '<br/><span style="color:#B45309;font-weight:700;">! ' + p.utildelteAvvik + ' utildelt — trenger ansvarlig</span>'
      : '';
    const ansvLinje = p.ansvarligeTekst
      ? '<br/><span>Ansvarlig: <strong>' + esc(p.ansvarligeTekst) + '</strong></span>'
      : '';
    const inspLinje = p.aktiveInspeksjoner > 0
      ? '<br/><span style="color:#005EB8;font-weight:600;">◎ Inspeksjon: ' + esc(p.inspeksjonTekst || (p.aktiveInspeksjoner + ' aktiv')) + '</span>'
      : '';
    return (
      '<strong>' + esc(p.kode) + ' — ' + esc(p.navn) + '</strong><br/>' +
      '<span>' + esc(p.omradeNavn) + ' · ' + esc(p.kategoriNavn) + ' · km ' + esc(p.kmTekst) + '</span><br/>' +
      '<span>' + statusLinje + '</span>' +
      utildeltLinje +
      ansvLinje +
      inspLinje
    );
  }

  function initOrGetMap(container) {
    if (container._rtMap) {
      return container._rtMap;
    }
    const map = L.map(container, {
      center: [61.8, 9.8],
      zoom: 6,
      zoomControl: true,
      scrollWheelZoom: true
    });

    const kartverketTopo = L.tileLayer(
      'https://cache.kartverket.no/v1/wmts/1.0.0/topo/default/webmercator/{z}/{y}/{x}.png',
      {
        maxZoom: 18,
        attribution: '&copy; <a href="https://www.kartverket.no/" target="_blank" rel="noopener">Kartverket</a> (NLOD)'
      }
    );

    const kartverketGraa = L.tileLayer(
      'https://cache.kartverket.no/v1/wmts/1.0.0/topograatone/default/webmercator/{z}/{y}/{x}.png',
      {
        maxZoom: 18,
        attribution: '&copy; <a href="https://www.kartverket.no/" target="_blank" rel="noopener">Kartverket</a> (NLOD)'
      }
    );

    const openStreetMap = L.tileLayer(
      'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
      {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener">OpenStreetMap</a>'
      }
    );

    const korridorLag = L.layerGroup();
    const markorLag = L.layerGroup();

    openStreetMap.addTo(map);
    korridorLag.addTo(map);
    markorLag.addTo(map);

    L.control.layers(
      {
        'OpenStreetMap (Standard)': openStreetMap,
        'Kartverket Topografisk (NLOD)': kartverketTopo,
        'Kartverket Gråtone (NLOD)': kartverketGraa
      },
      {
        'Områdegrenser & korridorer (1–3)': korridorLag
      },
      { collapsed: true, position: 'topright' }
    ).addTo(map);

    const state = {
      map: map,
      korridorLag: korridorLag,
      markorLag: markorLag,
      sisteOmradeZoom: null
    };
    container._rtMap = state;
    return state;
  }

  function renderNow(container, payloadJson, serverEl, zoomOmradeId) {
    if (!container || typeof L === 'undefined') {
      return;
    }
    const punkter = JSON.parse(payloadJson || '[]');
    const state = initOrGetMap(container);
    const { map, korridorLag, markorLag } = state;

    korridorLag.clearLayers();
    markorLag.clearLayers();

    // Tegn tydelige områdegrenser + strekningskorridorer per synlig område
    const perOmrade = new Map();
    for (const p of punkter) {
      if (!perOmrade.has(p.omradeId)) {
        perOmrade.set(p.omradeId, []);
      }
      perOmrade.get(p.omradeId).push(p);
    }
    for (const [omrId, liste] of perOmrade.entries()) {
      const farge = OMRADE_FARGER[omrId] || '#142B49';
      const grense = OMRADE_GRENSER[omrId];
      if (grense) {
        L.rectangle(grense.bounds, {
          color: farge,
          weight: 2.5,
          opacity: 0.72,
          dashArray: '8 6',
          fillColor: farge,
          fillOpacity: 0.08,
          interactive: false
        }).addTo(korridorLag);

        L.marker([grense.bounds[1][0], (grense.bounds[0][1] + grense.bounds[1][1]) / 2], {
          interactive: false,
          icon: L.divIcon({
            className: 'rt-map-divicon',
            html: '<div style="background:' + farge + ';color:#fff;font-size:11px;font-weight:800;padding:2px 8px;border-radius:999px;white-space:nowrap;box-shadow:0 2px 5px rgba(0,0,0,0.22);transform:translate(-50%,-50%);">' + esc(grense.navn) + '</div>',
            iconSize: [0, 0]
          })
        }).addTo(korridorLag);
      }

      if (liste.length >= 2) {
        const sortert = [...liste].sort((a, b) => a.kmPosisjon - b.kmPosisjon);
        const coords = sortert.map((x) => [x.breddegrad, x.lengdegrad]);
        L.polyline(coords, {
          color: farge,
          weight: 4,
          opacity: 0.78,
          dashArray: '8 6'
        }).addTo(korridorLag);
      }
    }

    const bounds = [];
    for (const p of punkter) {
      bounds.push([p.breddegrad, p.lengdegrad]);
      const icon = L.divIcon({
        className: 'rt-map-divicon',
        html: lagPinHtml(p, p.erValgt),
        iconSize: [74, 42],
        iconAnchor: [37, 16]
      });

      const marker = L.marker([p.breddegrad, p.lengdegrad], {
        icon: icon,
        zIndexOffset: p.versteAlvorlighet === 'KRITISK' ? 1000 : (p.erValgt ? 800 : 100)
      });

      marker.bindTooltip(lagTooltipHtml(p), {
        direction: 'top',
        offset: [0, -14],
        opacity: 0.96
      });

      marker.on('click', function () {
        if (serverEl && serverEl.$server && typeof serverEl.$server.velgKomponent === 'function') {
          serverEl.$server.velgKomponent(p.komponentId);
        }
      });

      marker.addTo(markorLag);
    }

    setTimeout(function () {
      map.invalidateSize();
      const harEndretZoom = state.sisteOmradeZoom !== zoomOmradeId;
      if (harEndretZoom && bounds.length > 0) {
        state.sisteOmradeZoom = zoomOmradeId;
        if (bounds.length === 1) {
          map.setView(bounds[0], 11, { animate: false });
        } else {
          map.fitBounds(bounds, { padding: [46, 46], maxZoom: 10, animate: false });
        }
      }
    }, 60);
  }

  window.RailTrackMap = {
    render: function (container, payloadJson, serverEl, zoomOmradeId) {
      if (typeof L !== 'undefined') {
        renderNow(container, payloadJson, serverEl, zoomOmradeId);
        return;
      }
      let forsok = 0;
      const timer = setInterval(function () {
        forsok += 1;
        if (typeof L !== 'undefined') {
          clearInterval(timer);
          renderNow(container, payloadJson, serverEl, zoomOmradeId);
        } else if (forsok > 40) {
          clearInterval(timer);
        }
      }, 100);
    },
    invalidate: function (container) {
      if (container && container._rtMap && container._rtMap.map) {
        setTimeout(function () {
          container._rtMap.map.invalidateSize();
        }, 60);
      }
    }
  };
})();
