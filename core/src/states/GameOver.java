package states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.mygdx.game.MainActivity;


public class GameOver extends State{

    private Music game_over = Gdx.audio.newMusic(Gdx.files.internal("music/game_over.mp3"));;
    private Texture black = new Texture("backgrounds/black.jpeg");
    Preferences preferences;
    private OrthographicCamera cameraUI;
    private Image invisible = new Image(new Texture("dialog/null.png"));
    private Sound buttonSound = Gdx.audio.newSound(Gdx.files.internal("music/button.mp3"));;
    private Stage uiStage;
    private Texture gameOver = new Texture("miniGame/gameOver.png");

    public GameOver(final GameStateManager gsm) {
        super(gsm);

        preferences = Gdx.app.getPreferences("Settings");

        game_over.setVolume(preferences.getFloat("music"));
        game_over.play();

        cameraUI = new OrthographicCamera();
        uiStage = new Stage(new StretchViewport(MainActivity.WIDTH , MainActivity.HEIGHT, cameraUI));

        invisible.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                buttonSound.play();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                while (gsm.size() != 1)
                    gsm.pop();
                super.touchUp(event, x, y, pointer, button);
            }
        });
        invisible.setWidth(1000f);
        invisible.setHeight(1000f);
        invisible.setPosition(0, 0);
        uiStage.addActor(invisible);

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(uiStage);
        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void update(float dt) {

    }

    @Override
    public void render(SpriteBatch batch) {
        batch.begin();
        batch.draw(black, 0, 0, 10000, 10000);
        batch.draw(gameOver, 180, -100, 1024, 1024);
        batch.end();

        uiStage.draw();
    }

    @Override
    public void dispose() {

    }
}
