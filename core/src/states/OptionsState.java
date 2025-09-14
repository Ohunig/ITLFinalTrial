package states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.mygdx.game.MainActivity;

public class OptionsState extends State {

    Texture menu;
    Button button_quit;
    Stage stage;
    Sound buttonSound;
    Music music;
    Image sound;
    private Label soundText;
    private Label rus;
    private Label eng;
    final Preferences preferences;


    public OptionsState(final GameStateManager gsm, Music music) {
        super(gsm);

        preferences = Gdx.app.getPreferences("Settings");

        this.music = music;

        camera.setToOrtho(false, MainActivity.WIDTH, MainActivity.HEIGHT);
        menu = new Texture("backgrounds/options_background.png");
        stage = new Stage(new StretchViewport(MainActivity.WIDTH, MainActivity.HEIGHT));

        music = Gdx.audio.newMusic(Gdx.files.internal("music/DokiDoki.mp3"));
        music.setLooping(true);

        buttonSound = Gdx.audio.newSound(Gdx.files.internal("music/button.mp3"));

        sound = new Image(new Texture("buttons/nbtn.png"));
        sound.setWidth(820);
        sound.setHeight(400);
        stage.addActor(sound);
        sound.setPosition(270, 316);

        BitmapFont font = new BitmapFont(Gdx.files.internal("font/aboba1.fnt"));
        soundText = new Label("", new Label.LabelStyle(font, Color.BLACK));
        soundText.setPosition(550, 510);
        soundText.setText("music volume");
        stage.addActor(soundText);


        //nbtn_left
        TextureAtlas atlas_nbtn = new TextureAtlas(Gdx.files.internal("buttons/nbtn2.atlas"));
        Skin skin_nbtn = new Skin(Gdx.files.internal("buttons/nbtn2.json"), atlas_nbtn);
        Button nbuttonLeft = new Button(skin_nbtn);
        nbuttonLeft.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                buttonSound.play();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                preferences.putFloat("lang", 1);
                preferences.flush();
                super.touchUp(event, x, y, pointer, button);
            }
        });
        nbuttonLeft.setWidth(320f);
        nbuttonLeft.setHeight(100f);
        nbuttonLeft.setPosition(330f, 300);
        stage.addActor(nbuttonLeft);
        //nbtn_left


        //nbtn_right
        TextureAtlas atlas_nbtn2 = new TextureAtlas(Gdx.files.internal("buttons/nbtn2.atlas"));
        Skin skin_nbtn2 = new Skin(Gdx.files.internal("buttons/nbtn2.json"), atlas_nbtn2);
        Button nbuttonLeft2 = new Button(skin_nbtn2);
        nbuttonLeft2.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                buttonSound.play();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                preferences.putFloat("lang", 2);
                preferences.flush();
                super.touchUp(event, x, y, pointer, button);
            }
        });
        nbuttonLeft2.setWidth(320f);
        nbuttonLeft2.setHeight(100f);
        nbuttonLeft2.setPosition(700f, 300);
        stage.addActor(nbuttonLeft2);
        //nbtn_right


        rus = new Label("", new Label.LabelStyle(font, Color.BLACK));
        eng = new Label("", new Label.LabelStyle(font, Color.BLACK));
        rus.setPosition(420, 350);
        eng.setPosition(805, 350);
        rus.setText("Russian");
        eng.setText("English");
        stage.addActor(rus);
        stage.addActor(eng);


        //quit button
        TextureAtlas atlas_btn_quit = new TextureAtlas(Gdx.files.internal("buttons/quit_button_start.atlas"));
        Skin skin_btn_quit = new Skin(Gdx.files.internal("buttons/quit_button_start.json"), atlas_btn_quit);
        button_quit = new Button(skin_btn_quit);
        button_quit.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                buttonSound.play();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                gsm.pop();
                gsm.update(Gdx.graphics.getDeltaTime());
                super.touchUp(event, x, y, pointer, button);
            }
        });
        button_quit.setWidth(160f);
        button_quit.setHeight(80f);
        button_quit.setPosition(180f, MainActivity.HEIGHT - button_quit.getHeight() - 10f);
        stage.addActor(button_quit);
        //quit button


        TextureAtlas atlas_plus_btn = new TextureAtlas(Gdx.files.internal("buttons/btnPlus.atlas"));
        Skin skin_plus_btn = new Skin(Gdx.files.internal("buttons/btnPlus.json"), atlas_plus_btn);
        Button plusButton = new Button(skin_plus_btn);
        plusButton.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                buttonSound.play();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (preferences.getFloat("music") <= 0.9)
                {
                    preferences.putFloat("music" , preferences.getFloat("music") + 0.1f);
                    preferences.flush();
                }
                else
                {
                    preferences.putFloat("music" , 1);
                    preferences.flush();
                }
                super.touchUp(event, x, y, pointer, button);
            }
        });
        plusButton.setWidth(100f);
        plusButton.setHeight(100f);
        plusButton.setPosition(920f, MainActivity.HEIGHT - plusButton.getHeight() - 300f);
        stage.addActor(plusButton);


        TextureAtlas atlas_minus_btn = new TextureAtlas(Gdx.files.internal("buttons/minusButton.atlas"));
        Skin skin_minus_btn = new Skin(Gdx.files.internal("buttons/minusButton.json"), atlas_minus_btn);
        Button minusButton = new Button(skin_minus_btn);
        minusButton.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                buttonSound.play();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (preferences.getFloat("music") >= 0.1)
                {
                    preferences.putFloat("music" , preferences.getFloat("music") - 0.1f);
                    preferences.flush();
                }
                else
                {
                    preferences.putFloat("music" , 0);
                    preferences.flush();
                }
                super.touchUp(event, x, y, pointer, button);
            }
        });
        minusButton.setWidth(100f);
        minusButton.setHeight(100f);
        minusButton.setPosition(330f, MainActivity.HEIGHT - plusButton.getHeight() - 300f);
        stage.addActor(minusButton);
    }

    @Override
    public void update(float dt) {
        if (music.isPlaying()) music.setVolume(preferences.getFloat("music"));

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(stage);
        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void render(SpriteBatch batch) {

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.setProjectionMatrix(camera.combined);
        //Gdx.gl.glClearColor(0.91f, 0.836f, 0.79f, 1f);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(menu, 0, 0, MainActivity.WIDTH, MainActivity.HEIGHT);
        batch.end();
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
    }

    @Override
    public void dispose() {
        menu.dispose();
        stage.dispose();
    }
}
