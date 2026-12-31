# POKEHOME

Servidor personal (antes Roa Server), codigo original. Convierte un Android en servidor
de casa con panel web completo, sin root. Proyecto personal, no va a Google Play.

**Dispositivo principal: Samsung Galaxy Note 10 Plus.** Con su clase de
12 GB de RAM aguanta de sobra esta v1 y tiene fuerza pa' modulos mas pesados
despues (media, casa inteligente, IA local). Igual compila con minSdk 26
(Android 8+) pa' que sirva en otros Android de Roa.

## Que trae la v1

- App en espanol, negro/dorado: poner tu clave, prender/apagar el servidor.
- Servicio en primer plano con notificacion y wake lock: se queda corriendo.
- Panel web en el puerto **8800**, protegido con tu clave (sesion por cookie).
- Estado en vivo: bateria, cargando o no, espacio, RAM, tiempo corriendo, IP.
- **Web:** sirve tu pagina desde la carpeta `www` de la app en `/site/`.
  Trae un `index.html` de ejemplo editable.
- **Archivos:** subir, bajar y borrar desde el panel. Al subir, cada archivo cae solo en su carpeta dentro de `archivos/`: `Imagenes`, `Videos`, `Audios`, `Documentos` u `Otros`, y el panel filtra por categoria con conteo. Los archivos viejos de la raiz siguen viendose en Otros.
- Modulos futuros (Jellyfin, Home Assistant, IA local) aparecen como
  **proximamente**, apagados. No estan fingidos: todavia no existen.

## Como se usa

1. Instala el APK en el Note 10 Plus.
2. Abre **POKEHOME**, escribe tu clave y dale **GUARDAR CLAVE**.
   La clave nunca va en el codigo: vive solo en el telefono (guardada como hash).
3. Dale **PRENDER SERVIDOR**. La app te muestra la direccion, algo como
   `http://192.168.1.20:8800`.
4. Abre esa direccion en el navegador de tu Mac o iPhone, en el mismo Wi-Fi,
   y entra con tu clave.
5. Tu pagina publica queda en `http://192.168.1.20:8800/site/`.

