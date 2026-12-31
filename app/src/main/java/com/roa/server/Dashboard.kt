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

<h2>Cómo usar POKEHOME</h2>
<div class="card guide">
<ol>
<li><b>Deja el servidor listo.</b> Mantén el teléfono servidor prendido y conectado a internet. Abre <b>POKEHOME</b> y toca <b>PRENDER SERVIDOR</b>.</li>
<li><b>Entra con tu clave.</b> Usa la clave que tú creaste en la app del teléfono servidor.</li>
<li><b>Elige la dirección correcta.</b> En la misma Wi-Fi usa la dirección <b>local</b>. Fuera de casa usa la dirección <b>remota</b>, con <b>Tailscale</b> prendido en ambos aparatos y la misma cuenta.</li>
<li><b>Sube tus archivos.</b> En <b>Archivos</b> puedes subir fotos, videos y documentos. POKEHOME los organiza solo en sus carpetas.</li>
<li><b>Descarga o borra.</b> Busca el archivo por su carpeta y toca <b>Bajar</b> para guardarlo o <b>Borrar</b> para quitarlo del servidor.</li>
<li><b>Crea el icono en tu iPhone.</b> Abre POKEHOME en Safari, toca <b>Compartir</b> y luego <b>Agregar a pantalla de inicio</b>. Así entras de un toque.</li>
</ol>
<p class="safe"><b>Seguridad:</b> no compartas tu clave ni tu dirección con nadie.</p>
</div>

<h2>Modulos</h2>
<div id="mods"></div>

<h2>Archivos</h2>
<input type="file" id="file">
<p><button onclick="subir()">SUBIR ARCHIVO</button> <span id="msg"></span></p>
<div class="tabs" id="tabs"></div>
<div id="lista"></div>

<p style="margin-top:40px"><a href="/logout">Cerrar sesion</a></p>
</main>
<script>
const mods=[
 ["Panel","Este panel web, con tu clave",true,"/"],
 ["Web","Tu pagina en /site/ desde la carpeta www",true,"/site/"],
 ["Archivos","Subir, bajar y borrar archivos",true,"#lista"],
 ["Estado","Bateria, espacio, RAM y tiempo corriendo",true,"#dir"],
 ["Ajustes","La clave se cambia en la app del telefono",true,null],
 ["Jellyfin","Peliculas y series",false,null],
 ["Home Assistant","Casa inteligente",false,null],
 ["IA local","Modelo corriendo en el telefono",false,null]
];
document.getElementById('mods').innerHTML=mods.map(m=>
 '<div class="row mod"><div><b>'+m[0]+'</b><br><small>'+m[1]+'</small></div>'+
 (m[2]?'<span class="tag">activo</span>'+(m[3]?' <a class="btn" href="'+m[3]+'">Abrir</a>':'')
      :'<span class="tag soon">proximamente</span>')+'</div>').join('');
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
function pintar(){
 tabs.innerHTML=cats.map(c=>{
  const n=c==='Todos'?todosArchivos.length:todosArchivos.filter(a=>a.categoria===c).length;
  return '<button class="tab'+(filtro===c?' on':'')+'" onclick="filtrar(\''+c+'\')">'+c+' ('+n+')</button>';
 }).join('');
 const vis=filtro==='Todos'?todosArchivos:todosArchivos.filter(a=>a.categoria===filtro);
 lista.innerHTML=vis.length?vis.map(a=>
  '<div class="row"><div><b>'+a.nombre+'</b><br><span class="cat">'+a.categoria+'</span> <small>'+(a.tamano/1024).toFixed(0)+' KB</small></div>'+
  '<div><button onclick="bajar(\''+a.ruta+'\',\''+a.nombre+'\')">Bajar</button> '+
  '<button class="del" onclick="borrar(\''+a.ruta+'\',\''+a.nombre+'\')">Borrar</button></div></div>').join('')
  :'<p style="color:#999">No hay archivos en '+filtro+'.</p>';
}
function filtrar(c){filtro=c;pintar()}
async function archivos(){
 try{const d=await fetchJson('/api/files',10000);
  todosArchivos=d.archivos;pintar();
 }catch(e){lista.innerHTML='<p style="color:#ff8a8a">No se pudo cargar la lista. Toca de nuevo en un momento.</p>'}
}
function subir(){
 const f=document.getElementById('file').files[0];
 if(!f){msg.textContent='Elige un archivo primero';return}
 msg.textContent='Subiendo...';
 const r=new FileReader();
 r.onload=async()=>{
  const datos=r.result.split(',')[1];
  const res=await fetch('/api/upload',{method:'POST',
   headers:{'Content-Type':'application/json'},
   body:JSON.stringify({nombre:f.name,datos})});
  const j=await res.json();
  msg.textContent=j.ok?('Listo, guardado en '+j.categoria):'Error al subir'; if(j.ok)filtro=j.categoria;
  archivos();
 };
 r.readAsDataURL(f);
}
async function bajar(ruta,n){
 const res=await fetch('/api/download',{headers:{'X-Roa-File':ruta}});
 const blob=await res.blob();
 const a=document.createElement('a');
 a.href=URL.createObjectURL(blob);a.download=n;a.click();
}
async function borrar(ruta,n){
 if(!confirm('Borrar '+n+'?'))return;
 await fetch('/api/delete',{method:'POST',headers:{'Content-Type':'application/json'},
  body:JSON.stringify({ruta:ruta})});
 archivos();
}
estado();archivos();setInterval(estado,5000);
</script></body></html>"""
}
