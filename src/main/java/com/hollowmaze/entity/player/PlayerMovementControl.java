package com.hollowmaze.entity.player;

import com.hollowmaze.input.GameInputHandler;
import com.hollowmaze.input.InputAction;
import com.hollowmaze.settings.PlayerMovementConfig;
import com.hollowmaze.systems.survival.stamina.StaminaSystem;
import com.hollowmaze.systems.noise.NoiseSource;
import com.hollowmaze.systems.noise.NoiseSystem;
import com.hollowmaze.systems.noise.NoiseEventDispatcher;
import com.hollowmaze.systems.noise.MovementSoundConfig;
import com.hollowmaze.systems.noise.NoiseEventProfile;
import com.hollowmaze.world.CollisionBox;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.math.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Controla el desplazamiento del jugador en el plano XZ.
 *
 * Las velocidades configurables usan una escala porcentual de 0 a 100.
 * La colisión se calcula contra el contorno exterior de la unión de las
 * celdas sólidas, no contra cada bloque por separado. Así se eliminan
 * esquinas artificiales entre bloques contiguos.
 *
 * También resuelve penetraciones producidas cuando una colisión dinámica,
 * como una puerta que comienza a cerrarse, aparece sobre el jugador.
 */
public final class PlayerMovementControl {

    private static final float MAX_DELTA_TIME = 0.05f;
    private static final float MAX_COLLISION_STEP = 0.025f;
    private static final float MIN_DIRECTION_LENGTH_SQUARED = 0.00000001f;
    private static final float COLLISION_EPSILON = 0.000001f;
    private static final float PENETRATION_CLEARANCE = 0.002f;
    private static final float PENETRATION_SEARCH_STEP = 0.05f;

    private final PlayerCharacter player;
    private final PlayerCameraControl cameraControl;
    private final GameInputHandler inputHandler;
    private final GameMap map;
    private final PlayerMovementConfig movementConfig;
    private final List<CollisionSegment> collisionBoundary;
    private final CollisionWorld collisionWorld;
    private final StaminaSystem staminaSystem;
    private final NoiseSystem noiseSystem;
    private final NoiseEventDispatcher noiseEventDispatcher;
    private final MovementSoundConfig movementSoundConfig;
    private float distanceSinceLastStep;
    private NoiseSource previousStepSource;

    private record CollisionSegment(float startX, float startZ,
                                    float endX, float endZ) {
    }

    public PlayerMovementControl(
            PlayerCharacter player,
            PlayerCameraControl cameraControl,
            GameInputHandler inputHandler,
            GameMap map
    ) {
        this(player, cameraControl, inputHandler, map,
                PlayerMovementConfig.defaultConfig(), new CollisionWorld());
    }

    public PlayerMovementControl(
            PlayerCharacter player,
            PlayerCameraControl cameraControl,
            GameInputHandler inputHandler,
            GameMap map,
            PlayerMovementConfig movementConfig
    ) {
        this(player, cameraControl, inputHandler, map,
                movementConfig, new CollisionWorld());
    }

    public PlayerMovementControl(
            PlayerCharacter player,
            PlayerCameraControl cameraControl,
            GameInputHandler inputHandler,
            GameMap map,
            PlayerMovementConfig movementConfig,
            CollisionWorld collisionWorld
    ) {
        this(player, cameraControl, inputHandler, map, movementConfig,
                collisionWorld, new StaminaSystem());
    }

    public PlayerMovementControl(
            PlayerCharacter player,
            PlayerCameraControl cameraControl,
            GameInputHandler inputHandler,
            GameMap map,
            PlayerMovementConfig movementConfig,
            CollisionWorld collisionWorld,
            StaminaSystem staminaSystem
    ) {
        this(player, cameraControl, inputHandler, map, movementConfig,
                collisionWorld, staminaSystem, new NoiseSystem());
    }

