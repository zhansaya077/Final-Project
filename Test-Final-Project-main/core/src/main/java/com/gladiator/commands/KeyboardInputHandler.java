package com.gladiator.commands;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.gladiator.entities.Player;

/**
 * KeyboardInputHandler (Command pattern) — читает WASD с клавиатуры и
 * передаёт команды движения/атаки игроку через CommandHistory.
 *
 * Phase 4: подключён в GameScreen для обработки ввода каждый кадр.
 */
public class KeyboardInputHandler implements PlayerInputHandler {

    private final Player player;
    private final CommandHistory history;
    private final MoveCommand moveCommand;

    public KeyboardInputHandler(Player player, CommandHistory history) {
        this.player = player;
        this.history = history;
        this.moveCommand = new MoveCommand(player);
    }

    /**
     * Вызывается каждый кадр — считывает клавиатуру, строит вектор движения,
     * нормализует диагональ и исполняет MoveCommand.
     */
    @Override
    public void handleInput() {
        float dx = 0f;
        float dy = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            dy += 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            dy -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            dx -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            dx += 1f;
        }

        // Нормализация диагонального вектора (8 направлений)
        if (dx != 0f && dy != 0f) {
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            dx /= len;
            dy /= len;
        }

        moveCommand.setDirection(dx, dy);
        history.execute(moveCommand);
    }
}
