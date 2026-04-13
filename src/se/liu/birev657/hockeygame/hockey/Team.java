package se.liu.birev657.hockeygame.hockey;

import com.badlogic.gdx.graphics.Texture;
import se.liu.birev657.hockeygame.hockey.objects.player.HockeyPlayer;
import se.liu.birev657.hockeygame.hockey.objects.player.fieldplayer.FieldPlayer;

import java.util.ArrayList;
import java.util.List;

public class Team
{
    public void addPlayer(HockeyPlayer player){
	//Avoid infinite callback
	if(players.contains(player)) return;

	players.add(player);
	player.joinTeam(this);
    }
    public String shortName = null;
    public final List<HockeyPlayer> players = new ArrayList<>();

    public Team(String shortName){
	this.shortName = shortName;
    }


    public List<FieldPlayer> getFieldPlayers() {
	List<FieldPlayer> fieldPlayers = new ArrayList<>();
	for (HockeyPlayer player : players){
	    if (player instanceof FieldPlayer) {
		fieldPlayers.add((FieldPlayer) player);
	    }
	}

	return fieldPlayers;
    }

    public Texture getSkateRaisedStickTexture() {
	return new Texture("player/"+shortName+"/skate_raised_stick.png");
    }

    public Texture getSkateTexture() {
	return new Texture("player/"+shortName+"/skate.png");
    }

    public Texture getGoalieTexture() {
	return new Texture("player/"+shortName+"/goalie.png");
    }
}
