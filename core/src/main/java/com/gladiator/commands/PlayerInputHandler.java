package com.gladiator.commands;

/**
 * PlayerInputHandler - абстракция для обработки пользовательского ввода (Command pattern).
 */
public interface PlayerInputHandler {
    /** Читает текущий ввод и исполняет команды. Вызывается каждый кадр. */
    void handleInput();

    /** Алias для handleInput() — вызывается из GameScreen как update(delta). */
    default void update(float delta) {
        handleInput();
    }
}
