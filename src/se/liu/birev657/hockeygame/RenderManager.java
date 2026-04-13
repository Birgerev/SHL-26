package se.liu.birev657.hockeygame;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.World;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.objects.CameraController;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RenderManager
{
    private final static boolean DEBUG_DRAW_COLLIDERS = false;
    private List<IRenderable> renderables = new ArrayList<>();
    private Box2DDebugRenderer debugRenderer = null;
    public Camera camera = null;
    public World world = null;

    public RenderManager(){
	debugRenderer = new Box2DDebugRenderer();
    }

    public void add(IRenderable r) {
	renderables.add(r);
    }

    public void renderAll(){
	//Sort renderables by Z-pos so they are rendered in order
	renderables.sort(Comparator.comparing(IRenderable::getZPosition));

	SpriteBatch batch = new SpriteBatch();
	batch.begin();
	for (IRenderable r : renderables) {
	    batch.setProjectionMatrix(camera.combined);
	    r.render(batch);
	}
	batch.end();

	if(DEBUG_DRAW_COLLIDERS)
	    debugRenderer.render(world, camera.combined);
    }

    public void disposeAll(){
	for (IRenderable r : renderables) {
	    if(r == null) continue;
	    r.dispose();
	}
	renderables.clear();
    }
}