    public PlayerMovementControl(
            PlayerCharacter player,
            PlayerCameraControl cameraControl,
            GameInputHandler inputHandler,
            GameMap map,
            PlayerMovementConfig movementConfig,
            CollisionWorld collisionWorld,
            StaminaSystem staminaSystem,
            NoiseSystem noiseSystem
    ) {
        this(player, cameraControl, inputHandler, map, movementConfig,
                collisionWorld, staminaSystem, noiseSystem, null,
                MovementSoundConfig.defaultConfig());
    }

    public PlayerMovementControl(
            PlayerCharacter player,
            PlayerCameraControl cameraControl,
            GameInputHandler inputHandler,
            GameMap map,
            PlayerMovementConfig movementConfig,
            CollisionWorld collisionWorld,
            StaminaSystem staminaSystem,
            NoiseSystem noiseSystem,
            NoiseEventDispatcher noiseEventDispatcher,
            MovementSoundConfig movementSoundConfig
    ) {
        if (player == null || cameraControl == null
                || inputHandler == null || map == null
                || movementConfig == null || collisionWorld == null
                || staminaSystem == null || noiseSystem == null
                || movementSoundConfig == null) {
            throw new IllegalArgumentException(
                    "El personaje, la cámara, la entrada, el mapa, el mundo de colisión, la resistencia y el ruido son obligatorios."
            );
        }

        this.player = player;
        this.cameraControl = cameraControl;
        this.inputHandler = inputHandler;
        this.map = map;
        this.movementConfig = movementConfig;
        this.collisionWorld = collisionWorld;
        this.staminaSystem = staminaSystem;
        this.noiseSystem = noiseSystem;
        this.noiseEventDispatcher = noiseEventDispatcher;
        this.movementSoundConfig = movementSoundConfig;
        this.collisionBoundary = buildCollisionBoundary(map);

        Vector3f initialPosition = player.getPosition();
        if (!canOccupy(initialPosition.x, initialPosition.z)) {
            throw new IllegalArgumentException(
                    "La posición inicial del personaje no es transitable."
            );
        }
    }

