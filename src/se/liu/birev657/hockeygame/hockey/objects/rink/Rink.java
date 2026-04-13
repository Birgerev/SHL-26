package se.liu.birev657.hockeygame.hockey.objects.rink;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.EdgeShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.jonkv82.annotations.BorrowedCode;

public class Rink implements IRenderable
{
    private Texture rinkTexture = null;
    private RinkVisualOverlay visualOverlay = null;
    //public RinkIceTraceRenderer traceRenderer;
    private HockeyMatch match = null;

    public static final float RINK_WIDTH = 216;
    public static final float RINK_RADIUS = 50.0f;
    public static final float RINK_HEIGHT = 465;
    private static final float COLLIDER_Y_OFFSET = 3;


    public static final float GOAL_LINE_OFFSET = 201;//Goal line offset from middle of rink

    public Rink(HockeyMatch match) {
	this.match = match;
	rinkTexture = new Texture("hockey-rink.png");

	match.renderManager.add(this);

	createWallColliders();

	visualOverlay = new RinkVisualOverlay(match);
	//traceRenderer = new RinkIceTraceRenderer(this);
    }

    @Override public float getZPosition() { return -1000; }

    @Override
    public void render(SpriteBatch batch){
	batch.draw(rinkTexture, rinkTexture.getWidth() / -2.0f, rinkTexture.getHeight() / -2.0f);
    }

    private void createWallColliders() {
	BodyDef wallDef = new BodyDef();
	wallDef.type = BodyDef.BodyType.StaticBody;

	//Bottom wall
	createWallCollider(wallDef, 0, -RINK_HEIGHT / 2, RINK_WIDTH, 0.5f);
	//Top wall
	createWallCollider(wallDef, 0, RINK_HEIGHT / 2, RINK_WIDTH, 0.5f);
	//Left wall
	createWallCollider(wallDef, -RINK_WIDTH / 2, 0, 0.5f, RINK_HEIGHT);
	//Right wall
	createWallCollider(wallDef, RINK_WIDTH / 2, 0, 0.5f, RINK_HEIGHT);

	createCornerArcCollider(-RINK_WIDTH / 2.0f + RINK_RADIUS, RINK_HEIGHT / 2.0f - RINK_RADIUS, RINK_RADIUS, true, false);  //Top-left
	createCornerArcCollider(RINK_WIDTH / 2.0f - RINK_RADIUS, RINK_HEIGHT / 2.0f - RINK_RADIUS, RINK_RADIUS, false, false); //Top-right
	createCornerArcCollider(-RINK_WIDTH / 2.0f + RINK_RADIUS, -RINK_HEIGHT / 2.0f + RINK_RADIUS, RINK_RADIUS, true, true);   //Bottom-left
	createCornerArcCollider(RINK_WIDTH / 2.0f - RINK_RADIUS, -RINK_HEIGHT / 2.0f + RINK_RADIUS, RINK_RADIUS, false, true);  //Bottom-right
    }

    private void createWallCollider(BodyDef def, float x, float y, float width, float height) {
	y -= COLLIDER_Y_OFFSET;
	def.position.set(x, y);
	Body wall = match.world.createBody(def);

	PolygonShape shape = new PolygonShape();
	shape.setAsBox(width / 2, height / 2);

	Fixture fixture = wall.createFixture(shape, 0.0f);
	fixture.setFriction(0);
	fixture.setRestitution(0.95f);
	shape.dispose();
    }

    @BorrowedCode(source = "Chatgpt")
    private void createCornerArcCollider(float centerX, float centerY, float radius, boolean flipX, boolean flipY) {
	centerY -= COLLIDER_Y_OFFSET;
	int segments = 12; //More segments = smoother arc
	float angleStep = (float) (Math.PI / 2.0f / segments); //90 degrees arc

	BodyDef def = new BodyDef();
	def.type = BodyDef.BodyType.StaticBody;
	Body arcBody = match.world.createBody(def);

	for (int i = 0; i < segments; i++) {
	    float angle1 = i * angleStep;
	    float angle2 = (i + 1) * angleStep;

	    //Get arc points
	    float x1 = (float) Math.cos(angle1) * radius;
	    float y1 = (float) Math.sin(angle1) * radius;
	    float x2 = (float) Math.cos(angle2) * radius;
	    float y2 = (float) Math.sin(angle2) * radius;

	    //Flip if needed
	    if (flipX) { x1 = -x1; x2 = -x2; }
	    if (flipY) { y1 = -y1; y2 = -y2; }

	    //Offset to corner position
	    x1 += centerX;
	    y1 += centerY;
	    x2 += centerX;
	    y2 += centerY;

	    EdgeShape edge = new EdgeShape();
	    edge.set(new Vector2(x1, y1), new Vector2(x2, y2));

	    Fixture fixture = arcBody.createFixture(edge, 0.0f);
	    fixture.setFriction(0);
	    fixture.setRestitution(0.95f);
	    edge.dispose();
	}
    }

    public void dispose(){
	rinkTexture.dispose();
    }
}
