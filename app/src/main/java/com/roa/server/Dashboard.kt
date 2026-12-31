package com.roa.server

/** Panel web responsive ES/EN, negro/dorado. Codigo original de Roa. */
object Dashboard {
    private const val CSS = """
*{box-sizing:border-box;min-width:0}
html,body{width:100%;max-width:100%;overflow-x:hidden}
body{margin:0;background:#0e0e10;color:#fff;font-family:-apple-system,Segoe UI,Roboto,sans-serif;-webkit-text-size-adjust:100%}
img{max-width:100%;height:auto}
header{padding:24px 16px 4px;text-align:center;width:100%}
.logo{width:min(280px,72vw);border-radius:50%;box-shadow:0 0 42px rgba(212,175,55,.45);margin-bottom:10px}
h1{color:#d4af37;margin:0;letter-spacing:2px;font-size:clamp(24px,7vw,34px);overflow-wrap:anywhere}
.sub{color:#999;margin-top:6px;overflow-wrap:anywhere}
main{width:min(100%,960px);margin:0 auto;padding:16px}
.langbar{display:flex;justify-content:flex-end;gap:8px;width:min(100%,960px);margin:0 auto;padding:12px 16px 0}
.langbar button{padding:8px 14px;background:#17171b;color:#ccc;border:1px solid #2a2a30}
.langbar button.on{background:#d4af37;color:#000}
.grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:12px;width:100%}
.card{background:#17171b;border:1px solid #2a2a30;border-radius:16px;padding:16px;overflow-wrap:anywhere}
.card b{color:#d4af37;display:block;font-size:clamp(17px,5vw,22px);margin-top:6px;overflow-wrap:anywhere}
.card span{color:#999;font-size:12px;text-transform:uppercase;letter-spacing:1px}
h2{color:#d4af37;margin:30px 0 12px;font-size:clamp(20px,6vw,26px)}
button,.btn{background:#d4af37;color:#000;border:0;border-radius:10px;padding:11px 16px;font-weight:700;cursor:pointer;text-decoration:none;display:inline-block;max-width:100%;white-space:normal;overflow-wrap:anywhere;text-align:center}
button:disabled{background:#333;color:#888;cursor:not-allowed}
input{background:#17171b;border:1px solid #2a2a30;color:#fff;border-radius:10px;padding:12px;width:100%;font-size:16px}
.tag{font-size:12px;padding:4px 10px;border-radius:20px;background:#12351c;color:#7ee2a0;white-space:nowrap}
.tag.soon{background:#2a2a30;color:#999}
.err{color:#ff8a8a;text-align:center}
a{color:#d4af37}
.tabs{display:flex;gap:8px;flex-wrap:wrap;margin:10px 0;width:100%}
.tab{background:#17171b;color:#ccc;border:1px solid #2a2a30;flex:1 1 auto}
.tab.on{background:#d4af37;color:#000}
.cat{color:#d4af37;font-size:12px}
.access{display:flex;justify-content:space-between;align-items:center;gap:14px;width:100%;text-align:left;background:linear-gradient(135deg,#1d1a10,#17171b);color:#fff;border:1px solid #6b5516;border-radius:18px;padding:18px;margin:0 0 12px}
.access b{color:#d4af37;font-size:clamp(18px,5vw,21px)}
.access .desc{display:block;color:#bbb;font-weight:400;margin-top:5px;line-height:1.45}
.access .go{flex:none;background:#d4af37;color:#000;border-radius:999px;padding:10px 15px;font-weight:800}
.modgrid{display:grid;grid-template-columns:minmax(0,1fr);gap:12px;width:100%}
.modcard{width:100%;min-height:118px;text-align:left;background:#17171b;color:#fff;border:1px solid #2a2a30;border-radius:18px;padding:18px;display:flex;flex-direction:column;gap:9px}
.modcard:hover,.access:hover{border-color:#d4af37}
.modcard b{font-size:20px;color:#fff}.modcard small{color:#aaa;line-height:1.45;font-weight:400}
.modcard .tag{align-self:flex-start;margin-top:auto}
.modal{display:none;position:fixed;inset:0;z-index:50;background:rgba(0,0,0,.82);padding:0;width:100%;max-width:100%}
.modal.open{display:block}
.window{width:100%;max-width:760px;height:100%;max-height:100dvh;margin:0 auto;overflow-y:auto;overflow-x:hidden;background:#111114;border:0;border-radius:0;padding:18px}
.winhead{display:flex;justify-content:space-between;align-items:flex-start;gap:14px;border-bottom:1px solid #2a2a30;padding-bottom:16px;margin-bottom:18px}
.winhead h2{margin:0}.winhead p{color:#aaa;line-height:1.5;margin:7px 0 0;overflow-wrap:anywhere}
.close{flex:none;width:44px;height:44px;border-radius:50%;font-size:24px;padding:0}
.winbody{line-height:1.6;color:#ddd;overflow-wrap:anywhere}.winbody ol{padding-left:24px}.winbody li{margin:13px 0}.winbody b{color:#fff}
.safe{margin:18px 0;padding:13px 15px;border:1px solid #6b5516;border-radius:12px;background:#211b08;color:#f3d98b}
.winactions{display:flex;gap:10px;flex-wrap:wrap;margin-top:22px}.winactions>*{flex:1 1 140px}
.secondary{background:#24242a;color:#fff;border:1px solid #3a3a42}
.actrow{display:flex;justify-content:space-between;align-items:center;gap:12px;background:#17171b;border:1px solid #2a2a30;border-radius:14px;padding:14px;margin:10px 0;width:100%}
.actrow .info{min-width:0}.actrow b{color:#fff}.actrow small{display:block;color:#aaa;line-height:1.4;margin-top:3px}
.actrow button,.actrow .btn{flex:none}
.files{padding:0;overflow:hidden}
.fileshead{display:flex;justify-content:space-between;gap:14px;align-items:flex-start;padding:18px;border-bottom:1px solid #2a2a30;flex-wrap:wrap}
.fileshead h3{margin:0;font-size:21px}.fileshead p{color:#999;margin:6px 0 0;line-height:1.45}
.count{flex:none;color:#d4af37;font-weight:800}
.upload{margin:14px;padding:18px;border:1.5px dashed #6b5516;border-radius:16px;background:#14120c;text-align:center}
.upload label{display:inline-block;background:#d4af37;color:#000;border-radius:10px;padding:11px 18px;font-weight:800;cursor:pointer;max-width:100%}
.upload input{position:absolute;opacity:0;pointer-events:none;width:1px}
.chosen{color:#ccc;margin:13px 0;overflow-wrap:anywhere}.status{min-height:24px;color:#f3d98b;margin-top:12px;overflow-wrap:anywhere}
.filetools{padding:0 14px}.filetools .tabs{margin:0 0 14px}
.filelist{padding:0 14px 14px;display:grid;grid-template-columns:repeat(auto-fill,minmax(148px,1fr));gap:12px;width:100%}
.filelist .empty{grid-column:1/-1}
.file{display:flex;flex-direction:column;gap:10px;background:#101013;border:1px solid #2a2a30;border-radius:14px;padding:10px;width:100%;overflow:hidden}
.thumb{position:relative;display:block;width:100%;aspect-ratio:4/3;border-radius:10px;overflow:hidden;background:#1a1a1f;border:0;padding:0;cursor:pointer}
.thumb img,.thumb video{width:100%;height:100%;object-fit:cover;display:block}
.thumb .play{position:absolute;inset:0;display:flex;align-items:center;justify-content:center;color:#fff;font-size:34px;text-shadow:0 2px 14px rgba(0,0,0,.8);pointer-events:none}
.thumb .icon{display:flex;flex-direction:column;align-items:center;justify-content:center;gap:6px;height:100%;color:#d4af37}
.thumb .icon b{font-size:26px;letter-spacing:1px}.thumb .icon span{color:#999;font-size:12px;text-transform:uppercase;letter-spacing:1px}
.filemain{min-width:0}.filename{font-weight:700;overflow-wrap:anywhere;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden}
.filemeta{color:#999;font-size:13px;margin-top:5px}.filemeta .cat{font-weight:700}
.fileactions{display:flex;gap:8px;width:100%;margin-top:auto}.fileactions button{flex:1 1 0;padding:10px 6px}
.viewer{width:100%;text-align:center}
.viewer img{max-width:100%;max-height:68dvh;object-fit:contain;border-radius:12px}
.viewer video{width:100%;max-height:68dvh;border-radius:12px;background:#000}
.viewer audio{width:100%;margin:18px 0}
.viewer iframe{width:100%;height:68dvh;border:1px solid #2a2a30;border-radius:12px;background:#fff}
.viewer .iconbig{font-size:54px;color:#d4af37;padding:34px 0 8px}
.del{background:#3a1518;color:#ff8a8a}
.empty{text-align:center;color:#999;border:1px dashed #34343c;border-radius:14px;padding:28px 16px;line-height:1.55}
.empty b{color:#ddd;display:block;font-size:17px;margin-bottom:5px}
.loginmain{width:min(100%,420px)}
@media(min-width:560px){
 .modgrid{grid-template-columns:repeat(2,minmax(0,1fr))}
 .filelist{grid-template-columns:repeat(auto-fill,minmax(180px,1fr))}
 .modal{padding:18px}.window{border:1px solid #6b5516;border-radius:22px;padding:22px;box-shadow:0 24px 80px rgba(0,0,0,.65)}
 main{padding:20px}
}
@media(min-width:900px){
 .grid{grid-template-columns:repeat(4,minmax(0,1fr))}
 .modgrid{grid-template-columns:repeat(3,minmax(0,1fr))}
}
@media(max-width:380px){.grid{grid-template-columns:minmax(0,1fr)}.access{flex-direction:column;align-items:stretch}.access .go{text-align:center}}
"""