    public void update(float deltaTime) {
        if (!Float.isFinite(deltaTime) || deltaTime < 0f) {
            throw new IllegalArgumentException(
                    "El tiempo de actualización no es válido."
            );
        }
        if (deltaTime == 0f) {
            return;
        }

        float dt = Math.min(deltaTime, MAX_DELTA_TIME);

        // Una puerta puede registrar su volumen sólido entre dos cuadros.
        // Resolver primero evita que el retorno por falta de input deje al
        // jugador atrapado dentro de la nueva colisión.
        resolveSolidPenetration();

        float forwardInput = getAxisInput(
                InputAction.MOVE_FORWARD,
                InputAction.MOVE_BACKWARD
        );
        float strafeInput = getAxisInput(
                InputAction.STRAFE_LEFT,
                InputAction.STRAFE_RIGHT
        );

        // El sprint solo se solicita al avanzar. La resistencia se actualiza
        // incluso cuando el personaje está quieto para permitir su recuperación.
        boolean sprintRequested = forwardInput > 0f
                && inputHandler.isPressed(InputAction.SPRINT);
        boolean sprintAllowed = sprintRequested && staminaSystem.canSprint();
        staminaSystem.update(dt, sprintRequested);

        if (forwardInput == 0f && strafeInput == 0f) {
            resetFootstepDistance();
            noiseSystem.update(dt, false);
            return;
        }

        Vector3f forward = horizontal(cameraControl.getCamera().getDirection());
        Vector3f left = horizontal(cameraControl.getCamera().getLeft());
        if (forward.lengthSquared() < MIN_DIRECTION_LENGTH_SQUARED
                || left.lengthSquared() < MIN_DIRECTION_LENGTH_SQUARED) {
            resetFootstepDistance();
            noiseSystem.update(dt, false);
            return;
        }
        forward.normalizeLocal();
        left.normalizeLocal();

        float forwardSpeed = 0f;
        if (forwardInput > 0f) {
            forwardSpeed = movementConfig.toWorldSpeed(
                    sprintAllowed
                            ? movementConfig.sprintSpeedPercent()
                            : movementConfig.forwardSpeedPercent()
            );
        } else if (forwardInput < 0f) {
            forwardSpeed = movementConfig.toWorldSpeed(
                    movementConfig.backwardSpeedPercent()
            );
        }

        float strafeSpeed = strafeInput == 0f
                ? 0f
                : movementConfig.toWorldSpeed(
                        movementConfig.strafeSpeedPercent()
                );

        Vector3f displacement = forward.mult(forwardInput * forwardSpeed * dt)
                .addLocal(left.mult(strafeInput * strafeSpeed * dt));

        // La diagonal no puede superar la velocidad del eje más rápido activo.
        float maximumSpeed = Math.max(forwardSpeed, strafeSpeed);
        float distance = displacement.length();
        float maximumDistance = maximumSpeed * dt;
        if (distance > maximumDistance && distance > 0f) {
            displacement.multLocal(maximumDistance / distance);
        }

        Vector3f previousPosition = player.getPosition();
        moveWithSubsteps(displacement.x, displacement.z);
        Vector3f currentPosition = player.getPosition();
        boolean actuallyMoved = previousPosition.distanceSquared(currentPosition)
                > MIN_DIRECTION_LENGTH_SQUARED;

        if (actuallyMoved) {
            NoiseSource source = sprintAllowed && forwardInput > 0f
                    ? NoiseSource.RUNNING
                    : NoiseSource.WALKING;
            noiseSystem.addMovementNoise(source, dt);
            emitFootsteps(source, previousPosition, currentPosition);
        } else {
            resetFootstepDistance();
        }
        noiseSystem.update(dt, actuallyMoved);
        cameraControl.update();
    }

    /**
     * Expulsa al jugador de una colisión sólida que apareció sobre él.
     * Busca puntos alrededor de las cuatro caras del rectángulo y solo acepta
     * recorridos que permanezcan libres de paredes y de las demás colisiones.
     */
    private void resolveSolidPenetration() {
        Vector3f position = player.getPosition();
        boolean relocated = false;
        int maximumAttempts = collisionWorld.getBoxes().size();

        for (int attempt = 0; attempt < maximumAttempts; attempt++) {
            CollisionBox penetratingBox = null;
            for (CollisionBox box : collisionWorld.getBoxes()) {
                if (box.overlapsCircle(position.x, position.z, player.getRadius())) {
                    penetratingBox = box;
                    break;
                }
            }

            if (penetratingBox == null) {
                break;
            }

            Vector3f escapePosition = findNearestSafeExit(position, penetratingBox);
            if (escapePosition == null) {
                // No se atraviesan paredes ni se desactiva la colisión para
                // forzar una salida cuando todos los lados están bloqueados.
                break;
            }

            position = escapePosition;
            player.setPosition(position);
            relocated = true;
        }

        if (relocated) {
            resetFootstepDistance();
            cameraControl.update();
        }
    }

