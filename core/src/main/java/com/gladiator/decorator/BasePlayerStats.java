package com.gladiator.decorator;

/**
 * BasePlayerStats — базовая реализация PlayerStats (Decorator pattern).
 *
 * Содержит исходные характеристики рыцаря до применения любых апгрейдов.
 * Каждый Decorator оборачивает этот объект и добавляет бонус поверх.
 *
 * Значения из GDD Section 7.1:
 *   HP = 100, Damage = 10, Speed = 150 px/s, AttackCooldown = 1.0 сек
 *
 * Phase 4: добавлен для завершения цепочки Decorator в Player.java.
 */
public class BasePlayerStats implements PlayerStats {

    private static final int   BASE_HP              = 100;
    private static final int   BASE_DAMAGE          = 10;
    private static final float BASE_SPEED           = 150f;
    private static final float BASE_ATTACK_COOLDOWN = 1.0f;

    @Override
    public int getMaxHp() {
        return BASE_HP;
    }

    @Override
    public int getDamage() {
        return BASE_DAMAGE;
    }

    @Override
    public float getSpeed() {
        return BASE_SPEED;
    }

    @Override
    public float getAttackCooldown() {
        return BASE_ATTACK_COOLDOWN;
    }
}
