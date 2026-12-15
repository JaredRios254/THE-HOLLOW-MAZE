
package com.hollowmaze.world;

import java.util.Objects;

public final class GameMap {

    private final char[][] tiles;
    private final int width;
    private final int height;

    public GameMap(String... rows) {
        Objects.requireNonNull(rows, "Las filas del mapa no pueden ser null");

        if (rows.length == 0) {
            throw new IllegalArgumentException("El mapa no puede estar vacío");
        }

        this.height = rows.length;
        this.width = Objects.requireNonNull(rows[0]).length();

        if (width == 0) {
            throw new IllegalArgumentException("El mapa no puede tener filas vacías");
        }

        this.tiles = new char[height][width];

        for (int y = 0; y < height; y++) {
            String row = Objects.requireNonNull(rows[y]);

            if (row.length() != width) {
                throw new IllegalArgumentException(
                    "Todas las filas deben tener la misma longitud"
                );
            }

            for (int x = 0; x < width; x++) {
                char tile = row.charAt(x);

                if (tile != '#' && tile != '.') {
                    throw new IllegalArgumentException(
                        "Carácter de mapa no válido: " + tile
                    );
                }

                tiles[y][x] = tile;
            }
        }
    }

    public boolean isWalkable(double x, double y) {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            return false;
        }

        int tileX = (int) Math.floor(x);
        int tileY = (int) Math.floor(y);

        if (tileX < 0 || tileY < 0 ||
            tileX >= width || tileY >= height) {
            return false;
        }

        return tiles[tileY][tileX] == '.';
    }

    public char getTile(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            throw new IndexOutOfBoundsException("Coordenadas fuera del mapa");
        }

        return tiles[y][x];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