    private Vector3f findNearestSafeExit(
            Vector3f origin,
            CollisionBox obstacle
    ) {
        float radius = player.getRadius() + PENETRATION_CLEARANCE;
        float minX = obstacle.centerX() - obstacle.halfWidth();
        float maxX = obstacle.centerX() + obstacle.halfWidth();
        float minZ = obstacle.centerZ() - obstacle.halfDepth();
        float maxZ = obstacle.centerZ() + obstacle.halfDepth();

        Vector3f best = null;
        float bestDistanceSquared = Float.POSITIVE_INFINITY;

        // Se muestrean las cuatro caras. Esto permite encontrar un hueco
        // lateral aunque el centro de una cara esté obstruido por una pared.
        for (float z = minZ - radius; z <= maxZ + radius + PENETRATION_SEARCH_STEP;
             z += PENETRATION_SEARCH_STEP) {
            best = chooseSafeCandidate(origin,
                    new Vector3f(minX - radius, origin.y, z), obstacle,
                    best, bestDistanceSquared);
            if (best != null) {
                bestDistanceSquared = origin.distanceSquared(best);
            }
            best = chooseSafeCandidate(origin,
                    new Vector3f(maxX + radius, origin.y, z), obstacle,
                    best, bestDistanceSquared);
            if (best != null) {
                bestDistanceSquared = origin.distanceSquared(best);
            }
        }

        for (float x = minX - radius; x <= maxX + radius + PENETRATION_SEARCH_STEP;
             x += PENETRATION_SEARCH_STEP) {
            best = chooseSafeCandidate(origin,
                    new Vector3f(x, origin.y, minZ - radius), obstacle,
                    best, bestDistanceSquared);
            if (best != null) {
                bestDistanceSquared = origin.distanceSquared(best);
            }
            best = chooseSafeCandidate(origin,
                    new Vector3f(x, origin.y, maxZ + radius), obstacle,
                    best, bestDistanceSquared);
            if (best != null) {
                bestDistanceSquared = origin.distanceSquared(best);
            }
        }
        return best;
    }

    private Vector3f chooseSafeCandidate(
            Vector3f origin,
            Vector3f candidate,
            CollisionBox obstacle,
            Vector3f currentBest,
            float currentBestDistanceSquared
    ) {
        float distanceSquared = origin.distanceSquared(candidate);
        if (distanceSquared >= currentBestDistanceSquared
                || !hasClearEscapePath(origin, candidate, obstacle.id())) {
            return currentBest;
        }
        return candidate;
    }

    /** Comprueba el recorrido ignorando únicamente la caja que invade al jugador. */
    private boolean hasClearEscapePath(
            Vector3f origin,
            Vector3f destination,
            String ignoredCollisionId
    ) {
        float deltaX = destination.x - origin.x;
        float deltaZ = destination.z - origin.z;
        float largestAxis = Math.max(Math.abs(deltaX), Math.abs(deltaZ));
        int steps = Math.max(1,
                (int) Math.ceil(largestAxis / MAX_COLLISION_STEP));

        for (int i = 1; i <= steps; i++) {
            float fraction = (float) i / steps;
            float x = origin.x + deltaX * fraction;
            float z = origin.z + deltaZ * fraction;
            if (!canOccupy(x, z, ignoredCollisionId)) {
                return false;
            }
        }
        return true;
    }

    private void resetFootstepDistance() {
        distanceSinceLastStep = 0f;
        previousStepSource = null;
    }

    /** Acumula distancia real y publica un evento al completar cada zancada. */
    private void emitFootsteps(
            NoiseSource source,
            Vector3f previousPosition,
            Vector3f currentPosition
    ) {
        if (noiseEventDispatcher == null) {
            return;
        }
        if (previousStepSource != source) {
            distanceSinceLastStep = 0f;
            previousStepSource = source;
        }
        Vector3f movement = currentPosition.subtract(previousPosition);
        float segmentDistance = movement.length();
        if (segmentDistance <= 0f) {
            return;
        }

        float stepDistance = source == NoiseSource.RUNNING
                ? movementSoundConfig.runningStepDistance()
                : movementSoundConfig.walkingStepDistance();
        NoiseEventProfile profile = source == NoiseSource.RUNNING
                ? movementSoundConfig.runningProfile()
                : movementSoundConfig.walkingProfile();

        // Coloca cada evento en el punto exacto donde se completa la distancia
        // de una pisada, incluso si el paso ocurre a mitad de una actualización.
        float distanceAlongSegment = 0f;
        while (distanceSinceLastStep + (segmentDistance - distanceAlongSegment)
                >= stepDistance) {
            float distanceToStep = stepDistance - distanceSinceLastStep;
            distanceAlongSegment += distanceToStep;
            Vector3f eventOrigin = previousPosition.add(
                    movement.mult(distanceAlongSegment / segmentDistance)
            );
            noiseEventDispatcher.publish(profile.type(), profile.intensity(),
                    profile.detectionRadius(), eventOrigin, profile.durationSeconds());
            distanceSinceLastStep = 0f;
        }
        distanceSinceLastStep += segmentDistance - distanceAlongSegment;
    }

