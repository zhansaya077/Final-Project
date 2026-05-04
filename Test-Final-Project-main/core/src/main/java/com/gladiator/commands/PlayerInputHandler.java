package com.gladiator.commands;

/**
 * PlayerInputHandler - абстракция для обработки пользовательского ввода (Command pattern).
 * Позволяет легко подменять способ управления (клавиатура, геймпад, AI).
 */
public interface PlayerInputHandler {
    /**
     * Читает текущий ввод и исполняет соответствующие команды.
     * Вызывается каждый кадр из GameScreen.
     */
    void handleInput();
}
