# 🕵️ Documentación del Proyecto: Error en el Sistema (ServerFail)

Este documento detalla la arquitectura, el diseño y la lógica del juego **Error en el Sistema**, un juego de deducción social tipo "Hotseat" (un solo dispositivo) ambientado en un entorno de ciberseguridad.

---

## 1. Resumen del Proyecto
**Error en el Sistema** es un juego interactivo donde un equipo de jugadores debe identificar a un culpable entre 12 sospechosos. El juego se divide en dos roles principales: el **Testigo** (quien conoce la identidad del culpable) y los **Detectives** (quienes deben deducir la identidad mediante pistas).

- **Estética**: Cyber-Noir / Hacker (Negros profundos y verde neón).
- **Plataforma**: Android (Jetpack Compose).
- **Modo de juego**: Hotseat (se pasa el móvil entre jugadores).

---

## 2. Arquitectura Técnica
El proyecto sigue el patrón de diseño **MVVM (Model-View-ViewModel)** para garantizar una separación clara entre la lógica de negocio y la interfaz de usuario.

### Estructura de Carpetas (app/src/main/java/com/serverfail/game/)
- **`data/`**: Modelos de datos y definiciones de estado.
- **`logic/`**: Clases de gestión (Managers) que contienen la lógica pura del juego y sonidos.
- **`ui/`**: 
    - **`screens/`**: Pantallas completas del juego.
    - **`components/`**: Elementos visuales reutilizables.
    - **`theme/`**: Configuración de colores, tipografía y estilo visual.

---

## 3. Capa de Datos (`Models.kt`)
Define las entidades fundamentales del juego:
- **`Character`**: Representa a un sospechoso (ID, nombre, imagen, rasgos de personalidad, hábitos).
- **`Question`**: Representa las pistas disponibles en el mazo.
- **`GamePhase`**: Enum que gestiona el flujo del juego (`START_MENU`, `RULES_SCREEN`, `TESTIGO_REVEAL`, etc.).
- **`GameState`**: Clase de datos inmutable que contiene el estado actual de la partida (culpable, cartas eliminadas, cronómetro, contador de preguntas).

---

## 4. Capa de Lógica (`logic/`)

### `GameManager.kt`
Es el cerebro del juego. Se encarga de:
- Cargar datos desde los archivos JSON (`assets/`).
- Barajar estrictamente las preguntas en cada nueva partida.
- Seleccionar al culpable de forma aleatoria.
- Gestionar la eliminación de sospechosos y verificar condiciones de victoria/derrota.
- Controlar el cronómetro de la partida.

### `SoundManager.kt`
Gestiona la experiencia auditiva mediante un enfoque mixto:
- **`MediaPlayer`**: Usado para el sonido `open` (Intro) para asegurar una reproducción inmediata al abrir la app.
- **`SoundPool`**: Usado para efectos cortos (`click`, `eliminate`, `victory`, `defeat`) cargados en RAM para una respuesta táctil instantánea (sin lag).

---

## 5. Interfaz de Usuario (`ui/`)

### Pantallas (`screens/GameScreen.kt`)
1.  **`StartGameScreen`**: Menú principal con logo animado (efecto pulso) y sonido de bienvenida.
2.  **`RulesScreen`**: Explicación detallada de la dinámica del juego.
3.  **`WitnessRevealScreen`**: Fase secreta donde el testigo ve al culpable. El culpable tiene animaciones de **levitación (flotación)** y un **aura pulsante verde**.
4.  **`WitnessAnswerScreen`**: Pantalla donde el testigo responde SÍ/NO a una pregunta aleatoria.
5.  **`DetectiveEliminationScreen`**: La "Pizarra de Investigación". 
    - **Fondo**: Imagen personalizada (`pizarra_fondo`).
    - **Interacción**: Cartas gigantes (280x420dp) que hacen **zoom y se elevan** al ser seleccionadas.
    - **Detalle**: Tachuelas plateadas en la esquina de cada carta activa.
6.  **`VictoryScreen`**: Muestra estadísticas finales (Tiempo total y número de preguntas).
7.  **`DefeatScreen`**: Pantalla roja de fallo del sistema.

### Componentes (`components/`)
- **`CharacterCard`**: El elemento visual más importante. Gestiona la visualización de las imágenes de los personajes (`personaje_1.png`, etc.) y el estado de "Eliminado" con una superposición de texto roja.

---

## 6. Recursos y Assets

### Imágenes (`res/drawable/`)
- **`app_logo.png`**: El logo principal de la aplicación.
- **`personaje_1.png` a `personaje_12.png`**: Ilustraciones de los sospechosos.
- **`pizarra_fondo.jpg`**: Textura de corcho para la fase de detectives.

### Sonidos (`res/raw/`)
- `open.mp3`: Intro.
- `click.mp3`: Interacción botones.
- `eliminate.mp3`: Descarte de sospechoso.
- `victory.mp3`: Éxito.
- `defeat.mp3`: Fracaso.

### Datos (`assets/`)
- **`characters_data.json`**: Contiene la biografía y rasgos de los 12 personajes.
- **`questions_data.json`**: Mazo de 50 preguntas únicas sobre seguridad y hábitos de oficina.

---

## 7. Flujo de Juego (Loop Principal)
1.  El usuario pulsa **"Comenzar"** (suena `open.mp3`).
2.  Se presentan las **Reglas**.
3.  El **Testigo** toma el móvil, identifica al culpable (animación flotante) y responde una pregunta.
4.  Los **Detectives** reciben el móvil, ven la pregunta y la respuesta, y seleccionan a quién **Descartar**.
5.  Para pasar de ronda, es obligatorio descartar al menos a un sospechoso.
6.  El juego termina si el culpable es descartado (**Derrota**) o si es el único que queda en la pizarra (**Victoria**).

---

## 8. Configuración de Estilo (`theme/`)
- **`Color.kt`**: Define la paleta **Cyber-Noir** con `AppBackground` (Negro), `Accent` (Verde Neón) y `Culprit` (Rojo).
- **`Type.kt`**: Configura `AppTypography` para asegurar que los textos técnicos se vean modernos y legibles.
