package se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayer;
import se.liu.birev657.hockeygame.hockey.objects.player.controller.FieldPlayerAIController;
import se.liu.birev657.hockeygame.hockey.objects.player.goalie.GoaliePlayerRenderer;
import se.liu.birev657.hockeygame.hockey.objects.rink.Rink;
import se.liu.jonkv82.annotations.BorrowedCode;

public class FieldPlayer extends HockeyPlayer
{
    public static  final float MAX_SPEED = 65; //Player's top speed
    private static  final float TURN_SPEED_IDLE = 0.11f;
    private static  final float TURN_SPEED_AT_MAX_SPEED = 0.01f;
    private final static  float ACCELERATION_FORCE_IDLE = 55000.0f;
    private final static  float ACCELERATION_FORCE_AT_MAX_SPEED = 5000.0f;
    private static final float BRAKE_FORCE = 8000.0f;
    private static final float ENEMY_TURN_SPEED_MULTIPLIER = 0.3f;	//This is a quick fix for enemies being too hard

    public boolean aiming;
    public FieldPlayerPuckController puckController;
    public TacticalPosition tacticalPosition;

    public FieldPlayer(HockeyMatch match, float x, float y, TacticalPosition tacticalPosition) {
	super(match, x, y);

	setRenderer(new FieldPlayerRenderer(this));
	puckController = new FieldPlayerPuckController(this);
    	this.tacticalPosition = tacticalPosition;
    }

    @Override protected void update() {
	super.update();

	//HockeyMatch.match.rink.traceRenderer.drawLine(0, 0, (int)body.getPosition().x, (int)body.getPosition().y);

	if(controller == null) return;
	puckController.update();

    }

    public void trySetAiming(boolean aiming) {
	if(this.aiming == aiming) return;

	if(TimeUtils.timeSinceMillis(lastShootTime) < 300) aiming = false;
	if(TimeUtils.timeSinceMillis(lastAimStopTime) < 300) aiming = false;

	this.aiming = aiming;
	if(aiming)
	    lastAimStopTime = TimeUtils.millis();
    }

    public void rotateTowards(float targetAngle){
	float currentAngle = body.getAngle();
	float deltaAngle = normalizeAngle(targetAngle - currentAngle);

	//Get current speed
	float currentSpeed = body.getLinearVelocity().len();

	//Interpolate turn speed
	float lerpedTurnSpeed = TURN_SPEED_IDLE + (TURN_SPEED_AT_MAX_SPEED - TURN_SPEED_IDLE) * (currentSpeed / MAX_SPEED);
	lerpedTurnSpeed = Math.max(TURN_SPEED_AT_MAX_SPEED, Math.min(TURN_SPEED_IDLE, lerpedTurnSpeed)); //Clamp speed

	//This is a quick fix for enemies being too hard
	if(getTeam().equals(match.team2)) lerpedTurnSpeed *= ENEMY_TURN_SPEED_MULTIPLIER;

	//Clamp angle delta to turn speed
	float clampedDelta = Math.max(-lerpedTurnSpeed, Math.min(lerpedTurnSpeed, deltaAngle));

	//Apply rotation
	float newAngle = currentAngle + clampedDelta;
	body.setTransform(body.getPosition(), newAngle);

	//Redirect current velocity in new forward direction
	Vector2 newDirection = new Vector2((float)Math.cos(newAngle), (float)Math.sin(newAngle)).nor();
	Vector2 redirectedVelocity = newDirection.scl(currentSpeed);
	body.setLinearVelocity(redirectedVelocity);
    }

    public void accelerate(){
	float angle = body.getAngle(); //in radians
	Vector2 direction = new Vector2((float)Math.cos(angle), (float)Math.sin(angle)).nor();

	//Get current speed
	Vector2 velocity = body.getLinearVelocity();
	float currentSpeed = velocity.len();

	//Speed-based diminishing acceleration
	float speedFactor = Math.min(currentSpeed / MAX_SPEED, 1.0f);
	float scaledForce = ACCELERATION_FORCE_IDLE - (ACCELERATION_FORCE_IDLE - ACCELERATION_FORCE_AT_MAX_SPEED) * speedFactor;

	//Apply the scaled force
	lastAccelerateTime = TimeUtils.millis();
	body.applyForceToCenter(direction.scl(scaledForce), true);

	//Clamp final speed to MAX_SPEED
	Vector2 newVelocity = body.getLinearVelocity();
	if (newVelocity.len2() > MAX_SPEED * MAX_SPEED) {
	    newVelocity.nor().scl(MAX_SPEED);
	    body.setLinearVelocity(newVelocity);
	}
    }

    public void brake() {
	Vector2 vel = body.getLinearVelocity();
	float speed = vel.len();
	if (speed <= 1.0f) return;//already stopped

	//Build a force vector opposite to current motion
	Vector2 brakeDir = vel.cpy().nor().scl(-BRAKE_FORCE);

	//Apply it
	body.applyForceToCenter(brakeDir, true);

	Vector2 newVel = body.getLinearVelocity();
	if (newVel.dot(vel) < 0)
	    //we've actually reversed, so zero out
	    body.setLinearVelocity(0, 0);
    }

    public Vector2 getTacticalTargetPosition() {
	Vector2 puckPos = match.puck.body.getPosition();
	Vector2 offset     = tacticalPosition.offset.cpy();

	//flip for team2 (so their forward is “down” instead of “up”)
	if (getTeam().equals(match.team2))
	    offset.scl(-1.0f, -1.0f);

	Vector2 target = puckPos.cpy().add(offset);

	//Clamp target into rink bounds
	float halfW = (Rink.RINK_WIDTH + Rink.RINK_RADIUS / 2) / 2.0f;
	float halfH = Rink.RINK_HEIGHT / 2.0f;
	target.x = Math.max(-halfW, Math.min(halfW, target.x));
	target.y = Math.max(-halfH, Math.min(halfH, target.y));

	return target;
    }

    @BorrowedCode(source = "ChatGPT")
    private float normalizeAngle(float angle) {
	return (float)Math.atan2(Math.sin(angle), Math.cos(angle));
    }
}
