# Roa Server

Servidor personal de Roa, codigo original. Convierte un Android en servidor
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
- **Archivos:** subir, bajar y borrar archivos desde el panel.
- Modulos futuros (Jellyfin, Home Assistant, IA local) aparecen como
  **proximamente**, apagados. No estan fingidos: todavia no existen.

## Como se usa

1. Instala el APK en el Note 10 Plus.
2. Abre **Roa Server**, escribe tu clave y dale **GUARDAR CLAVE**.
   La clave nunca va en el codigo: vive solo en el telefono (guardada como hash).
3. Dale **PRENDER SERVIDOR**. La app te muestra la direccion, algo como
   `http://192.168.1.20:8800`.
4. Abre esa direccion en el navegador de tu Mac o iPhone, en el mismo Wi-Fi,
   y entra con tu clave.
5. Tu pagina publica queda en `http://192.168.1.20:8800/site/`.

Pa' que Android no duerma el servidor: en Ajustes del telefono, busca la app
Roa Server y quitala del ahorro de bateria (en Samsung: "Apps que nunca se
suspenden" / Never sleeping apps).

## Seguridad, claro y sin cuento

- El panel va por **HTTP local sin cifrar**. Usalo solo en tu Wi-Fi de confianza.
- **Nunca abras el puerto 8800 a internet** desde el router.
- Pa' entrar desde fuera de casa: Tailscale o Cloudflare Tunnel, no puertos abiertos.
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

