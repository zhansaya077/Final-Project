package com.gladiator.decorator;

/**
 * DamageModifier — дополнительный интерфейс для декораторов,
 * которые уменьшают входящий урон игроку.
 *
 * Реализует: ArmorDecorator
 * Используется: Player.applyUpgrade() для применения множителя урона
 */
public interface DamageModifier {
    /** Возвращает множитель входящего урона (например 0.8f = -20%). */
    float getDamageMultiplier();
}
