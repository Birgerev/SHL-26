package se.liu.birev657.hockeygame.hockey.objects.player;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.Team;
import se.liu.birev657.hockeygame.hockey.objects.player.controller.IHockeyPlayerController;
import se.liu.birev657.hockeygame.hockey.objects.player.goalie.GoaliePlayerRenderer;

public abstract class HockeyPlayer implements IRenderable
{
    public static  final float PLAYER_TEXTURE_SIZE = 0.75f;
    public static final float TEXTURE_Y_OFFSET = 6;


    public long lastAccelerateTime;
    public long lastShootTime;
    public long lastAimStopTime;
    public Body body = null;
    private Team team = null;
    public HockeyMatch match = null;

    private ShapeRenderer shapeRenderer = null;
    protected HockeyPlayerRenderer renderer = null;
    public IHockeyPlayerController controller = null;


    protected HockeyPlayer(final HockeyMatch match, final float x, final float y) {
        this.match = match;
        shapeRenderer = new ShapeRenderer();
        match.renderManager.add(this);

        //Spawn body
        BodyDef bodyDefenition = new BodyDef();
        bodyDefenition.type = BodyDef.BodyType.DynamicBody;
        bodyDefenition.position.set(x, y);
        body = match.world.createBody(bodyDefenition);

        //Create collider
        CircleShape shape = new CircleShape();
        shape.setRadius(getColliderRadius());
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1.0f;
        fixtureDef.friction = 0.0f; //Friction against walls
        fixtureDef.restitution = 0.2f; //Bounciness
        Fixture fixture = body.createFixture(fixtureDef);
        body.setLinearDamping(0.3f);//Ice friction
        shape.dispose();

        //For identifying player
        fixture.setUserData(this);
    }

    protected void update(){
        if(controller == null) return;

        //HockeyMatch.match.rink.traceRenderer.drawLine((int) body.getPosition().x, (int) body.getPosition().y, (int) body.getPosition().x, (int)  body.getPosition().y);
        body.setAngularVelocity(0);
        controller.update();
    }

    public void setRenderer(HockeyPlayerRenderer renderer){
        this.renderer = renderer;
    }

    public void setController(IHockeyPlayerController controller){
        this.controller = controller;
    }

    public float getColliderRadius() { return 5.0f; }

    @Override public float getZPosition() { return 20 - body.getPosition().y; }

    @Override public void render(SpriteBatch batch){
        update();

        TextureRegion texture = renderer.getTexture();
        batch.draw(texture,
               body.getPosition().x - ((texture.getRegionWidth() * PLAYER_TEXTURE_SIZE) / 2.0f),
                   TEXTURE_Y_OFFSET + body.getPosition().y - ((texture.getRegionHeight() * PLAYER_TEXTURE_SIZE) / 2.0f),
                   texture.getRegionWidth() * PLAYER_TEXTURE_SIZE,
                   texture.getRegionHeight() * PLAYER_TEXTURE_SIZE);
    }

    public void joinTeam(Team team){
        //Avoid infinite callback
        if(team.equals(this.team)) return;

        this.team = team;
        team.addPlayer(this);
        renderer.updateTeamTextures();
    }

    public Team getTeam(){ return team; }

    public void dispose(){
        shapeRenderer.dispose();
        renderer.dispose();
    }
}
