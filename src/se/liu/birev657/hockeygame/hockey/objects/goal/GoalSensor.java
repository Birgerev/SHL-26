package se.liu.birev657.hockeygame.hockey.objects.goal;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.objects.puck.Puck;
import se.liu.birev657.hockeygame.physics.GameContactListenerManager;

import java.util.Objects;

import static se.liu.birev657.hockeygame.hockey.objects.goal.Goal.GOAL_DEPTH;
import static se.liu.birev657.hockeygame.hockey.objects.goal.Goal.GOAL_FRAME_WIDTH;

public class GoalSensor
{
    private Goal goal;
    private Body sensorBody;

    public GoalSensor(Goal goal){
        this.goal = goal;

        Vector2 sensorCenter = new Vector2(0, -GOAL_DEPTH / 2.0f);
        //Mirror sensor center if this is top goal
        if(goal.topGoal) sensorCenter = new Vector2(0, GOAL_DEPTH / 2.0f);
        sensorCenter.add(new Vector2(goal.body.getPosition().x, goal.body.getPosition().y));

        BodyDef def = new BodyDef();
        def.type = BodyDef.BodyType.StaticBody;
        def.position.set(sensorCenter);

        sensorBody = goal.body.getWorld().createBody(def);

        //Add sensor for scoring detection
        PolygonShape sensorShape = new PolygonShape();
        sensorShape.setAsBox(GOAL_FRAME_WIDTH / 2.0f, GOAL_DEPTH / 2.2f, new Vector2(0, 0), 0);

        FixtureDef sensorFixture = new FixtureDef();
        sensorFixture.shape = sensorShape;
        sensorFixture.isSensor = true;
        Fixture fixture = sensorBody.createFixture(sensorFixture);
        fixture.setUserData(this);
        sensorShape.dispose();

        goal.match.contactListener.beginContactListeners.add(this::beginContact);
    }

    public void beginContact(final Contact contact) {
        Object a = contact.getFixtureA().getUserData();
        Object b = contact.getFixtureB().getUserData();

        Puck puck = null;
        GoalSensor sensor = null;

        if (a instanceof Puck) puck = (Puck) a;
        if (b instanceof Puck) puck = (Puck) b;

        if (a instanceof GoalSensor) sensor = (GoalSensor) a;
        if (b instanceof GoalSensor) sensor = (GoalSensor) b;

        if (puck == null) return;
        if (!Objects.equals(sensor, this)) return;
        if (TimeUtils.timeSinceMillis(goal.lastGoalTime) < 4000) return; //Cooldown to prevent duplicate calls
        if (puck.getOwner() != null) return; //only allow free pucks

        goal.notifyGoalScored();
    }
}
