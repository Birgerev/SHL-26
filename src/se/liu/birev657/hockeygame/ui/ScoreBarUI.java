package se.liu.birev657.hockeygame.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class ScoreBarUI implements IRenderable
{
    private Texture scoreTexture;
    private BitmapFont font;
    private HockeyMatch match;

    public ScoreBarUI(HockeyMatch match){
        this.match = match;

        scoreTexture = new Texture("ui/scoreboard.png");
        font = new BitmapFont();

        match.renderManager.add(this);
    }

    @Override public float getZPosition() {
        return 100000;
    }

    @Override public void render(final SpriteBatch batch) {
        final float size = 3;
        final float margin = 10;

        float x = margin;
        float y = Gdx.graphics.getHeight() - scoreTexture.getHeight() * size - margin;
        float width = scoreTexture.getWidth() * size;
        float height = scoreTexture.getHeight() * size;

        //Special drawing mode for UI
        batch.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));
        batch.draw(scoreTexture, x, y, width, height);

        //Draw texts on top of the scoreboard
        String scoreText = match.scoreTeam1 + " - " + match.scoreTeam2;
        font.getData().setScale(2.5f);
        font.draw(batch, scoreText, x + width * 0.32f, y + height * 0.9f);

        String timeText = getFormattedFakeTime();
        font.getData().setScale(1.8f);
        font.draw(batch, timeText, x + width * 0.83f, y + height * 0.86f);

        String perdiodText = "PERIOD " + match.periodNumber;
        font.getData().setScale(1.0f);
        font.draw(batch, perdiodText, x + width * 0.75f, y + height * 0.25f);
    }

    @Override public void dispose() {
        scoreTexture.dispose();
        font.dispose();
    }

    private String getFormattedFakeTime(){
        float remainingPeriodTime01 = MathUtils.clamp(
                (int)match.getPeriodRemainingSeconds() / HockeyMatch.PERIOD_DURATION_SECONDS,
                0, 1);

        //Scale to fake hockey time, 20:00 is a whole period
        int fakeTotalSeconds = (int)(remainingPeriodTime01 * 20 * 60); //20 min = 1200 seconds

        //Format to MM:SS
        int minutes = fakeTotalSeconds / 60;
        int seconds = fakeTotalSeconds % 60;

        return String.format("%02d:%02d", minutes, seconds);
    }
}
