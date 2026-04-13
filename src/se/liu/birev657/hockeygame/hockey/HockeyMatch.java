package se.liu.birev657.hockeygame.hockey;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.Timer;
import se.liu.birev657.hockeygame.RenderManager;
import se.liu.birev657.hockeygame.hockey.objects.CameraController;
import se.liu.birev657.hockeygame.hockey.objects.RefereeObject;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayer;
import se.liu.birev657.hockeygame.hockey.objects.player.PlayerOwnerManager;
import se.liu.birev657.hockeygame.hockey.objects.player.controller.FieldPlayerAIController;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.FieldPlayer;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.TacticalPosition;
import se.liu.birev657.hockeygame.hockey.objects.player.goalie.GoaliePlayer;
import se.liu.birev657.hockeygame.physics.GameContactListenerManager;
import se.liu.birev657.hockeygame.hockey.objects.goal.Goal;
import se.liu.birev657.hockeygame.hockey.objects.rink.Rink;
import se.liu.birev657.hockeygame.hockey.objects.puck.Puck;
import se.liu.birev657.hockeygame.ui.GoalTextUI;
import se.liu.birev657.hockeygame.ui.MatchResultsUI;
import se.liu.birev657.hockeygame.ui.PeriodTextUI;
import se.liu.birev657.hockeygame.ui.ScoreBarUI;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class HockeyMatch
{
    public World world;
    public OrthographicCamera camera;

    public static final float PPM = 100.0f; //100 pixels = 1 meter
    private static final float CAMERA_WIDTH = 1920 / PPM;
    private static final float CAMERA_HEIGHT = 1080 / PPM;
    public static final float PERIOD_DURATION_SECONDS = 60;

    public GameContactListenerManager contactListener;

    public Rink rink = null;
    public Puck puck = null;
    public Goal goalTop, goalBottom = null;
    public Team team1 = null;
    public Team team2 = null;
    private CameraController cameraController = null;
    private ScoreBarUI scoreBar = null;
    private GoalTextUI goalTextUI = null;
    private PeriodTextUI periodTextUI = null;
    private MatchResultsUI matchResultsUI = null;
    private PlayerOwnerManager playerOwnerManager = null;
    private RefereeObject referee = null;
    public RenderManager renderManager = null;
    public int scoreTeam1 = 0;
    public int scoreTeam2 = 0;
    public long periodStartTime = -1;
    public int periodNumber = 0;
    public boolean gameOver = false;
    public boolean clickToEndGame = false;

    public HockeyMatch(RenderManager renderManager) {
        this.renderManager = renderManager;

        world = new World(new Vector2(0,0), true);
        camera = new OrthographicCamera(CAMERA_WIDTH, CAMERA_HEIGHT);
        contactListener = new GameContactListenerManager();
        world.setContactListener(contactListener);

        //Initialize rendermanager
        renderManager.camera = camera;
        renderManager.world = world;

        //Prepare UI classes
        scoreBar       = new ScoreBarUI(this);
        goalTextUI     = new GoalTextUI(this);
        periodTextUI   = new PeriodTextUI(this);
        matchResultsUI = new MatchResultsUI(this);

        //Prepare camera controller & player ownership manager
        cameraController   = new CameraController(camera);
        playerOwnerManager = new PlayerOwnerManager(this);

        //create rink & goals
        rink       = new Rink(this);
        goalTop    = new Goal(this, new Vector2(0, +Rink.GOAL_LINE_OFFSET), true);
        goalBottom = new Goal(this, new Vector2(0, -Rink.GOAL_LINE_OFFSET), false);
        goalTop.addGoalListener(this::scoreGoal);
        goalBottom.addGoalListener(this::scoreGoal);
        puck = new Puck(this, 0,0);

        createTeams();

        //Prepare game for start by resseting
        resetGame();
    }

    public void resetGame() {
        //clear any timers
        Timer.instance().clear();

        //reset all flags & scores
        scoreTeam1 = 0;
        scoreTeam2 = 0;
        periodNumber = 0;
        gameOver = false;
        clickToEndGame = false;
        matchResultsUI.show = false;

        //reset camera
        camera.position.set(0,0,0);
        camera.update();

        //hide puck
        puck.hide();

        //give initial control & faceoff
        FieldPlayer first = team1.getFieldPlayers().get(0);
        playerOwnerManager.takeControlOfPlayer(first);
        cameraController.setCameraTargetPlayer(first);

        spawnFaceoff(new Vector2());
    }

    private void createTeams() {
        team1 = new Team("BIF");
        team1.addPlayer(new FieldPlayer(this, 0, 0, TacticalPosition.CENTER_FORWARD));
        team1.addPlayer(new FieldPlayer(this, 0, 0, TacticalPosition.LEFT_WING));
        team1.addPlayer(new FieldPlayer(this, 0, 0, TacticalPosition.RIGHT_WING));
        team1.addPlayer(new FieldPlayer(this, 0, 0, TacticalPosition.LEFT_DEFENSE));
        team1.addPlayer(new FieldPlayer(this, 0, 0, TacticalPosition.RIGHT_DEFENSE));
        team1.addPlayer(new GoaliePlayer(this, goalBottom));

        team2 = new Team("LIF");
        team2.addPlayer(new FieldPlayer(this, 0, 0, TacticalPosition.CENTER_FORWARD));
        team2.addPlayer(new FieldPlayer(this, 0, 0, TacticalPosition.LEFT_WING));
        team2.addPlayer(new FieldPlayer(this, 0, 0, TacticalPosition.RIGHT_WING));
        team2.addPlayer(new FieldPlayer(this, 0, 0, TacticalPosition.LEFT_DEFENSE));
        team2.addPlayer(new FieldPlayer(this, 0, 0, TacticalPosition.RIGHT_DEFENSE));
        team2.addPlayer(new GoaliePlayer(this, goalTop));

        for(FieldPlayer player : team1.getFieldPlayers())
            player.setController(new FieldPlayerAIController(this, player));
        for(FieldPlayer player : team2.getFieldPlayers())
            player.setController(new FieldPlayerAIController(this, player));
    }

    public void startGame(){
        startNextPeriod();
    }

    public void periodOver(){
        //Set remaining period to really big number in between periods so this doesn't get called again
        periodStartTime = Long.MIN_VALUE;
        //TODO horn sound

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                if(periodNumber == 3)
                    endGame();
                else
                    startNextPeriod();
            }
        }, 4.0f);
    }

    private void endGame() {
        matchResultsUI.show = true;

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                clickToEndGame = true;
            }
        }, 2.0f);
    }

    private void startNextPeriod(){
        periodStartTime = TimeUtils.millis();
        periodNumber++;

        periodTextUI.showPeriodText(periodNumber);

        refereeStartDropPuck();
        spawnFaceoff(new Vector2());
    }

    public void refereeStartDropPuck(){
        puck.hide();
        puck.body.setTransform(new Vector2(0, 0), 0); //Move puck outside world
        referee = new RefereeObject(this, -10, 10);

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                puck.unhide();
                puck.body.setTransform(new Vector2(), 0);
                puck.setOwner(null);
                referee.playDropPuckAnimation();
            }
        }, referee.getRandomDropTime()); //delay in seconds

    }

    private void scoreGoal(Goal goal){
        cameraController.focusOnGoal(goal);
        goalTextUI.showGoalText();

        if(goal.topGoal)
            scoreTeam1++;
        else
            scoreTeam2++;

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                spawnFaceoff(new Vector2());
                refereeStartDropPuck();
                cameraController.clearCameraOverrideTarget();
            }
        }, 4.0f);
    }

    public void spawnFaceoff(Vector2 faceoffCenter){
        List<Vector2> team1Offsets = Arrays.asList(
                new Vector2( 0, -25),
                new Vector2(-40, -20),
                new Vector2( 40, -10),
                new Vector2(-30, -40),
                new Vector2( 30, -40)
        );

        int spawnIndex = 0;
        for (FieldPlayer player : team1.getFieldPlayers()) {
            Vector2 offset = team1Offsets.get(spawnIndex);
            Vector2 pos = faceoffCenter.cpy().add(offset);
            float angle = faceoffCenter.cpy().sub(pos).angleRad();

            player.body.setTransform(pos, angle);
            player.body.setLinearVelocity(0, 0);
            spawnIndex ++;
        }

        spawnIndex = 0;
        for (FieldPlayer player : team2.getFieldPlayers()) {
            Vector2 offset = team1Offsets.get(spawnIndex);
            Vector2 mirrored = new Vector2(-offset.x, -offset.y);
            Vector2 pos = faceoffCenter.cpy().add(mirrored);
            float angle = faceoffCenter.cpy().sub(pos).angleRad();

            player.body.setTransform(pos, angle);
            player.body.setLinearVelocity(0, 0);
            spawnIndex ++;
        }
    }

    public void render() {
        world.step(1 / 60.0f, 6, 2);

        playerOwnerManager.update();
        cameraController.setCameraTargetPlayer(playerOwnerManager.controlledPlayer);
        cameraController.update();

        //Detect period over, can't be done before game is started
        if(getPeriodRemainingSeconds() <= 0 && periodNumber != 0){
            periodOver();
        }

        if(clickToEndGame && Gdx.input.isButtonPressed(Input.Buttons.LEFT)){
            gameOver = true;//Let Main start a new game
            clickToEndGame = false;
        }
    }

    public List<HockeyPlayer> getPlayers() {
        return Stream.concat(team1.players.stream(), team2.players.stream())
                .collect(Collectors.toList());
    }

    public HockeyPlayer getPuckPlayer(){
        for(HockeyPlayer player : getPlayers()){
            if(player instanceof FieldPlayer &&     //Only field players can control puck
               ((FieldPlayer)player).puckController.controlledPuck != null)
                return player;
        }

        return null;
    }

    public float getPeriodRemainingSeconds(){
        return PERIOD_DURATION_SECONDS - (TimeUtils.timeSinceMillis(periodStartTime) / 1000.0f);
    }

    public boolean isGameOver() {
        return gameOver;
    }
}
