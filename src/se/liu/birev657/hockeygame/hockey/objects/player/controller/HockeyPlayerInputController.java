package se.liu.birev657.hockeygame.hockey.objects.player.controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayer;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.FieldPlayer;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.ShootVisualiser;
import se.liu.birev657.hockeygame.hockey.objects.puck.Puck;
import se.liu.jonkv82.annotations.BorrowedCode;

public class HockeyPlayerInputController implements IHockeyPlayerController
{
    private final ShootVisualiser shootVisualiser;
    private long shootChargeStartTime = -1;
    private final static float MIN_SHOOT_POWER = 100.0f;
    private final static float MAX_SHOOT_POWER = 2000.0f;
    private final static float MAX_CHARGE_TIME = 500.0f; //in ms

    private FieldPlayer player;

    public HockeyPlayerInputController(FieldPlayer player) {
        this.player = player;

	shootVisualiser = new ShootVisualiser(player.match);
	//TODO ownership indicator
    }

    @Override public void update() {

	float deltaTargetAngle = normalizeAngle(getTargetDirection(player).angleRad() - player.body.getAngle());

	player.trySetAiming(Gdx.input.isButtonPressed(Input.Buttons.RIGHT));

	//Set shoot visualiser values
	updateShootVisualiserValues();
	player.rotateTowards(getTargetDirection(player).angleRad());

	//We cant move until puck is spawned
	if(player.match.puck == null || player.match.puck.hidden) return;

	if (Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {
	    shootChargeStartTime = System.currentTimeMillis(); //Start charging
	}
	if (!Gdx.input.isButtonPressed(Input.Buttons.RIGHT) && shootChargeStartTime > 0){
	    //End charging and shoot
	    float powerRatio = shotPower01();
	    float power = MIN_SHOOT_POWER + powerRatio * (MAX_SHOOT_POWER - MIN_SHOOT_POWER);

	    player.puckController.shoot(getTargetDirection(player), power);
	    shootChargeStartTime = -1;
    	}

	if (!player.aiming) {
	    //if delta offset to target is error is huge (>180 deg), brake instead of accelerating
	    if (Gdx.input.isButtonPressed(Input.Buttons.LEFT) && Math.abs(deltaTargetAngle) > Math.PI / 2) {
		player.brake();
	    }
	    else if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT))
                player.accelerate();
        }
    }

    private void updateShootVisualiserValues() {
	if(player.aiming && player.puckController.controlledPuck != null){
	    shootVisualiser.mouseTarget = getMousePosInWorldSpace().cpy();
	}
	else {
	    shootVisualiser.mouseTarget = null;
	}
    }

    public Vector2 getTargetDirection(final HockeyPlayer player){
	Vector2 mousePos = getMousePosInWorldSpace();
	Vector2 playerPos = player.body.getPosition();
	Vector2 targetDirection = mousePos.cpy().sub(playerPos).nor();

	return targetDirection;
    }

    public Vector2 getMousePosInWorldSpace(){
	Vector3 mouseScreenPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
	Vector3 mouseWorldPos = player.match.camera.unproject(mouseScreenPos);
	return new Vector2(mouseWorldPos.x, mouseWorldPos.y);
    }

    public float shotPower01() {
	if(shootChargeStartTime < 0) return 0;
	long heldTime = System.currentTimeMillis() - shootChargeStartTime;
	float t = Math.min(heldTime / MAX_CHARGE_TIME, 1.0f);

	return t;
    }

    @BorrowedCode(source = "ChatGPT")
    private float normalizeAngle(float angle) {
	return (float)Math.atan2(Math.sin(angle), Math.cos(angle));
    }
}
