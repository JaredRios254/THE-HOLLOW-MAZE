# Prueba de integración del sistema de interacción

## Objetivo

Esta integración incorpora un objeto temporal en la escena de desarrollo para comprobar el recorrido completo: geometría 3D, detección por rayo, selección del objetivo, indicador contextual y ejecución mediante la tecla `E`.

## Objeto de prueba

- Nombre visible: `Gabinete de prueba`.
- Identificador: `development.test-cabinet`.
- Acción disponible: `EXAMINE`.
- Distancia máxima propia: 2.5 unidades.
- Ubicación: delante de la posición inicial del jugador, en la escena provisional.
- El objeto es exclusivamente técnico y no forma parte del canon narrativo.

## Comprobación en ejecución

1. Ejecutar `mvn exec:java` desde la raíz del proyecto.
2. Al iniciar, el jugador aparece mirando hacia el gabinete.
3. La mira debe apuntar al gabinete y aparecer el indicador `[E] EXAMINAR`.
4. Pulsar `E` una vez.
5. La consola debe registrar `Interacción completada` y el mensaje del gabinete.
6. Repetir la pulsación: el contador de exámenes debe aumentar.
7. Mirar a otra dirección: el indicador debe desaparecer gradualmente.

## Límites de esta prueba

- El gabinete no es todavía un objeto definitivo del juego.
- No administra inventario ni evidencia narrativa.
- No incorpora colisión física para el movimiento del jugador; la prueba se centra en interacción por mirada.
- Los mensajes de resultado se registran en consola. Una futura interfaz de notificaciones podrá presentarlos en pantalla.

## Pruebas automatizadas

`DevelopmentTestInteractableTest` valida identidad, acción principal, distancia, permisos, resultado, rechazo de acciones no admitidas y contador de interacciones.