    private Vector3f horizontal(Vector3f direction) {
        return new Vector3f(direction.x, 0f, direction.z);
    }

    private float getAxisInput(
            InputAction positiveAction,
            InputAction negativeAction
    ) {
        boolean positive = inputHandler.isPressed(positiveAction);
        boolean negative = inputHandler.isPressed(negativeAction);
        if (positive == negative) {
            return 0f;
        }
        return positive ? 1f : -1f;
    }

    /** Divide el desplazamiento para evitar atravesar paredes entre cuadros. */
    private void moveWithSubsteps(float deltaX, float deltaZ) {
        float largestAxis = Math.max(Math.abs(deltaX), Math.abs(deltaZ));
        int steps = Math.max(
                1,
                (int) Math.ceil(largestAxis / MAX_COLLISION_STEP)
        );

        float stepX = deltaX / steps;
        float stepZ = deltaZ / steps;
        Vector3f position = player.getPosition();
        float x = position.x;
        float z = position.z;

        for (int i = 0; i < steps; i++) {
            float targetX = x + stepX;
            float targetZ = z + stepZ;

            if (canOccupy(targetX, targetZ)) {
                x = targetX;
                z = targetZ;
                continue;
            }

            // Si la diagonal está bloqueada, se conserva el eje que sí puede avanzar.
            boolean canMoveX = canOccupy(targetX, z);
            boolean canMoveZ = canOccupy(x, targetZ);

            if (canMoveX && canMoveZ) {
                // Se prueban ambos órdenes para no favorecer siempre el mismo eje.
                float xThenZProgress = stepX * stepX;
                float zThenXProgress = stepZ * stepZ;
                if (xThenZProgress >= zThenXProgress) {
                    x = targetX;
                    if (canOccupy(x, targetZ)) {
                        z = targetZ;
                    }
                } else {
                    z = targetZ;
                    if (canOccupy(targetX, z)) {
                        x = targetX;
                    }
                }
            } else if (canMoveX) {
                x = targetX;
            } else if (canMoveZ) {
                z = targetZ;
            }
        }

        player.setPosition(new Vector3f(x, position.y, z));
    }

    /**
     * Construye únicamente los lados expuestos de las celdas sólidas.
     * Las caras compartidas entre dos celdas bloqueadas no se consideran
     * esquinas ni obstáculos independientes.
     */
    private List<CollisionSegment> buildCollisionBoundary(GameMap sourceMap) {
        List<CollisionSegment> segments = new ArrayList<>();

        for (int z = 0; z < sourceMap.getHeight(); z++) {
            for (int x = 0; x < sourceMap.getWidth(); x++) {
                if (sourceMap.getTile(x, z) != '#') {
                    continue;
                }

                if (isWalkableTile(sourceMap, x - 1, z)) {
                    segments.add(new CollisionSegment(x, z, x, z + 1f));
                }
                if (isWalkableTile(sourceMap, x + 1, z)) {
                    segments.add(new CollisionSegment(x + 1f, z, x + 1f, z + 1f));
                }
                if (isWalkableTile(sourceMap, x, z - 1)) {
                    segments.add(new CollisionSegment(x, z, x + 1f, z));
                }
                if (isWalkableTile(sourceMap, x, z + 1)) {
                    segments.add(new CollisionSegment(x, z + 1f, x + 1f, z + 1f));
                }
            }
        }
        return List.copyOf(segments);
    }

