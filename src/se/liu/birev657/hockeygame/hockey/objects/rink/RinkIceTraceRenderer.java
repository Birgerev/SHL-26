package se.liu.birev657.hockeygame.hockey.objects.rink;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;

public class RinkIceTraceRenderer //implements IRenderable
{
    ///Work in progress class for drawing lines behind player
    /*
    private Rink rink;
    private ShapeRenderer traceRenderer;
    private TextureRegion iceRegion;
    private FrameBuffer iceBuffer;

    public RinkIceTraceRenderer(Rink rink) {
	this.rink = rink;

	iceBuffer = new FrameBuffer(Pixmap.Format.RGBA8888, (int) Rink.RINK_WIDTH, (int) Rink.RINK_HEIGHT, false);
	iceRegion = new TextureRegion(iceBuffer.getColorBufferTexture());
	iceRegion.flip(false, true); //Flip Y if needed

	traceRenderer = new ShapeRenderer();

	iceBuffer.begin();
	Gdx.gl.glClearColor(0, 0, 0, 0); //transparent
	Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
	iceBuffer.end();

	//Main.renderManager.add(this);
    }

    public void drawLine(int prevX, int prevY, int currentX, int currentY){
	prevX += Rink.RINK_WIDTH / 2;
	prevY += Rink.RINK_HEIGHT / 2;
	currentX += Rink.RINK_WIDTH / 2;
	currentY += Rink.RINK_HEIGHT / 2;

	iceBuffer.begin();
	traceRenderer.begin(ShapeRenderer.ShapeType.Line);
	traceRenderer.setColor(.85f, 1f, 1f, 0.15f); //light white/gray, semi-transparent
	traceRenderer.line(prevX, prevY, currentX, currentY);
	traceRenderer.end();
	iceBuffer.end();
    }

    @Override public float getZPosition() {
	return 5;
    }

    @Override public void render(final SpriteBatch batch) {
	//Flush the batch so we can safely use ShapeRenderer
	//batch.end();

	//traceRenderer.setProjectionMatrix(HockeyMatch.camera.combined);
	Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
	batch.draw(iceRegion, -Rink.RINK_WIDTH / 2, -Rink.RINK_HEIGHT / 2, (int) Rink.RINK_WIDTH, (int) Rink.RINK_HEIGHT); //scale as needed

	//Resume the batch for the rest game renders
	//batch.begin();
    }

    @Override public void dispose() {
	traceRenderer.dispose();
	iceBuffer.dispose();
    }*/
}
