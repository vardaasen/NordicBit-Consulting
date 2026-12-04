const CACHE_NAME = 'railtrack-felt-v10';
const SHELL_ASSETS = [
  '/felt/',
  '/felt/index.html',
  '/felt/felt.css',
  '/felt/api.js',
  '/felt/fokuskort.js',
  '/felt/komponentView.js',
  '/felt/felt.js',
  '/felt/manifest.webmanifest',
  '/felt/icon.svg',
  '/vendor/leaflet/leaflet.css',
  '/vendor/leaflet/leaflet.js'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(SHELL_ASSETS))
  );
  self.skipWaiting();
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    )
  );
  self.clients.claim();
});

self.addEventListener('fetch', (event) => {
  const url = new URL(event.request.url);
  // Aldri mellomlagre API-kall, vedlegg eller muterende forespørsler
  if (event.request.method !== 'GET' || url.pathname.startsWith('/api/')) {
    return;
  }
  if (url.pathname.startsWith('/felt/')) {
    event.respondWith(
      fetch(event.request)
        .then((res) => {
          const copy = res.clone();
          caches.open(CACHE_NAME).then((cache) => cache.put(event.request, copy));
          return res;
        })
        .catch(() => caches.match(event.request))
    );
  }
});
