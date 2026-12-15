
package com.hollowmaze.entity;

import com.hollowmaze.world.GameMap;

public final class Player {

    private static final double COLLISION_RADIUS = 0.18;

    private double x;
    private double y;
    private double angle;

    public Player(double x, double y, double angle) {
        if (!Double.isFinite(x) || !Double.isFinite(y) ||
            !Double.isFinite(angle)) {
            throw new IllegalArgumentException("La posición y el ángulo deben ser finitos");
        }

        this.x = x;
        this.y = y;
        this.angle = normalizeAngle(angle);
    }

    public void move(double deltaX, double deltaY, GameMap map) {
        if (!Double.isFinite(deltaX) || !Double.isFinite(deltaY)) {
            throw new IllegalArgumentException("El desplazamiento debe ser finito");
        }

        if (map == null) {
            throw new IllegalArgumentException("El mapa no puede ser null");
        }

        double nextX = x + deltaX;
        double nextY = y + deltaY;

        if (canOccupy(nextX, y, map)) {
            x = nextX;
        }

        if (canOccupy(x, nextY, map)) {
            y = nextY;
        }
    }

    private boolean canOccupy(double candidateX, double candidateY, GameMap map) {
        double r = COLLISION_RADIUS;

        return map.isWalkable(candidateX - r, candidateY - r)
            && map.isWalkable(candidateX + r, candidateY - r)
            && map.isWalkable(candidateX - r, candidateY + r)
            && map.isWalkable(candidateX + r, candidateY + r);
    }

    public void rotate(double deltaAngle) {
        if (!Double.isFinite(deltaAngle)) {
            throw new IllegalArgumentException("El giro debe ser finito");
        }

        angle = normalizeAngle(angle + deltaAngle);
    }

    private double normalizeAngle(double value) {
        double fullRotation = Math.PI * 2;
        return ((value % fullRotation) + fullRotation) % fullRotation;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getAngle() {
        return angle;
    }

    public double getCollisionRadius() {
        return COLLISION_RADIUS;
    }
}
