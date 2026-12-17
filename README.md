<div align="center">

# 🎬 CineVerse Compose

**App Android de películas y series sobre la API de [TMDB](https://www.themoviedb.org/), con Jetpack Compose, Clean Architecture y modularización por capas y features.**

[![CI](https://github.com/Caglos12/CineVerseCompose/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/Caglos12/CineVerseCompose/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.12.00-4285F4?logo=jetpackcompose&logoColor=white)
![AGP](https://img.shields.io/badge/AGP-9.5.3-3DDC84?logo=android&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-27-blue)
![compileSdk](https://img.shields.io/badge/compileSdk-37.1-blue)

</div>

---

## 📖 Tabla de contenido

- [Descripción](#-descripción)
- [Funcionalidades](#-funcionalidades)
- [Stack tecnológico](#-stack-tecnológico)
- [Arquitectura](#-arquitectura)
- [Estructura del proyecto](#-estructura-del-proyecto)
- [Puesta en marcha](#-puesta-en-marcha)
- [Flujo de ramas](#-flujo-de-ramas)
- [CI/CD](#-cicd)
- [Seguridad](#-seguridad)
- [Roadmap](#-roadmap)
- [Autor](#-autor)

---

## 📝 Descripción

**CineVerse** es un cliente de TMDB para explorar películas y series: catálogos con filtros, búsqueda, detalle completo (reparto, director, guionista, reseñas, tráiler y plataformas), detalle de actores y una sección de **favoritos guardados localmente** que funciona sin conexión.

El proyecto se construye **por fases**. Cada fase deja la app compilando y mostrando algo nuevo en pantalla, y queda congelada en su propia rama (`fase-XX-*`) y tag (`vX.Y.Z-faseN`).

---

## ✨ Funcionalidades

| Sección | Qué incluye |
|---|---|
| **Películas** | Cuadrícula de pósters en 3 columnas, búsqueda y filtros: *Populares*, *En cartelera*, *Próximamente* y *Mejor valoradas*. Botón de favorito en cada póster. |
| **Series** | Igual que Películas, con filtros propios: *Populares*, *Al aire hoy*, *En emisión* y *Mejor valoradas*. |
| **Detalle** | Título, sinopsis, géneros, calificación, director, guionista, reparto principal, palabras clave, reseñas (avisa si no hay), tráiler de YouTube y plataformas donde verla. |
| **Actor** | Biografía, "conocido por" y filmografía con el personaje interpretado. |
| **Favoritos** | Se guardan en **Room**. La lista y su detalle se leen sólo de la base local y funcionan sin internet. |
| **Offline** | Caché local de catálogos y detalles, aviso de "sin conexión" y reintento automático al recuperar la red. |
| **UI** | Material 3, navegación adaptativa, barra de navegación con efecto *glass* (Haze), *shared element transitions*, *shimmer*, Lottie y splash animado. |

---

## 🧰 Stack tecnológico

| Área | Librerías |
|---|---|
| **Lenguaje y build** | Kotlin 2.3 · AGP 9.5 (Kotlin integrado) · Gradle 9.7 · Version Catalog · Convention Plugins (`build-logic`) · KSP |
| **UI** | Jetpack Compose · Material 3 · Material 3 Adaptive Navigation Suite · Haze · Lottie Compose · Coil 3 · Core SplashScreen |
| **Arquitectura** | MVVM · Clean Architecture · Navigation Compose *type-safe* · Lifecycle / ViewModel |
| **Inyección de dependencias** | Dagger Hilt · Hilt WorkManager |
| **Red** | Retrofit 2 · OkHttp 4 · Kotlinx Serialization |
| **Datos** | Room · Paging 3 + `RemoteMediator` · WorkManager |
| **Asincronía** | Kotlin Coroutines · Flow (`StateFlow` para estado, `Channel` para eventos de una sola vez) |
| **Multimedia** | android-youtube-player |
| **Calidad** | JUnit · kotlinx-coroutines-test · Android Lint · GitHub Actions |

---

## 🏛 Arquitectura

```mermaid
flowchart TD
    subgraph Presentación
        F["feature:*<br/>(Screens + ViewModels)"]
        UI["core:ui<br/>(componentes compartidos)"]
        DS["core:designsystem<br/>(tema, íconos, componentes base)"]
    end
    subgraph Dominio
        D["core:domain<br/>(casos de uso + interfaces de repositorio)"]
        M["core:model<br/>(modelos puros)"]
    end
    subgraph Datos
        DATA["core:data<br/>(repositorios offline-first, WorkManager)"]
        NET["core:network<br/>(Retrofit, interceptores, safeApiCall)"]
        DB["core:database<br/>(Room)"]
    end
    C["core:common<br/>(AppResult, errores, dispatchers)"]

    APP["app"] --> F
    F --> UI --> DS
    F --> D
    D --> M
    DATA --> D
    DATA --> NET
    DATA --> DB
    NET --> C
    D --> C
```

**Reglas principales**

- Las features **no se conocen entre sí**. La navegación entre ellas se arma en `app`.
- `core:domain` es **Kotlin puro**, sin Android: define *qué* se hace. `core:data` decide *cómo* se hace.
- **Manejo de errores tipado** sin `try/catch` repartidos ni `kotlin.Result`:
    - `AppResult<D, E>` (`Success` / `Error`) con errores de dominio: `NoInternet`, `Unauthorized`, `RateLimited`, `ServerError` y `Unknown`.
    - Todo pasa por un `safeApiCall` centralizado.
    - Los errores que persisten van en el `UiState` (pantalla con *Reintentar*). Los avisos de una sola vez (Snackbar) van por un `Channel` expuesto como `Flow`.
- **Offline-first**: la red refresca la base local y la UI observa la base local.

---

## 📁 Estructura del proyecto

```text
CineVerseCompose/
├── app/                      # Punto de entrada: Activity, navegación, Application, splash
├── build-logic/              # Convention plugins: configuración compartida de Gradle
│   └── convention/
│       └── src/main/kotlin/
│           ├── AndroidApplicationConventionPlugin.kt
│           ├── AndroidLibraryConventionPlugin.kt
│           ├── AndroidComposeConventionPlugin.kt
│           ├── AndroidFeatureConventionPlugin.kt
│           ├── AndroidRoomConventionPlugin.kt
│           ├── HiltConventionPlugin.kt
│           ├── JvmLibraryConventionPlugin.kt
│           └── com/example/cineversecompose/buildlogic/
│               ├── KotlinAndroid.kt        # compileSdk, minSdk, Java/JVM target
│               └── ProjectExtensions.kt    # AppConfig + acceso al catálogo "libs"
├── core/
│   ├── common/               # AppResult, DataError, qualifiers de dispatchers      (JVM)
│   ├── model/                # Modelos de dominio: MediaItem, MediaDetail, Person… (JVM)
│   ├── domain/               # Casos de uso e interfaces de repositorio             (JVM)
│   ├── network/              # TMDB API, interceptores Auth/Language, safeApiCall
│   ├── database/             # Room: entidades, DAOs, base de datos
│   ├── data/                 # Repositorios offline-first, sincronización con WorkManager
│   ├── designsystem/         # Tema, colores, tipografía, íconos, shimmer, Haze, Lottie
│   └── ui/                   # Componentes compartidos: pósters, estados, catálogo base
├── feature/
│   ├── movies/               # Catálogo de películas
│   ├── tvshows/              # Catálogo de series
│   ├── detail/               # Detalle de película / serie
│   ├── person/               # Detalle de actor
│   └── favorites/            # Favoritos (Room)
├── gradle/
│   ├── libs.versions.toml    # Única fuente de versiones
│   └── wrapper/
└── .github/workflows/        # CI/CD
```

### ¿Qué son los *convention plugins*?

En vez de repetir `compileSdk`, `minSdk`, Java y la configuración de Compose en cada módulo, `build-logic` lo define **una sola vez**. Cada módulo sólo declara qué es:

```kotlin
plugins {
    alias(libs.plugins.cineverse.android.library)
    alias(libs.plugins.cineverse.android.compose)
}
```

| Plugin | Aplica |
|---|---|
| `cineverse.android.application` | `com.android.application` · SDKs · Java 11 · targetSdk |
| `cineverse.android.library` | `com.android.library` · SDKs · Java 11 · JUnit |
| `cineverse.android.compose` | Compose Compiler · BOM · herramientas de *Preview* |
| `cineverse.android.feature` | Library + Compose + Hilt + dependencias comunes de una feature |
| `cineverse.android.room` | Room + KSP + exportación de esquemas |
| `cineverse.hilt` | Hilt + KSP |
| `cineverse.jvm.library` | Módulo Kotlin puro (sin Android) |

> **Regla:** `compileSdk`, `minSdk`, `targetSdk` y la versión de Java se cambian **sólo** en `AppConfig`. Si se repiten en el `build.gradle.kts` de un módulo, ese valor reemplaza al del plugin.

---

## 🚀 Puesta en marcha

### Requisitos

- Android Studio con soporte para **AGP 9.5**
- **JDK 21** (el JBR que trae Android Studio sirve)
- Plataforma **Android API 37.1** instalada desde el SDK Manager

### Pasos

1. Clona el repositorio:

   ```bash
   git clone https://github.com/Caglos12/CineVerseCompose.git
   cd CineVerseCompose
   git switch develop
   ```

2. Consigue un **API Read Access Token** en [themoviedb.org/settings/api](https://www.themoviedb.org/settings/api) y agrégalo a `local.properties` (este archivo **no** se versiona):

   ```properties
   TMDB_ACCESS_TOKEN=eyJhbGciOiJIUzI1NiJ9...
   ```

3. Abre el proyecto en Android Studio, sincroniza Gradle y ejecuta la configuración `app`.

### Comandos útiles

```bash
./gradlew assembleDebug          # APK debug
./gradlew testDebugUnitTest      # Pruebas unitarias
./gradlew lintDebug              # Análisis estático
./gradlew assembleRelease        # APK release (R8 activado)
```

---

## 🌿 Flujo de ramas

```mermaid
gitGraph
    commit id: "Fase 1"
    branch develop
    checkout develop
    branch feature/fase-2-tmdb
    commit id: "network"
    commit id: "pantalla TMDB"
    checkout develop
    merge feature/fase-2-tmdb
    branch qas
    checkout qas
    commit id: "build QA"
    checkout main
    merge qas tag: "v0.2.0"
```

| Rama | Uso | Se actualiza desde |
|---|---|---|
| `develop` | **Rama por defecto.** Integración del trabajo diario. | `feature/*`, `fix/*` (Pull Request) |
| `qas` | Versión candidata para pruebas. Genera un APK de QA. | `develop` (Pull Request) |
| `main` | Producción. Cada merge publica un *GitHub Release*. | `qas` (Pull Request) |
| `feature/*`, `fix/*` | Trabajo puntual. Se crean desde `develop`. | — |
| `fase-XX-*` | **Congeladas.** Instantánea de cada fase del proyecto. | Nunca se modifican |

**Convención de commits** ([Conventional Commits](https://www.conventionalcommits.org/es/)):
`feat:`, `fix:`, `refactor:`, `docs:`, `build:`, `ci:`, `test:`.

---

## ⚙️ CI/CD

| Workflow | Se dispara con | Qué hace |
|---|---|---|
| [`ci.yml`](.github/workflows/ci.yml) | Pull Request a `develop`, `qas` o `main`; *push* a `develop` | Valida el Gradle Wrapper y corre Lint, las pruebas unitarias y `assembleDebug`. Sube los reportes y el APK debug. |
| [`cd.yml`](.github/workflows/cd.yml) | *Push* a `qas` o `main` | **qas:** APK release firmado como artefacto. **main:** APK + AAB y un *GitHub Release*. |

### Secrets del repositorio

*Settings › Secrets and variables › Actions*

| Secret | Uso |
|---|---|
| `TMDB_ACCESS_TOKEN` | Token de TMDB para compilar (desde la Fase 2) |
| `SIGNING_KEYSTORE_BASE64` | Keystore de firma en Base64 |
| `SIGNING_KEYSTORE_PASSWORD` | Contraseña del keystore |
| `SIGNING_KEY_ALIAS` | Alias de la llave |
| `SIGNING_KEY_PASSWORD` | Contraseña de la llave |

> Si los secrets de firma no existen, el release se firma con la llave *debug*. Así el APK se puede instalar para pruebas, pero **no** sirve para Google Play.

---

## 🔐 Seguridad

- **El token nunca se versiona:** vive en `local.properties` o en GitHub Secrets. Sólo `core:network` lo recibe por `BuildConfig`.
- **El header `Authorization` sólo se envía a `api.themoviedb.org`.**
- **El logging HTTP existe sólo en debug** (`debugImplementation`) y oculta el header `Authorization`.
- **Sin tráfico HTTP en claro:** se controla con `network_security_config`. Las CAs de usuario sólo se aceptan en debug.
- **Los datos locales no salen del dispositivo:** `allowBackup="false"` + `data_extraction_rules`.
- **R8 activado en release:** ofusca el código y elimina los `Log.v/d/i`.
- **Para producción** se recomienda poner un **BFF/proxy** delante de TMDB: cualquier token embebido en una app se puede extraer.

---

## 🗺 Roadmap

| Fase | Contenido | Estado |
|---|---|---|
| 1 | Version Catalog, `build-logic`, `core:designsystem` | ✅ `v0.1.0-fase1` |
| 2 | `core:common`, `core:model`, `core:network` + Hilt: conexión con TMDB | ✅ `v0.2.0-fase2` |
| 3 | `core:domain`, `core:database`, `core:data`, `core:ui`, `feature:movies`: catálogo con Paging 3 + `RemoteMediator`, Room, filtros y búsqueda | ✅ `v0.3.0-fase3` |
| 4 | Navegación *type-safe*, `feature:detail` (tráiler y plataformas incluidos), *shared elements* | ` ✅ v0.4.0-fase4`|
| 5 | `feature:person`: biografía, "conocido por" y filmografía | ` ✅ v0.5.0-fase5` |
| 6 | `feature:favorites` con Room + WorkManager | ` ✅ v0.6.0-fase6` |
| 7 | `feature:tvshows` | 🚧 En progreso |
| 8 | Navegación adaptativa, Haze, aviso sin conexión | ⏳ |
| 9 | Splash animado, Lottie, endurecimiento de seguridad y R8 | ⏳ |
---

## 👤 Autor

**Carlos Juárez Campos** · Desarrollador Full Stack (Web + Android)
GitHub: [@Caglos12](https://github.com/Caglos12)

---

<sub>Este producto usa la API de TMDB, pero TMDB no lo respalda ni lo certifica.</sub>