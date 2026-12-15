
# THE HOLLOW MAZE

Videojuego de survival horror en primera persona,
desarrollado en Java.

## Información

- Versión: 0.1.0
- Lenguaje: Java 21
- Gestor: Maven
- Gráficos: Java2D
- Interfaz: Swing
- Pruebas: JUnit 5

## Objetivo

Desarrollar una experiencia de terror y supervivencia
basada en exploración, resolución de situaciones,
administración de recursos y narrativa ambiental.

## Ejecutar

Requisitos:
- JDK 21
- Maven

Comando:

    mvn clean compile

Ejecutar el juego:

    mvn exec:java

Ejecutar pruebas:

    mvn test

## Arquitectura

El código se organiza por responsabilidades:
- bootstrap: inicio de la aplicación.
- core: funcionamiento principal.
- graphics: renderizado.
- settings: configuración.
- ui: ventanas e interfaces.

## Estado

Versión inicial de infraestructura.

```
JUEGOS-JAVA
├─ assets
│  ├─ animations
│  ├─ art
│  │  ├─ characters
│  │  ├─ effects
│  │  ├─ environment
│  │  ├─ objects
│  │  └─ ui
│  ├─ audio
│  │  ├─ ambience
│  │  ├─ music
│  │  ├─ sfx
│  │  └─ voices
│  ├─ fonts
│  ├─ maps
│  └─ source
├─ CHANGELOG.md
├─ config
├─ docs
│  ├─ arquitecture
│  ├─ assets
│  ├─ design
│  ├─ development
│  ├─ systems
│  └─ testing
├─ pom.xml
├─ README.md
├─ src
│  ├─ main
│  │  ├─ java
│  │  │  └─ com
│  │  │     └─ hollowmaze
│  │  │        ├─ bootstrap
│  │  │        │  ├─ GameApplication.java
│  │  │        │  └─ Main.java
│  │  │        ├─ core
│  │  │        │  └─ GameLoop.java
│  │  │        ├─ entity
│  │  │        │  ├─ Player.java
│  │  │        │  └─ PlayerController.java
│  │  │        ├─ graphics
│  │  │        │  ├─ GamePanel.java
│  │  │        │  └─ GameRenderer.java
│  │  │        ├─ input
│  │  │        │  ├─ GameAction.java
│  │  │        │  └─ InputHandler.java
│  │  │        ├─ settings
│  │  │        │  └─ GameConfig.java
│  │  │        ├─ ui
│  │  │        │  └─ GameWindow.java
│  │  │        └─ world
│  │  │           └─ GameMap.java
│  │  └─ resources
│  │     └─ logback.xml
│  ├─ resources
│  └─ test
│     └─ java
│        └─ com
│           └─ hollowmaze
│              ├─ entity
│              │  ├─ PlayerControllerTest.java
│              │  └─ PlayerTest.java
│              ├─ settings
│              │  └─ GameConfigTest.java
│              └─ world
│                 └─ GameMapTest.java
└─ tools

```