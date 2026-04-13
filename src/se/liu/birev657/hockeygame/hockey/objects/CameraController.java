package se.liu.birev657.hockeygame.hockey.objects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import se.liu.birev657.hockeygame.hockey.objects.goal.Goal;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayer;
import se.liu.birev657.hockeygame.hockey.objects.player.controller.HockeyPlayerInputController;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.FieldPlayer;

public class CameraController
{
    private static final float GOAL_SCORE_ZOOM = 10;
    private final static float DEFAULT_ZOOM = 16.0f;
    private final static float AIM_EXTRA_ZOOM = -0.5f;
    private final static float CHARGED_SHOT_EXTRA_ZOOM = 3.0f;
    private static final float MAX_MOUSE_LOOK_AHEAD_DISTANCE = 10;
    private static final float MAX_VELOCITY_LOOK_AHEAD_DISTANCE = 40.0f;

    private final static float POSITION_LERP_SPEED = 5.0f;
    private final static float ZOOM_LERP_SPEED = 2.0f;

    private HockeyPlayer targetPlayer = null;
    private OrthographicCamera camera = null;
    private Vector2 overrideTarget = null;
    private float overrideZoom = 0;

    private final Vector2 currentPosition = new Vector2();

    public CameraController(OrthographicCamera camera) {
	//TODO subtle look ahead when press skate
	this.camera = camera;
	this.currentPosition.set(camera.position.x, camera.position.y);
    }

    public void setCameraTargetPlayer(HockeyPlayer player) {
	this.targetPlayer = player;
    }

    public void setCameraOverrideTarget(Vector2 target) {
	this.overrideTarget = target;
    }

    public void clearCameraOverrideTarget() {
	this.overrideTarget = null;
    }

    public void update() {
	Vector2 targetPos = getTargetPosition();
	float targetZoom = getTargetZoom();

	if (overrideTarget != null) {
	    targetPos = overrideTarget;
	    targetZoom = overrideZoom;
	}

	currentPosition.lerp(targetPos, Gdx.graphics.getDeltaTime() * POSITION_LERP_SPEED);
	camera.position.set(currentPosition.x, currentPosition.y, 0);

	camera.zoom += (targetZoom - camera.zoom) * Gdx.graphics.getDeltaTime() * ZOOM_LERP_SPEED;
	camera.update();
    }

    public Vector2 getTargetPosition() {
	if (targetPlayer == null) {
	    return new Vector2(0, 0);
	}

	//When aiming: use mouse look-ahead
	if (targetPlayer instanceof FieldPlayer && ((FieldPlayer) targetPlayer).aiming) {
	    Vector2 mousePos = ((HockeyPlayerInputController) targetPlayer.controller).getMousePosInWorldSpace();
	    float lookAheadDistance = Math.min(MAX_MOUSE_LOOK_AHEAD_DISTANCE, mousePos.len());
	    Vector2 clampedMousePos = mousePos.nor().scl(lookAheadDistance);
	    return targetPlayer.body.getPosition().cpy().add(clampedMousePos);
	}

	//When not aiming: use velocity-based look-ahead
	Vector2 velocity = targetPlayer.body.getLinearVelocity();
	if (velocity.len2() > 0.0001f) {
	    Vector2 lookAhead = velocity.cpy().nor().scl(Math.min(velocity.len(), MAX_VELOCITY_LOOK_AHEAD_DISTANCE));
	    return targetPlayer.body.getPosition().add(lookAhead);
	}

	return targetPlayer.body.getPosition();
    }

    public void focusOnGoal(Goal goal) {
	overrideTarget = goal.body.getPosition();
	overrideZoom = GOAL_SCORE_ZOOM;
    }

    public float getTargetZoom() {
	float zoom = DEFAULT_ZOOM;
	//Default zoom if not targeting player
	if (!(targetPlayer instanceof FieldPlayer)) {
	    return zoom;
	}

	//Extra zoom out effect when aiming & shooting
	if (((FieldPlayer) targetPlayer).aiming) {
	    zoom += AIM_EXTRA_ZOOM;
	}
	if (((FieldPlayer) targetPlayer).aiming && ((FieldPlayer) targetPlayer).puckController.controlledPuck != null) {
	    zoom += CHARGED_SHOT_EXTRA_ZOOM * ((HockeyPlayerInputController) targetPlayer.controller).shotPower01();
	}

	return zoom;
    }
}
