package states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FillViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.mygdx.game.Animator;
import com.mygdx.game.MainActivity;

public class MenuState extends State{


    private Animator martaAnimation = new Animator(new Texture("animations/Marta_animation.png"), 2, 1, 0.5f);;

    private final Stage stage;
    private Texture background;
    private Button button_start;
    private Button button_options;
    private Button button_quit;
    private Music music;
    private Sound buttonSound;

    public MenuState(final GameStateManager gsm) {
        super(gsm);

        Preferences preferences = Gdx.app.getPreferences("Settings");
        preferences.putFloat("music", 0.5f);
        preferences.putFloat("lang", 1);
        preferences.flush();


        stage = new Stage(new StretchViewport(MainActivity.WIDTH, MainActivity.HEIGHT));
        camera.setToOrtho(false, MainActivity.WIDTH, MainActivity.HEIGHT);
        background = new Texture("backgrounds/MainBackgroundGame.png");

        music = Gdx.audio.newMusic(Gdx.files.internal("music/DokiDoki.mp3"));
        music.setLooping(true);
        music.setVolume(preferences.getFloat("music"));
        buttonSound = Gdx.audio.newSound(Gdx.files.internal("music/button.mp3"));

        // Button start begin
        TextureAtlas atlas_btn_start = new TextureAtlas(Gdx.files.internal("buttons/start_button.atlas"));
        Skin skin_btn_start = new Skin(Gdx.files.internal("buttons/start_button.json"), atlas_btn_start);
        button_start = new Button(skin_btn_start);
        button_start.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                buttonSound.play();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                gsm.push(new GameState(gsm));
                gsm.update(Gdx.graphics.getDeltaTime());
                music.pause();
                super.touchUp(event, x, y, pointer, button);
            }
        });
        button_start.setWidth(200f);
        button_start.setHeight(80f);
        button_start.setPosition(MainActivity.WIDTH * 1f / 2 - button_start.getWidth() / 2, MainActivity.HEIGHT * 1f / 2 - button_start.getHeight() - 50f);
        stage.addActor(button_start);
        //Button start end


        //Button options begin
        TextureAtlas atlas_btn_options = new TextureAtlas(Gdx.files.internal("buttons/options_button.atlas"));
        Skin skin_btn_options = new Skin(Gdx.files.internal("buttons/options_button.json"), atlas_btn_options);
        button_options = new Button(skin_btn_options);
        button_options.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                buttonSound.play();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                gsm.push(new OptionsState(gsm, music));
                super.touchUp(event, x, y, pointer, button);
            }
        });
        button_options.setWidth(175f);
        button_options.setHeight(70f);
        button_options.setPosition(MainActivity.WIDTH * 1f / 2 - button_options.getWidth() / 2 + 375f, MainActivity.HEIGHT * 1f / 2 - button_options.getHeight() - 60f);
        stage.addActor(button_options);
        //Button options end


        //Button quit begin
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
                Gdx.app.exit();
                super.touchUp(event, x, y, pointer, button);
            }
        });
        button_quit.setWidth(175f);
        button_quit.setHeight(70f);
        button_quit.setPosition(MainActivity.WIDTH * 1f / 2 - button_quit.getWidth() / 2 - 410f, MainActivity.HEIGHT * 1f / 2 - button_quit.getHeight() - 60f);
        stage.addActor(button_quit);
        //Button quit end


        update(Gdx.graphics.getDeltaTime());
    }

    @Override
    public void update(float dt) {
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(stage);
        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!music.isPlaying())
        {
            music.setPosition(0);
            music.play();
        }
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(background, 0, 0, MainActivity.WIDTH, MainActivity.HEIGHT);
        batch.end();
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
    }

    @Override
    public void dispose() {
        background.dispose();
        stage.dispose();
        music.dispose();
        buttonSound.dispose();
    }
}
