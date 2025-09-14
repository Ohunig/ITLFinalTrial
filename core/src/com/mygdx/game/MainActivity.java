package com.mygdx.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.TimeUtils;

import java.awt.Menu;

import states.GameStateManager;
import states.MenuState;
import states.OptionsState;

public class MainActivity extends Game {
	public static final int HEIGHT = 864;
	public static final int WIDTH = 1357;

	private GameStateManager gsm;
	private SpriteBatch batch;
	
	@Override
	public void create () {
		Gdx.gl.glClearColor(0.25f, 0.25f, 0.4f, 1f);
		batch = new SpriteBatch();
		gsm = new GameStateManager();
		gsm.push(new MenuState(gsm));
	}

	@Override
	public void render () {
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
		gsm.update(Gdx.graphics.getDeltaTime());
		gsm.render(batch);
	}
	
	@Override
	public void dispose () {
		batch.dispose();
	}
}
