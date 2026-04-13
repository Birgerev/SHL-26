package se.liu.birev657.hockeygame.hockey.objects.player.goalie;

import com.badlogic.gdx.physics.box2d.World;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.objects.goal.Goal;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayer;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.FieldPlayerPuckController;
import se.liu.birev657.hockeygame.hockey.objects.player.controller.GoaliePlayerAIController;

public class GoaliePlayer extends HockeyPlayer
{
    //public FieldPlayerPuckController puckController;
    public Goal goal;

    public GoaliePlayer(final HockeyMatch match, final Goal goal) {
	super(match, goal.getBody().getPosition().x, goal.getBody().getPosition().y);

	this.goal = goal;
	setRenderer(new GoaliePlayerRenderer(this));
	setController(new GoaliePlayerAIController(this));
	//puckController = new FieldPlayerPuckController(this);
    }

    @Override public float getColliderRadius() {
	return 6.0f;
    }
}
