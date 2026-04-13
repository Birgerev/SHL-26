package se.liu.birev657.hockeygame.hockey.objects.player.controller;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.utils.TimeUtils;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.objects.goal.Goal;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayer;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.FieldPlayer;
import se.liu.birev657.hockeygame.hockey.objects.puck.Puck;
import se.liu.birev657.hockeygame.hockey.objects.rink.Rink;
import se.liu.jonkv82.annotations.BorrowedCode;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class FieldPlayerAIController implements IHockeyPlayerController
{
    private static final float STAY_IN_POSITION_RADIUS = 50.0f;
    private static final float SHOOT_RANGE = 60.0f;
    private static final float SHOOT_POWER = 900.0f;

    private static final float ACCELERATION_COOLDOWN = 0.3f; //The lower this is the quicker ai will be
    private static final int X_CLOSEST_PLAYERS_SHOULD_TACKLE = 2;

    private FieldPlayer player;
    private long lastAccelerationTime;
    private HockeyMatch match;

    public FieldPlayerAIController(HockeyMatch match, FieldPlayer player) {
        this.match = match;
        this.player = player;
    }

    @Override public void update(){
        //We cant move until puck is spawned
        if(puck() == null || puck().hidden) return;
        //Stop moving if just scored
        if(TimeUtils.millis() - match.goalBottom.lastGoalTime < 4000 || TimeUtils.millis() - match.goalTop.lastGoalTime < 4000) return;

        if(isPuckFree()){
            if(closestTeamPlayerToPuck()){
                moveForBodyPredicted(puck().body);
            }else{
                stayInPosition();
            }

	}else{
            //Puck is controlled
            if(isTeamInControlOfPuck()){
                if(weHavePuck()){
                    moveForPosition(opposingTeamGoalCreasePosition());
                    maybeShoot();
                    //TODO pass if pressured /
                    //TODO pass other player has a better shot at goal
                }else{
                    stayInPosition();
                }

	    }else{
                //Puck is controlled by opposing team
                //Try to tackle puck holder if we are closest to opposing teams puck holder
                if(getTeamPlayersSortedByPuckDistance(true).indexOf(this) < X_CLOSEST_PLAYERS_SHOULD_TACKLE){
                    moveForBodyPredicted(puck().body);
                }else{
                    stayInPosition();
                    //TODO could prevent passes by standing between puck and other players
                }
	    }
        }
    }

    private void maybeShoot() {
        if (!weHavePuck()) return;

        Vector2 playerPos = player.body.getPosition();
        Vector2 goalPos = opposingTeamGoal().body.getPosition();
        float distToGoal = playerPos.dst(goalPos);

        if (distToGoal > SHOOT_RANGE) return;

        //We randomize a horizontal position between the goal posts to shoot at
        float halfWidth = Goal.GOAL_FRAME_WIDTH / 2.0f;
        float randomOffset = MathUtils.random(-halfWidth, halfWidth);

        Vector2 aimTarget = new Vector2(goalPos.x + randomOffset, goalPos.y);
        shootForPosition(aimTarget);
    }


    @BorrowedCode(source = "ChatGPT")
    private void shootForPosition(Vector2 target) {
        //1) compute D = direction from puck to target
        Vector2 puckPos  = puck().body.getPosition();
        Vector2 D = target.cpy().sub(puckPos).nor();

        //2) get the player's (inherited) velocity
        Vector2 vPlayer = player.body.getLinearVelocity();

        //3) build the raw impulse vector = P*D - vPlayer
        Vector2 rawImpulse = D.scl(SHOOT_POWER).sub(vPlayer);

        //4) normalize for direction
        Vector2 shootDir = rawImpulse.nor();

        //5) fire
        player.puckController.shoot(shootDir, SHOOT_POWER);
    }

    @BorrowedCode(source = "ChatGPT")
    private void moveForBodyPredicted(Body body) {
        //1) gather data
        Vector2 playerPosition = player.body.getPosition();
        Vector2 targetPosition = body.getPosition();
        Vector2 targetVelocity = body.getLinearVelocity();
        float speed = FieldPlayer.MAX_SPEED/2;//player.body.getLinearVelocity().len();  //or peek from player

        //2) time to reach current position (very rough!)
        float distance     = targetPosition.dst(playerPosition);
        float timeToReach  = distance / speed;

        //3) predict future position
        Vector2 predicted  = targetPosition.cpy().mulAdd(targetVelocity, timeToReach);

        //4) (optional) clamp predicted inside rink
        float halfW = Rink.RINK_WIDTH / 2.0f;
        float halfH = Rink.RINK_HEIGHT / 2.0f;
        predicted.x = MathUtils.clamp(predicted.x, -halfW, halfW);
        predicted.y = MathUtils.clamp(predicted.y, -halfH, halfH);

        //6) steer & go
        moveForPosition(predicted);
    }

    private void stayInPosition() {
        stayWithinCircle(player.getTacticalTargetPosition(), STAY_IN_POSITION_RADIUS);
    }

    private void stayWithinCircle(Vector2 target, float radius) {
        Vector2 deltaTargetPos = target.cpy().sub(player.body.getPosition());
        Vector2 faceTowardsPosition = null;

        if(deltaTargetPos.len() > radius){
            //Start moving towards circle
            tryAccelerate();
            faceTowardsPosition = target;
        }else {
            player.brake();
            faceTowardsPosition = puck().body.getPosition();
        }

        float targetFaceAngle = faceTowardsPosition.cpy().sub(player.body.getPosition()).angleRad();
        player.rotateTowards(targetFaceAngle);
    }

    private void moveForPosition(Vector2 target) {
        Vector2 currentPos = player.body.getPosition();
        Vector2 toTarget   = target.cpy().sub(currentPos);

        float desiredAngle = toTarget.angleRad();

        player.rotateTowards(desiredAngle);

        float currentAngle = player.body.getAngle();
        float deltaAngle   = normalizeAngle(desiredAngle - currentAngle);

        if (Math.abs(deltaAngle) < Math.PI)
            tryAccelerate();
        else player.brake();
    }

    private boolean isTeamInControlOfPuck(){
        if(isPuckFree()) return false;
        HockeyPlayer puckPlayer = match.getPuckPlayer();
        if(puckPlayer == null) return false;

        return puckPlayer.getTeam().equals(player.getTeam());
    }

    private boolean weHavePuck(){
        return player.puckController.controlledPuck != null;
    }

    private boolean isPuckFree(){
        return puck().getOwner() == null;
    }

    private Puck puck(){
        return match.puck;
    }

    private Vector2 opposingTeamGoalCreasePosition() {  //The outer crease position in front of the goal
        Vector2 position = opposingTeamGoal().body.getPosition();
        if(opposingTeamGoal().topGoal)
            position.add(0, -Goal.GOAL_CREASE_DISTANCE);
        else
            position.add(0, Goal.GOAL_CREASE_DISTANCE);

        return position;
    }

    private Goal opposingTeamGoal() {
        boolean isTeam1 = match.team1.players.contains(player);
        return isTeam1 ? match.goalTop : match.goalBottom;
    }

    private void tryAccelerate() {
        if (TimeUtils.millis() - lastAccelerationTime > ACCELERATION_COOLDOWN * 1000) {
            player.accelerate();
            lastAccelerationTime = TimeUtils.millis();
        }
    }

    private List<FieldPlayer> getPlayersSortedByPuckDistance() {
        Vector2 puckPos = puck().body.getPosition();
        return match.getPlayers().stream()
                .filter(fp -> fp instanceof FieldPlayer)
                .map(fp -> (FieldPlayer) fp)
                .sorted(Comparator.comparing(fp -> fp.body.getPosition().dst2(puckPos)))
                .collect(Collectors.toList());
    }

    private List<FieldPlayer> getTeamPlayersSortedByPuckDistance(boolean ourTeam) {
        return getPlayersSortedByPuckDistance().stream()
                .filter(fp -> (Objects.equals(fp.getTeam(), player.getTeam()) == ourTeam))
                .collect(Collectors.toList());
    }

    private boolean closestTeamPlayerToPuck(){
        return getTeamPlayersSortedByPuckDistance(true).get(0).equals(player);
    }

    private boolean closestPlayerToPuck(){
        return getPlayersSortedByPuckDistance().get(0).equals(player);
    }

    @BorrowedCode(source = "ChatGPT")
    private float normalizeAngle(float angle) {
        return (float)Math.atan2(Math.sin(angle), Math.cos(angle));
    }
}
