package com.gladiator.factories;

import com.gladiator.ai.AggressiveAI;
import com.gladiator.entities.Enemy;
import com.gladiator.managers.AssetManager;
import com.gladiator.managers.GameManager;
import com.gladiator.strategy.DifficultyStrategy;

/**
 * ArcherFactory (Factory Method pattern) — создаёт врага-лучника.
 *
 * Лучник держит дистанцию и стреляет снарядами. Характеристики масштабируются
 * по выбранной сложности (Strategy pattern).
 *
 * Phase 4: добавлен вместе с BruteFactory для полноценной системы врагов.
 */
public class ArcherFactory extends EnemyFactory {

    @Override
    public Enemy create(float x, float y) {
        DifficultyStrategy diff = GameManager.getInstance().getDifficulty();

        Enemy archer = new Enemy(x, y, 42f, 54f);
        archer.setTypeName("Archer");

        float baseHp     = 30f;
        float baseDmg    = 8f;
        float baseSpeed  = 70f;

        archer.setStats(
            baseHp,
            baseDmg  * diff.getEnemyDamageMult(),
            baseSpeed * diff.getEnemySpeedMult()
        );
        archer.setScoreReward(20);
        archer.setAnimationKey(AssetManager.ANIM_ARCHER);
        archer.setRenderColor(0.11f, 0.26f, 0.23f);

        // Лучник агрессивно преследует, но основной урон — снарядами
        archer.setAi(new AggressiveAI());

        // Настраиваем дальнобойную атаку
        archer.configureRanged(
            2.4f,                             // cooldown (сек)
            baseDmg * diff.getEnemyDamageMult(),  // урон снаряда
            220f,                             // скорость снаряда
            340f                              // дальность поражения
        );

        return archer;
    }
}
