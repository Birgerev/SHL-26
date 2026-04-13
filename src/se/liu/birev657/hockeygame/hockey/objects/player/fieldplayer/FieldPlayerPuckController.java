package se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.objects.puck.Puck;
import se.liu.birev657.hockeygame.hockey.objects.puck.PuckController;
import se.liu.birev657.hockeygame.physics.GameContactListenerManager;
import se.liu.jonkv82.annotations.BorrowedCode;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FieldPlayerPuckController implements PuckController
{
    private static final float SENSOR_RADIUS = 6.0f;
    public Puck controlledPuck = null;
    private long puckGrabDisabledUntilTime = 0;
    private FieldPlayer player = null;
    public Body sensorBody = null;
    private final List<Puck> overlappedPucks = new ArrayList<>();

    public FieldPlayerPuckController(FieldPlayer player){
        this.player = player;

        BodyDef def = new BodyDef();
        def.type = BodyDef.BodyType.KinematicBody;
        def.position.set(player.body.getPosition());

        sensorBody = player.match.world.createBody(def);

        CircleShape sensorShape = new CircleShape();
        sensorShape.setRadius(SENSOR_RADIUS);

        FixtureDef sensorFixture = new FixtureDef();
        sensorFixture.shape = sensorShape;
        sensorFixture.isSensor = true;
        Fixture fixture = sensorBody.createFixture(sensorFixture);
        fixture.setUserData(this);
        sensorShape.dispose();

        player.match.contactListener.beginContactListeners.add(this::beginPuckContact);
        player.match.contactListener.endContactListeners.add(this::endPuckContact);
        player.match.contactListener.beginContactListeners.add(this::tackleContact);
    }

    public void update(){
        //Follow the player's position
        //sensorBody.setTransform(player.body.getPosition(), 0);
        tryTakePuckControll();
        updateControlledPuckPosition();
    }

    private void tryTakePuckControll(){
        if (controlledPuck != null) return;
        if (TimeUtils.millis() < puckGrabDisabledUntilTime) return; //Puck cooldown active, don't grab

        for(Puck puck : overlappedPucks) {
            if (puck.getOwner() != null) continue;//Cant get control if it is already controlled

            puck.setOwner(this);
            return;
        }
    }

    @Override public void beginPuckControl(final Puck puck) {
        controlledPuck = puck;
    }

    @Override public void endPuckControl(final Puck puck) {
        controlledPuck = null;
    }

    public void addPuckGrabCooldown(float durationSeconds) {
        puckGrabDisabledUntilTime = TimeUtils.millis() + (long) (durationSeconds * 1000);
    }

    public void updateControlledPuckPosition(){
        updateControlledPuckPosition(get8DirectionAngle(player.body.getAngle()));
    }

    private void updateControlledPuckPosition(float angle) {

        Vector2 direction = new Vector2((float)Math.cos(angle), (float)Math.sin(angle)).nor();

        //Position puck a fixed distance in front of player
        Vector2 puckPosition = player.body.getPosition().cpy().add(direction.scl(10));

        sensorBody.setTransform(puckPosition, 0);

        if (controlledPuck == null) return;
        controlledPuck.body.setTransform(puckPosition, 0); //0 if you don't want to rotate the puck
        controlledPuck.body.setLinearVelocity(player.body.getLinearVelocity()); //Match player speed
    }

    public void shoot(Vector2 shootDirection, float shootPower) {
        if (controlledPuck == null) return; //No puck to shoot

        //Place puck on right side of player for this shot
        updateControlledPuckPosition(shootDirection.angleRad());

        //Apply impulse to puck
        controlledPuck.body.applyLinearImpulse(shootDirection.scl(shootPower), controlledPuck.body.getWorldCenter(), true);

        //Release puck control
        controlledPuck.setOwner(null); //Notify puck it is no longer controlled
        controlledPuck = null;
        player.lastShootTime = TimeUtils.millis();

        //Set no longer aiming
        player.aiming = false;

        addPuckGrabCooldown(0.5f);
    }

    public void tackleContact(final Contact contact) {
        Object a = contact.getFixtureA().getUserData();
        Object b = contact.getFixtureB().getUserData();

        if(a == null || b == null) return;
        if(!(a instanceof FieldPlayer && b instanceof FieldPlayer)) return;

        FieldPlayer player1 = (FieldPlayer) a;
        FieldPlayer player2 = (FieldPlayer) b;

        FieldPlayer puckPlayer = null;
        if(player1.puckController.controlledPuck != null)
            puckPlayer = player1;
        else if(player2.puckController.controlledPuck != null)
            puckPlayer = player2;
        else return;  //We only care when player 1 has a puck

        addPuckGrabCooldown(0.5f);

        if(!puckPlayer.puckController.equals(this)) return;   //Only tackle puck holder puck controller


        //Get velocity of each body at contact point
        Vector2 contactPoint = contact.getWorldManifold().getPoints()[0];
        Vector2 vel1 = player1.body.getLinearVelocityFromWorldPoint(contactPoint);
        Vector2 vel2 = player2.body.getLinearVelocityFromWorldPoint(contactPoint);
        //Relative velocity = vel1 - vel2
        Vector2 relativeVel = vel1.cpy().sub(vel2);

        //Drop puck
        Puck puck = puckPlayer.puckController.controlledPuck;
        puck.setOwner(null);

        //Add impact force to now freed puck
        puck.body.setLinearVelocity(puck.body.getLinearVelocity().add(relativeVel));
    }

    @BorrowedCode(source = "ChatGPT")
    private float get8DirectionAngle(float angle) {
        //Normalize angle to [0, 2π)
        angle = (angle % (float)(2 * Math.PI) + (float)(2 * Math.PI)) % (float)(2 * Math.PI);

        //Each of the 8 directions is 45 degrees (π/4 radians)
        float sectorSize = (float)(Math.PI / 4);
        int sector = Math.round(angle / sectorSize);

        return sector * sectorSize;
    }

    public void beginPuckContact(final Contact contact) {
        Object a = contact.getFixtureA().getUserData();
        Object b = contact.getFixtureB().getUserData();
        Puck puck = null;
        FieldPlayerPuckController involvedPlayer = null;

        if (a instanceof Puck) puck = (Puck) a;
        if (b instanceof Puck) puck = (Puck) b;

        if (a instanceof FieldPlayerPuckController) involvedPlayer = (FieldPlayerPuckController) a;
        if (b instanceof FieldPlayerPuckController) involvedPlayer = (FieldPlayerPuckController) b;

        if(puck == null || involvedPlayer == null) return;
        if(!Objects.equals(involvedPlayer, this)) return;  //We only care about this involvedPlayer
        if(overlappedPucks.contains(puck)) return;

        overlappedPucks.add(puck);
    }

    public void endPuckContact(final Contact contact) {
        Object a = contact.getFixtureA().getUserData();
        Object b = contact.getFixtureB().getUserData();
        Puck puck = null;
        FieldPlayerPuckController involvedPlayer = null;

        if (a instanceof Puck) puck = (Puck) a;
        if (b instanceof Puck) puck = (Puck) b;

        if (a instanceof FieldPlayerPuckController) involvedPlayer = (FieldPlayerPuckController) a;
        if (b instanceof FieldPlayerPuckController) involvedPlayer = (FieldPlayerPuckController) b;

        if(puck == null || involvedPlayer == null) return;
        if(!Objects.equals(involvedPlayer, this)) return;  //We only care about this involvedPlayer
        if(!overlappedPucks.contains(puck)) return;

        overlappedPucks.remove(puck);
    }
}
