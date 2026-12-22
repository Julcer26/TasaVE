# Guía de Migración y Contexto para Antigravity (Tasa VE)

Última actualización: **22 de diciembre de 2026**
Cuenta Google / Drive principal: `julioingdlop@gmail.com`

Este respaldo contiene todo lo necesario para continuar el desarrollo, la publicación en Google Play, la web y el marketing de **Tasa VE** en una nueva PC.

---

## 1. Estructura de esta carpeta (`TasaVE_Migracion_PC_2026`)

```text
TasaVE_Migracion_PC_2026/
├── 00_LEEME_ANTIGRAVITY.md          (este archivo)
├── 01_Codigo_Proyectos/
│   ├── TasaVE-2.0_limpio.zip        (App Android en producción v2.0.0 / vc23)
│   ├── TasaVE-Admin_limpio.zip      (App Android Admin + apps_script_admin.gs)
│   └── TasaVE_web_y_wip.zip         (Repo Git de la web tasave.net en docs/ + WIP previo)
├── 02_Claves_y_Config_PRIVADO/
│   ├── my-upload-key.jks            (CRÍTICO: firma de Play Store)
│   ├── keystore.properties          (CRÍTICO: credenciales de firma)
│   ├── google-services.json         (Firebase / GA4)
│   ├── TasaVE-Admin_debug.keystore  (Keystore de debug de Tasa VE ADMIN)
│   ├── apps_script_admin.gs         (Backend unificado Sheets + GA4 + AdMob)
│   └── README_NO_SUBIR_A_GITHUB.txt
├── 03_Marketing_Comerciantes_v2/
│   └── marketing_comerciantes_v2.zip (5 PNG S26 Ultra, 2 Reels MP4, guiones_y_captions.md)
└── 04_Antigravity_Config/
    └── antigravity_skills_custom.zip (34 skills personalizadas)
```

---

## 2. Dónde descomprimir cada proyecto en la nueva PC

Sugerencia recomendada (la misma convención de Antigravity):

1. Descomprimir `TasaVE-2.0_limpio.zip` → `C:\Users\<TU_USUARIO>\.gemini\antigravity\scratch\TasaVE-2.0\`
2. Descomprimir `TasaVE-Admin_limpio.zip` → `C:\Users\<TU_USUARIO>\.gemini\antigravity\scratch\TasaVE-Admin\`
3. Descomprimir `TasaVE_web_y_wip.zip` → `C:\Users\<TU_USUARIO>\.gemini\antigravity\scratch\TasaVE\`
   *(o clonar `https://github.com/Julcer26/TasaVE.git` directamente desde GitHub)*
4. Descomprimir `marketing_comerciantes_v2.zip` → `C:\Users\<TU_USUARIO>\Documents\TasaVE-Marketing\`
5. (Opcional) Descomprimir `antigravity_skills_custom.zip` → `C:\Users\<TU_USUARIO>\.gemini\config\skills\`

> **Nota de Android Studio:** si el nombre de usuario en Windows cambia en la nueva PC, borra `local.properties` en cada proyecto Android o deja que Android Studio lo regenere con la nueva ruta del Android SDK.

---

## 3. Estado actual de producción (referencia rápida para Antigravity)

- **Nombre comercial:** **Tasa VE** (no usar "Tasa VE 2.0" en textos públicos)
- **Package ID Android:** `com.julcer26.tasave`
- **MainActivity:** `com.julcer26.tasave.MainActivity`
- **Versión en Google Play:** `v2.0.0` (`versionCode = 23`), ya publicada en Producción
- **Web oficial:** `https://tasave.net` (publicada desde `Julcer26/TasaVE`, carpeta `docs/`, diseño Silk Wave / Titanium Phone, último commit web: `9524a7b`)
- **Política de privacidad:** `https://tasave.net/privacy-policy.html` (actualizada al `15 de diciembre de 2026`)
- **Regla de producto vigente:** las funciones/menciones de QR bancario fueron eliminadas temporalmente de app, legal y web hasta que Julio indique retomarlas.
- **GitHub repo web:** `https://github.com/Julcer26/TasaVE.git` *(OJO: al subir cambios de la web, hacer `git add docs` únicamente; nunca subir `my-upload-key.jks`, `keystore.properties` ni `google-services.json` a un repo público).*

---

## 4. IDs y servicios conectados (sin secretos)

- **Google Analytics 4 Property ID:** `565593340`
- **AdMob Publisher ID:** `pub-1192254236776922`
- **AdMob App ID:** `ca-app-pub-1192254236776922~3391721063`
- **Meta for Developers App ID (Tasa VE):** `1180632034944501` (Publicada)
- **Meta Ads Account ID:** `1477911997827703`
- **Campaña Meta activa (prueba 5 días):** `21 dic 2026` → `26 dic 2026` (Promoción de la app, carrusel de 5 imágenes S26 Ultra, botón nativo **Instalar** directo a Google Play).
- **Apps Script de Tasa VE ADMIN:** `https://script.google.com/macros/s/AKfycbzFBJrZWEONKdgMem4FF_MjowGqnD08fQYYqQ11ODJXO3O5UJIwHNyMl_mfljD9Lf0c3g/exec` *(acceso configurado como **Anyone**; requiere el `ADMIN_TOKEN` interno que ya está dentro de `apps_script_admin.gs`).*

---

## 5. Cómo crear repos PRIVADOS en GitHub para `TasaVE-2.0` y `TasaVE-Admin` (opcional)

Cuando inicies sesión con `gh auth login` en la nueva PC (o en la anterior):

```powershell
# Dentro de TasaVE-2.0 (verifica que .gitignore excluya *.jks, keystore.properties, local.properties, google-services.json y *.apk)
git init
git add .
git commit -m "Respaldo inicial Tasa VE v2.0.0 vc23"
gh repo create Julcer26/TasaVE-2.0 --private --source=. --remote=origin --push
```

---

## 6. Prompt corto para abrir Antigravity en la nueva PC

Copia y pega esto al iniciar una nueva conversación en la nueva PC:

> *"Lee el archivo `00_LEEME_ANTIGRAVITY.md` de mi carpeta de migración `TasaVE_Migracion_PC_2026`. Mis proyectos principales están en `TasaVE-2.0` (app Android v2.0.0 vc23 en producción), `TasaVE` (web `tasave.net` en `docs/`) y `TasaVE-Admin` (app Admin + `apps_script_admin.gs`). Recuerda: nunca menciones QR bancario hasta que yo lo pida, llama siempre a la app `Tasa VE`, y nunca subas `my-upload-key.jks`, `keystore.properties` ni `google-services.json` a GitHub."*
