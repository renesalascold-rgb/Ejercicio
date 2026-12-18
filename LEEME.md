# Rep · versión Android

Esta carpeta es tu app lista para convertirse en APK.

- `www/index.html`: la app (funciona sin internet y guarda tus datos en el teléfono).
- `assets/`: ícono y pantalla de carga.
- `www/vendor/`: las dos librerías de los códigos QR (una los dibuja y otra los lee), con sus licencias en `LICENCIAS.txt`.
- `plugins/widgets/`: los widgets para la pantalla de inicio del celular ("Toca hoy" y "Racha"). También pide el permiso de cámara para escanear códigos.
- `.github/workflows/main.yml`: instrucciones para que GitHub compile el APK.

## Opción A: que GitHub lo compile (sin instalar nada)

1. Crea una cuenta en github.com si no tienes.
2. Crea un repositorio nuevo (botón **New**). Nombre: `calistenia`. Puede ser privado.
3. En el repositorio vacío, toca **uploading an existing file** y arrastra **todo el contenido** de esta carpeta
   (`www`, `assets`, `package.json`, `package-lock.json`, `capacitor.config.json`, `LEEME.md`, `.gitignore`). Guarda con **Commit changes**.
4. Crea el archivo del flujo: **Add file → Create new file**. En el nombre escribe exactamente
   `.github/workflows/compilar-apk.yml` y pega dentro el contenido del archivo `compilar-apk.yml` de esta carpeta.
   Guarda con **Commit changes**. (Este paso es necesario porque las carpetas que empiezan con punto a veces no se suben al arrastrar.)
5. Ve a la pestaña **Actions**. Verás "Compilar APK" corriendo (tarda 4–6 min). Si no arranca, ábrelo y toca **Run workflow**.
6. Cuando salga la palomita verde, entra a esa ejecución y descarga **Rep-apk** (viene en .zip; adentro está el `.apk`).
7. Pasa el `.apk` a tu celular, ábrelo y permite **instalar apps de fuentes desconocidas**.
   Si Play Protect avisa, elige **Instalar de todos modos** (pasa con cualquier APK que no viene de la Play Store).

Cada vez que cambies `www/index.html` en GitHub, se compila un APK nuevo solo.

Además, cada compilación publica un **release** (v1.N) con el `Rep.apk` adjunto. Este enlace siempre baja la versión más nueva,
sirve para compartirlo en tu perfil:

https://github.com/renesalascold-rgb/ejercicio/releases/latest/download/Rep.apk

## Opción B: en tu computadora con Android Studio

Necesitas Node.js 20+ y Android Studio.

```
npm install
npx cap add android
npx capacitor-assets generate --android
npx cap open android
```

En Android Studio: **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.

## Widgets

Hay de dos tipos:

- **Dentro de la app:** el tablero de la pestaña Hoy. Con "Editar widgets" se ordenan, cambian de tamaño, se quitan y se agregan.
  Cada uno vive en `WDG` dentro de `www/index.html`.
- **En la pantalla de inicio del celular:** "Toca hoy" (tu rutina, tu racha y un botón que empieza el entrenamiento) y "Racha".
  Se ponen desde "Editar widgets", sección "En la pantalla de inicio", o manteniendo pulsado un espacio vacío del inicio y tocando Widgets.
  Capacitor los detecta solo al compilar; no hay que copiar nada a mano.

El estilo de la app se elige en Apariencia (el botón de la paleta): Agresivo, Suave, Contorno o Bloques.
Las animaciones de cómic se apagan en Apariencia › Animaciones.

## Perfiles para conocer gente del gym

En Amigos está tu perfil: un avatar que armas (piel, pelo, ojos, boca, barba, extras, ropa y fondo), tu nombre, una frase de hasta 100 letras
y hasta 3 medallas de profesión. El metal de cada medalla dice qué tanto: bronce si lo estudias, plata si trabajas en eso, oro si llevas años.

- **Mi código** muestra un código QR con tu perfil. La otra persona lo lee con **Escanear** y te agrega a sus amigos con tu tarjeta.
  Para que ella también quede en tu teléfono, tú escaneas el suyo.
- Si la cámara no abre, se puede elegir una foto del código, o mandarse la invitación por WhatsApp y pegarla en Amigos › Pegar código.
- No hay servidor: el perfil solo sale del teléfono dentro del código o de la invitación.
- La primera vez que se abre Escanear, Android pide permiso para usar la cámara.

## Notas

- Es un APK de depuración: sirve para instalarlo tú. Para subirlo a la Play Store hace falta firmarlo con tu propia llave.
- La app del teléfono guarda en el teléfono. No se sincroniza con la versión que abres en Claude: son datos separados.
- El botón Atrás de Android te regresa a "Hoy"; en un entrenamiento no cierra la app por accidente.

## Actualizar sin perder datos

- Cada APK se firma con la misma llave (`firma/debug.keystore`) y sube su número de versión solo
  (versión 1.N, donde N es el número de compilación en Actions). Así Android deja instalar el APK
  nuevo encima del anterior y conserva tus datos.
- La primera vez que instales un APK con esta firma fija tendrás que desinstalar el anterior
  (venía firmado con una llave distinta). Antes de hacerlo, guarda un respaldo: en la app,
  Coach → Tus datos → Copiar respaldo o Guardar como archivo. Después restáuralo desde ahí mismo.
- No cambies `appId` en `capacitor.config.json` ni borres la carpeta `firma`: cualquiera de los dos
  cambios obliga a desinstalar.
- La llave es de depuración y está en el repositorio, así que solo sirve para instalar el APK tú mismo,
  no para publicar en la Play Store.
