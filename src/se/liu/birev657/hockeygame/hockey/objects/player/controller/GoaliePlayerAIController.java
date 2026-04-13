package se.liu.birev657.hockeygame.hockey.objects.player.controller;

import com.badlogic.gdx.math.Vector2;
import se.liu.birev657.hockeygame.hockey.objects.goal.Goal;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayer;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.FieldPlayer;
import se.liu.birev657.hockeygame.hockey.objects.player.goalie.GoaliePlayer;
import se.liu.birev657.hockeygame.hockey.objects.puck.Puck;
import se.liu.jonkv82.annotations.BorrowedCode;

public class GoaliePlayerAIController implements IHockeyPlayerController
{
    private static final float SPEED = 2.0f;

    //Vertical thresholds
    private static final float NEAR_DISTANCE = 25.0f;  //puck very close vertically
    private static final float FAR_DISTANCE  = 50.0f;  //puck farther away vertically

    private GoaliePlayer player;

    public GoaliePlayerAIController(GoaliePlayer player) {
        this.player = player;
    }

    @Override public void update() {
        move(player);
    }

    public void move(final GoaliePlayer goalie){
        if(goalie.match.puck == null) return;

        float deltaX = getTargetXPosition(goalie) - goaliePos(goalie).x;
        float deltaY = getTargetYPosition(goalie) - goaliePos(goalie).y;

        goalie.body.setLinearVelocity(deltaX * SPEED, deltaY * SPEED);
        goalie.body.setTransform(goalie.body.getPosition(), getGoalieAngle(goalie));
    }

    @BorrowedCode(source = "ChatGPT")
    public float getTargetXPosition(final GoaliePlayer goalie){
        float targetX = puckPos().x;

        Vector2 puckPos = goalie.match.puck.body.getPosition();
        Vector2 puckVel = goalie.match.puck.body.getLinearVelocity();

        //If puck is owned or moving vertically too slowly, just track it directly
        if (goalie.match.puck.getOwner() != null || Math.abs(puckVel.y) < 0.01f) {
            return clampToGoal(puckPos.x, goalie);
        }

        float goalieY = goalie.body.getPosition().y;

        //Time to reach the goalie’s Y position
        float timeToGoalie = (goalieY - puckPos.y) / puckVel.y;

        //If puck is moving away or time is too large, track current X
        if (timeToGoalie < 0 || timeToGoalie > 2.0f) {
            return clampToGoal(puckPos.x, goalie);
        }

        float predictedX = puckPos.x + puckVel.x * timeToGoalie;

        return clampToGoal(predictedX, goalie);
    }

    @BorrowedCode(source = "ChatGPT")
    public float getTargetYPosition(final GoaliePlayer goalie) {
        Vector2 puckPos   = goalie.match.puck.body.getPosition();
        Vector2 goaliePos = goalPos(goalie);
        float goalLineY   = goaliePos.y;        //the fixed Y of the goal line
        final float CREASE_OFFSET = 20.0f;

        //pick which way the crease is from the goal line
        float creaseLineY = goalie.goal.topGoal
                            ? goalLineY - CREASE_OFFSET   //top goal: crease is above goal line
                            : goalLineY + CREASE_OFFSET;  //bottom goal: crease is below goal line

        //If puck is behind the net, stay on the goal line
        if ((goalie.goal.topGoal && puckPos.y > goalLineY) ||
            (!goalie.goal.topGoal && puckPos.y < goalLineY)) {
            return goalLineY;
        }

        //Use only vertical distance for interpolation
        float distanceToPuck = Math.abs(puckPos.y - goaliePos.y);

        //Normalize into [0..1]
        float t = (distanceToPuck - NEAR_DISTANCE) / (Goal.GOAL_CREASE_DISTANCE - NEAR_DISTANCE);
        t = Math.max(0.0f, Math.min(1.0f, t));

        //t=0 → stay deep on goal line; t=1 → challenge out at crease
        return goalLineY + t * (creaseLineY - goalLineY);
    }

    private Vector2 puckPos(){
        return player.match.puck.body.getPosition();
    }

    private Vector2 goaliePos(GoaliePlayer goalie){
         return goalie.body.getPosition();
    }

    private Vector2 goalPos(GoaliePlayer goalie){
        return goalie.goal.getBody().getPosition();
    }

    //Clamp to within goal frame
    private float clampToGoal(float x, GoaliePlayer goalie) {
        float goalLeft = goalPos(goalie).x - Goal.GOAL_FRAME_WIDTH / 2.0f;
        float goalRight = goalPos(goalie).x + Goal.GOAL_FRAME_WIDTH / 2.0f;
        return Math.min(Math.max(x, goalLeft), goalRight);
    }

    @BorrowedCode(source = "ChatGPT")
    public float getGoalieAngle(final GoaliePlayer goalie) {
        Vector2 goalCenter = goalPos(goalie);
        Vector2 goaliePos  = goalie.body.getPosition();

        //2) Build the direction vector
        Vector2 dir = goaliePos.cpy().sub(goalCenter);

        //3) Compute angle in radians (0 = right, +π/2 = up, etc)
        return (float)Math.atan2(dir.y, dir.x);
    }
}
