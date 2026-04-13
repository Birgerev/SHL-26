package se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.Direction;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayerRenderer;

import java.util.ArrayList;
import java.util.List;

public class FieldPlayerRenderer implements HockeyPlayerRenderer
{
    private final static float RAISE_STICK_SPEED_THRESHOLD = 35;
    private final static float SKATE_ANIMATION_SPEED = 0.20f;
    private final static float SKATE_ANIMATION_RETURN_TO_IDLE_TIME = SKATE_ANIMATION_SPEED * 2;
    private final static int SKATE_ANIMATION_FRAMES = 2;
    public FieldPlayer player = null;

    private int currentSkateFrame = 1; //0, 1 = Left leg | 2, 3 = Right Leg
    private long lastSkateFrameChangeTime = 0;

    private Texture skateTexture = null;
    private Texture skateRaisedStickTexture = null;
    private Animation<TextureRegion>[] skateAnimation = new Animation[8];
    private Animation<TextureRegion>[] skateRaisedStickAnimation = new Animation[8];

    public FieldPlayerRenderer(FieldPlayer player){
	this.player = player;

	updateTeamTextures();
    }

    public void updateTeamTextures(){
	if(player.getTeam() == null) {
	    skateTexture = new Texture("player/skate.png");
	    skateRaisedStickTexture = new Texture("player/skate_raised_stick.png");

	    skateAnimation = getDirectionalAnimation(skateTexture, 47, 42, 1);
	    skateRaisedStickAnimation = getDirectionalAnimation(skateRaisedStickTexture, 47, 42, 1);
	    return;
	}

	skateTexture = player.getTeam().getSkateTexture();
	skateRaisedStickTexture = player.getTeam().getSkateRaisedStickTexture();

	skateAnimation = getDirectionalAnimation(skateTexture, 47, 42, 1);
	skateRaisedStickAnimation = getDirectionalAnimation(skateRaisedStickTexture, 47, 42, 1);
    }

    public TextureRegion getTexture(){
	int dirIndex = getDirectionIndex();
	Animation<TextureRegion> anim;

	if (shouldStickBeRaised())
	    anim = skateRaisedStickAnimation[dirIndex];
	else
	    anim = skateAnimation[dirIndex];

	if(TimeUtils.timeSinceMillis(player.lastAccelerateTime) / 1000.0f < SKATE_ANIMATION_RETURN_TO_IDLE_TIME){
	    //Go to next frame after delay
	    if (TimeUtils.timeSinceMillis(lastSkateFrameChangeTime) / 1000.0f > SKATE_ANIMATION_SPEED) {
		//0, 1 = Left leg | 2, 3 = Right Leg
		//Frame 1 & 3 need input to go to next frame
		if(currentSkateFrame == 1 || currentSkateFrame == 3){
		    //If just pressed accelerate, start anim
		    if(TimeUtils.timeSinceMillis(player.lastAccelerateTime) < 100){
			currentSkateFrame++;
			lastSkateFrameChangeTime = TimeUtils.millis();
		    }
		}else{
		    currentSkateFrame++;
		    lastSkateFrameChangeTime = TimeUtils.millis();
		}
	    }

	    if(currentSkateFrame == 4) {
		currentSkateFrame = 0;
	    }

	    return anim.getKeyFrame(currentSkateFrame + 1);
	}

	return anim.getKeyFrame(0);
    }

    private boolean shouldStickBeRaised(){
	//If player aims, raise club (before shooting)
	if (player.aiming) return true;
	//Can't raise club if player has puck
	if (player.puckController.controlledPuck != null) return false;
	//If player is sprinting
	if (player.body.getLinearVelocity().len() > RAISE_STICK_SPEED_THRESHOLD) return true;

	return false;
    }

    private static Animation<TextureRegion>[] getDirectionalAnimation(Texture texture, int width, int height, float frameDuration){
	//We need a list here instead of array, unit tests wont allow for array initialization with Animation[] type
	List<Animation<TextureRegion>> resultAnimation = new ArrayList<>(8);
	for (int i = 0; i < 8; i++) {
	    resultAnimation.add(null);
	}
	TextureRegion[][] spriteSheet = TextureRegion.split(texture, 47, 42);
	for (int dir = 0; dir < Direction.values().length; dir++) {
	    resultAnimation.set(dir, new Animation<TextureRegion>(
		    frameDuration, //frame duration
		    spriteSheet[dir] //one full row = one direction
	    ));
	    resultAnimation.get(dir).setPlayMode(Animation.PlayMode.LOOP);
	}

	return resultAnimation.toArray(new Animation[0]);
    }

    private int getDirectionIndex(){
	float angle = player.body.getAngle(); //in radians
	Vector2 direction = new Vector2((float)Math.cos(angle), (float)Math.sin(angle));
	return Direction.fromVector(direction).ordinal();
    }

    public void dispose(){
	skateTexture.dispose();
	skateRaisedStickTexture.dispose();
    }
}
