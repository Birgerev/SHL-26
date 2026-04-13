package se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.objects.puck.Puck;
import se.liu.birev657.hockeygame.hockey.objects.puck.PuckController;

public class ShootVisualiser implements IRenderable
{
    public Vector2 mouseTarget = null;

    private ShapeRenderer shapeRenderer = null;
    private HockeyMatch match = null;

    public ShootVisualiser(HockeyMatch match) {
	this.match = match;
	shapeRenderer = new ShapeRenderer();
	match.renderManager.add(this);
    }

    @Override public float getZPosition() { return 90000; }

    @Override public void render(SpriteBatch batch){
	//We don't render if line target is null
	if(mouseTarget == null) return;

	//Flush the batch so we can safely use ShapeRenderer
	batch.end();

	shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
	shapeRenderer.setProjectionMatrix(match.camera.combined);

	shapeRenderer.setColor(Color.RED);
	shapeRenderer.line(match.puck.body.getPosition().x, match.puck.body.getPosition().y, mouseTarget.x, mouseTarget.y); //Draw a line from (100, 100) to (200, 200)

	shapeRenderer.setColor(Color.GREEN);
	shapeRenderer.end();

	//Resume the batch for the rest game renders
	batch.begin();
    }

    public void dispose(){
	shapeRenderer.dispose();
    }
}
