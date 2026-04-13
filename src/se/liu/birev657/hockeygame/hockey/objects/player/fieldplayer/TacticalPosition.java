package se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer;

import com.badlogic.gdx.math.Vector2;

public enum TacticalPosition
{
    CENTER_FORWARD (  0,  -40),
    LEFT_WING      ( -90, 00),
    RIGHT_WING     (  90, 00),
    LEFT_DEFENSE   ( -60, -80),
    RIGHT_DEFENSE  (  60, -80);

    public final Vector2 offset;
    TacticalPosition(float ox, float oy) {
	this.offset = new Vector2(ox, oy);
    }
    public boolean isForward() {
        return this == LEFT_WING || this == CENTER_FORWARD || this == RIGHT_WING;
    }
}
