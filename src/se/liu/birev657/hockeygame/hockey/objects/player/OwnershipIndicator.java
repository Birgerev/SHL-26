package se.liu.birev657.hockeygame.hockey.objects.player;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import se.liu.birev657.hockeygame.IRenderable;
import se.liu.birev657.hockeygame.Main;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.FieldPlayer;
import se.liu.birev657.hockeygame.hockey.objects.puck.Puck;

public class OwnershipIndicator implements IRenderable
{

    private PlayerOwnerManager ownerManager;
    private ShapeRenderer shapeRenderer;
    private Texture texture;
    private Texture puckTexture;

    public OwnershipIndicator(PlayerOwnerManager ownerManager) {
	this.ownerManager = ownerManager;

	shapeRenderer = new ShapeRenderer();
	texture = new Texture("player/ownership_indicator.png");
	puckTexture = new Texture("player/ownership_indicator_puck.png");
	ownerManager.match.renderManager.add(this);
    }

    @Override public float getZPosition() {
	if(ownerManager.controlledPlayer == null) return 0;
	return 5 - ownerManager.controlledPlayer.body.getPosition().y;
    }

    @Override public void render(SpriteBatch batch){
	//Dont render if not owning a player
	if(ownerManager.controlledPlayer == null) return;

	Texture currectTexture = texture;
	if(((FieldPlayer)ownerManager.controlledPlayer).puckController.controlledPuck != null)
	    currectTexture = puckTexture;

	batch.draw(currectTexture,
		   ownerManager.controlledPlayer.body.getPosition().x - ((currectTexture.getWidth() * HockeyPlayer.PLAYER_TEXTURE_SIZE) /
									 2.0f),
		   HockeyPlayer.TEXTURE_Y_OFFSET + ownerManager.controlledPlayer.body.getPosition().y - ((currectTexture.getWidth() * HockeyPlayer.PLAYER_TEXTURE_SIZE) /
													 2.0f),
		   currectTexture.getWidth() * HockeyPlayer.PLAYER_TEXTURE_SIZE,
		   currectTexture.getHeight() * HockeyPlayer.PLAYER_TEXTURE_SIZE);
    }

    public void dispose(){
	shapeRenderer.dispose();
	puckTexture.dispose();
    }
}
