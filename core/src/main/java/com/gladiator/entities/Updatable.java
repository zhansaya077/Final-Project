package com.gladiator.entities;

/**
 * Updatable — интерфейс сегрегации (SOLID — Interface Segregation).
 * Реализуют только объекты, которые обновляются каждый кадр.
 */
public interface Updatable {
    void update(float delta);
}
