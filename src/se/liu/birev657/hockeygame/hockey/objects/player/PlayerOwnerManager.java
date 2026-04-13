package se.liu.birev657.hockeygame.hockey.objects.player;

import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.hockey.objects.player.controller.HockeyPlayerInputController;
import se.liu.birev657.hockeygame.hockey.objects.player.controller.IHockeyPlayerController;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.FieldPlayer;

public class PlayerOwnerManager
{
    public HockeyPlayer controlledPlayer = null;
    private IHockeyPlayerController previousController = null;
    private OwnershipIndicator indicator = null;
    public HockeyMatch match = null;

    public PlayerOwnerManager(HockeyMatch match){
        this.match = match;
        indicator = new OwnershipIndicator(this);
    }

    public void update(){
        HockeyPlayer puckPlayer = match.getPuckPlayer();

        if(puckPlayer != null &&
           puckPlayer instanceof FieldPlayer &&
           !puckPlayer.equals(controlledPlayer) &&
            puckPlayer.getTeam().equals(match.team1))    //Player is on player team
            takeControlOfPlayer((FieldPlayer) puckPlayer);
    }

    public void takeControlOfPlayer(FieldPlayer player){
        //Reassign previous controller
        if(controlledPlayer != null)
            controlledPlayer.controller = previousController;

        //Claim new player
        controlledPlayer = player;
        previousController = controlledPlayer.controller;
        controlledPlayer.controller = new HockeyPlayerInputController(player);
    }
}
