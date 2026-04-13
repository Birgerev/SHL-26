package se.liu.birev657.hockeygame.hockey.objects.rink;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;

public class RinkVisualOverlay implements IRenderable
{
    private Texture rinkOverlayTexture;

    public static final float RINK_WIDTH = 216;
    public static final float RINK_HEIGHT = 472;

    public RinkVisualOverlay(HockeyMatch match) {
	rinkOverlayTexture = new Texture("hockey-rink-overlay.png");
	match.renderManager.add(this);
    }

    @Override public float getZPosition() { return 10000; }

    @Override
    public void render(SpriteBatch batch){
	batch.draw(rinkOverlayTexture, rinkOverlayTexture.getWidth() / -2.0f, rinkOverlayTexture.getHeight() / -2.0f);
    }

    public void dispose(){
	rinkOverlayTexture.dispose();
    }
}
