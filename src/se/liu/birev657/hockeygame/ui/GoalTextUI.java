package se.liu.birev657.hockeygame.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;

public class GoalTextUI implements IRenderable {
    private static final long DISPLAY_TIME_MS = 1500;
    private static final float UI_SIZE = 5;
    private long showStartTime = 0;

    private Texture texture;

    public GoalTextUI(HockeyMatch match) {
	texture = new Texture("ui/goal.png");
	match.renderManager.add(this);
    }

    public void showGoalText() {
	showStartTime = TimeUtils.millis();
    }

    @Override
    public float getZPosition() {
	return 100000;
    }

    @Override
    public void render(final SpriteBatch batch) {
	//Only show image during DISPLAY_TIME_MS duration
	if (TimeUtils.timeSinceMillis(showStartTime) > DISPLAY_TIME_MS) {
	    return;
	}

	//Render the goal text image in the center of the screen
	float width = texture.getWidth() * UI_SIZE;
	float height = texture.getHeight() * UI_SIZE;
	float x = (Gdx.graphics.getWidth() / 2.0f) - width / 2;
	float y = (Gdx.graphics.getHeight() / 2.0f) - height / 2;

	//Special drawing mode for UI
	batch.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));
	batch.draw(texture, x, y, width, height);
    }

    @Override
    public void dispose() {
	texture.dispose();
    }
}
