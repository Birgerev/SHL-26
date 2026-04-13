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
public class MatchResultsUI implements IRenderable
{
    public boolean show = false;

    private static final float UI_SIZE = 3;
    private Texture titleTexture;
    private BitmapFont font;
    private HockeyMatch match;

    public MatchResultsUI(HockeyMatch match){
        titleTexture = new Texture("ui/match-results.png");
        font = new BitmapFont();
        this.match = match;

        match.renderManager.add(this);
    }

    @Override public float getZPosition() {
        return 100000;
    }

    @Override public void render(final SpriteBatch batch) {
        if(!show) return;

        //Render the goal text image in the center of the screen
        float width = titleTexture.getWidth() * UI_SIZE;
        float height = titleTexture.getHeight() * UI_SIZE;
        float centerX = (Gdx.graphics.getWidth() / 2.0f);
        float centerY = (Gdx.graphics.getHeight() / 2.0f);
        float titleX = centerX - width * 0.5f;
        float titleY = centerY - height * 0.3f;

        //Special drawing mode for UI
	batch.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));
	batch.draw(titleTexture, titleX, titleY, width, height);

        //Draw statistics
        font.getData().setScale(3.0f);
        font.draw(batch,
                  "   STATISTICS   \n" +
                  match.team1.shortName + "       -       " + match.team2.shortName + "\n" +
                  match.scoreTeam1 + "     GOALS     " + match.scoreTeam2,
                  centerX - width * 0.15f, centerY - height * 0.15f);

        if(match.clickToEndGame){
            font.getData().setScale(5.0f);
            font.draw(batch, "Click to continue...",
                      centerX - width * 0.20f, centerY - height * 0.65f);
        }
    }

    @Override public void dispose() {
        titleTexture.dispose();
        font.dispose();
    }

    private String getFormattedFakeTime(){
        float remainingPeriodTime01 = MathUtils.clamp(
                (int)match.getPeriodRemainingSeconds() / HockeyMatch.PERIOD_DURATION_SECONDS,
                0, 1);

        //Scale to fake hockey time, 20:00 is a whole period
        int fakeTotalSeconds = (int)(remainingPeriodTime01 * 20 * 60); //20 min = 1200 seconds

        //Format as MM:SS
        int minutes = fakeTotalSeconds / 60;
        int seconds = fakeTotalSeconds % 60;

        return String.format("%02d:%02d", minutes, seconds);
    }
}
