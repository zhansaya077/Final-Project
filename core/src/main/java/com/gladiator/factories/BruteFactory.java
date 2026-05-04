package com.gladiator.factories;

import com.gladiator.ai.AggressiveAI;
import com.gladiator.entities.Enemy;
import com.gladiator.managers.AssetManager;
import com.gladiator.managers.GameManager;
import com.gladiator.strategy.DifficultyStrategy;

/**
 * BruteFactory (Factory Method pattern) — создаёт врага-громилу.
 *
 * Громила медленный, но очень живучий и наносит много урона при контакте.
 * Характеристики масштабируются по сложности (Strategy pattern).
 *
 * Phase 4: добавлен вместе с ArcherFactory для разнообразия волн.
 */
public class BruteFactory extends EnemyFactory {

    @Override
    public Enemy create(float x, float y) {
        DifficultyStrategy diff = GameManager.getInstance().getDifficulty();

        Enemy brute = new Enemy(x, y, 56f, 62f);
        brute.setTypeName("Brute");

        float baseHp    = 120f;
        float baseDmg   = 20f;
        float baseSpeed = 55f;

        brute.setStats(
            baseHp,
            baseDmg  * diff.getEnemyDamageMult(),
            baseSpeed * diff.getEnemySpeedMult()
        );
        brute.setScoreReward(40);
        brute.setAnimationKey(AssetManager.ANIM_BRUTE);
        brute.setRenderColor(0.44f, 0.15f, 0.12f);
        brute.setAi(new AggressiveAI());

        return brute;
    }
}
