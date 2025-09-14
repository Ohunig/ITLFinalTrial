package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Animator {

    private int FRAME_COLS;
    private int FRAME_ROWS;

    private Animation animation;
    private Texture sheet;
    private TextureRegion[] frames;
    private TextureRegion currentFrame;

    float frameDuration;
    float stateTime;

    public Animator(Texture sheet, int FRAME_COLS, int FRAME_ROWS, float frameDuration){
        this.sheet = sheet;
        this.FRAME_COLS = FRAME_COLS;
        this.FRAME_ROWS = FRAME_ROWS;
        this.frameDuration = frameDuration;
        TextureRegion[][] tmp = TextureRegion.split(sheet, sheet.getWidth()/FRAME_COLS, sheet.getHeight()/FRAME_ROWS); // #10
        frames = new TextureRegion[FRAME_COLS * FRAME_ROWS];
        int index = 0;
        for (int i = 0; i < FRAME_ROWS; i++) {
            for (int j = 0; j < FRAME_COLS; j++) {
                frames[index++] = tmp[i][j];
            }
        }
        animation = new Animation(frameDuration, frames); // #11
        stateTime = 0f; // #13
    }

    public TextureRegion getFrame(){
        stateTime += Gdx.graphics.getDeltaTime();
        currentFrame = (TextureRegion) animation.getKeyFrame(stateTime, true);
        return currentFrame;
    }
}
