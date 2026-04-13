package se.liu.birev657.hockeygame;

import com.badlogic.gdx.math.Vector2;
import se.liu.jonkv82.annotations.BorrowedCode;

public enum Direction
{
    NORTH(0),
    NORTHEAST(1),
    EAST(2),
    SOUTHEAST(3),
    SOUTH(4),
    SOUTHWEST(5),
    WEST(6),
    NORTHWEST(7);

    public final int index;

    Direction(int index) {
	this.index = index;
    }

    @BorrowedCode(source = "ChatGPT")
    public static Direction fromVector(Vector2 direction) {
	if (direction.isZero(0.1f)) return SOUTH; //default direction when idle

	float angle = direction.angleDeg();

	if (angle >= 337.5f || angle < 22.5f) return EAST;
	if (angle >= 22.5f && angle < 67.5f) return NORTHEAST;
	if (angle >= 67.5f && angle < 112.5f) return NORTH;
	if (angle >= 112.5f && angle < 157.5f) return NORTHWEST;
	if (angle >= 157.5f && angle < 202.5f) return WEST;
	if (angle >= 202.5f && angle < 247.5f) return SOUTHWEST;
	if (angle >= 247.5f && angle < 292.5f) return SOUTH;
	if (angle >= 292.5f && angle < 337.5f) return SOUTHEAST;

	return SOUTH; //fallback
    }
}
