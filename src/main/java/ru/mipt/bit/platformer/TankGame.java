package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Interpolation;
import ru.mipt.bit.platformer.graphics.GameRenderer;
import ru.mipt.bit.platformer.graphics.TankRenderer;
import ru.mipt.bit.platformer.graphics.TreeRenderer;
import ru.mipt.bit.platformer.input.KeyboardHandler;
import ru.mipt.bit.platformer.model.Level;
import ru.mipt.bit.platformer.model.LevelSource;
import ru.mipt.bit.platformer.model.Tank;

import java.util.Arrays;

import static com.badlogic.gdx.Input.Keys.*;
import static ru.mipt.bit.platformer.graphics.GdxGameUtils.getSingleLayer;

public final class TankGame extends ApplicationAdapter {

    private static final float TANK_MOVEMENT_DURATION = 0.4f;

    private final LevelSource levelSource;
    private Tank tank;
    private KeyboardHandler keyboardHandler;
    private GameRenderer renderer;
    private TiledMap background;
    private Texture tankTexture;
    private Texture treeTexture;

    public TankGame(LevelSource levelSource) {
        this.levelSource = levelSource;
    }

    @Override
    public void create() {
        Level level = levelSource.load();
        background = new TmxMapLoader().load("level.tmx");
        try {
            TiledMapTileLayer ground = getSingleLayer(background);
            level.requireSize(ground.getWidth(), ground.getHeight());
        } catch (IllegalArgumentException exception) {
            background.dispose();
            background = null;
            throw exception;
        }

        GameField field = new GameField(level.getWidth(), level.getHeight(), level.getTrees());

        tank = new Tank(field, level.getTankStart(), TANK_MOVEMENT_DURATION);
        keyboardHandler = new KeyboardHandler(Gdx.input::isKeyPressed);
        keyboardHandler.bind(UP, () -> tank.move(Direction.UP));
        keyboardHandler.bind(W, () -> tank.move(Direction.UP));
        keyboardHandler.bind(LEFT, () -> tank.move(Direction.LEFT));
        keyboardHandler.bind(A, () -> tank.move(Direction.LEFT));
        keyboardHandler.bind(DOWN, () -> tank.move(Direction.DOWN));
        keyboardHandler.bind(S, () -> tank.move(Direction.DOWN));
        keyboardHandler.bind(RIGHT, () -> tank.move(Direction.RIGHT));
        keyboardHandler.bind(D, () -> tank.move(Direction.RIGHT));

        tankTexture = new Texture("images/tank_blue.png");
        treeTexture = new Texture("images/greenTree.png");
        renderer = new GameRenderer(background, Interpolation.smooth, Arrays.asList(
                new TankRenderer(tank, new TextureRegion(tankTexture)),
                new TreeRenderer(level.getTrees(), new TextureRegion(treeTexture))
        ));
    }

    @Override
    public void render() {
        keyboardHandler.handleInput();
        tank.update(Gdx.graphics.getDeltaTime());
        renderer.render();
    }

    @Override
    public void dispose() {
        if (renderer != null) {
            renderer.dispose();
        }
        if (background != null) {
            background.dispose();
        }
        if (tankTexture != null) {
            tankTexture.dispose();
        }
        if (treeTexture != null) {
            treeTexture.dispose();
        }
    }
}
