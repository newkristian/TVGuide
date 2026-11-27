# TVGuide 🎬

**TVGuide** es una aplicación Android nativa para el descubrimiento, exploración y búsqueda de películas conectada en tiempo real con la API de **TMDB (The Movie Database)**.

Su diseño está inspirado en plataformas de streaming modernas, ofreciendo un catálogo organizado con carrusel de tendencias, exploración por categorías y géneros, búsqueda con *debounce* y vista detallada con enlaces a tráilers oficiales y recomendaciones.

---

## ✨ Características Principales

- **Home & Catálogo Dinámico**:
  - **Hero Carousel**: Carrusel interactivo con el Top 5 de películas en tendencia de la semana.
  - **Secciones por Categoría**: Carruseles horizontales para películas *Populares*, *En cartelera*, *Mejor valoradas* y *Próximamente*.
  - **Secciones por Género**: Acceso rápido mediante chips superiores y filas por género con tarjeta de acceso rápido *"Ver más"* integrada al final de cada carrusel.
  - **Pull-to-Refresh & Reintento por Sección**: Recarga completa deslizando hacia abajo o reintento individual en caso de fallo de red en alguna sección específica.
- **Búsqueda en Tiempo Real (`SearchScreen`)**:
  - Búsqueda de películas por título con *debounce* automático mientras el usuario escribe y ejecución inmediata desde la acción de teclado.
- **Exploración por Género (`GenreScreen`)**:
  - Vista dedicada en cuadrícula adaptativa (`LazyVerticalGrid`) con el catálogo de películas filtrado por el género seleccionado.
- **Detalle de Película (`DetailScreen`)**:
  - Cabecera inmersiva *edge-to-edge*, calificación, año de lanzamiento, duración formateada, chips de género interactivos, sinopsis, acceso directo al **tráiler oficial en YouTube**, opción para **compartir película** y carrusel de **películas similares**.
- **Tema Material 3**:
  - Paleta personalizada con soporte para modo oscuro (*Low-Glare Slate*), modo claro (*Editorial & Clean*) y Dynamic Color en Android 12+.

---

## 🛠️ Stack Tecnológico y Arquitectura

El proyecto está construido siguiendo **Clean Architecture** (`domain`, `data`, `presentation`) y el patrón **MVI (Model-View-Intent) / Unidirectional Data Flow (UDF)** en la capa de presentación:

- **Lenguaje**: [Kotlin](https://kotlinlang.org/) `2.4.10` (Coroutines & Flow / `StateFlow` / `Channel`)
- **UI**: [Jetpack Compose](https://developer.android.com/compose) (`compose-bom: 2026.02.01`) + **Material Design 3**
- **Navegación**: [Jetpack Navigation Compose](https://developer.android.com/guide/navigation/design) (`2.10.2`) con rutas tipadas (`@Serializable`)
- **Inyección de Dependencias**: [Koin](https://insert-koin.io/) (`4.2.2` - `koin-core`, `koin-android`, `koin-compose`, `koin-compose-viewmodel`)
- **Red y Serialización**:
  - [Retrofit](https://square.github.io/retrofit/) `3.0.0` + `converter-kotlinx-serialization`
  - [OkHttp](https://square.github.io/okhttp/) `5.5.1` (`Interceptor` de autenticación/idioma y `HttpLoggingInterceptor`)
  - [Kotlinx Serialization JSON](https://github.com/Kotlin/kotlinx.serialization) `1.8.0`
- **Carga de Imágenes**: [Coil 3](https://coil-kt.github.io/coil/) (`3.6.3` - `coil-compose` + `coil-network-okhttp`)

### Estructura de Capas
```text
me.kristianconk.tvguide
├── data/
│   ├── api/          # TmdbApiService y RetrofitFactory
│   ├── dto/          # DTOs serializables de TMDB
│   ├── mapper/       # Mappers de DTOs hacia modelos de dominio
│   ├── middleware/   # TmdbAuthInterceptor (Bearer Token + language=es-MX)
│   └── repository/   # Implementación de MovieRepository (MovieRepositoryImpl)
├── domain/
│   ├── model/        # Modelos puros de dominio (Movie, MovieDetail, Genre, HomeContent, etc.)
│   ├── repository/   # Contrato MovieRepository con retorno Result<T>
│   └── usecase/      # Casos de uso (GetHomeContent, GetMovieDetail, SearchMovies, etc.)
├── presentation/
│   ├── components/   # Componentes Compose reutilizables con sus @Preview
│   ├── home/         # Pantalla principal (HomeContracts, HomeViewModel, HomeScreen)
│   ├── detail/       # Detalle de película (DetailContracts, DetailViewModel, DetailScreen)
│   ├── genre/        # Películas por género (GenreContracts, GenreViewModel, GenreScreen)
│   ├── search/       # Búsqueda de películas (SearchContracts, SearchViewModel, SearchScreen)
│   ├── navigation/   # Grafo de navegación tipado (AppNavigation)
│   └── theme/        # Configuración de Material 3 (Color, Theme, Type)
└── di/
    └── KoinModules.kt # Módulos de inyección de dependencias (data, domain, presentation)
```

---

## ⚙️ Requisitos y Configuración Inicial (¡Importante!)

Para compilar y ejecutar el proyecto correctamente, **es indispensable configurar tus credenciales de TMDB** en el archivo `local.properties` en la raíz del proyecto.

### 1. Obtener Credenciales de TMDB
Crea una cuenta gratuita de desarrollador en [The Movie Database (TMDB) - Settings / API](https://www.themoviedb.org/settings/api) para obtener tu **API Key** y tu **API Read Access Token (Bearer Token)**.

### 2. Configurar `local.properties`
Abre (o crea) el archivo `local.properties` en la raíz del proyecto y añade las siguientes dos propiedades con tus llaves:

```properties
sdk.dir=/ruta/a/tu/Android/sdk

TMDB_API_KEY=tu_api_key_de_tmdb_aqui
TMDB_BEARER_TOKEN=tu_api_read_access_token_bearer_aqui
```

> ⚠️ **Nota**: El script de compilación (`app/build.gradle.kts`) lee automáticamente `TMDB_API_KEY` y `TMDB_BEARER_TOKEN` desde `local.properties` y los expone de forma segura a través de `BuildConfig` para que `TmdbAuthInterceptor` autentique todas las peticiones hacia `https://api.themoviedb.org/3/`. Si no se definen estas variables, las peticiones a la API devolverán error `401 Unauthorized`.

---

## 🚀 Compilación y Ejecución

1. Clona el repositorio y ábrelo en **Android Studio**.
2. Agrega `TMDB_API_KEY` y `TMDB_BEARER_TOKEN` en `local.properties`.
3. Sincroniza Gradle (**Sync Project with Gradle Files**) o compila desde la terminal:

```bash
# Compilar APK de Debug
./gradlew assembleDebug

# Ejecutar pruebas unitarias
./gradlew testDebugUnitTest
```

### Especificaciones de SDK
- **Min SDK**: 28 (Android 9.0)
- **Target / Compile SDK**: 37
- **Java Compatibility**: Java 11

---

## 👨‍💻 Autor

**Christian Soto**
- 📧 **Email**: [christiansoto6@gmail.com](mailto:christiansoto6@gmail.com)
- 🐙 **GitHub**: [@newkristian](https://github.com/newkristian)
- 💼 **LinkedIn**: [kristianconk](https://www.linkedin.com/in/kristianconk/)
