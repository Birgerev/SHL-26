package se.liu.birev657.hockeygame.hockey.objects.goal;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.EdgeShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;

import java.util.ArrayList;
import java.util.List;

public class Goal implements IRenderable
{
    public static final float GOAL_FRAME_WIDTH = 30.0f;
    public static final float GOAL_OUTER_WIDTH = 38.0f;
    public static final float GOAL_DEPTH = 11.0f;
    public static final float POST_RADIUS = 0.5f;
    public static final float GOAL_CREASE_DISTANCE = 50.0f;

    public Body body;
    public boolean topGoal;
    public long lastGoalTime;

    private final List<GoalListener> listeners = new ArrayList<>();
    private Texture goalTexture;
    private GoalSensor goalSensor;
    private GoalScoreLightEffect scoreLightEffect;
    public HockeyMatch match;

    public Goal(HockeyMatch match, Vector2 position, boolean topGoal) {
        this.match = match;
        this.topGoal = topGoal;

        if(topGoal)
            goalTexture = new Texture("goal_top.png");
        else
            goalTexture = new Texture("goal_bottom.png");
        match.renderManager.add(this);

        BodyDef def = new BodyDef();
        def.type = BodyDef.BodyType.StaticBody;
        def.position.set(position);

        body = match.world.createBody(def);

        goalSensor = new GoalSensor(this);

        //left post (drawing half a triangle since goal is round)
        createEdgeCollider(new Vector2(-GOAL_FRAME_WIDTH / 2, 0), new Vector2(-GOAL_OUTER_WIDTH / 2, GOAL_DEPTH/2), !topGoal);
        createEdgeCollider(new Vector2(-GOAL_OUTER_WIDTH / 2, GOAL_DEPTH/2), new Vector2(-GOAL_FRAME_WIDTH / 2, GOAL_DEPTH), !topGoal);

        //right post (drawing half a triangle since goal is round)
        createEdgeCollider(new Vector2(GOAL_FRAME_WIDTH / 2, 0), new Vector2(GOAL_OUTER_WIDTH / 2, GOAL_DEPTH/2), !topGoal);
        createEdgeCollider(new Vector2(GOAL_OUTER_WIDTH / 2, GOAL_DEPTH/2), new Vector2(GOAL_FRAME_WIDTH / 2, GOAL_DEPTH), !topGoal);

        //back post
        createEdgeCollider(new Vector2(-GOAL_FRAME_WIDTH / 2, GOAL_DEPTH), new Vector2(GOAL_FRAME_WIDTH / 2, GOAL_DEPTH), !topGoal);

        scoreLightEffect = new GoalScoreLightEffect(this);
        addGoalListener(goal1 -> lastGoalTime = TimeUtils.millis());
    }

    private void createEdgeCollider(Vector2 v1, Vector2 v2, boolean mirrorY){
        if(mirrorY) {
            v1.y = -v1.y;
            v2.y = -v2.y;
        }

        EdgeShape edge = new EdgeShape();
        edge.set(v1, v2);
        Fixture fixture = body.createFixture(edge, 0.0f);
        fixture.setFriction(0);
        fixture.setRestitution(0.25f);
        edge.dispose();
    }


    @Override public float getZPosition() {
        if(topGoal)
            return 10 - body.getPosition().y;
        else
            return 30 - body.getPosition().y;
    }


    @Override public void render(final SpriteBatch batch) {
        batch.draw(goalTexture,
                   body.getPosition().x - goalTexture.getWidth() / 2.0f,
                   body.getPosition().y - goalTexture.getHeight() / 2.0f);
    }

    public void dispose() {
	goalTexture.dispose();
    }

    public Body getBody() {
	return body;
    }

    public void addGoalListener(GoalListener listener) {
        listeners.add(listener);
    }

    public void removeGoalListener(GoalListener listener) {
        listeners.remove(listener);
    }

    public void notifyGoalScored() {
        for (GoalListener listener : listeners) {
            listener.onGoalScored(this);
        }
    }

}

