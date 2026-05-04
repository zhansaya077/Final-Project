package com.gladiator.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.gladiator.managers.AssetManager;

/**
 * Projectile — снаряд, выпущенный врагом-лучником (Archer).
 *
 * Летит по прямой от источника к цели. При попадании в игрока
 * наносит урон. Исчезает при выходе за границы арены или истечении
 * времени жизни (maxAge).
 *
 * Phase 4: необходим для поддержки дальнобойных врагов (ArcherFactory).
 * GameScreen хранит список Projectile и обрабатывает коллизии.
 */
public class Projectile implements Renderable, Updatable {

    private static final float RADIUS   = 5f;
    private static final float MAX_AGE  = 3.0f;  // секунды жизни

    private float x;
    private float y;
    private final float vx;
    private final float vy;
    private final float damage;
    private final String sourceType;   // "Archer" и т.д. — для причины смерти
    private final Rectangle bounds;

    // Цвет свечения снаряда
    private final float r;
    private final float g;
    private final float b;

    private float age;
    private boolean alive;

    /**
     * @param fromX      начальная X
     * @param fromY      начальная Y
     * @param toX        X цели (игрок)
     * @param toY        Y цели (игрок)
     * @param speed      скорость в px/сек
     * @param damage     урон при попадании
     * @param sourceType строка для логирования
     * @param r,g,b      RGB цвет снаряда (0..1)
     */
    public Projectile(float fromX, float fromY,
                      float toX, float toY,
                      float speed, float damage,
                      String sourceType,
                      float r, float g, float b) {
        this.x = fromX;
        this.y = fromY;
        this.damage = damage;
        this.sourceType = sourceType;
        this.r = r;
        this.g = g;
        this.b = b;
        this.alive = true;
        this.age = 0f;
        this.bounds = new Rectangle(fromX - RADIUS, fromY - RADIUS, RADIUS * 2, RADIUS * 2);

        // Нормализованный вектор направления
        float dx = toX - fromX;
        float dy = toY - fromY;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len > 0f) {
            this.vx = (dx / len) * speed;
            this.vy = (dy / len) * speed;
        } else {
            this.vx = speed;
            this.vy = 0f;
        }
    }

    @Override
    public void update(float delta) {
        if (!alive) return;
        age += delta;
        x += vx * delta;
        y += vy * delta;
        bounds.set(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2);

        // Уничтожаем снаряд, вышедший за арену или истёкший по времени
        if (age > MAX_AGE || x < -RADIUS || x > 800f + RADIUS
                || y < -RADIUS || y > 480f + RADIUS) {
            alive = false;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        // Снаряды рисуются через ShapeRenderer в GameScreen — этот метод не используется.
    }

    /**
     * Рисует снаряд через ShapeRenderer.
     * Вызывается в GameScreen внутри shapeRenderer.begin(Filled).
     */
    public void renderShape(ShapeRenderer sr) {
        if (!alive) return;
        float alpha = MathUtils.clamp(1f - age / MAX_AGE, 0.4f, 1f);
        sr.setColor(r, g, b, alpha);
        sr.circle(x, y, RADIUS);
        // Маленький белый центр для выразительности
        sr.setColor(1f, 1f, 1f, alpha * 0.7f);
        sr.circle(x, y, RADIUS * 0.4f);
    }

    // ─────────────────────────────────────────────
    //  Геттеры
    // ─────────────────────────────────────────────

    public boolean isAlive() { return alive; }

    public Rectangle getBounds() { return bounds; }

    public float getDamage() { return damage; }

    public String getSourceType() { return sourceType; }

    /** Alias для совместимости с GameScreen. */
    public String getSourceName() { return sourceType; }

    public float getCenterX() { return x; }

    public float getCenterY() { return y; }

    /** Alias — левый край снаряда (для spawnBurst в GameScreen). */
    public float getX() { return x; }

    /** Alias — нижний край снаряда (для spawnBurst в GameScreen). */
    public float getY() { return y; }

    /** Принудительное уничтожение снаряда (при попадании). */
    public void destroy() { alive = false; }
}
