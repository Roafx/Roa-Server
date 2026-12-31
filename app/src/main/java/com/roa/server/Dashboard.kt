package com.roa.server

/** Panel web en espanol, negro/dorado, todo en linea. Codigo original de Roa. */
object Dashboard {
    private const val CSS = """
*{box-sizing:border-box}body{margin:0;background:#0e0e10;color:#fff;
font-family:-apple-system,Segoe UI,Roboto,sans-serif}
header{padding:28px 20px 8px;text-align:center}
.logo{width:min(320px,80vw);border-radius:50%;box-shadow:0 0 42px rgba(212,175,55,.45);margin-bottom:10px}
h1{color:#d4af37;margin:0;letter-spacing:3px;font-size:30px}
.sub{color:#999;margin-top:6px}
main{max-width:860px;margin:0 auto;padding:20px}
.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:14px}
.card{background:#17171b;border:1px solid #2a2a30;border-radius:16px;padding:18px}
.card b{color:#d4af37;display:block;font-size:22px;margin-top:6px}
.card span{color:#999;font-size:13px;text-transform:uppercase;letter-spacing:1px}
h2{color:#d4af37;margin:34px 0 12px}
button,.btn{background:#d4af37;color:#000;border:0;border-radius:10px;
padding:11px 18px;font-weight:700;cursor:pointer;text-decoration:none;display:inline-block}
button:disabled{background:#333;color:#888;cursor:not-allowed}
input{background:#17171b;border:1px solid #2a2a30;color:#fff;border-radius:10px;
padding:12px;width:100%;font-size:16px}
.row{display:flex;justify-content:space-between;align-items:center;gap:10px;
background:#17171b;border:1px solid #2a2a30;border-radius:12px;padding:12px 16px;margin:8px 0}
.row small{color:#999}
.del{background:#3a1518;color:#ff8a8a}
.mod{display:flex;justify-content:space-between;align-items:center}
.tag{font-size:12px;padding:4px 10px;border-radius:20px;background:#12351c;color:#7ee2a0}
.tag.soon{background:#2a2a30;color:#999}
.err{color:#ff8a8a;text-align:center}
a{color:#d4af37}
.tabs{display:flex;gap:8px;flex-wrap:wrap;margin:10px 0}
.tab{background:#17171b;color:#ccc;border:1px solid #2a2a30}
.tab.on{background:#d4af37;color:#000}
.cat{color:#d4af37;font-size:12px}
.access{display:flex;justify-content:space-between;align-items:center;gap:16px;width:100%;text-align:left;background:linear-gradient(135deg,#1d1a10,#17171b);color:#fff;border:1px solid #6b5516;border-radius:18px;padding:20px}
.access b{color:#d4af37;font-size:21px}.access span{display:block;color:#bbb;font-weight:400;margin-top:5px;line-height:1.45}.access .go{flex:none;background:#d4af37;color:#000;border-radius:999px;padding:10px 15px;font-weight:800}
.modgrid{display:grid;grid-template-columns:repeat(auto-fit,minmax(190px,1fr));gap:14px}
.modcard{width:100%;min-height:132px;text-align:left;background:#17171b;color:#fff;border:1px solid #2a2a30;border-radius:18px;padding:18px;display:flex;flex-direction:column;gap:9px}
.modcard:hover,.access:hover{border-color:#d4af37}.modcard b{font-size:20px;color:#fff}.modcard small{color:#aaa;line-height:1.45;font-weight:400}.modcard .tag{align-self:flex-start;margin-top:auto}
.modal{display:none;position:fixed;inset:0;z-index:50;background:rgba(0,0,0,.82);padding:18px}
.modal.open{display:block}.window{max-width:760px;height:100%;margin:0 auto;overflow:auto;background:#111114;border:1px solid #6b5516;border-radius:22px;padding:22px;box-shadow:0 24px 80px rgba(0,0,0,.65)}
.winhead{display:flex;justify-content:space-between;align-items:flex-start;gap:16px;border-bottom:1px solid #2a2a30;padding-bottom:16px;margin-bottom:18px}
.winhead h2{margin:0}.winhead p{color:#aaa;line-height:1.5;margin:7px 0 0}.close{flex:none;width:44px;height:44px;border-radius:50%;font-size:24px;padding:0}
.winbody{line-height:1.6;color:#ddd}.winbody ol{padding-left:24px}.winbody li{margin:13px 0}.winbody b{color:#fff}
.safe{margin:18px 0;padding:13px 15px;border:1px solid #6b5516;border-radius:12px;background:#211b08;color:#f3d98b}
.winactions{display:flex;gap:10px;flex-wrap:wrap;margin-top:22px}.secondary{background:#24242a;color:#fff;border:1px solid #3a3a42}
.files{padding:0;overflow:hidden}.fileshead{display:flex;justify-content:space-between;gap:14px;align-items:flex-start;padding:20px;border-bottom:1px solid #2a2a30}
.fileshead h3{margin:0;font-size:21px}.fileshead p{color:#999;margin:6px 0 0;line-height:1.45}.count{flex:none;color:#d4af37;font-weight:800}
.upload{margin:18px;padding:20px;border:1.5px dashed #6b5516;border-radius:16px;background:#14120c;text-align:center}
.upload label{display:inline-block;background:#d4af37;color:#000;border-radius:10px;padding:11px 18px;font-weight:800;cursor:pointer}
.upload input{position:absolute;opacity:0;pointer-events:none}.chosen{color:#ccc;margin:13px 0;overflow-wrap:anywhere}.status{min-height:24px;color:#f3d98b;margin-top:12px}
.filetools{padding:0 18px}.filetools .tabs{margin:0 0 14px}.filelist{padding:0 18px 18px}
.file{display:flex;justify-content:space-between;align-items:center;gap:14px;background:#101013;border:1px solid #2a2a30;border-radius:14px;padding:14px;margin:10px 0}
.filemain{min-width:0}.filename{font-weight:700;overflow-wrap:anywhere}.filemeta{color:#999;font-size:13px;margin-top:5px}.filemeta .cat{font-weight:700}
.fileactions{display:flex;gap:8px;flex:none}.empty{text-align:center;color:#999;border:1px dashed #34343c;border-radius:14px;padding:30px 18px;line-height:1.55}.empty b{color:#ddd;display:block;font-size:17px;margin-bottom:5px}
@media(max-width:620px){main{padding:16px}.access{align-items:flex-start}.file{align-items:stretch;flex-direction:column}.fileactions button{flex:1}.modal{padding:0}.window{border-radius:0;border:0;padding:18px}.fileshead{flex-direction:column}}
.guide{line-height:1.55}.guide ol{margin:0;padding-left:24px;color:#ddd}.guide li{margin:12px 0}.guide b{color:#fff}.guide .safe{margin:16px 0 0;padding:12px 14px;border:1px solid #6b5516;border-radius:12px;background:#211b08;color:#f3d98b}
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
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>POKEHOME</title>$PWA_HEAD<style>$CSS</style></head><body>
<header><img class="logo" src="/logo.jpg" alt="POKEHOME"><h1>POKEHOME</h1><div class="sub">Tu servidor personal</div></header>
<main style="max-width:380px">
${if (error != null) "<p class=\"err\">$error</p>" else ""}
<form method="post" action="/login">
<input type="password" name="password" placeholder="Tu clave" autofocus>
<p><button style="width:100%">ENTRAR</button></p></form>
</main></body></html>"""

