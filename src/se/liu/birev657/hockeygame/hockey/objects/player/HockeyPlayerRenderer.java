package se.liu.birev657.hockeygame.hockey.objects.player;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.Direction;

public interface HockeyPlayerRenderer
{
    public void updateTeamTextures();

    public TextureRegion getTexture();

    public void dispose();
}