    private boolean isWalkableTile(GameMap sourceMap, int x, int z) {
        return sourceMap.isWalkable(x + 0.5, z + 0.5);
    }

    /** Comprueba la separación del círculo del jugador respecto al contorno sólido. */
    private boolean canOccupy(float x, float z) {
        return canOccupy(x, z, null);
    }

    /**
     * Variante utilizada durante la evacuación: omite solo la colisión dinámica
     * que contiene actualmente al jugador; todas las demás siguen bloqueando.
     */
    private boolean canOccupy(
            float x,
            float z,
            String ignoredCollisionId
    ) {
        float radius = player.getRadius();

        if (x - radius < 0f || z - radius < 0f
                || x + radius > map.getWidth()
                || z + radius > map.getHeight()
                || !map.isWalkable(x, z)) {
            return false;
        }

        for (CollisionBox box : collisionWorld.getBoxes()) {
            if (ignoredCollisionId != null
                    && ignoredCollisionId.equals(box.id())) {
                continue;
            }
            if (box.overlapsCircle(x, z, radius)) {
                return false;
            }
        }

        float radiusSquared = radius * radius;
        float minX = x - radius;
        float maxX = x + radius;
        float minZ = z - radius;
        float maxZ = z + radius;

        for (CollisionSegment segment : collisionBoundary) {
            float segmentMinX = Math.min(segment.startX(), segment.endX());
            float segmentMaxX = Math.max(segment.startX(), segment.endX());
            float segmentMinZ = Math.min(segment.startZ(), segment.endZ());
            float segmentMaxZ = Math.max(segment.startZ(), segment.endZ());

            if (segmentMaxX < minX || segmentMinX > maxX
                    || segmentMaxZ < minZ || segmentMinZ > maxZ) {
                continue;
            }

            float segmentX = segment.endX() - segment.startX();
            float segmentZ = segment.endZ() - segment.startZ();
            float lengthSquared = segmentX * segmentX + segmentZ * segmentZ;
            float projection = ((x - segment.startX()) * segmentX
                    + (z - segment.startZ()) * segmentZ) / lengthSquared;
            projection = Math.max(0f, Math.min(1f, projection));

            float closestX = segment.startX() + projection * segmentX;
            float closestZ = segment.startZ() + projection * segmentZ;
            float dx = x - closestX;
            float dz = z - closestZ;
            float distanceSquared = dx * dx + dz * dz;

            if (distanceSquared + COLLISION_EPSILON < radiusSquared) {
                return false;
            }
        }
        return true;
    }

    public CollisionWorld getCollisionWorld() {
        return collisionWorld;
    }

    public StaminaSystem getStaminaSystem() {
        return staminaSystem;
    }

    public NoiseSystem getNoiseSystem() {
        return noiseSystem;
    }

    public float getMovementSpeed() {
        return getForwardSpeed();
    }

    public float getForwardSpeed() {
        return movementConfig.toWorldSpeed(movementConfig.forwardSpeedPercent());
    }

    public float getSprintSpeed() {
        return movementConfig.toWorldSpeed(movementConfig.sprintSpeedPercent());
    }

    public float getBackwardSpeed() {
        return movementConfig.toWorldSpeed(movementConfig.backwardSpeedPercent());
    }

    public float getStrafeSpeed() {
        return movementConfig.toWorldSpeed(movementConfig.strafeSpeedPercent());
    }

    public float getForwardSpeedPercent() {
        return movementConfig.forwardSpeedPercent();
    }

    public float getSprintSpeedPercent() {
        return movementConfig.sprintSpeedPercent();
    }

    public float getBackwardSpeedPercent() {
        return movementConfig.backwardSpeedPercent();
    }

    public float getStrafeSpeedPercent() {
        return movementConfig.strafeSpeedPercent();
    }
}
