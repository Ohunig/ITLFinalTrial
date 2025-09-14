package states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Null;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.mygdx.game.Animator;
import com.mygdx.game.MainActivity;
import com.badlogic.gdx.scenes.scene2d.ui.Image;


import java.util.Iterator;

import Actors.Joystick;
import Actors.JoystickArea;
import Utils.Constants;

public class MiniGameState extends State
{

    private Texture black = new Texture("backgrounds/black.jpeg");
    private Stage uiStage;
    private OrthographicCamera cameraUI;
    private Image rectangle;
    private Texture hitpoints, mana;
    private Texture heartImage;
    private Rectangle heart;
    private Joystick joystick;
    private Array<Rectangle> drops;
    private Animator skin;
    private Texture barrier;
    private int n;
    private float speed;
    long lastDropTime;
    Preferences preferences;
    private int sch = 0;
    private Music crash = Gdx.audio.newMusic(Gdx.files.internal("music/sound_crash.mp3"));
    private Music miniGameSound = Gdx.audio.newMusic(Gdx.files.internal("music/miniGameSound.mp3"));
    private int res = 0;


    public MiniGameState(GameStateManager gsm, Animator skin, Texture barrier, int n, float speed) {
        super(gsm);
        this.skin = skin;
        this.barrier = barrier;
        this.n = n;
        this.speed = speed;

        preferences = Gdx.app.getPreferences("Settings");

        crash.setVolume(preferences.getFloat("music"));
        miniGameSound.setVolume(preferences.getFloat("music"));
        miniGameSound.setLooping(true);
        miniGameSound.play();

        hitpoints = new Texture("buttons/hitpoint.png");
        mana = new Texture("buttons/mana.png");

        cameraUI = new OrthographicCamera();

        uiStage = new Stage(new StretchViewport(MainActivity.WIDTH , MainActivity.HEIGHT, cameraUI));

        rectangle = new Image(new Texture("miniGame/rectangle.png"));
        rectangle.setPosition(MainActivity.WIDTH / 2 - 225, 100);
        rectangle.setSize(450, 450);
        uiStage.addActor(rectangle);

        heart = new Rectangle();
        heartImage = new Texture("miniGame/heart.png");
        heart.setPosition(MainActivity.WIDTH / 2 - 25, 325 - 25);
        heart.setSize(35, 35);

        //joystick
        Texture circle = new Texture("buttons/circle_joystick_white.png");
        Texture cur = new Texture("buttons/cur_joystick_white.png");
        joystick = new Joystick(circle, cur);
        joystick.setDefaultWH();
        joystick.setDefaultXY();
        uiStage.addActor(joystick);
        //joystick

        drops = new Array<Rectangle>();
        spawnDrop();

        updateMultiplexer();
    }

    public void spawnDrop()
    {
        Rectangle drop = new Rectangle();
        drop.x = MathUtils.random(MainActivity.WIDTH / 2 - 210, MainActivity.WIDTH / 2 + 160);
        drop.y = 372 + 112;
        drop.width = 44;
        drop.height = 44;
        drops.add(drop);
        lastDropTime = TimeUtils.nanoTime();

    }

    public void updateMultiplexer(){
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(uiStage);
        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void update(float dt) {

    }

    @Override
    public void render(SpriteBatch batch) {
        if (joystick.isJoystickDown())
        {
            float x = joystick.getValueX();
            float y = joystick.getValueY();
            heart.setPosition(heart.getX() + 7 * x, heart.getY() + 7 * y);
            if (heart.getX() < MainActivity.WIDTH / 2 - 200) heart.setX(MainActivity.WIDTH / 2 - 200);
            if (heart.getX() > MainActivity.WIDTH / 2 + 170) heart.setX(MainActivity.WIDTH / 2 + 170);
            if (heart.getY() < 122) heart.setY(122);
            if (heart.getY() > 112 + 380) heart.setY(380 + 112);
        }

        cameraUI.update();

        batch.setProjectionMatrix(cameraUI.combined);

        if (res == n && drops.size == 0)
        {
            gsm.pop();
            miniGameSound.stop();
            preferences.putFloat("flag", 1);
            preferences.flush();
        }

        if (TimeUtils.nanoTime() - lastDropTime > 400000000 && res < n)
        {
            spawnDrop();
            res++;
        }

        Iterator<Rectangle> iter = drops.iterator();
        while (iter.hasNext())
        {
            Rectangle drop = iter.next();
            drop.y -= speed * Gdx.graphics.getDeltaTime();
            if (drop.y < 112) iter.remove();
            if (drop.overlaps(heart))
            {
                crash.play();
                iter.remove();
                preferences.putFloat("Hp", preferences.getFloat("Hp") - 10);
                sch++;
                preferences.flush();
                if (preferences.getFloat("Hp") == 0)
                {
                    gsm.push(new GameOver(gsm));
                    miniGameSound.stop();
                }
            }
        }

        batch.begin();
        batch.draw(black, 0, 0, 10000, 10000);
        for (Rectangle drop : drops)
        {
            batch.draw(barrier, drop.x - 10, drop.y - 10, 64, 64);
        }
        batch.draw(heartImage, heart.x - 10, heart.y - 10, 50, 50);
        batch.draw(hitpoints, 960 + sch, 150, preferences.getFloat("Hp") * 3, 200);
        batch.draw(mana, 960, 100, preferences.getFloat("Mana") * 3, 200);
        batch.draw(skin.getFrame(), MainActivity.WIDTH / 2 - 100, 600, 200, 250);
        batch.end();

        uiStage.draw();
    }

    @Override
    public void dispose() {
        uiStage.dispose();
        miniGameSound.dispose();
    }
}
