const CACHE="alquran-app-v19";

const FILES=[
 "./",
 "./index.html",
 "./quran.html",
 "./audio.html",
 "./dua.html",
 "./hijri.html",
 "./prayer.html",
 "./hijri-data.json",
 "./manifest.json",
 "./icon-192.png",
 "./icon-512.png",
 "./support-banner.svg"
];

self.addEventListener("install",e=>{
 e.waitUntil(
  caches.open(CACHE)
   .then(c=>c.addAll(FILES))
   .then(()=>self.skipWaiting())
 );
});

self.addEventListener("activate",e=>{
 e.waitUntil(
  caches.keys()
   .then(keys=>Promise.all(
    keys.filter(k=>k!==CACHE).map(k=>caches.delete(k))
   ))
   .then(()=>self.clients.claim())
 );
});

self.addEventListener("fetch",e=>{
 if(e.request.method!=="GET" ||
    new URL(e.request.url).origin!==location.origin)return;

 if(e.request.mode==="navigate"){
  e.respondWith(
   fetch(e.request).then(r=>{
    caches.open(CACHE).then(c=>c.put(e.request,r.clone()));
    return r;
   }).catch(()=>caches.match(e.request).then(r=>r||caches.match("./index.html")))
  );
 }else{
  e.respondWith(
   caches.match(e.request).then(r=>r||fetch(e.request).then(v=>{
    caches.open(CACHE).then(c=>c.put(e.request,v.clone()));
    return v;
   }))
  );
 }
});
