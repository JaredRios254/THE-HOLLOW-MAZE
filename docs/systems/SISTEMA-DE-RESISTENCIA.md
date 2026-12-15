# Sistema de resistencia

## Parámetros actuales

- Resistencia máxima: 100 puntos.
- Consumo de sprint: 5 puntos por segundo.
- Duración máxima de sprint continuo desde 100: 20 segundos.
- Recuperación natural normal: 10 puntos por segundo.
- Recuperación después del agotamiento: 5 puntos por segundo.
- Retraso después de detener voluntariamente el sprint: 0.75 segundos.

## Reglas de funcionamiento

1. El sprint puede utilizarse con cualquier cantidad de resistencia superior a cero, siempre que el jugador no esté bajo bloqueo por agotamiento.
2. Mientras el sprint consume resistencia, no existe regeneración natural.
3. Al detener voluntariamente el sprint antes de llegar a cero, se espera 0.75 segundos y después se recupera a 10 puntos por segundo.
4. Si la resistencia llega a cero, se activa el estado de agotamiento.
5. Durante el agotamiento, la recuperación natural es de 5 puntos por segundo.
6. Después de agotarse, el sprint permanece bloqueado hasta recuperar los 100 puntos.
7. El indicador visual representa los valores fraccionarios de manera continua; no aplica saltos de diez puntos.
8. Los objetos especiales podrán restaurar resistencia incluso durante el sprint. La API `restore` existe para esa futura integración; el consumo natural y la regeneración natural siguen siendo excluyentes.

## Arquitectura

`StaminaSystem` contiene las reglas y los valores del recurso. `StaminaConfig` concentra los parámetros. `StaminaIndicator` únicamente representa el porcentaje y el estado visual; no modifica la resistencia.

## Indicador HUD

- Ubicación provisional: esquina inferior izquierda.
- Apariencia base: barra discreta gris verdosa y etiqueta RESISTENCIA.
- Agotamiento: barra roja con parpadeo.
- La recuperación se dibuja de forma continua a partir del valor fraccionario del sistema.

## Pruebas

Las pruebas cubren consumo, duración máxima, ausencia de regeneración durante sprint, retraso voluntario, recuperación normal, agotamiento, recuperación lenta, bloqueo hasta 100, restauración por objeto y reinicio.