    private const val PWA_HEAD = """
<link rel="manifest" href="/manifest.json">
<meta name="theme-color" content="#0e0e10">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">
<meta name="apple-mobile-web-app-title" content="POKEHOME">
<link rel="apple-touch-icon" href="/apple-touch-icon.png">
<link rel="icon" type="image/jpeg" href="/logo.jpg">
"""

    // Selector ES/EN compartido: persiste en el navegador.
    private const val LANG_JS = """
let lang=localStorage.getItem('pokehome-lang')||'es';
if(lang!=='es'&&lang!=='en')lang='es';
function setLang(l){lang=l;localStorage.setItem('pokehome-lang',l);applyLang()}
function paintLangBtns(){
 document.querySelectorAll('[data-langbtn]').forEach(b=>b.classList.toggle('on',b.dataset.langbtn===lang));
 document.documentElement.lang=lang;
}
"""

    fun manifest(): String = """{
  "name": "POKEHOME",
  "short_name": "POKEHOME",
  "start_url": "/",
  "scope": "/",
  "display": "standalone",
  "background_color": "#0e0e10",
  "theme_color": "#0e0e10",
  "icons": [
    {"src": "/icon-192.png", "sizes": "192x192", "type": "image/png"},
    {"src": "/icon-512.png", "sizes": "512x512", "type": "image/png"},
    {"src": "/icon.svg", "sizes": "any", "type": "image/svg+xml"}
  ]
}"""

