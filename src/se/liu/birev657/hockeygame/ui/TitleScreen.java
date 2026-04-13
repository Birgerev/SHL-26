package se.liu.birev657.hockeygame.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.RenderManager;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class TitleScreen implements IRenderable
{
    public boolean show;
    private Texture texture;

    public TitleScreen(RenderManager renderManager){
        texture = new Texture("ui/titlescreen.png");

        renderManager.add(this);
    }

    @Override public float getZPosition() {
        return 100000;
    }

    @Override public void render(final SpriteBatch batch) {
        if(!show) return;

        //render menu in center of screen
        float size = 6;
        float width = texture.getWidth() * size;
        float height = texture.getHeight() * size;
        float x = (Gdx.graphics.getWidth() / 2.0f) - width / 2;
        float y = (Gdx.graphics.getHeight() / 2.0f) - height / 2;

        //Special drawing mode for UI
        batch.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));
        batch.draw(texture, x, y, width, height);
    }

    @Override public void dispose() {
        texture.dispose();
    }
}
