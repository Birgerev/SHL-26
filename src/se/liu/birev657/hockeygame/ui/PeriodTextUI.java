package se.liu.birev657.hockeygame.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;

public class PeriodTextUI implements IRenderable {
    private static final long DISPLAY_TIME_MS = 1200;
    private static final float UI_SIZE = 5;

    private long showStartTime = -1;

    private Texture period2;
    private Texture period3;

    private Texture currentTexture = null;

    public PeriodTextUI(HockeyMatch match) {
	period2 = new Texture("ui/period2.png");
	period3 = new Texture("ui/period3.png");

	match.renderManager.add(this);
    }

    public void showPeriodText(int period) {
	switch (period) {
	    case 1:
		currentTexture = null; //No period texture for first period
		break;
	    case 2:
		currentTexture = period2;
		break;
	    case 3:
		currentTexture = period3;
		break;
	    default:
		currentTexture = null;
		return;
	}
	showStartTime = TimeUtils.millis();
    }

    @Override
    public float getZPosition() {
	return 100000;
    }

    @Override
    public void render(final SpriteBatch batch) {
	//Only show image during DISPLAY_TIME_MS duration
	if (currentTexture == null || TimeUtils.timeSinceMillis(showStartTime) > DISPLAY_TIME_MS) return;

	float width = currentTexture.getWidth() * UI_SIZE;
	float height = currentTexture.getHeight() * UI_SIZE;
	float x = (Gdx.graphics.getWidth() / 2.0f) - width / 2;
	float y = (Gdx.graphics.getHeight() / 2.0f) - height / 2;

	batch.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));
	batch.draw(currentTexture, x, y, width, height);
    }

    @Override
    public void dispose() {
	period2.dispose();
	period3.dispose();
    }
}
