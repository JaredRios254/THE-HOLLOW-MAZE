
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
│  │  ├─ GESTION-DE-RECURSOS.md
│  │  └─ SISTEMA-DE-ENTRADA.md
│  ├─ assets
│  ├─ design
│  ├─ development
│  │  ├─ CORRECCIONES-COLISION-CAMARA.md
│  │  └─ CORRECCIONES-MOVIMIENTO-COLISIONES.md
│  ├─ systems
│  │  ├─ COLISIONES-Y-ATMOSFERA-BASE.md
│  │  ├─ DETECCION-ESPACIAL-EVENTOS-SONOROS.md
│  │  ├─ DETECCION-Y-SELECCION-INTERACTIVA.md
│  │  ├─ EJECUCION-DE-INTERACCIONES.md
│  │  ├─ INDICADOR-DE-INTERACCION.md
│  │  ├─ INDICADOR-DE-RUIDO-HUD.md
│  │  ├─ INTEGRACION-EVENTOS-SONOROS-DESPLAZAMIENTO.md
│  │  ├─ INTEGRACION-REGISTRO-EVENTOS-SONOROS.md
│  │  ├─ INTEGRACION-RUIDO-DESPLAZAMIENTO.md
│  │  ├─ INTEGRACION-RUIDO-EVENTOS-CONTEXTO.md
│  │  ├─ INTEGRACION-RUIDO-INTERACCIONES.md
│  │  ├─ PERCEPCION-AUDITIVA.md
│  │  ├─ PRUEBA-DE-INTEGRACION-DE-INTERACCION.md
│  │  ├─ SISTEMA-DE-INTERACCION.md
│  │  ├─ SISTEMA-DE-RESISTENCIA.md
│  │  └─ SISTEMA-DE-RUIDO.md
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
│  │  │        │  ├─ HollowMazeApplication.java
│  │  │        │  ├─ JmePrototype.java
│  │  │        │  └─ Main.java
│  │  │        ├─ core
│  │  │        │  ├─ GameContext.java
│  │  │        │  ├─ GameErrorHandler.java
│  │  │        │  ├─ GameLoop.java
│  │  │        │  └─ GameStateController.java
│  │  │        ├─ entity
│  │  │        │  ├─ creatures
│  │  │        │  │  ├─ behavior
│  │  │        │  │  │  ├─ GridOccupancy.java
│  │  │        │  │  │  ├─ GridPathfinder.java
│  │  │        │  │  │  ├─ NoiseTargetSelector.java
│  │  │        │  │  │  └─ SusurranteMovementController.java
│  │  │        │  │  └─ susurrante
│  │  │        │  │     ├─ model
│  │  │        │  │     │  ├─ PhysicalModelBuilder.java
│  │  │        │  │     │  ├─ PsychologicalModelBuilder.java
│  │  │        │  │     │  ├─ SusurranteAppearance.java
│  │  │        │  │     │  ├─ SusurranteMaterials.java
│  │  │        │  │     │  └─ SusurranteModel.java
│  │  │        │  │     ├─ Susurrante.java
│  │  │        │  │     ├─ SusurranteConfig.java
│  │  │        │  │     └─ SusurranteMovementConfig.java
│  │  │        │  ├─ player
│  │  │        │  │  ├─ PlayerCameraControl.java
│  │  │        │  │  ├─ PlayerCharacter.java
│  │  │        │  │  └─ PlayerMovementControl.java
│  │  │        │  ├─ Player.java
│  │  │        │  └─ PlayerController.java
│  │  │        ├─ graphics
│  │  │        │  ├─ GamePanel.java
│  │  │        │  └─ GameRenderer.java
│  │  │        ├─ input
│  │  │        │  ├─ CursorModeController.java
│  │  │        │  ├─ GameAction.java
│  │  │        │  ├─ GameInputHandler.java
│  │  │        │  ├─ InputAction.java
│  │  │        │  ├─ InputBindings.java
│  │  │        │  ├─ InputHandler.java
│  │  │        │  └─ MouseLookControl.java
│  │  │        ├─ resources
│  │  │        │  └─ GameAssetManager.java
│  │  │        ├─ settings
│  │  │        │  ├─ EngineConfig.java
│  │  │        │  ├─ GameConfig.java
│  │  │        │  └─ PlayerMovementConfig.java
│  │  │        ├─ systems
│  │  │        │  ├─ interaction
│  │  │        │  │  ├─ Interactable.java
│  │  │        │  │  ├─ InteractionAction.java
│  │  │        │  │  ├─ InteractionController.java
│  │  │        │  │  ├─ InteractionExecutor.java
│  │  │        │  │  ├─ InteractionNoiseProcessor.java
│  │  │        │  │  ├─ InteractionNoiseProfile.java
│  │  │        │  │  ├─ InteractionResult.java
│  │  │        │  │  ├─ InteractionSystem.java
│  │  │        │  │  └─ InteractionTarget.java
│  │  │        │  ├─ noise
│  │  │        │  │  ├─ HearingComponent.java
│  │  │        │  │  ├─ HearingProfile.java
│  │  │        │  │  ├─ MovementSoundConfig.java
│  │  │        │  │  ├─ NoiseAction.java
│  │  │        │  │  ├─ NoiseConfig.java
│  │  │        │  │  ├─ NoiseEvent.java
│  │  │        │  │  ├─ NoiseEventDetection.java
│  │  │        │  │  ├─ NoiseEventDispatcher.java
│  │  │        │  │  ├─ NoiseEventProfile.java
│  │  │        │  │  ├─ NoiseEventRegistry.java
│  │  │        │  │  ├─ NoiseEventType.java
│  │  │        │  │  ├─ NoiseLevel.java
│  │  │        │  │  ├─ NoisePerception.java
│  │  │        │  │  ├─ NoiseSource.java
│  │  │        │  │  └─ NoiseSystem.java
│  │  │        │  └─ survival
│  │  │        │     └─ stamina
│  │  │        │        ├─ StaminaConfig.java
│  │  │        │        ├─ StaminaState.java
│  │  │        │        └─ StaminaSystem.java
│  │  │        ├─ ui
│  │  │        │  ├─ GameWindow.java
│  │  │        │  └─ hud
│  │  │        │     ├─ InteractionPrompt.java
│  │  │        │     ├─ NoiseIndicator.java
│  │  │        │     └─ StaminaIndicator.java
│  │  │        └─ world
│  │  │           ├─ CollisionBox.java
│  │  │           ├─ CollisionMode.java
│  │  │           ├─ CollisionWorld.java
│  │  │           ├─ DevelopmentScene.java
│  │  │           ├─ DevelopmentSceneState.java
│  │  │           ├─ DevelopmentTestInteractable.java
│  │  │           └─ GameMap.java
│  │  └─ resources
│  │     └─ logback.xml
│  ├─ resources
│  └─ test
│     └─ java
│        └─ com
│           └─ hollowmaze
│              ├─ core
│              │  ├─ GameContextInputTest.java
│              │  ├─ GameContextResourceTest.java
│              │  ├─ GameContextTest.java
│              │  ├─ GameErrorHandlerTest.java
│              │  └─ GameStateControllerTest.java
│              ├─ entity
│              │  ├─ creatures
│              │  │  ├─ behavior
│              │  │  │  ├─ GridPathfinderTest.java
│              │  │  │  ├─ NoiseTargetSelectorTest.java
│              │  │  │  └─ SusurranteMovementControllerTest.java
│              │  │  └─ susurrante
│              │  │     └─ SusurranteConfigTest.java
│              │  ├─ player
│              │  │  ├─ PlayerCameraControlTest.java
│              │  │  ├─ PlayerCharacterTest.java
│              │  │  ├─ PlayerMovementControlTest.java
│              │  │  ├─ PlayerMovementFootstepEventTest.java
│              │  │  └─ PlayerMovementNoiseIntegrationTest.java
│              │  ├─ PlayerControllerTest.java
│              │  └─ PlayerTest.java
│              ├─ input
│              │  ├─ GameInputHandlerTest.java
│              │  ├─ InputBindingsTest.java
│              │  └─ MouseLookControlTest.java
│              ├─ resources
│              │  └─ GameAssetManagerTest.java
│              ├─ settings
│              │  ├─ EngineConfigTest.java
│              │  ├─ GameConfigTest.java
│              │  └─ PlayerMovementConfigTest.java
│              ├─ systems
│              │  ├─ interaction
│              │  │  ├─ InteractionControllerTest.java
│              │  │  ├─ InteractionExecutorTest.java
│              │  │  ├─ InteractionNoiseProcessorTest.java
│              │  │  ├─ InteractionResultTest.java
│              │  │  └─ InteractionSystemTest.java
│              │  ├─ noise
│              │  │  ├─ HearingComponentTest.java
│              │  │  ├─ HearingPipelineIntegrationTest.java
│              │  │  ├─ NoiseConfigTest.java
│              │  │  ├─ NoiseEventDetectionTest.java
│              │  │  ├─ NoiseEventDispatcherTest.java
│              │  │  ├─ NoiseEventRegistryTest.java
│              │  │  ├─ NoiseEventTest.java
│              │  │  ├─ NoiseLevelTest.java
│              │  │  ├─ NoisePerceptionTest.java
│              │  │  └─ NoiseSystemTest.java
│              │  └─ survival
│              │     └─ stamina
│              │        ├─ StaminaConfigTest.java
│              │        └─ StaminaSystemTest.java
│              ├─ ui
│              │  └─ hud
│              │     ├─ InteractionPromptTest.java
│              │     └─ NoiseIndicatorTest.java
│              └─ world
│                 ├─ CollisionWorldTest.java
│                 ├─ DevelopmentTestInteractableTest.java
│                 └─ GameMapTest.java
└─ tools

```