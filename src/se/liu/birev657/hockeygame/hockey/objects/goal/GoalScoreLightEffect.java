package se.liu.birev657.hockeygame.hockey.objects.goal;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.Main;

public class GoalScoreLightEffect implements IRenderable
{
    private static final int ShowLightDurationMS = 4000;
    private static final int FlickerLightDurationMS = 1300;
    private static final int FlickerLightPeriodMS = 1000 / 15;
    private Texture lightOverlayTexture;

    private Goal goal;

    public GoalScoreLightEffect(Goal goal) {
	lightOverlayTexture = new Texture("goal_score_light_effect.png");
	goal.match.renderManager.add(this);
	this.goal = goal;
    }

    @Override public float getZPosition() { return -800; }

    @Override
    public void render(SpriteBatch batch){
	long timeSinceGoal = TimeUtils.timeSinceMillis(goal.lastGoalTime);
	if(timeSinceGoal < ShowLightDurationMS){
	    boolean flickerVisible = ((int)(timeSinceGoal / FlickerLightPeriodMS)) % 2 == 0; //toggle each half-period

	    //If done flickering, just always show light
	    if(timeSinceGoal > FlickerLightDurationMS) flickerVisible = true;

	    if (flickerVisible) {
		batch.draw(lightOverlayTexture, goal.body.getPosition().x + lightOverlayTexture.getWidth() / -2.0f,
			   goal.body.getPosition().y + lightOverlayTexture.getHeight() / -2.0f);
	    }
	}
    }

    public void dispose(){
	lightOverlayTexture.dispose();
    }
}
