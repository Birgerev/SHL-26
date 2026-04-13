package se.liu.birev657.hockeygame;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.physics.box2d.World;

public interface IRenderable
{
    float getZPosition();

    void render(SpriteBatch batch);

    void dispose();
}
