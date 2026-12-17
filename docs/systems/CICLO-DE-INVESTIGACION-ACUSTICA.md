
# Ciclo de investigación acústica — El Susurrante

## Objetivo

Implementar el ciclo de investigación de sonidos de El Susurrante,
manteniendo independientes la percepción auditiva, la selección
de objetivos, la navegación y el comportamiento.

## Arquitectura

- HearingComponent: detecta eventos acústicos audibles.
- NoiseTargetSelector: selecciona el evento audible más cercano.
- GridPathfinder: calcula rutas mediante A*.
- SusurranteMovementController: ejecuta el desplazamiento y comprueba colisiones.
- SusurranteBehaviorController: administra el ciclo de investigación.
- Susurrante: integra los componentes de la entidad.

## Estados

### LISTENING

La entidad permanece escuchando y espera un objetivo acústico.

### MOVING_TO_SOUND

La entidad se desplaza hacia el origen del evento seleccionado.

Un sonido más cercano puede sustituir el objetivo actual.

### INVESTIGATING

La entidad permanece en la zona durante el intervalo configurado.

El valor inicial de desarrollo es de 3 segundos.

Durante este estado sigue escuchando nuevos eventos.

## Eventos investigados

Cada evento se identifica mediante su ID.

Cuando una investigación termina, el selector registra el ID
como investigado y evita seleccionarlo nuevamente.

El historial pertenece a la instancia de NoiseTargetSelector.

## Fallos de navegación

Si el destino no tiene una ruta válida o el desplazamiento
queda bloqueado, el evento se da por atendido para evitar
intentos repetidos sobre el mismo objetivo.

## Límites de esta etapa

Todavía no se implementan:

- Persecución visual.
- Ataques.
- Apertura de puertas.
- Animaciones de investigación.
- Reacciones corporales.
- Cambios de velocidad por distancia.
- Comportamiento de otras entidades.

## Parámetros provisionales

- Duración de investigación: 3 segundos.
- Velocidad de desplazamiento: 1.8 unidades/segundo.
- Radio de colisión: 0.30 unidades.
- Tolerancia de llegada: 0.10 unidades.
- Paso máximo de movimiento: 0.025 unidades.

Los parámetros físicos permanecen bajo SusurranteMovementConfig.
La duración de investigación pertenece a SusurranteBehaviorConfig.
