package se.liu.birev657.hockeygame.hockey.objects.puck;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayer;

public class Puck implements IRenderable
{
    private ShapeRenderer shapeRenderer = null;
    public Body body = null;
    private Texture puckTexture = null;
    private PuckController owner = null;

    private static final float COLLIDER_RADIUS = 1.5f;
    public boolean hidden;

    public Puck(final HockeyMatch match, final float x, final float y) {
        shapeRenderer = new ShapeRenderer();
        puckTexture = new Texture("puck.png");
        match.renderManager.add(this);

        //Spawn puck
        BodyDef bodyDefenition = new BodyDef();
        bodyDefenition.type = BodyDef.BodyType.DynamicBody;
        bodyDefenition.position.set(x, y);
        body = match.world.createBody(bodyDefenition);

        //Create collider
        CircleShape shape = new CircleShape();
        shape.setRadius(COLLIDER_RADIUS);
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1.0f;
        fixtureDef.friction = 0.1f; //Friction against walls
        fixtureDef.restitution = 0.4f; //Bounciness
        Fixture fixture = body.createFixture(fixtureDef);
        body.setLinearDamping(0.3f);//Ice friction
        shape.dispose();

        //For identifying physics puck
        fixture.setUserData(this);
    }

    public void setOwner(PuckController controller) {
        if(owner != null) owner.endPuckControl(this);

        owner = controller;
        if(owner != null) owner.beginPuckControl(this);
    }

    public void releasePuck() {
        setOwner(null);
    }

    public PuckController getOwner() { return owner; }

    @Override public float getZPosition() { return 10 - body.getPosition().y; }

    @Override public void render(SpriteBatch batch){
        if(hidden) return;
        batch.draw(puckTexture,
               body.getPosition().x - puckTexture.getWidth() / 2.0f,
               body.getPosition().y - puckTexture.getHeight() / 2.0f);
    }

    public void dispose(){
        shapeRenderer.dispose();
    }

    public void hide() {
        hidden = true;
    }

    public void unhide() {
        hidden = false;
    }
}
