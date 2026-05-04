package com.gladiator.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Renderable — интерфейс сегрегации (SOLID — Interface Segregation).
 * Реализуют только объекты, которые нужно отрисовывать.
 */
public interface Renderable {
    void render(SpriteBatch batch);
}
