package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.g2d.Batch;
import ru.mipt.bit.platformer.util.TileMovement;

public interface EntityRenderer {

    void render(Batch batch, TileMovement tileMovement);
}