    fun panel(): String = """<!DOCTYPE html>
<html lang="es"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>POKEHOME</title>$PWA_HEAD<style>$CSS</style></head><body>
<header><img class="logo" src="/logo.jpg" alt="POKEHOME"><h1>POKEHOME</h1><div class="sub" id="dir">Panel completo</div></header>
<main>
<h2>Estado en vivo</h2>
<div class="grid">
<div class="card"><span>Bateria</span><b id="bat">-</b></div>
<div class="card"><span>Espacio libre</span><b id="alm">-</b></div>
<div class="card"><span>RAM libre</span><b id="ram">-</b></div>
<div class="card"><span>Corriendo</span><b id="up">-</b></div>
</div>

<h2>Acceso y ayuda</h2>
<button class="access" onclick="abrirAcceso()">
<span><b>Acceso fijo en tu ordenador</b>
<span>Toca para abrir las indicaciones paso a paso y entrar siempre sin escribir la dirección.</span></span>
<span class="go">Abrir</span>
</button>

<h2>Módulos</h2>
<div class="modgrid" id="mods"></div>

<h2 id="archivos">Archivos</h2>
<section class="card files">
<div class="fileshead"><div><h3>Tu biblioteca</h3>
<p>Sube fotos, videos, audios y documentos. POKEHOME los guarda automáticamente en su carpeta.</p></div>
<div class="count" id="conteo">0 archivos</div></div>
<div class="upload">
<label for="file">Elegir archivo</label>
<input type="file" id="file">
<div class="chosen" id="chosen">Todavía no elegiste ningún archivo.</div>
<button id="uploadBtn" onclick="subir()" disabled>SUBIR ARCHIVO</button>
<div class="status" id="msg" aria-live="polite"></div>
</div>
<div class="filetools"><div class="tabs" id="tabs"></div></div>
<div class="filelist" id="lista"></div>
</section>

<div class="modal" id="modal" role="dialog" aria-modal="true" aria-labelledby="winTitle" onclick="if(event.target===this)cerrarVentana()">
<div class="window">
<div class="winhead"><div><h2 id="winTitle"></h2><p id="winSub"></p></div>
<button class="close" onclick="cerrarVentana()" aria-label="Cerrar ventana">×</button></div>
<div class="winbody" id="winBody"></div>
<div class="winactions" id="winActions"></div>
</div></div>

<p style="margin-top:40px"><a href="/logout">Cerrar sesion</a></p>
</main>
<script>
const mods=[
 ["Panel","Controla tu servidor y mira su estado en vivo.",true,"Estás dentro del panel de POKEHOME. Desde aquí puedes revisar el estado, abrir tus módulos y administrar tus archivos con tu clave.",null],
 ["Web","Tu página personal servida por POKEHOME.",true,"Tu página vive en la carpeta www del teléfono servidor y se abre en la ruta /site/. Puedes editar su index.html para cambiar lo que se ve.","/site/"],
 ["Archivos","Sube, descarga y borra tus archivos.",true,"Tus archivos se organizan automáticamente en Imagenes, Videos, Audios, Documentos y Otros. Entra a la biblioteca para subir, descargar o borrar.","#archivos"],
 ["Estado","Batería, espacio, RAM y tiempo corriendo.",true,"",null],
 ["Ajustes","Clave, temas, idioma y actualizaciones.",true,"Los ajustes principales están en la app POKEHOME del teléfono servidor: ahí cambias tu clave, el tema y el idioma, buscas actualizaciones y copias tus direcciones local y remota.",null],
 ["Jellyfin","Películas y series desde tu servidor.",false,"Este módulo todavía está en preparación. Cuando esté listo, servirá para ver tu biblioteca de películas y series desde POKEHOME.",null],
 ["Home Assistant","Control de tu casa inteligente.",false,"Este módulo todavía está en preparación. Cuando esté listo, servirá para conectar y controlar aparatos de tu casa.",null],
 ["IA local","Un modelo corriendo en el teléfono.",false,"Este módulo todavía está en preparación. Cuando esté listo, permitirá usar una IA pequeña directamente en el teléfono servidor.",null]
];
document.getElementById('mods').innerHTML=mods.map((m,i)=>
 '<button class="modcard" onclick="abrirModulo('+i+')"><b>'+m[0]+'</b><small>'+m[1]+'</small>'+
 (m[2]?'<span class="tag">activo</span>':'<span class="tag soon">próximamente</span>')+'</button>').join('');
function abrirVentana(titulo,sub,html,acciones){
 winTitle.textContent=titulo;winSub.textContent=sub;winBody.innerHTML=html;
 winActions.innerHTML=(acciones||'')+'<button class="secondary" onclick="cerrarVentana()">Volver</button>';
 modal.classList.add('open');document.body.style.overflow='hidden';
}
function cerrarVentana(){modal.classList.remove('open');document.body.style.overflow=''}
document.addEventListener('keydown',e=>{if(e.key==='Escape')cerrarVentana()});
function abrirAcceso(){
 abrirVentana('Acceso fijo en tu ordenador','Indicaciones para entrar a POKEHOME sin escribir la dirección cada vez.',
 '<ol>'+
 '<li><b>Deja el servidor listo.</b> Mantén el teléfono servidor prendido y conectado a internet. Abre <b>POKEHOME</b> y toca <b>PRENDER SERVIDOR</b>.</li>'+
 '<li><b>Entra con tu clave.</b> Usa la clave que tú creaste en la app del teléfono servidor.</li>'+
 '<li><b>Elige la dirección correcta.</b> En la misma Wi-Fi usa la dirección <b>local</b>. Fuera de casa usa la dirección <b>remota</b>, con <b>Tailscale</b> prendido en tu ordenador y en el teléfono servidor, usando la misma cuenta.</li>'+
 '<li><b>Guarda el acceso.</b> En tu ordenador guarda la dirección remota como favorito del navegador. En iPhone, abre Safari, toca <b>Compartir</b> y luego <b>Agregar a pantalla de inicio</b> para crear el icono POKEHOME.</li>'+
 '<li><b>Usa tus archivos.</b> Sube fotos, videos y documentos; se organizan solos en carpetas. Desde Archivos puedes descargarlos o borrarlos.</li>'+
 '</ol><p class="safe"><b>Seguridad:</b> no compartas tu clave ni tu dirección con nadie.</p>');
}
function abrirModulo(i){
 const m=mods[i];let html='<p>'+(m[3]||m[1])+'</p>';let acciones='';
 if(m[0]==='Estado'){
  html='<div class="grid"><div class="card"><span>Batería</span><b>'+bat.textContent+'</b></div>'+
  '<div class="card"><span>Espacio libre</span><b>'+alm.textContent+'</b></div>'+
  '<div class="card"><span>RAM libre</span><b>'+ram.textContent+'</b></div>'+
  '<div class="card"><span>Corriendo</span><b>'+up.textContent+'</b></div></div>'+
  '<p>Dirección actual: <b>'+dir.textContent+'</b></p>';
 }
 if(m[4])acciones='<a class="btn" href="'+m[4]+'" onclick="cerrarVentana()">Abrir '+m[0]+'</a>';
 abrirVentana(m[0],m[2]?'Módulo activo':'Módulo próximamente',html,acciones);
}
const gb=n=>(n/1073741824).toFixed(1)+' GB';
async function fetchJson(url,ms){
 const ctl=new AbortController();const t=setTimeout(()=>ctl.abort(),ms||8000);
 try{const r=await fetch(url,{signal:ctl.signal});return await r.json()}
 finally{clearTimeout(t)}
}
let estadoEnCurso=false;
async function estado(){
 if(estadoEnCurso)return;estadoEnCurso=true;
 try{const s=await fetchJson('/api/status',8000);
  bat.textContent=s.bateria+'%'+(s.cargando?' cargando':'');
  alm.textContent=gb(s.almacenLibre)+' / '+gb(s.almacenTotal);
  ram.textContent=gb(s.ramLibre)+' / '+gb(s.ramTotal);
  const h=Math.floor(s.uptimeSeg/3600),m=Math.floor(s.uptimeSeg%3600/60);
  up.textContent=h+'h '+m+'m';
  dir.textContent='http://'+location.host;
 }catch(e){dir.textContent='Reconectando con tu servidor...'}
 finally{estadoEnCurso=false}
}
let filtro='Todos',todosArchivos=[];
const cats=['Todos','Imagenes','Videos','Audios','Documentos','Otros'];
const tamano=n=>n>=1073741824?(n/1073741824).toFixed(1)+' GB':n>=1048576?(n/1048576).toFixed(1)+' MB':Math.max(1,Math.round(n/1024))+' KB';
function pintar(){
 conteo.textContent=todosArchivos.length+(todosArchivos.length===1?' archivo':' archivos');
 tabs.innerHTML=cats.map(c=>{
  const n=c==='Todos'?todosArchivos.length:todosArchivos.filter(a=>a.categoria===c).length;
  return '<button class="tab'+(filtro===c?' on':'')+'" onclick="filtrar(\''+c+'\')">'+c+' ('+n+')</button>';
 }).join('');
 const vis=filtro==='Todos'?todosArchivos:todosArchivos.filter(a=>a.categoria===filtro);
 lista.innerHTML=vis.length?vis.map(a=>
  '<div class="file"><div class="filemain"><div class="filename">'+a.nombre+'</div>'+
  '<div class="filemeta"><span class="cat">'+a.categoria+'</span> · '+tamano(a.tamano)+'</div></div>'+
  '<div class="fileactions"><button onclick="bajar(\''+a.ruta+'\',\''+a.nombre+'\')">Descargar</button>'+
  '<button class="del" onclick="borrar(\''+a.ruta+'\',\''+a.nombre+'\')">Borrar</button></div></div>').join('')
  :'<div class="empty"><b>No hay archivos aquí todavía</b>Sube tu primer archivo y POKEHOME lo guardará automáticamente en su carpeta.</div>';
}
function filtrar(c){filtro=c;pintar()}
async function archivos(){
 try{const d=await fetchJson('/api/files',10000);
  todosArchivos=d.archivos;pintar();
 }catch(e){lista.innerHTML='<div class="empty"><b>No se pudo cargar la lista</b>Revisa que el servidor siga prendido e inténtalo otra vez en un momento.</div>'}
}
document.getElementById('file').addEventListener('change',e=>{
 const f=e.target.files[0];
 chosen.textContent=f?('Elegido: '+f.name+' · '+tamano(f.size)):'Todavía no elegiste ningún archivo.';
 uploadBtn.disabled=!f;msg.textContent='';
});
function subir(){
 const input=document.getElementById('file');const f=input.files[0];
 if(!f){msg.textContent='Elige un archivo primero.';return}
 uploadBtn.disabled=true;msg.textContent='Subiendo '+f.name+'...';
 const r=new FileReader();
 r.onload=async()=>{
  try{
   const datos=r.result.split(',')[1];
   const res=await fetch('/api/upload',{method:'POST',
    headers:{'Content-Type':'application/json'},
    body:JSON.stringify({nombre:f.name,datos})});
   const j=await res.json();
   if(j.ok){filtro=j.categoria;msg.textContent='Listo. Guardado en '+j.categoria+'.';input.value='';chosen.textContent='Todavía no elegiste ningún archivo.';}
   else{msg.textContent='No se pudo subir. Inténtalo otra vez.';uploadBtn.disabled=false;}
  }catch(e){msg.textContent='No se pudo subir. Revisa la conexión con el servidor.';uploadBtn.disabled=false;}
  archivos();
 };
 r.onerror=()=>{msg.textContent='No se pudo leer ese archivo.';uploadBtn.disabled=false};
 r.readAsDataURL(f);
}
async function bajar(ruta,n){
 const res=await fetch('/api/download',{headers:{'X-Roa-File':ruta}});
 const blob=await res.blob();
 const a=document.createElement('a');
 a.href=URL.createObjectURL(blob);a.download=n;a.click();
}
async function borrar(ruta,n){
 if(!confirm('¿Seguro que quieres borrar '+n+'? Esta acción no se puede deshacer.'))return;
 await fetch('/api/delete',{method:'POST',headers:{'Content-Type':'application/json'},
  body:JSON.stringify({ruta:ruta})});
 archivos();
}
estado();archivos();setInterval(estado,5000);
</script></body></html>"""
}
