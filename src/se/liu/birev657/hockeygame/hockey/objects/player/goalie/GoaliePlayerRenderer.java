package se.liu.birev657.hockeygame.hockey.objects.player.goalie;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.Direction;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayerRenderer;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.FieldPlayer;

public class GoaliePlayerRenderer implements HockeyPlayerRenderer
{
    public GoaliePlayer player = null;

    private Texture goalieTexture = null;
    private Animation<TextureRegion>[] goalieAnimation = (Animation<TextureRegion>[]) new Animation[8];

    public GoaliePlayerRenderer(GoaliePlayer player){
	this.player = player;

	updateTeamTextures();
    }

    public void updateTeamTextures(){
	if(player.getTeam() == null) {
	    goalieTexture = new Texture("player/goalie.png");

	    goalieAnimation = getDirectionalAnimation(goalieTexture, 32, 32, 1);
	    return;
	}

	goalieTexture = player.getTeam().getGoalieTexture();
	goalieAnimation = getDirectionalAnimation(goalieTexture, 32, 32, 1);
    }



    public TextureRegion getTexture(){
	int dirIndex = getDirectionIndex();
	Animation<TextureRegion> anim = goalieAnimation[dirIndex];

	return anim.getKeyFrame(0);
    }


    private static Animation<TextureRegion>[] getDirectionalAnimation(Texture texture, int width, int height, float frameDuration){
	Animation<TextureRegion>[] resultAnimation = new Animation[8];

	TextureRegion[][] spriteSheet = TextureRegion.split(texture, 32, 32);
	for (int dir = 0; dir < Direction.values().length; dir++) {
	    resultAnimation[dir] = new Animation<TextureRegion>(
		    frameDuration, //frame duration
		    spriteSheet[dir] //one full row = one direction
	    );
	    resultAnimation[dir].setPlayMode(Animation.PlayMode.LOOP);
	}

	return resultAnimation;
    }

    private int getDirectionIndex(){
	float angle = player.body.getAngle(); //in radians
	Vector2 direction = new Vector2((float)Math.cos(angle), (float)Math.sin(angle));
	return Direction.fromVector(direction).ordinal();
    }

    public void dispose(){
	goalieTexture.dispose();
    }
}
