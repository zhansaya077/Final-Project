package com.gladiator.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.gladiator.managers.AudioManager;
import com.gladiator.managers.GameStateManager;

/**
 * PauseScreen — экран паузы (State pattern).
 *
 * Отображается поверх GameScreen при нажатии ESC во время игры.
 * Игровой цикл и враги заморожены — PauseScreen просто ждёт выбора игрока.
 *
 * Переходы:
 *   ESC / Resume → GameScreen (pop() возвращает на предыдущий экран)
 *   Main Menu    → MenuScreen (set() сбрасывает стек)
 *
 * Phase 4: реализован согласно GDD Section 14 и Phase 2 Task 4.
 */
public class PauseScreen implements Screen {

    private static final float W = 800f;
    private static final float H = 480f;

    private final GameStateManager gsm;
    private final SpriteBatch      batch;
    private final BitmapFont       font;
    private final ShapeRenderer    shapeRenderer;
    private final OrthographicCamera camera;

    // Область кнопок для mouse click (опционально)
    private static final float BTN_W  = 220f;
    private static final float BTN_H  = 44f;
    private static final float BTN_X  = (W - BTN_W) / 2f;
    private static final float BTN_RESUME_Y = 190f;
    private static final float BTN_MENU_Y   = 135f;

    public PauseScreen(GameStateManager gsm) {
        this.gsm  = gsm;
        batch         = new SpriteBatch();
        font          = new BitmapFont();
        shapeRenderer = new ShapeRenderer();
        camera        = new OrthographicCamera();
        camera.setToOrtho(false, (int) W, (int) H);
    }

    @Override
    public void show() {
        // Паузим музыку, пока экран виден
        AudioManager.getInstance().pauseMusic();
    }

    @Override
    public void render(float delta) {
        // Полупрозрачное затемнение — не чистим экран полностью,
        // чтобы оставался "фон" GameScreen (буфер уже нарисован)
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        camera.update();
        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        // Затемнение
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.62f);
        shapeRenderer.rect(0f, 0f, W, H);

        // Панель паузы
        shapeRenderer.setColor(0.06f, 0.05f, 0.04f, 0.92f);
        shapeRenderer.rect(260f, 110f, 280f, 260f);
        shapeRenderer.setColor(0.55f, 0.12f, 0.06f, 0.9f);
        shapeRenderer.rect(260f, 364f, 280f, 6f);

        // Кнопка Resume
        shapeRenderer.setColor(0.14f, 0.38f, 0.14f, 0.9f);
        shapeRenderer.rect(BTN_X, BTN_RESUME_Y, BTN_W, BTN_H);

        // Кнопка Main Menu
        shapeRenderer.setColor(0.28f, 0.10f, 0.08f, 0.9f);
        shapeRenderer.rect(BTN_X, BTN_MENU_Y, BTN_W, BTN_H);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // Текст
        batch.begin();

        font.getData().setScale(2.6f);
        font.setColor(0.96f, 0.78f, 0.28f, 1f);
        font.draw(batch, "PAUSED", 298f, 350f);

        font.getData().setScale(1.15f);
        font.setColor(0.88f, 0.88f, 0.78f, 1f);
        font.draw(batch, "[ESC] or click Resume", 305f, 280f);

        // Кнопки — текст
        font.getData().setScale(1.3f);
        font.setColor(0.9f, 1f, 0.9f, 1f);
        font.draw(batch, "Resume  [ESC]", BTN_X + 18f, BTN_RESUME_Y + 30f);

        font.setColor(1f, 0.72f, 0.68f, 1f);
        font.draw(batch, "Main Menu", BTN_X + 46f, BTN_MENU_Y + 30f);

        batch.end();

        // ── Ввод ──────────────────────────────────────────────────────────
        handleInput();
    }

    private void handleInput() {
        // ESC → возобновить игру
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            doResume();
            return;
        }

        // Клик мышью
        if (Gdx.input.justTouched()) {
            float mx = Gdx.input.getX();
            float my = H - Gdx.input.getY();  // libGDX Y инвертирован

            if (inButton(mx, my, BTN_X, BTN_RESUME_Y)) {
                doResume();
            } else if (inButton(mx, my, BTN_X, BTN_MENU_Y)) {
                goMainMenu();
            }
        }
    }

    private void doResume() {
        // pop() убирает PAUSE из стека → GameStateManager возвращает GAME
        AudioManager.getInstance().resumeMusic();
        gsm.pop();
    }

    private void goMainMenu() {
        AudioManager.getInstance().stopMusic();
        gsm.set(GameStateManager.State.MENU);
    }

    private boolean inButton(float mx, float my, float bx, float by) {
        return mx >= bx && mx <= bx + BTN_W && my >= by && my <= by + BTN_H;
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
    }
}