Pa' que Android no duerma el servidor: en Ajustes del telefono, busca la app
POKEHOME y quitala del ahorro de bateria (en Samsung: "Apps que nunca se
suspenden" / Never sleeping apps).

## Acceso remoto desde cualquier lugar (v1.2)

Con **Tailscale** (gratis) entras a tu servidor desde cualquier parte del
mundo, sin abrir puertos a internet. La conexion va cifrada entre tus
aparatos; nadie mas ve tu panel.

1. En el Note: abre POKEHOME, toca el engranaje de Ajustes y dale
   **ABRIR / INSTALAR TAILSCALE**. Instala Tailscale y entra con tu cuenta.
2. En tu iPhone o Mac: instala Tailscale (App Store / tailscale.com) y
   entra con **la misma cuenta**.
3. Prende Tailscale en los dos aparatos y deja el Note con internet
   (Wi-Fi o datos) y el servidor prendido.
4. En Ajustes de POKEHOME dale **VER MI DIRECCION REMOTA**: sale algo
   como `http://100.x.x.x:8800`. Esa tambien aparece en la pantalla
   principal como "Remoto:" cuando el servidor corre.
5. Abre esa direccion en el navegador del iPhone o la Mac, desde donde
   sea, y entra con la clave del panel. Tienes acceso a todo lo que
   metas en el servidor: panel, archivos y tu pagina en `/site/`.

Si la direccion remota no se detecta: confirma que Tailscale esta
prendido en el Note y vuelve a tocar **VER MI DIRECCION REMOTA**.

## Acceso fijo con icono en el iPhone (v1.4)

La direccion del Wi-Fi puede cambiar cuando el telefono se reconecta,
pero **la direccion remota de Tailscale no cambia**. Guardala como icono
y entras de un toque, sin escribir IP cada vez:

1. Prende Tailscale en el Note y en tu iPhone, con la misma cuenta, y
   deja el servidor prendido.
2. En Ajustes de POKEHOME dale **COPIAR DIRECCION REMOTA (FIJA)** si
   quieres pegarla en otro aparato.
3. En Safari del iPhone abre esa direccion remota **una sola vez** y
   entra con tu clave.
4. Toca **Compartir** > **Agregar a pantalla de inicio**, dejale el
   nombre **POKEHOME** y toca **Agregar**.
5. De ahi en adelante tocas el icono **POKEHOME** en tu iPhone,
   pones tu clave y entras desde cualquier parte.

La v1.4 tambien endurece el servidor: conexiones concurrentes con pool
acotado y timeouts cortos (las conexiones vacias de Safari ya no lo
dejan cargando), descargas en streaming sin cargar el archivo entero en
memoria, y el panel se reconecta solo si una consulta tarda.

## Seguridad, claro y sin cuento

- El panel va por **HTTP local sin cifrar**. Usalo solo en tu Wi-Fi de confianza.
- **Nunca abras el puerto 8800 a internet** desde el router.
- Pa' entrar desde fuera de casa: Tailscale (arriba), no puertos abiertos.
  Con Tailscale el trafico viaja cifrado entre tus aparatos y tu panel
  nunca queda expuesto al internet publico. La clave del panel sigue
  protegiendo la entrada aunque alguien tenga la direccion.
- Telefono prendido 24/7 = calor y bateria trabajando. Dejalo ventilado,
  y si la bateria se hincha o se calienta feo, apagalo. Sin root, el control
  de carga depende de Samsung.

## Como compilar

Igual que Roa Tablet Home: Kotlin, sin dependencias externas, AGP 8.5.2,
Kotlin 1.9.24, Gradle 8.7, JDK 17, compileSdk 34, minSdk 26, targetSdk 29.

Local (con Android SDK instalado):

```
gradle assembleRelease
```

O por GitHub Actions: el texto del workflow esta en `build.yml.txt`
(se pega en `.github/workflows/build.yml` del repo). Compila el APK firmado
con la firma fija de Roa desde los secrets `KEYSTORE_BASE64` y
`KEYSTORE_PASSWORD`, y publica el Release `v<versionCode>`. La clave de firma
nunca vive en el repo.


## POKEHOME (v1.5)

La app se renombro a **POKEHOME** con su logo redondo negro/dorado/naranja
en el icono, la pantalla principal y el panel web. El paquete Android y el
repo de actualizaciones siguen siendo los mismos de siempre a proposito:
asi la v1.5 se instala encima de la version anterior sin perder la clave
del panel ni los archivos.

## Guia de uso (v1.6)

El panel ahora trae **Acceso fijo en tu ordenador** como ventana con indicaciones, los modulos abren en ventana completa y Archivos esta organizado como biblioteca profesional. La guia explica: dejar el
telefono servidor prendido y conectado, encender el servidor, entrar con
la clave creada por el usuario, usar la direccion local en la misma Wi-Fi
o la remota con Tailscale fuera de casa, subir archivos que se organizan
en carpetas, descargarlos o borrarlos, crear el icono en el iPhone y no
compartir la clave ni la direccion.

## Panel responsive ES/EN (v1.7)

El panel se ajusta de verdad a la pantalla: en celular se ve como celular
(sin moverse de lado ni scroll horizontal) y en ordenador se ajusta a la
pantalla del ordenador. Trae selector **ES / EN** arriba, guardado en el
navegador, que traduce el panel, las ventanas, los modulos, Archivos y las
indicaciones. **Modulos activos** abre su ventana con todo lo que ya
funciona y acciones reales (Panel, Web, Archivos, Estado, Ajustes);
Jellyfin, Home Assistant e IA local siguen marcados proximamente.
La actualizacion es dentro de la app: POKEHOME chequea sola al abrir y al
entrar a Ajustes, avisa si hay version nueva y el boton
**BUSCAR / INSTALAR ACTUALIZACION** descarga con progreso y abre el
instalador, con reintentos y ruta alterna si la API de GitHub falla.
Nada de buscar links a mano.


## Principal limpia (v1.8)

La página principal ya no duplica la lista de módulos: Panel, Web, Archivos, Estado, Ajustes, Jellyfin, Home Assistant e IA local activos viven dentro de la ventana **Módulos activos** y los conectores por venir (Jellyfin, Home Assistant, IA local) dentro de **Conexiones a futuro**, cada uno con su ventana. La principal deja solo casillas cerradas: estado en vivo, Acceso fijo en tu ordenador, Módulos activos, Conexiones a futuro y la biblioteca de Archivos; nada de módulos abiertos/regados.


## Galeria de archivos (v1.9)

Archivos ahora se ve como Drive: miniaturas reales de imagenes y videos en
una galeria responsive, y al tocar un archivo se abre el visor en ventana
completa sin salir del panel: imagen grande, video con controles (con
Range, pa' adelantarlo), audio con reproductor y vista previa de PDF/texto
si el navegador lo permite. La vista previa va por `/api/preview`, solo
despues de entrar con la clave; la descarga sigue siendo descarga.

## Logo dragon original (v2.0)

Nuevo logo POKEHOME aprobado: dragon de fuego original (sin personajes de
terceros) con casa-servidor, en el icono de la app, pantalla principal,
login/panel, iconos PWA/Apple y notificacion. Mismo paquete y repo, pa'
actualizar encima sin perder clave ni archivos.


## Galeria limpia (v2.1)

En Archivos cada tarjeta muestra solo la miniatura y el nombre, sin botones ni menu.
Al tocar la imagen, video, audio o archivo se abre el visor; dentro estan los
controles de reproduccion y las acciones Descargar, Borrar y cerrar.

## Logo fondo negro (v2.2)

El emblema del dragon queda sobre fondo negro completo, sin esquinas blancas, en icono, app, panel y notificacion.

Ajustes por secciones cerradas desplegables con fondo de esferas de energia originales; estado verde corriendo / rojo apagado; sin titulo duplicado bajo el logo.
