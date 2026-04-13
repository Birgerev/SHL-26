package se.liu.birev657.hockeygame.hockey.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayer;

public class RefereeObject implements IRenderable {
    private static final float MIN_DROP_DELAY = 2.5f;
    private static final float MAX_DROP_DELAY = 4.0f;
    private static final float FADE_DURATION = 1;
    private Texture texture = null;
    private Texture dropTexture = null;
    private long dropTime = -1;
    private final float x, y;

    public RefereeObject(HockeyMatch match, float x, float y) {
	this.x = x;
	this.y = y;
	texture = new Texture("referee.png");
	dropTexture = new Texture("referee_drop.png");
	match.renderManager.add(this);
    }

    public void playDropPuckAnimation(){
	dropTime = TimeUtils.millis();
    }

    public float getRandomDropTime() {
	return MathUtils.random(MIN_DROP_DELAY, MAX_DROP_DELAY);
    }

    @Override
    public float getZPosition() {
	return 10005;
    }

    @Override
    public void render(SpriteBatch batch) {
	float alpha = 1.0f;
	if (dropTime != -1) {//Fading currently not working :(
	    float t = MathUtils.clamp(TimeUtils.timeSinceMillis(dropTime) / FADE_DURATION, 0.0f, 1.0f);
	    alpha = 1.0f - t;
	    if (t >= 1.0f) {
		return;
	    }
	}

	batch.setColor(1.0f, 1.0f, 1.0f, alpha);
	batch.draw(texture,
		   x - (texture.getWidth() * HockeyPlayer.PLAYER_TEXTURE_SIZE) / 2.0f,
		   y - (texture.getHeight() * HockeyPlayer.PLAYER_TEXTURE_SIZE) / 2.0f,
		   texture.getWidth() * HockeyPlayer.PLAYER_TEXTURE_SIZE,
			texture.getHeight() * HockeyPlayer.PLAYER_TEXTURE_SIZE);
	batch.setColor(1.0f, 1.0f, 1.0f, 1.0f);
    }

    @Override
    public void dispose() {
	texture.dispose();
	dropTexture.dispose();
    }
}
