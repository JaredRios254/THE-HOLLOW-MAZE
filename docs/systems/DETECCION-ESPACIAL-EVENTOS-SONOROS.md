# Detección espacial de eventos sonoros — Parte 4.4

## Objetivo

Incorporar una comprobación geométrica reutilizable para determinar si el radio
configurado de un `NoiseEvent` alcanza una posición del mundo. Esto permite
probar los radios sin necesitar todavía entidades ni inteligencia artificial.

## API

`NoiseEventDetection.isWithinDetectionRadius(event, listenerPosition)`

- Devuelve `true` si la posición está dentro o exactamente en el límite del radio.
- Utiliza distancia euclidiana tridimensional (X, Y, Z).
- Devuelve `false` si la posición queda fuera del radio.

`NoiseEventDetection.findDetectableEvents(events, listenerPosition)`

- Filtra una colección conservando el orden de los eventos.
- Devuelve una lista inmutable.

## Alcance y límites

Esta etapa solo responde una pregunta geométrica: ¿la posición está dentro del
radio declarado por el evento? No determina si una entidad tiene oído, si está
atenta, si reconoce el sonido o si decide investigar.

Todavía no contempla:

- Paredes, puertas cerradas ni oclusión acústica.
- Materiales, absorción o propagación por superficies.
- Atenuación gradual por distancia o intensidad mínima de audición.
- Diferencias de percepción entre tipos de entidades.
- Reacciones, búsqueda del origen o persecución.

El radio sigue siendo un dato configurado por cada emisor. Esta utilidad no
inventa ni modifica radios. La futura percepción de entidades podrá combinar
esta comprobación con sus propias capacidades y reglas.

## Pruebas

Se cubren posiciones interiores, límite exacto, exterior, distancia 3D,
filtrado de varios eventos, inmutabilidad y entradas inválidas.