    fun iconSvg(): String = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512">
<rect width="512" height="512" fill="#0e0e10"/>
<circle cx="256" cy="256" r="220" fill="none" stroke="#d4af37" stroke-width="18"/>
<text x="256" y="350" font-family="Arial,sans-serif" font-size="300" font-weight="bold"
 fill="#d4af37" text-anchor="middle">P</text></svg>"""

    fun login(error: String?): String = """<!DOCTYPE html>
<html lang="es"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">
<title>POKEHOME</title>$PWA_HEAD<style>$CSS</style></head><body>
<div class="langbar"><button data-langbtn="es" onclick="setLang('es')">ES</button><button data-langbtn="en" onclick="setLang('en')">EN</button></div>
<header><img class="logo" src="/logo.jpg" alt="POKEHOME"><h1>POKEHOME</h1><div class="sub" id="sub">Tu servidor personal</div></header>
<main class="loginmain">
${if (error != null) "<p class=\"err\" id=\"err\">$error</p>" else ""}
<form method="post" action="/login">
<input type="password" name="password" id="pass" placeholder="Tu clave" autocomplete="current-password" autofocus>
<p><button style="width:100%" id="enter">ENTRAR</button></p></form>
</main>
<script>
$LANG_JS
function applyLang(){
 paintLangBtns();
 sub.textContent=lang==='es'?'Tu servidor personal':'Your personal server';
 pass.placeholder=lang==='es'?'Tu clave':'Your password';
 enter.textContent=lang==='es'?'ENTRAR':'ENTER';
 const e=document.getElementById('err');
 if(e)e.textContent=lang==='es'?'Clave incorrecta':'Wrong password';
}
applyLang();
</script></body></html>"""

    fun panel(): String = """<!DOCTYPE html>
<html lang="es"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">
<title>POKEHOME</title>$PWA_HEAD<style>$CSS</style></head><body>
<div class="langbar"><button data-langbtn="es" onclick="setLang('es')">ES</button><button data-langbtn="en" onclick="setLang('en')">EN</button></div>
<header><img class="logo" src="/logo.jpg" alt="POKEHOME"><h1>POKEHOME</h1><div class="sub" id="dir">Panel completo</div></header>
<main>
<h2 data-t="live"></h2>
<div class="grid">
<div class="card"><span data-t="battery"></span><b id="bat">-</b></div>
<div class="card"><span data-t="freeSpace"></span><b id="alm">-</b></div>
<div class="card"><span data-t="freeRam"></span><b id="ram">-</b></div>
<div class="card"><span data-t="running"></span><b id="up">-</b></div>
</div>

<h2 data-t="accessHelp"></h2>
<button class="access" onclick="abrirAcceso()">
<span><b data-t="fixedTitle"></b><span class="desc" data-t="fixedDesc"></span></span>
<span class="go" data-t="open"></span>
</button>
<button class="access" onclick="abrirActivos()">
<span><b data-t="activeTitle"></b><span class="desc" data-t="activeDesc"></span></span>
<span class="go" data-t="open"></span>
</button>
<button class="access" onclick="abrirFuturas()">
<span><b data-t="futureTitle"></b><span class="desc" data-t="futureDesc"></span></span>
<span class="go" data-t="open"></span>
</button>


<h2 id="archivos" data-t="files"></h2>
<section class="card files">
<div class="fileshead"><div><h3 data-t="library"></h3>
<p data-t="libraryDesc"></p></div>
<div class="count" id="conteo"></div></div>
<div class="upload">
<label for="file" data-t="choose"></label>
<input type="file" id="file">
<div class="chosen" id="chosen"></div>
<button id="uploadBtn" onclick="subir()" disabled data-t="upload"></button>
<div class="status" id="msg" aria-live="polite"></div>
</div>
<div class="filetools"><div class="tabs" id="tabs"></div></div>
<div class="filelist" id="lista"></div>
</section>

<div class="modal" id="modal" role="dialog" aria-modal="true" aria-labelledby="winTitle" onclick="if(event.target===this)cerrarVentana()">
<div class="window">
<div class="winhead"><div><h2 id="winTitle"></h2><p id="winSub"></p></div>
<button class="close" onclick="cerrarVentana()" aria-label="Close">×</button></div>
<div class="winbody" id="winBody"></div>
<div class="winactions" id="winActions"></div>
</div></div>

<p style="margin-top:40px"><a href="/logout" data-t="logout"></a></p>
</main>
<script>
$LANG_JS
const T={
 es:{live:'Estado en vivo',battery:'Batería',freeSpace:'Espacio libre',freeRam:'RAM libre',running:'Corriendo',
 accessHelp:'Acceso y ayuda',fixedTitle:'Acceso fijo en tu ordenador',
 fixedDesc:'Toca para abrir las indicaciones paso a paso y entrar siempre sin escribir la dirección.',
 activeTitle:'Módulos activos',activeDesc:'Toca para ver todo lo que ya puedes usar y abrir cada cosa desde ahí.',
 futureTitle:'Conexiones a futuro',futureDesc:'Toca para ver los conectores que vienen: Jellyfin, Home Assistant e IA local.',
 open:'Abrir',files:'Archivos',library:'Tu biblioteca',
 libraryDesc:'Sube fotos, videos, audios y documentos. Se guardan solos en su carpeta y los puedes ver aquí mismo, como en Drive.',
 choose:'Elegir archivo',upload:'SUBIR ARCHIVO',logout:'Cerrar sesión',back:'Volver',
 active:'activo',soon:'próximamente',activeSub:'Módulo activo',soonSub:'Módulo próximamente',
 charging:' cargando',reconnect:'Reconectando con tu servidor...',panelFull:'Panel completo',
 file1:' archivo',fileN:' archivos',download:'Descargar',del:'Borrar',view:'Ver',noPreview:'Este archivo no se puede ver aquí. Descárgalo para abrirlo.',
 emptyT:'No hay archivos aquí todavía',emptyD:'Sube tu primer archivo y POKEHOME lo guardará automáticamente en su carpeta.',
 loadErrT:'No se pudo cargar la lista',loadErrD:'Revisa que el servidor siga prendido e inténtalo otra vez en un momento.',
 noChosen:'Todavía no elegiste ningún archivo.',chosen:'Elegido: ',chooseFirst:'Elige un archivo primero.',
 uploading:'Subiendo ',savedIn:'Listo. Guardado en ',uploadErr:'No se pudo subir. Inténtalo otra vez.',
 uploadConnErr:'No se pudo subir. Revisa la conexión con el servidor.',readErr:'No se pudo leer ese archivo.',
 confirmDel:'¿Seguro que quieres borrar ',confirmDel2:'? Esta acción no se puede deshacer.',
 curAddr:'Dirección actual: ',refresh:'Actualizar estado',goFiles:'Ir a Archivos',viewStatus:'Ver estado',
 cats:{Todos:'Todos',Imagenes:'Imágenes',Videos:'Videos',Audios:'Audios',Documentos:'Documentos',Otros:'Otros'}},
 en:{live:'Live status',battery:'Battery',freeSpace:'Free space',freeRam:'Free RAM',running:'Running',
 accessHelp:'Access & help',fixedTitle:'Fixed access on your computer',
 fixedDesc:'Tap to open the step-by-step instructions and always get in without typing the address.',
 activeTitle:'Active modules',activeDesc:'Tap to see everything you can already use and open each thing from there.',
 futureTitle:'Future connections',futureDesc:'Tap to see the connectors coming next: Jellyfin, Home Assistant and Local AI.',
 open:'Open',files:'Files',library:'Your library',
 libraryDesc:'Upload photos, videos, audio and documents. They save themselves into their folder and you can view them right here, like in Drive.',
 choose:'Choose file',upload:'UPLOAD FILE',logout:'Log out',back:'Back',
 active:'active',soon:'coming soon',activeSub:'Active module',soonSub:'Coming soon module',
 charging:' charging',reconnect:'Reconnecting to your server...',panelFull:'Full panel',
 file1:' file',fileN:' files',download:'Download',del:'Delete',view:'View',noPreview:'This file cannot be previewed here. Download it to open it.',
 emptyT:'No files here yet',emptyD:'Upload your first file and POKEHOME will save it automatically in its folder.',
 loadErrT:'Could not load the list',loadErrD:'Check the server is still on and try again in a moment.',
 noChosen:'You have not chosen a file yet.',chosen:'Chosen: ',chooseFirst:'Choose a file first.',
 uploading:'Uploading ',savedIn:'Done. Saved in ',uploadErr:'Upload failed. Try again.',
 uploadConnErr:'Upload failed. Check the connection to the server.',readErr:'Could not read that file.',
 confirmDel:'Are you sure you want to delete ',confirmDel2:'? This cannot be undone.',
 curAddr:'Current address: ',refresh:'Refresh status',goFiles:'Go to Files',viewStatus:'View status',
 cats:{Todos:'All',Imagenes:'Images',Videos:'Videos',Audios:'Audio',Documentos:'Documents',Otros:'Other'}}
};
const t=()=>T[lang];
const mods=[
 {id:'panel',on:true,es:['Panel','Controla tu servidor y mira su estado en vivo.','Estás dentro del panel de POKEHOME. Desde aquí revisas el estado, abres tus módulos y administras tus archivos con tu clave.'],
  en:['Panel','Control your server and watch its live status.','You are inside the POKEHOME panel. From here you check the status, open your modules and manage your files with your password.']},
 {id:'web',on:true,es:['Web','Tu página personal servida por POKEHOME.','Tu página vive en la carpeta www del teléfono servidor y se abre en la ruta /site/. Puedes editar su index.html para cambiar lo que se ve.'],
  en:['Web','Your personal page served by POKEHOME.','Your page lives in the www folder on the server phone and opens at /site/. Edit its index.html to change what it shows.']},
 {id:'files',on:true,es:['Archivos','Sube, descarga y borra tus archivos.','Tus archivos se organizan automáticamente en Imágenes, Videos, Audios, Documentos y Otros. Entra a la biblioteca para subir, descargar o borrar.'],
  en:['Files','Upload, download and delete your files.','Your files are organized automatically into Images, Videos, Audio, Documents and Other. Open the library to upload, download or delete.']},
 {id:'status',on:true,es:['Estado','Batería, espacio, RAM y tiempo corriendo.',''],
  en:['Status','Battery, space, RAM and uptime.','']},
 {id:'settings',on:true,es:['Ajustes','Clave, temas, idioma y actualizaciones.','Los ajustes principales están en la app POKEHOME del teléfono servidor: ahí cambias tu clave, el tema y el idioma, buscas actualizaciones y copias tus direcciones local y remota. En este panel puedes cambiar el idioma con los botones ES / EN de arriba.'],
  en:['Settings','Password, themes, language and updates.','The main settings are in the POKEHOME app on the server phone: change your password, theme and language, check for updates and copy your local and remote addresses there. In this panel you can switch language with the ES / EN buttons at the top.']},
 {id:'jellyfin',on:false,es:['Jellyfin','Películas y series desde tu servidor.','Este módulo todavía está en preparación. Cuando esté listo, servirá para ver tu biblioteca de películas y series desde POKEHOME.'],
  en:['Jellyfin','Movies and shows from your server.','This module is still in preparation. When ready, it will stream your movie and show library from POKEHOME.']},
 {id:'home',on:false,es:['Home Assistant','Control de tu casa inteligente.','Este módulo todavía está en preparación. Cuando esté listo, servirá para conectar y controlar aparatos de tu casa.'],
  en:['Home Assistant','Smart home control.','This module is still in preparation. When ready, it will connect and control devices in your home.']},
 {id:'ai',on:false,es:['IA local','Un modelo corriendo en el teléfono.','Este módulo todavía está en preparación. Cuando esté listo, permitirá usar una IA pequeña directamente en el teléfono servidor.'],
  en:['Local AI','A model running on the phone.','This module is still in preparation. When ready, it will run a small AI directly on the server phone.']}
];
function esc(s){return String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))}
function abrirVentana(titulo,sub,html,acciones){
 winTitle.textContent=titulo;winSub.textContent=sub;winBody.innerHTML=html;
 winActions.innerHTML=(acciones||'')+'<button class="secondary" onclick="cerrarVentana()">'+t().back+'</button>';
 modal.classList.add('open');document.body.style.overflow='hidden';
 modal.querySelector('.window').scrollTop=0;
}
function cerrarVentana(){modal.classList.remove('open');document.body.style.overflow='';winBody.innerHTML='';winActions.innerHTML=''}
document.addEventListener('keydown',e=>{if(e.key==='Escape')cerrarVentana()});
function irA(id){cerrarVentana();const el=document.getElementById(id);if(el)el.scrollIntoView({behavior:'smooth'})}
function abrirAcceso(){
 const es=lang==='es';
 abrirVentana(t().fixedTitle,
  es?'Indicaciones para entrar a POKEHOME sin escribir la dirección cada vez.':'How to get into POKEHOME without typing the address every time.',
  es?'<ol>'+
  '<li><b>Deja el servidor listo.</b> Mantén el teléfono servidor prendido y conectado a internet. Abre <b>POKEHOME</b> y toca <b>PRENDER SERVIDOR</b>.</li>'+
  '<li><b>Entra con tu clave.</b> Usa la clave que tú creaste en la app del teléfono servidor.</li>'+
  '<li><b>Elige la dirección correcta.</b> En la misma Wi-Fi usa la dirección <b>local</b>. Fuera de casa usa la dirección <b>remota</b>, con <b>Tailscale</b> prendido en tu ordenador y en el teléfono servidor, usando la misma cuenta.</li>'+
  '<li><b>Guarda el acceso.</b> En tu ordenador guarda la dirección remota como favorito del navegador. En iPhone, abre Safari, toca <b>Compartir</b> y luego <b>Agregar a pantalla de inicio</b> para crear el icono POKEHOME.</li>'+
  '<li><b>Usa tus archivos.</b> Sube fotos, videos y documentos; se organizan solos en carpetas. Desde Archivos puedes descargarlos o borrarlos.</li>'+
  '</ol><p class="safe"><b>Seguridad:</b> no compartas tu clave ni tu dirección con nadie.</p>'
  :'<ol>'+
  '<li><b>Keep the server ready.</b> Leave the server phone on and connected to the internet. Open <b>POKEHOME</b> and tap <b>TURN ON SERVER</b>.</li>'+
  '<li><b>Enter with your password.</b> Use the password you created in the app on the server phone.</li>'+
  '<li><b>Pick the right address.</b> On the same Wi-Fi use the <b>local</b> address. Away from home use the <b>remote</b> address, with <b>Tailscale</b> on in your computer and the server phone, using the same account.</li>'+
  '<li><b>Save the access.</b> On your computer bookmark the remote address in your browser. On iPhone, open Safari, tap <b>Share</b>, then <b>Add to Home Screen</b> to create the POKEHOME icon.</li>'+
  '<li><b>Use your files.</b> Upload photos, videos and documents; they organize themselves into folders. From Files you can download or delete them.</li>'+
  '</ol><p class="safe"><b>Security:</b> do not share your password or your address with anyone.</p>');
}
function statusHtml(){
 return '<div class="grid"><div class="card"><span>'+t().battery+'</span><b>'+esc(bat.textContent)+'</b></div>'+
 '<div class="card"><span>'+t().freeSpace+'</span><b>'+esc(alm.textContent)+'</b></div>'+
 '<div class="card"><span>'+t().freeRam+'</span><b>'+esc(ram.textContent)+'</b></div>'+
 '<div class="card"><span>'+t().running+'</span><b>'+esc(up.textContent)+'</b></div></div>'+
 '<p>'+t().curAddr+'<b>'+esc(dir.textContent)+'</b></p>';
}
function abrirActivos(){
 const es=lang==='es';
 const rows=mods.filter(m=>m.on).map(m=>{
  const i=mods.indexOf(m);
  return '<div class="actrow"><div class="info"><b>'+esc(m[lang][0])+'</b><small>'+esc(m[lang][1])+'</small></div>'+
   '<button onclick="abrirModulo('+i+')">'+t().open+'</button></div>';
 }).join('');
 abrirVentana(t().activeTitle,
  es?'Todo esto ya funciona. Toca Abrir y úsalo de una vez.':'All of this already works. Tap Open and use it right away.',
  rows);
}
function abrirFuturas(){
 const es=lang==='es';
 const rows=mods.filter(m=>!m.on).map(m=>{
  const i=mods.indexOf(m);
  return '<div class="actrow"><div class="info"><b>'+esc(m[lang][0])+'</b><small>'+esc(m[lang][1])+'</small></div>'+
   '<button onclick="abrirModulo('+i+')">'+t().open+'</button></div>';
 }).join('');
 abrirVentana(t().futureTitle,
  es?'Estos conectores todavía se están preparando. Toca Abrir para ver qué hará cada uno.':'These connectors are still in preparation. Tap Open to see what each one will do.',
  rows);
}
function abrirModulo(i){
 const m=mods[i];let html='<p>'+esc(m[lang][2]||m[lang][1])+'</p>';let acciones='';
 if(m.id==='status'){html=statusHtml();acciones='<button onclick="estado().then(()=>abrirModulo('+i+'))">'+t().refresh+'</button>'}
 if(m.id==='panel')acciones='<button onclick="abrirModulo(3)">'+t().viewStatus+'</button><button onclick="irA(\'archivos\')">'+t().goFiles+'</button>';
 if(m.id==='web')acciones='<a class="btn" href="/site/">'+t().open+' Web</a>';
 if(m.id==='files')acciones='<button onclick="irA(\'archivos\')">'+t().open+' '+esc(m[lang][0])+'</button>';
 if(m.id==='settings')acciones='<button onclick="abrirAcceso()">'+esc(t().fixedTitle)+'</button>';
 abrirVentana(m[lang][0],m.on?t().activeSub:t().soonSub,html,acciones);
}
const gb=n=>(n/1073741824).toFixed(1)+' GB';
async function fetchJson(url,ms){
 const ctl=new AbortController();const tt=setTimeout(()=>ctl.abort(),ms||8000);
 try{const r=await fetch(url,{signal:ctl.signal});return await r.json()}
 finally{clearTimeout(tt)}
}
let estadoEnCurso=false,lastStatus=null;
async function estado(){
 if(estadoEnCurso)return;estadoEnCurso=true;
 try{const s=await fetchJson('/api/status',8000);lastStatus=s;pintarEstado()}
 catch(e){dir.textContent=t().reconnect}
 finally{estadoEnCurso=false}
}
function pintarEstado(){
 const s=lastStatus;if(!s){dir.textContent=t().panelFull;return}
 bat.textContent=s.bateria+'%'+(s.cargando?t().charging:'');
 alm.textContent=gb(s.almacenLibre)+' / '+gb(s.almacenTotal);
 ram.textContent=gb(s.ramLibre)+' / '+gb(s.ramTotal);
 const h=Math.floor(s.uptimeSeg/3600),m=Math.floor(s.uptimeSeg%3600/60);
 up.textContent=h+'h '+m+'m';
 dir.textContent='http://'+location.host;
}
let filtro='Todos',todosArchivos=[],listaError=false;
const cats=['Todos','Imagenes','Videos','Audios','Documentos','Otros'];
const tamano=n=>n>=1073741824?(n/1073741824).toFixed(1)+' GB':n>=1048576?(n/1048576).toFixed(1)+' MB':Math.max(1,Math.round(n/1024))+' KB';
function pintar(){
 conteo.textContent=todosArchivos.length+(todosArchivos.length===1?t().file1:t().fileN);
 tabs.innerHTML=cats.map(c=>{
  const n=c==='Todos'?todosArchivos.length:todosArchivos.filter(a=>a.categoria===c).length;
  return '<button class="tab'+(filtro===c?' on':'')+'" onclick="filtrar(\''+c+'\')">'+t().cats[c]+' ('+n+')</button>';
 }).join('');
 if(listaError){lista.innerHTML='<div class="empty"><b>'+t().loadErrT+'</b>'+t().loadErrD+'</div>';return}
 const vis=todosArchivos.map((a,i)=>({a,i})).filter(x=>filtro==='Todos'||x.a.categoria===filtro);
 lista.innerHTML=vis.length?vis.map(x=>
  '<div class="file">'+thumbHtml(x.a,x.i)+
  '<div class="filemain"><div class="filename">'+esc(x.a.nombre)+'</div>'+
  '<div class="filemeta"><span class="cat">'+esc(t().cats[x.a.categoria]||x.a.categoria)+'</span> · '+tamano(x.a.tamano)+'</div></div>'+
  '<div class="fileactions"><button onclick="verArchivo('+x.i+')">'+t().view+'</button>'+
  '<button class="secondary" onclick="bajar('+x.i+')">'+t().download+'</button>'+
  '<button class="del" onclick="borrar('+x.i+')">'+t().del+'</button></div></div>').join('')
  :'<div class="empty"><b>'+t().emptyT+'</b>'+t().emptyD+'</div>';
}
function ext(a){const n=a.nombre||'';const i=n.lastIndexOf('.');return i<0?'':n.slice(i+1).toLowerCase()}
function tipoArchivo(a){
 const e=ext(a);
 if(['jpg','jpeg','png','gif','webp','svg','bmp','heic','heif','avif'].includes(e))return'image';
 if(['mp4','mov','webm','m4v','3gp','mkv','avi'].includes(e))return'video';
 if(['mp3','wav','m4a','aac','ogg','flac','opus'].includes(e))return'audio';
 if(e==='pdf')return'pdf';
 if(['txt','md','csv','log'].includes(e))return'text';
 return'other';
}
const previewUrl=a=>'/api/preview?f='+encodeURIComponent(a.ruta);
const thumbUrl=a=>previewUrl(a)+'&thumb=1';
function iconHtml(a){
 const e=(ext(a)||'file').toUpperCase();
 return '<span class="icon"><b>'+esc(e.slice(0,5))+'</b><span>'+esc(t().cats[a.categoria]||a.categoria)+'</span></span>';
}
function thumbHtml(a,i){
 const tp=tipoArchivo(a);let inner;
 if(tp==='image')inner='<img loading="lazy" src="'+thumbUrl(a)+'" alt="'+esc(a.nombre)+'" onerror="this.onerror=null;this.src=\''+previewUrl(a)+'\'">';
 else if(tp==='video')inner='<img loading="lazy" src="'+thumbUrl(a)+'" alt="'+esc(a.nombre)+'" onerror="this.outerHTML=\'<span class=&quot;icon&quot;><b>VIDEO</b></span>\'"><span class="play">▶</span>';
 else inner=iconHtml(a);
 return '<button class="thumb" onclick="verArchivo('+i+')" aria-label="'+t().view+' '+esc(a.nombre)+'">'+inner+'</button>';
}
function verArchivo(i){
 const a=todosArchivos[i];if(!a)return;
 const tp=tipoArchivo(a),url=previewUrl(a);let html;
 if(tp==='image')html='<div class="viewer"><img src="'+url+'" alt="'+esc(a.nombre)+'" onerror="this.onerror=null;this.src=\''+thumbUrl(a)+'\'"></div>';
 else if(tp==='video')html='<div class="viewer"><video controls playsinline preload="metadata" poster="'+thumbUrl(a)+'" src="'+url+'"></video></div>';
 else if(tp==='audio')html='<div class="viewer"><div class="iconbig">♪</div><audio controls preload="metadata" src="'+url+'"></audio></div>';
 else if(tp==='pdf'||tp==='text')html='<div class="viewer"><iframe src="'+url+'" title="'+esc(a.nombre)+'"></iframe></div>';
 else html='<div class="viewer"><div class="iconbig">'+esc((ext(a)||'FILE').toUpperCase().slice(0,5))+'</div><p>'+t().noPreview+'</p></div>';
 const acciones='<button onclick="bajar('+i+')">'+t().download+'</button>'+
  '<button class="del" onclick="borrar('+i+')">'+t().del+'</button>';
 abrirVentana(a.nombre,(t().cats[a.categoria]||a.categoria)+' · '+tamano(a.tamano),html,acciones);
}
function filtrar(c){filtro=c;pintar()}
async function archivos(){
 try{const d=await fetchJson('/api/files',10000);
  todosArchivos=d.archivos;listaError=false;pintar();
 }catch(e){listaError=true;pintar()}
}
const fileInput=document.getElementById('file');
function pintarChosen(){
 const f=fileInput.files[0];
 chosen.textContent=f?(t().chosen+f.name+' · '+tamano(f.size)):t().noChosen;
 uploadBtn.disabled=!f;
}
fileInput.addEventListener('change',()=>{pintarChosen();msg.textContent=''});
function subir(){
 const f=fileInput.files[0];
 if(!f){msg.textContent=t().chooseFirst;return}
 uploadBtn.disabled=true;msg.textContent=t().uploading+f.name+'...';
 const r=new FileReader();
 r.onload=async()=>{
  try{
   const datos=r.result.split(',')[1];
   const res=await fetch('/api/upload',{method:'POST',
    headers:{'Content-Type':'application/json'},
    body:JSON.stringify({nombre:f.name,datos})});
   const j=await res.json();
   if(j.ok){filtro=j.categoria;msg.textContent=t().savedIn+(t().cats[j.categoria]||j.categoria)+'.';fileInput.value='';pintarChosen();}
   else{msg.textContent=t().uploadErr;uploadBtn.disabled=false;}
  }catch(e){msg.textContent=t().uploadConnErr;uploadBtn.disabled=false;}
  archivos();
 };
 r.onerror=()=>{msg.textContent=t().readErr;uploadBtn.disabled=false};
 r.readAsDataURL(f);
}
async function bajar(i){
 const a=todosArchivos[i];if(!a)return;
 const res=await fetch('/api/download',{headers:{'X-Roa-File':a.ruta}});
 const blob=await res.blob();
 const link=document.createElement('a');
 link.href=URL.createObjectURL(blob);link.download=a.nombre;link.click();
 setTimeout(()=>URL.revokeObjectURL(link.href),4000);
}
async function borrar(i){
 const a=todosArchivos[i];if(!a)return;
 if(!confirm(t().confirmDel+a.nombre+t().confirmDel2))return;
 await fetch('/api/delete',{method:'POST',headers:{'Content-Type':'application/json'},
  body:JSON.stringify({ruta:a.ruta})});
 if(modal.classList.contains('open'))cerrarVentana();
 archivos();
}
function applyLang(){
 paintLangBtns();
 document.querySelectorAll('[data-t]').forEach(el=>{el.textContent=t()[el.dataset.t]||''});
 pintar();pintarChosen();pintarEstado();
 if(modal.classList.contains('open'))cerrarVentana();
}
applyLang();estado();archivos();setInterval(estado,5000);
</script></body></html>"""
}
