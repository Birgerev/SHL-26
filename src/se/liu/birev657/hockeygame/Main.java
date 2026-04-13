package se.liu.birev657.hockeygame;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import se.liu.birev657.hockeygame.hockey.HockeyMatch;
import se.liu.birev657.hockeygame.ui.TitleScreen;

public class Main extends ApplicationAdapter
{
    private RenderManager renderManager = null;
    private HockeyMatch game = null;
    private TitleScreen titleScreen = null;

    @Override
    public void create() {
	renderManager = new RenderManager();
	titleScreen = new TitleScreen(renderManager);
	titleScreen.show = true;

	game = new HockeyMatch(renderManager);

	//Todo Fixa alla code report thingies
	//TODO kommentarer
	//TODO skriva rapport
    }

    private void resetGame() {
	game.resetGame(); //Properly clean up the old game if it exists
    }

    @Override
    public void render() {
	Gdx.gl.glClearColor(0.05f, 0.05f, 0.12f, 1);
	Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

	renderManager.renderAll();

	game.render();

	//Click to start game from title screen
	if (game.periodNumber == 0 && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
	    game.startGame();
	    titleScreen.show = false;
	}

	//Click to restart game to title screen
	if (game.isGameOver()) {
	    titleScreen.show = true;
	    resetGame();
	}
    }

    @Override
    public void dispose() {
	renderManager.disposeAll();
    }
}
