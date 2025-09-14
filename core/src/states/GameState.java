package states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.mygdx.game.Animator;
import com.mygdx.game.MainActivity;

import Actors.JoystickArea;
import Characters.AmirCharacter;
import Utils.Constants;
import map.TiledObjectsConverter;
import map.WorldManager;


public class GameState extends State{

    private static final float crtwo = (float) Math.sqrt(2) / 2;
    private int sc = 0;
    private int martaY;
    private int dialogSch = 0;
    private int dialogNumber = 0;
    private int testAns = 0, leftSch = 0, rightSch = 0, prefR = 0, prefL = 0;
    private OrthographicCamera cameraBcg;
    private OrthographicCamera cameraUI;
    private Stage uiStage;
    private Stage bcgStage;
    private JoystickArea joystickArea;
    private AmirCharacter amir;
    private Button button_quit;
    private Music music;
    private Sound buttonSound;
    private Sound doorSound;
    private Music menWalk;
    private WorldManager worldManager;
    private TiledMap map;
    private OrthogonalTiledMapRenderer tmr;
    private Array<Fixture> mapBody;
    private float accumulator = 0;
    private Box2DDebugRenderer debugRenderer;
    private Animator martaAnimation;
    private Animator robertAnimator;
    private Animator muratAnimator;
    private Image hitpoints;
    private Image mana;
    private Image header;
    private Image dialog;
    private Image dialogReverse;
    private Image invisible = new Image(new Texture("dialog/null.png"));
    private Label dialogName1, dialogName2, dialogLeft, dialogRight;
    private Label dialogText;
    private boolean flMarta = false, flMurat = false;
    private boolean stDialog;
    private boolean murat = false;
    private boolean firstDok = false, secondDok = false, isOpened = false, board = false, haveKey = false, fl = false;
    private Button leftButton, rightButton;
    final Preferences preferences;


    public GameState(final GameStateManager gsm) {
        super(gsm);

        preferences = Gdx.app.getPreferences("Settings");
        preferences.putFloat("Hp", 100f);
        preferences.putFloat("Mana", 100f);
        preferences.putFloat("flag", 0);
        preferences.flush();

        music = Gdx.audio.newMusic(Gdx.files.internal("music/YourReality.mp3"));
        music.setLooping(true);
        music.setVolume(preferences.getFloat("music"));
        buttonSound = Gdx.audio.newSound(Gdx.files.internal("music/button.mp3"));
        doorSound = Gdx.audio.newSound(Gdx.files.internal("music/door.mp3"));
        menWalk = Gdx.audio.newMusic(Gdx.files.internal("music/menWalk.mp3"));

        cameraBcg = new OrthographicCamera();
        cameraUI = new OrthographicCamera();

        uiStage = new Stage(new StretchViewport(MainActivity.WIDTH , MainActivity.HEIGHT, cameraUI));
        bcgStage = new Stage(new StretchViewport(MainActivity.WIDTH/ Constants.PPM, MainActivity.HEIGHT/ Constants.PPM, cameraBcg));


        cameraUI.setToOrtho(false, MainActivity.WIDTH, MainActivity.HEIGHT);
        cameraBcg.setToOrtho(false, MainActivity.WIDTH / Constants.PPM, MainActivity.HEIGHT / Constants.PPM);


        //Map start
        worldManager = new WorldManager();
        debugRenderer = new Box2DDebugRenderer();
        float mapScale = 1.3f;
        map = new TmxMapLoader().load("Map/map.tmx");
        tmr = new OrthogonalTiledMapRenderer(map, mapScale, bcgStage.getBatch());
        mapBody = TiledObjectsConverter.importObjects(map, worldManager, mapScale);
        //Map end

        martaY = 200;
        martaAnimation = new Animator(new Texture("animations/Marta_animation.png"), 2, 1, 0.5f);
        robertAnimator = new Animator(new Texture("animations/Robert_animation.png"), 2, 1, 0.5f);
        muratAnimator = new Animator(new Texture("animations/Murat_animation.png"), 2, 1, 0.5f);

        amir = new AmirCharacter("Amir", 30, 30, 128 / Constants.PPM, 160 / Constants.PPM, worldManager);
        cameraBcg.position.set(amir.getPositionX() + amir.getWidth() / 2 - 10, amir.getPositionY() + amir.getHeight() / 2 - 10, 0);
        cameraBcg.update();


        //dialog
        dialog = new Image(new Texture ("dialog/dialog.png"));
        dialog.setPosition(100, -1000);
        dialog.setWidth(MainActivity.WIDTH - 200);
        dialog.setHeight(MainActivity.HEIGHT);
        uiStage.addActor(dialog);

        dialogReverse = new Image(new Texture("dialog/dialog2.png"));
        dialogReverse.setPosition(100, -1000);
        dialogReverse.setWidth(MainActivity.WIDTH - 200);
        dialogReverse.setHeight(MainActivity.HEIGHT);
        uiStage.addActor(dialogReverse);

        BitmapFont font = new BitmapFont(Gdx.files.internal("font/rus.fnt")); //Шрифт/////////////////////////////////
        dialogName1 = new Label("", new Label.LabelStyle(font, Color.BLACK));
        uiStage.addActor(dialogName1);
        dialogName1.setX(140);
        dialogName1.setY(210);
        dialogName1.setSize(100, 100);

        dialogName2 = new Label("", new Label.LabelStyle(font, Color.BLACK));
        uiStage.addActor(dialogName2);
        dialogName2.setX(MainActivity.WIDTH - 300);
        dialogName2.setY(210);
        dialogName2.setSize(100, 100);


        TextureAtlas atlas_left_btn = new TextureAtlas(Gdx.files.internal("buttons/leftrightButton.atlas"));
        Skin skin_left_btn = new Skin(Gdx.files.internal("buttons/leftrightButton.json"), atlas_left_btn);
        leftButton = new Button(skin_left_btn);
        leftButton.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                buttonSound.play();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                leftSch++;
                super.touchUp(event, x, y, pointer, button);
            }
        });
        leftButton.setHeight(120);
        leftButton.setWidth(557);
        leftButton.setPosition(-1000, 25);
        uiStage.addActor(leftButton);

        TextureAtlas atlas_right_btn = new TextureAtlas(Gdx.files.internal("buttons/leftrightButton.atlas"));
        Skin skin_right_btn = new Skin(Gdx.files.internal("buttons/leftrightButton.json"), atlas_right_btn);
        rightButton = new Button(skin_right_btn);
        rightButton.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                buttonSound.play();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                rightSch++;
                super.touchUp(event, x, y, pointer, button);
            }
        });
        rightButton.setHeight(120);
        rightButton.setWidth(557);
        rightButton.setPosition(-1000, 25);
        uiStage.addActor(rightButton);


        dialogLeft = new Label("", new Label.LabelStyle(font, Color.BLACK));
        uiStage.addActor(dialogLeft);
        dialogLeft.setPosition(320, 85);
        dialogLeft.setSize(0, 0);

        dialogRight = new Label("", new Label.LabelStyle(font, Color.BLACK));
        uiStage.addActor(dialogRight);
        dialogRight.setPosition(920, 85);
        dialogRight.setSize(0, 0);

        dialogText = new Label("", new Label.LabelStyle(font, Color.BLACK));
        uiStage.addActor(dialogText);
        dialogText.setX(140);
        dialogText.setY(100);
        dialogText.setSize(100, 100);
        //dialog


        //button quit
        TextureAtlas atlas_btn_quit = new TextureAtlas(Gdx.files.internal("buttons/quit_button.atlas"));
        Skin skin_btn_quit = new Skin(Gdx.files.internal("buttons/quit_button.json"), atlas_btn_quit);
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
        button_quit.setWidth(120f);
        button_quit.setHeight(60f);
        button_quit.setPosition(MainActivity.WIDTH - button_quit.getWidth() - 10f, MainActivity.HEIGHT - button_quit.getHeight() - 10f);
        uiStage.addActor(button_quit);
        //button quit


        //dialog button
        invisible.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                buttonSound.play();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                dialogSch++;
                super.touchUp(event, x, y, pointer, button);
            }
        });
        invisible.setWidth(0f);
        invisible.setHeight(0f);
        invisible.setPosition(0, 0);
        uiStage.addActor(invisible);
        //dialog button


        //joystick
        Texture circle = new Texture("buttons/circle_joystick.png");
        Texture cur = new Texture("buttons/cur_joystick.png");
        joystickArea = new JoystickArea(circle, cur);
        joystickArea.setDefaultXY();
        joystickArea.setDefaultWH();
        uiStage.addActor(joystickArea);
        //joystick end


        //hitpoints and mana
        hitpoints = new Image(new Texture("buttons/hitpoint.png"));
        mana = new Image(new Texture("buttons/mana.png"));
        header = new Image(new Texture("buttons/Amir_header.png"));
        header.setWidth(250f);
        header.setHeight(300f);
        header.setX(-48f);
        header.setY(MainActivity.HEIGHT - header.getHeight() + 85);
        uiStage.addActor(header);
        hitpoints.setWidth(amir.getHitpoint() * 2);
        hitpoints.setHeight(150);
        hitpoints.setPosition(30, 645);
        uiStage.addActor(hitpoints);
        mana.setWidth(amir.getMana() * 2);
        mana.setHeight(150);
        mana.setPosition(30, 600);
        uiStage.addActor(mana);
        // end hitpoints and mana

        //gsm.push(new MiniGameState(gsm, martaAnimation, new Texture("backgrounds/black.jpeg"), 25, 1));

        updateMultiplexer();
    }


    public boolean isOnZone(float x1, float y1, float x2, float y2)
    {
        if (amir.getPositionX() >= x1 && amir.getPositionY() >= y1 && amir.getPositionX() <= x2 && amir.getPositionY() <= y2)
            return true;
        else
            return false;
    }


    public void startDialog()
    {
        joystickArea.setX(-1000);
        button_quit.setX(-1000);
        header.setX(-1000);
        hitpoints.setX(-1000);
        mana.setX(-1000);
        invisible.setWidth(2000);
        invisible.setHeight(1000);
        stDialog = true;
    }


    public void endDialog()
    {
        leftSch = 0;
        rightSch = 0;
        prefR = 0;
        prefL = 0;
        dialogLeft.setText("");
        dialogRight.setText("");
        testAns = 0;
        leftButton.setX(-1000);
        rightButton.setX(-1000);
        dialog.setY(-1000);
        dialogReverse.setY(-1000);
        joystickArea.setX(10);
        button_quit.setX(MainActivity.WIDTH - button_quit.getWidth() - 10f);
        header.setX(-48);
        hitpoints.setX(30);
        mana.setX(30);
        invisible.setWidth(0);
        invisible.setHeight(0);
        dialogText.setText("");
        dialogName1.setText("");
        dialogName2.setText("");
        stDialog = false;
    }


    public void updateMultiplexer(){
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(uiStage);
        Gdx.input.setInputProcessor(multiplexer);
    }


    @Override
    public void update(float dt) {
        if (preferences.getFloat("lang") == 1)
        {
            if (isOnZone(29 - 12, 29, 31 - 12, 31) && dialogNumber == 0)
            {
                startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogText.setText("Добро пожаловать в ITL Final Trial!");
                }
                else if (dialogSch == 1)
                {
                    dialogName1.setText("Амир");
                    dialogText.setText("Мда, сегодня здесь довольно пустынно.\nТочно, сейчас же вечер субботы...");
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("Что ж, сейчас мне нужно найти Мурата Богатыровича, чтобы\nполучить топ-40 (Привилегии олимпиадникам).\nЯ надену наушники и, наконец, отправлюсь на его поиски.");
                    if (!music.isPlaying()) music.play();
                }
                else if (dialogSch == 3) {endDialog(); dialogNumber++; dialogSch = 0;}
            }

            //dialog Marta
            else if (isOnZone(1200, 140, 1450, 230) && dialogNumber == 1)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Амир");
                    dialogText.setText("Привет!");
                }
                else if (dialogSch == 1)
                {
                    dialog.setY(-1000);
                    dialogReverse.setY(25);
                    dialogName2.setText("Марта");
                    dialogText.setText("Привет, почему ты бегаешь по коридорам?");
                    dialogName1.setText("");
                }
                else if (dialogSch == 2)
                {
                    dialog.setY(25);
                    dialogReverse.setY(-1000);
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                    dialogText.setText("Что? Я же не бегал.\nСечас я ищу Мурата Богатыровича.\nТы не знаешь, где он может быть?");
                }
                else if (dialogSch == 3)
                {
                    dialogName1.setText("");
                    dialogName2.setText("Марта");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogText.setText("Я знаю, куда тебе нужно пойти, но сначала помоги мне\nрешить эти задания");
                }
                else if (dialogSch == 4)
                {
                    dialogText.setText("Сколько будет 2 + 2?");
                    dialogReverse.setY(150);
                    dialogText.setY(225);//100
                    dialogName2.setY(335);//210
                    leftButton.setX(100);
                    rightButton.setX(700);
                    dialogLeft.setText("   4");
                    dialogRight.setText("   5");
                    invisible.setWidth(0);
                    invisible.setHeight(0);
                    if (leftSch + rightSch == 1)
                    {
                        if (leftSch == prefL + 1) {prefL++;testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 5)
                {
                    dialogText.setText("Сколько будет (2 + 2) * 16?");
                    dialogLeft.setText("   16");
                    dialogRight.setText("   64");
                    if (leftSch + rightSch == 2)
                    {
                        if (rightSch == prefR + 1) {prefR++;testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 6)
                {
                    dialogText.setText("Сколько будет (4 * 2 * 15) * 5?");
                    dialogLeft.setText("   600");
                    dialogRight.setText("   640");
                    if (leftSch + rightSch == 3)
                    {
                        if (leftSch == prefL + 1) {prefL++;testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 7)
                {
                    leftButton.setX(-1000);
                    rightButton.setX(-1000);
                    invisible.setWidth(2000);
                    invisible.setHeight(1000);
                    dialogText.setY(100);
                    dialogReverse.setY(25);
                    dialogLeft.setText("");
                    dialogRight.setText("");
                    dialogName2.setY(210);
                    if (testAns < 3)
                    {
                        dialogText.setText("Похоже, ты и не пытался.\nТы даже не пытался открыть калькулятор.\nЭто небольшой, но минус в карму!");
                        preferences.flush();
                        if (!flMarta)
                        {
                            sc++;
                            preferences.putFloat("Mana", preferences.getFloat("Mana") - 25f);
                            flMarta = true;
                        }
                    }
                    else dialogText.setText("Ты гений!\nНе каждый может так здорово считать на калькуляторе!");
                }
                else if (dialogSch == 8)
                {
                    if (testAns < 3) dialogText.setText("Что ж, найти Мурата Богатыровича - задача не из легких, я\nпомогу тебе. Иди в первый офис справа.\nМожет быть, там знают, куда тебе следует идти.");
                    else dialogText.setText("Иди в первый офис справа.\nМожет быть, там знают, куда тебе следует идти.");
                }
                else if (dialogSch == 9)
                {
                    dialogText.setText("Но перед этим я должна показать, как здесь спорят друг с\nдругом.");
                }
                else if (dialogSch == 10)
                {
                    dialogText.setText("Ты должен избегать приближающихся объектов.\nПогнали!");
                }
                else if (dialogSch == 11)
                {
                    if (preferences.getFloat("flag") == 1)
                    {
                        dialogSch++;
                        music.play();
                    }
                    else
                    {
                        gsm.push(new MiniGameState(gsm, martaAnimation, new Texture("miniGame/ship.png"), 30, 250));
                        music.stop();
                    }
                }
                else if (dialogSch == 12)
                {
                    dialogText.setText("Круто, ты справился с этим.\nТеперь ты можешь продолжить свой путь.");
                }
                else if (dialogSch == 13)
                {
                    dialogText.setText("Хорошо, спасибо!");
                    dialog.setY(25);
                    dialogReverse.setY(-1000);
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                }
                else if (dialogSch == 14)
                {
                    dialogText.setText("Удачи!");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogName2.setText("Марта");
                    dialogName1.setText("");
                }
                else {
                    dialogName2.setText("");
                    dialogText.setText("");
                    dialogReverse.setY(-1000);
                    if (martaY != -90) {martaY--;}
                    else {endDialog(); dialogNumber++; dialogSch = 0; martaY = -1000;}
                }
            }
            //dialog Marta


            //dialog Robert
            else if (isOnZone(1540, 230, 1670, 400) && dialogNumber == 2)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Амир");
                    dialogText.setText("Здравствуйте!");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("Добрый вечер, ты что-то хотел?");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogName2.setText("Роберт");
                    dialogName1.setText("");
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("Да, мне нужен один человек, и я думаю, вы знаете, где он\nнаходится.");
                    dialog.setY(25);
                    dialogReverse.setY(-1000);
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                }
                else if (dialogSch == 3)
                {
                    dialogText.setText("Весело, мне кажется, я понял, о ком ты говоришь.\n" +
                            "Насколько я помню, он пошел в интернат.");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogName2.setText("Роберт");
                    dialogName1.setText("");
                }
                else if (dialogSch == 4)
                {
                    dialogText.setText("Конечно, у меня есть ключ от него, но чтобы получить его,\n" +
                            "пройдись по кабинетам, собери бумаги со столов.\n" +
                            "Главное - не смотри, что в них.");
                }
                else if (dialogSch == 5)
                {
                    dialogText.setText("*Черт, нужно снова что-то сделать :(*");
                    dialog.setY(25);
                    dialogReverse.setY(-1000);
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                }
                else if (dialogSch == 6)
                {
                    dialogText.setText("Ладно, мне придется это сделать.\n" +
                            "Я надеюсь, что он действительно там, где вы сказали.");
                }
                else {endDialog(); dialogNumber++; dialogSch = 0;}
            }
            //dialog Robert


            //dialog Robert 2
            else if (isOnZone(1540, 230, 1670, 400) && dialogNumber == 3 && firstDok && secondDok)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Амир");
                    dialogText.setText("Я принес то, что было нужно.");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("Отличная работа! Держи ключ!");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogName2.setText("Роберт");
                    dialogName1.setText("");
                    haveKey = true;
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("Спасибо!");
                    dialog.setY(25);
                    dialogReverse.setY(-1000);
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                }
                else if (dialogSch == 3)
                {
                    if (isOpened)
                    {
                        dialogText.setText("О, похоже, ты открыл эти документы. Это большой\nминус в карму!");
                        if (!fl)
                        {
                            preferences.putFloat("Mana", preferences.getFloat("Mana") - 50f);
                            preferences.flush();
                            sc++;
                            fl = true;
                        }
                    }
                    else
                        dialogText.setText("Без проблем!");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogName2.setText("Роберт");
                    dialogName1.setText("");
                }
                else if (dialogSch == 4)
                {
                    if (isOpened)
                    {
                        dialogText.setText("Теперь тебе конец.");
                    }
                    else
                    {
                        dialogText.setText("Стоп. Ты прогулял последний урок физики.\nТеперь тебе конец.");
                    }
                }
                else if (dialogSch == 5)
                {
                    if (preferences.getFloat("flag") == 1)
                    {
                        dialogSch++;
                        music.play();
                    }
                    else
                    {
                        gsm.push(new MiniGameState(gsm, robertAnimator, new Texture("miniGame/two.png"), 60, 350));
                        music.stop();
                    }
                }
                else if (dialogSch == 6)
                {
                    dialogText.setText("Ладно, я разберусь с тобой в следующий раз. Пока.");
                }
                else
                {
                    endDialog(); dialogNumber++; dialogSch = 0;
                }
            }
            //dialog Robert 2



            if (isOnZone(1300, 470, 1600, 500) && dialogNumber == 2)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Амир");
                    dialogText.setText("Мне нужно было зайти в первый офис справа.");
                }
                else {endDialog(); dialogSch = 0; amir.body.setTransform(amir.getPositionX() + 11, 469, 0);}
            }


            //Robert desk
            if (isOnZone(1550, 300, 1670, 400) && dialogNumber != 2)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialogText.setText("Пожалуйста, не заходи за мой стол.");
                    dialogReverse.setY(25);
                    dialogName2.setText("Роберт");
                }
                else
                {
                    endDialog(); dialogSch = 0;
                    amir.body.setTransform(1560, amir.getPositionY(), 0);
                }
            }
            //Robert desk


            //board
            if (isOnZone(170, 1380, 210, 1395) && !board)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Амир");
                    dialogText.setText("На доске что-то написано.");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("Судя по всему, это география, мне придется\nпройти тест.");
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("Сколько стран существует в мире?");
                    dialog.setY(150);
                    dialogText.setY(225);//100
                    dialogName1.setY(335);//210
                    leftButton.setX(100);
                    rightButton.setX(700);
                    dialogLeft.setText("   197");
                    dialogRight.setText("   253");
                    invisible.setWidth(0);
                    invisible.setHeight(0);
                    if (leftSch + rightSch == 1)
                    {
                        if (leftSch == prefL + 1) {prefL++; testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 3)
                {
                    dialogText.setText("Каков диаметр земли в километрах?");
                    dialogLeft.setText("   15742");
                    dialogRight.setText("   12742");
                    if (leftSch + rightSch == 2)
                    {
                        if (rightSch == prefR + 1) {prefR++; testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 4)
                {
                    dialogText.setText("Какова окружность земли?");
                    dialogLeft.setText("   40075");
                    dialogRight.setText("   30075");
                    if (leftSch + rightSch == 3)
                    {
                        if (leftSch == prefL + 1) {prefL++; testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 5)
                {
                    leftButton.setX(-1000);
                    rightButton.setX(-1000);
                    invisible.setWidth(2000);
                    invisible.setHeight(1000);
                    dialogText.setY(100);
                    dialog.setY(25);
                    dialogLeft.setText("");
                    dialogRight.setText("");
                    dialogName1.setY(210);
                    if (testAns == 3)
                    {
                        dialogText.setText("Я крут, я на все правильно ответил!");
                    }
                    else
                    {
                        dialogText.setText("Что ж, у меня почти получилось.");
                    }
                }
                else {endDialog(); dialogSch = 0; board = true;}
            }
            //board


            //first kabinet
            if(isOnZone(318, 1310, 390, 1395) && !firstDok)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Амир");
                    dialogText.setText("Я думаю, что это те документы, которые мне нужно взять.");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("Что ж, я взял их.");
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("Должен ли я посмотреть, что там?");
                    dialog.setY(150);
                    dialogText.setY(225);//100
                    dialogName1.setY(335);//210
                    leftButton.setX(100);
                    rightButton.setX(700);
                    dialogLeft.setText("   Да!");
                    dialogRight.setText("   Нет!");
                    invisible.setWidth(0);
                    invisible.setHeight(0);
                    if (leftSch + rightSch == 1)
                    {
                        if (leftSch == prefL + 1) {isOpened = true;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 3)
                {
                    leftButton.setX(-1000);
                    rightButton.setX(-1000);
                    invisible.setWidth(2000);
                    invisible.setHeight(1000);
                    dialogText.setY(100);
                    dialog.setY(25);
                    dialogLeft.setText("");
                    dialogRight.setText("");
                    dialogName1.setY(210);
                    dialogText.setText("Ладно, погнали!");
                }
                else if (dialogSch == 4)
                {
                    dialogText.setText("Но перед этим я могу осмотреть этот кабинет внимательнее.\nВдруг тут будет что-то интересное.");
                }
                else {endDialog(); dialogSch = 0; firstDok = true;}
            }
            //first kab


            //second kab
            if (isOnZone(1130 - 11, 1290, 1200 - 11, 1385) && !secondDok)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Амир");
                    dialogText.setText("Я думаю, что это те документы, которые мне нужно взять.");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("Что ж, я взял их.");
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("Должен ли я посмотреть, что там?");
                    dialog.setY(150);
                    dialogText.setY(225);//100
                    dialogName1.setY(335);//210
                    leftButton.setX(100);
                    rightButton.setX(700);
                    dialogLeft.setText("   Да!");
                    dialogRight.setText("   Нет!");
                    invisible.setWidth(0);
                    invisible.setHeight(0);
                    if (leftSch + rightSch == 1)
                    {
                        if (leftSch == prefL + 1) {isOpened = true;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 3)
                {
                    leftButton.setX(-1000);
                    rightButton.setX(-1000);
                    invisible.setWidth(2000);
                    invisible.setHeight(1000);
                    dialogText.setY(100);
                    dialog.setY(25);
                    dialogLeft.setText("");
                    dialogRight.setText("");
                    dialogName1.setY(210);
                    dialogText.setText("Ладно, погнали!");
                }
                else if (dialogSch == 4)
                {
                    dialogText.setText("Но перед этим я могу осмотреть этот кабинет внимательнее.\nВдруг тут будет что-то интересное.");
                }
                else {endDialog(); dialogSch = 0; secondDok = true;}
            }
            //second kab


            if (isOnZone(1475, 790, 1530, 800) && !haveKey)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Амир");
                    dialogText.setText("У меня нет ключа.");
                }
                else {endDialog(); dialogSch = 0; amir.body.setTransform(amir.getPositionX() + 11, 789, 0);}
            }

            if (isOnZone(1650, 1500, 1800, 1700) && dialogNumber == 4)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Амир");
                    dialogText.setText("Здравствуйте!");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("*Какого чёрта, я не думал что найду его так быстро*");
                }
                else if (dialogSch == 2)
                {
                    dialogName2.setText("Мурат");
                    dialogName1.setText("");
                    dialogText.setText("Привет! Тебе что-то нужно?");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 3)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                    dialogText.setText("Да, я хотел попросить у вас кое-что.");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 4)
                {
                    dialogName2.setText("Мурат");
                    dialogName1.setText("");
                    dialogText.setText("Хорошо, тогда иди, погуляй по кабинетам, может потом\nнайдёшь меня там. Пока что я занят.");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 5)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                    dialogText.setText("*Чего???*");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 6)
                {
                    dialogText.setText("Ну хорошо.");
                }
                else
                {
                    endDialog(); dialogSch = 0; dialogNumber++;
                }
            }

            if (isOnZone(1650, 1550, 2000, 1600) && dialogNumber == 5)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Мурат");
                    dialogText.setText("Я же сказал, что пока занят.");
                }
                else
                {
                    endDialog(); dialogSch = 0;
                    amir.body.setTransform(amir.getPositionX() + 11, 1548, 0);
                }
            }

            if (isOnZone(318, 1300, 500, 1395) && dialogNumber == 5)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialogName2.setText("Мурат");
                    dialogText.setText("Приветствую ещё раз!");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 1)
                {
                    dialogName1.setText("Амир");
                    dialogName2.setText("");
                    dialogText.setText("З-здравствуйте..");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 2)
                {
                    dialogName2.setText("Мурат");
                    dialogName1.setText("");
                    dialogText.setText("Что тебе было нужно?");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 3)
                {
                    dialogName1.setText("Амир");
                    dialogName2.setText("");
                    dialogText.setText("*Почему так легко, тут точно есть подвох*\nМне нужен топ-40");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 4)
                {
                    dialogName2.setText("Мурат");
                    dialogName1.setText("");
                    dialogText.setText("Ничего себе, ну тогда выполни вот это");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 5)
                {
                    dialogName1.setText("Амир");
                    dialogName2.setText("");
                    dialogText.setText("*Вот в чём подвох*");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 6)
                {
                    dialogName2.setText("Мурат");
                    dialogName1.setText("");
                    dialogText.setText("За минимальную единицу количества информации\nпринимается:");
                    dialogReverse.setY(150);
                    dialog.setY(-1000);
                    dialogText.setY(225);//100
                    dialogName2.setY(335);//210
                    leftButton.setX(100);
                    rightButton.setX(700);
                    dialogLeft.setText("   бит");
                    dialogRight.setText("   байт");
                    invisible.setWidth(0);
                    invisible.setHeight(0);
                    if (leftSch + rightSch == 1)
                    {
                        if (leftSch == prefL + 1) {prefL++;testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 7)
                {
                    dialogText.setText("Процесс изменения содержания информации\nназывается … информации");
                    dialogLeft.setText("Хранением");
                    dialogRight.setText("Обработкой");
                    if (leftSch + rightSch == 2)
                    {
                        if (rightSch == prefR + 1) {prefR++;testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 8)
                {
                    leftButton.setX(-1000);
                    rightButton.setX(-1000);
                    invisible.setWidth(2000);
                    invisible.setHeight(1000);
                    dialogText.setY(100);
                    dialogReverse.setY(25);
                    dialogLeft.setText("");
                    dialogRight.setText("");
                    dialogName2.setY(210);
                    if (testAns < 2)
                    {
                        if (sc != 2) dialogText.setText("Красавчик, ты НЕ справился с тестом для 7 класса");
                        else
                        {
                            dialogText.setText("Красавчик, ты НЕ справился с тестом для 7 класса.\nУ тебя ещё и карма закончилась.\nПохоже, что ты проиграл, но дам тебе второй шанс.");
                            preferences.putFloat("Mana", 0);
                        }
                    }
                    else dialogText.setText("Красавчик, ты справился с тестом для 7 класса");
                }
                else if (dialogSch == 9)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                    dialogText.setText("А для чего я вообще его проходил?");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 10)
                {
                    dialogName2.setText("Мурат");
                    dialogName1.setText("");
                    dialogText.setText("Ну нельзя же просто так тебя отпускать\nИ вообще это были цветочки!");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 11)
                {
                    dialogText.setText("Берегись!");
                }
                else if (dialogSch == 12)
                {
                    if (preferences.getFloat("flag") == 1)
                    {
                        dialogSch++;
                        music.play();
                    }
                    else
                    {
                        gsm.push(new MiniGameState(gsm, muratAnimator, new Texture("miniGame/ship.png"), 40, 450));
                        music.stop();
                    }
                }
                else if (dialogSch == 13)
                {
                    dialogText.setText("Вау, ты это сделал.\nТак и быть, ты получишь что хотел.");
                }
                else if (dialogSch == 14)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                    dialogText.setText("Я что, в раю?");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 15)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                    dialogText.setText("Что, серьёзно?");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 16)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                    dialogText.setText("Тогда моя миссия здесь окончена, прощайте...");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 17)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Амир");
                    dialogText.setText("Спасибо за всё...");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else {
                    gsm.push(new GameNotOver(gsm));
                    music.stop();
                }
            }
        }
        else
        {
            if (isOnZone(29 - 12, 29, 31 - 12, 31) && dialogNumber == 0)
            {
                startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogText.setText("Welcome to the ITL Final Trial!");
                }
                else if (dialogSch == 1)
                {
                    dialogName1.setText("Amir");
                    dialogText.setText("Yeah, it's pretty deserted today.\nOh yes, it's already Saturday afternoon...");
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("Well, I still have to find Murat Bogatyrovich to get the top 40.\nThen I'll put on my headphones and finally go in search of him.");
                    if (!music.isPlaying()) music.play();
                }
                else if (dialogSch == 3) {endDialog(); dialogNumber++; dialogSch = 0;}
            }

            //dialog Marta
            else if (isOnZone(1200, 140, 1450, 230) && dialogNumber == 1)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Amir");
                    dialogText.setText("Hello!");
                }
                else if (dialogSch == 1)
                {
                    dialog.setY(-1000);
                    dialogReverse.setY(25);
                    dialogName2.setText("Marta");
                    dialogText.setText("Hi, why are you running around the corridors?");
                    dialogName1.setText("");
                }
                else if (dialogSch == 2)
                {
                    dialog.setY(25);
                    dialogReverse.setY(-1000);
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                    dialogText.setText("What? I didn't seem to run.\nHowever, I'm looking for Murat Bogatyrovich.\nDo you know where he could be?");
                }
                else if (dialogSch == 3)
                {
                    dialogName1.setText("");
                    dialogName2.setText("Marta");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogText.setText("I know where you need to go, but first help me solve this\nlittle test.");
                }
                else if (dialogSch == 4)
                {
                    dialogText.setText("How much is 2 + 2?");
                    dialogReverse.setY(150);
                    dialogText.setY(225);//100
                    dialogName2.setY(335);//210
                    leftButton.setX(100);
                    rightButton.setX(700);
                    dialogLeft.setText("   4");
                    dialogRight.setText("   5");
                    invisible.setWidth(0);
                    invisible.setHeight(0);
                    if (leftSch + rightSch == 1)
                    {
                        if (leftSch == prefL + 1) {prefL++;testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 5)
                {
                    dialogText.setText("How much is (2 + 2) * 16?");
                    dialogLeft.setText("   16");
                    dialogRight.setText("   64");
                    if (leftSch + rightSch == 2)
                    {
                        if (rightSch == prefR + 1) {prefR++;testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 6)
                {
                    dialogText.setText("How much is (4 * 2 * 15) * 5?");
                    dialogLeft.setText("   600");
                    dialogRight.setText("   640");
                    if (leftSch + rightSch == 3)
                    {
                        if (leftSch == prefL + 1) {prefL++;testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 7)
                {
                    leftButton.setX(-1000);
                    rightButton.setX(-1000);
                    invisible.setWidth(2000);
                    invisible.setHeight(1000);
                    dialogText.setY(100);
                    dialogReverse.setY(25);
                    dialogLeft.setText("");
                    dialogRight.setText("");
                    dialogName2.setY(210);
                    if (testAns < 3)
                    {
                        dialogText.setText("Looks like you didn't try.\nYou didn't even try to open the calculator.\nThis is a minus in karma.");
                        preferences.flush();
                        if (!flMarta)
                        {
                            sc++;
                            preferences.putFloat("Mana", preferences.getFloat("Mana") - 25f);
                            flMarta = true;
                        }
                    }
                    else dialogText.setText("You're a genius!\nNot everyone can count so cool on a calculator!");
                }
                else if (dialogSch == 8)
                {
                    if (testAns < 3) dialogText.setText("Well, finding Murat Bogatyrovich is not an easy task, so I'll\nhelp you. Go to the first office on the right.\nMaybe they know where you should go.");
                    else dialogText.setText("Go to the first office on the right.\nI think they know where you need to go.");
                }
                else if (dialogSch == 9)
                {
                    dialogText.setText("But before that, I'll have to show how disputes happen here.");
                }
                else if (dialogSch == 10)
                {
                    dialogText.setText("You must avoid objects approaching you.\nLet's go!");
                }
                else if (dialogSch == 11)
                {
                    if (preferences.getFloat("flag") == 1)
                    {
                        dialogSch++;
                        music.play();
                    }
                    else
                    {
                        gsm.push(new MiniGameState(gsm, martaAnimation, new Texture("miniGame/ship.png"), 30, 250));
                        music.stop();
                    }
                }
                else if (dialogSch == 12)
                {
                    dialogText.setText("Cool, you did it.\nNow you can continue on your way.");
                }
                else if (dialogSch == 13)
                {
                    dialogText.setText("Ok, thanks!");
                    dialog.setY(25);
                    dialogReverse.setY(-1000);
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                }
                else if (dialogSch == 14)
                {
                    dialogText.setText("Good luck!");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogName2.setText("Marta");
                    dialogName1.setText("");
                }
                else {
                    dialogName2.setText("");
                    dialogText.setText("");
                    dialogReverse.setY(-1000);
                    if (martaY != -90) {martaY--;}
                    else {endDialog(); dialogNumber++; dialogSch = 0; martaY = -1000;}
                }
            }
            //dialog Marta


            //dialog Robert
            else if (isOnZone(1540, 230, 1670, 400) && dialogNumber == 2)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Amir");
                    dialogText.setText("Hello!");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("Good evening, did you want something?");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogName2.setText("Robert");
                    dialogName1.setText("");
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("Yes, I need one person, and I think you can know where he is.");
                    dialog.setY(25);
                    dialogReverse.setY(-1000);
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                }
                else if (dialogSch == 3)
                {
                    dialogText.setText("It's fun, I think I've figured out who you're talking about.\nAs I remember, he went to the dorm for some reason.");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogName2.setText("Robert");
                    dialogName1.setText("");
                }
                else if (dialogSch == 4)
                {
                    dialogText.setText("Of course I have a key to it, but to get it, walk around the\n" +
                            "offices, collect the papers that are on the tables.\n" +
                            "The main thing is not to look at what's there.");
                }
                else if (dialogSch == 5)
                {
                    dialogText.setText("*Damn, to do something again :(*");
                    dialog.setY(25);
                    dialogReverse.setY(-1000);
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                }
                else if (dialogSch == 6)
                {
                    dialogText.setText("Okay, I'll have to do it.\n" +
                            "I hope he is really where you said.");
                }
                else {endDialog(); dialogNumber++; dialogSch = 0;}
            }
            //dialog Robert


            //dialog Robert 2
            else if (isOnZone(1540, 230, 1670, 400) && dialogNumber == 3 && firstDok && secondDok)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Amir");
                    dialogText.setText("I brought what I needed.");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("Well done! Hold the key!");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogName2.setText("Robert");
                    dialogName1.setText("");
                    haveKey = true;
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("Thanks!");
                    dialog.setY(25);
                    dialogReverse.setY(-1000);
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                }
                else if (dialogSch == 3)
                {
                    if (isOpened)
                    {
                        dialogText.setText("Oh, it looks like you opened these documents. This is a big\nminus in karma!");
                        if (!fl)
                        {
                            preferences.putFloat("Mana", preferences.getFloat("Mana") - 50f);
                            preferences.flush();
                            sc++;
                            fl = true;
                        }
                    }
                    else
                        dialogText.setText("No problem!");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                    dialogName2.setText("Robert");
                    dialogName1.setText("");
                }
                else if (dialogSch == 4)
                {
                    if (isOpened)
                    {
                        dialogText.setText("Now, you are a goner.");
                    }
                    else
                    {
                        dialogText.setText("Stop. You skipped your last physics class.\nNow, you are goner.");
                    }
                }
                else if (dialogSch == 5)
                {
                    if (preferences.getFloat("flag") == 1)
                    {
                        dialogSch++;
                        music.play();
                    }
                    else
                    {
                        gsm.push(new MiniGameState(gsm, robertAnimator, new Texture("miniGame/two.png"), 60, 350));
                        music.stop();
                    }
                }
                else if (dialogSch == 6)
                {
                    dialogText.setText("Okay, I'll deal with you next time. Bye.");
                }
                else
                {
                    endDialog(); dialogNumber++; dialogSch = 0;
                }
            }
            //dialog Robert 2



            if (isOnZone(1300, 470, 1600, 500) && dialogNumber == 2)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Amir");
                    dialogText.setText("I had to go to the first office on the right.");
                }
                else {endDialog(); dialogSch = 0; amir.body.setTransform(amir.getPositionX() + 11, 469, 0);}
            }


            //Robert desk
            if (isOnZone(1550, 300, 1670, 400) && dialogNumber != 2)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialogText.setText("Please don't come to my desk.");
                    dialogReverse.setY(25);
                    dialogName2.setText("Robert");
                }
                else
                {
                    endDialog(); dialogSch = 0;
                    amir.body.setTransform(1560, amir.getPositionY(), 0);
                }
            }
            //Robert desk


            //board
            if (isOnZone(170, 1380, 210, 1395) && !board)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Amir");
                    dialogText.setText("There's something written on the board.");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("Apparently this is a geography class, you will have to take\na test.");
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("How many countries are there in the world?");
                    dialog.setY(150);
                    dialogText.setY(225);//100
                    dialogName1.setY(335);//210
                    leftButton.setX(100);
                    rightButton.setX(700);
                    dialogLeft.setText("   197");
                    dialogRight.setText("   253");
                    invisible.setWidth(0);
                    invisible.setHeight(0);
                    if (leftSch + rightSch == 1)
                    {
                        if (leftSch == prefL + 1) {prefL++; testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 3)
                {
                    dialogText.setText("What is the diameter of the earth in kilometers?");
                    dialogLeft.setText("   15742");
                    dialogRight.setText("   12742");
                    if (leftSch + rightSch == 2)
                    {
                        if (rightSch == prefR + 1) {prefR++; testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 4)
                {
                    dialogText.setText("What is the circumference of the earth?");
                    dialogLeft.setText("   40075");
                    dialogRight.setText("   30075");
                    if (leftSch + rightSch == 3)
                    {
                        if (leftSch == prefL + 1) {prefL++; testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 5)
                {
                    leftButton.setX(-1000);
                    rightButton.setX(-1000);
                    invisible.setWidth(2000);
                    invisible.setHeight(1000);
                    dialogText.setY(100);
                    dialog.setY(25);
                    dialogLeft.setText("");
                    dialogRight.setText("");
                    dialogName1.setY(210);
                    if (testAns == 3)
                    {
                        dialogText.setText("I'm cool, I answered everything correctly!");
                    }
                    else
                    {
                        dialogText.setText("Well I almost made it.");
                    }
                }
                else {endDialog(); dialogSch = 0; board = true;}
            }
            //board


            //first kabinet
            if(isOnZone(318, 1310, 390, 1395) && !firstDok)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Amir");
                    dialogText.setText("I think these are the documents I need to take.");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("Well, I took them.");
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("Should I see what's there?");
                    dialog.setY(150);
                    dialogText.setY(225);//100
                    dialogName1.setY(335);//210
                    leftButton.setX(100);
                    rightButton.setX(700);
                    dialogLeft.setText("   Yes!");
                    dialogRight.setText("   No!");
                    invisible.setWidth(0);
                    invisible.setHeight(0);
                    if (leftSch + rightSch == 1)
                    {
                        if (leftSch == prefL + 1) {isOpened = true;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 3)
                {
                    leftButton.setX(-1000);
                    rightButton.setX(-1000);
                    invisible.setWidth(2000);
                    invisible.setHeight(1000);
                    dialogText.setY(100);
                    dialog.setY(25);
                    dialogLeft.setText("");
                    dialogRight.setText("");
                    dialogName1.setY(210);
                    dialogText.setText("OK, let's go!");
                }
                else if (dialogSch == 4)
                {
                    dialogText.setText("But before that, I can examine this office more closely.\nSuddenly there will be something interesting.");
                }
                else {endDialog(); dialogSch = 0; firstDok = true;}
            }
            //first kab


            //second kab
            if (isOnZone(1130 - 11, 1290, 1200 - 11, 1385) && !secondDok)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Amir");
                    dialogText.setText("I think these are the documents I need to take.");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("Well, I took them.");
                }
                else if (dialogSch == 2)
                {
                    dialogText.setText("Should I see what's there?");
                    dialog.setY(150);
                    dialogText.setY(225);//100
                    dialogName1.setY(335);//210
                    leftButton.setX(100);
                    rightButton.setX(700);
                    dialogLeft.setText("   Yes!");
                    dialogRight.setText("   No!");
                    invisible.setWidth(0);
                    invisible.setHeight(0);
                    if (leftSch + rightSch == 1)
                    {
                        if (leftSch == prefL + 1) {isOpened = true;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 3)
                {
                    leftButton.setX(-1000);
                    rightButton.setX(-1000);
                    invisible.setWidth(2000);
                    invisible.setHeight(1000);
                    dialogText.setY(100);
                    dialog.setY(25);
                    dialogLeft.setText("");
                    dialogRight.setText("");
                    dialogName1.setY(210);
                    dialogText.setText("OK, let's go!");
                }
                else if (dialogSch == 4)
                {
                    dialogText.setText("But before that, I can examine this office more closely.\nSuddenly there will be something interesting.");
                }
                else {endDialog(); dialogSch = 0; secondDok = true;}
            }
            //second kab


            if (isOnZone(1475, 790, 1530, 800) && !haveKey)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Amir");
                    dialogText.setText("I don't have a key.");
                }
                else {endDialog(); dialogSch = 0; amir.body.setTransform(amir.getPositionX() + 11, 789, 0);}
            }

            if (isOnZone(1650, 1500, 1800, 1700) && dialogNumber == 4)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Amir");
                    dialogText.setText("Hello!");
                }
                else if (dialogSch == 1)
                {
                    dialogText.setText("*What the hell, I didn't think I'd find him so quickly*");
                }
                else if (dialogSch == 2)
                {
                    dialogName2.setText("Murat");
                    dialogName1.setText("");
                    dialogText.setText("Hello! Do you need something?");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 3)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                    dialogText.setText("Yes, I wanted to ask you something.");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 4)
                {
                    dialogName2.setText("Murat");
                    dialogName1.setText("");
                    dialogText.setText("Okay, then go take a walk around the offices, maybe\nyou'll find me there later. I'm busy right now.");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 5)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                    dialogText.setText("*What???*");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 6)
                {
                    dialogText.setText("Ok.");
                }
                else
                {
                    endDialog(); dialogSch = 0; dialogNumber++;
                }
            }

            if (isOnZone(1650, 1550, 2000, 1600) && dialogNumber == 5)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialog.setY(25);
                    dialogName1.setText("Murat");
                    dialogText.setText("I told you I'm busy for now.");
                }
                else
                {
                    endDialog(); dialogSch = 0;
                    amir.body.setTransform(amir.getPositionX() + 11, 1548, 0);
                }
            }

            if (isOnZone(318, 1300, 500, 1395) && dialogNumber == 5)
            {
                if (!stDialog) startDialog();
                if (dialogSch == 0)
                {
                    dialogName2.setText("Murat");
                    dialogText.setText("Hello again.");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 1)
                {
                    dialogName1.setText("Amir");
                    dialogName2.setText("");
                    dialogText.setText("H-hello..");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 2)
                {
                    dialogName2.setText("Murat");
                    dialogName1.setText("");
                    dialogText.setText("What did you need?");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 3)
                {
                    dialogName1.setText("Amir");
                    dialogName2.setText("");
                    dialogText.setText("* Why is it so easy, there's definitely a catch*\nI need a top 40");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 4)
                {
                    dialogName2.setText("Murat");
                    dialogName1.setText("");
                    dialogText.setText("Wow, well, then do this");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 5)
                {
                    dialogName1.setText("Amir");
                    dialogName2.setText("");
                    dialogText.setText("*Here's the catch*");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 6)
                {
                    dialogName2.setText("Murat");
                    dialogName1.setText("");
                    dialogText.setText("The minimum unit of the amount of information\nis taken as:");
                    dialogReverse.setY(150);
                    dialog.setY(-1000);
                    dialogText.setY(225);//100
                    dialogName2.setY(335);//210
                    leftButton.setX(100);
                    rightButton.setX(700);
                    dialogLeft.setText("   bit");
                    dialogRight.setText("   byte");
                    invisible.setWidth(0);
                    invisible.setHeight(0);
                    if (leftSch + rightSch == 1)
                    {
                        if (leftSch == prefL + 1) {prefL++;testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 7)
                {
                    dialogText.setText("The process of changing the content of information\nis called ... information");
                    dialogLeft.setText("Storage");
                    dialogRight.setText("Processing");
                    if (leftSch + rightSch == 2)
                    {
                        if (rightSch == prefR + 1) {prefR++;testAns++;}
                        dialogSch++;
                    }
                }
                else if (dialogSch == 8)
                {
                    leftButton.setX(-1000);
                    rightButton.setX(-1000);
                    invisible.setWidth(2000);
                    invisible.setHeight(1000);
                    dialogText.setY(100);
                    dialogReverse.setY(25);
                    dialogLeft.setText("");
                    dialogRight.setText("");
                    dialogName2.setY(210);
                    if (testAns < 2)
                    {
                        if (sc != 2) dialogText.setText("Handsome, you failed the test for the 7th grade.");
                        else
                        {
                            dialogText.setText("Handsome, you failed the test for the 7th grade.\nYou've also run out of karma.\nIt looks like you've lost, I'll give you a chance.");
                            preferences.putFloat("Mana", 0);
                        }
                    }
                    else dialogText.setText("Handsome, you passed the test for the 7th grade.");
                }
                else if (dialogSch == 9)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                    dialogText.setText("And why did I take it at all?");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 10)
                {
                    dialogName2.setText("Murat");
                    dialogName1.setText("");
                    dialogText.setText("Well, you can't just let you go.\nAnd in general, they were flowers!");
                    dialogReverse.setY(25);
                    dialog.setY(-1000);
                }
                else if (dialogSch == 11)
                {
                    dialogText.setText("Watch out!");
                }
                else if (dialogSch == 12)
                {
                    if (preferences.getFloat("flag") == 1)
                    {
                        dialogSch++;
                        music.play();
                    }
                    else
                    {
                        gsm.push(new MiniGameState(gsm, muratAnimator, new Texture("miniGame/ship.png"), 40, 450));
                        music.stop();
                    }
                }
                else if (dialogSch == 13)
                {
                    dialogText.setText("Wow, you did it.\nSo be it, you'll get what you wanted.");
                }
                else if (dialogSch == 14)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                    dialogText.setText("Am I in heaven?");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 15)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                    dialogText.setText("What, seriously?");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 16)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                    dialogText.setText("Then my mission here is over, goodbye...");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else if (dialogSch == 17)
                {
                    dialogName2.setText("");
                    dialogName1.setText("Amir");
                    dialogText.setText("Thanks for everything...");
                    dialogReverse.setY(-1000);
                    dialog.setY(25);
                }
                else {
                    gsm.push(new GameNotOver(gsm));
                    music.stop();
                }
            }
        }


        //doors

        if (isOnZone(1475, 790, 1530, 800) && haveKey)
        {
            doorSound.play();
            amir.body.setTransform(1739, 1215, 0);
        }

        if (isOnZone(1720, 1200, 1750, 1213))
        {
            doorSound.play();
            amir.body.setTransform(1505, 788, 0);
        }

        if (isOnZone(1165, 700, 1210, 720))
        {
            doorSound.play();
            amir.body.setTransform(1170, 1210, 0);
        }

        if(isOnZone(1150, 1200, 1190, 1209))
        {
            doorSound.play();
            amir.body.setTransform(1190, 699, 0);
        }

        if (isOnZone(890, 700, 940, 720) && haveKey && dialogNumber == 5)
        {
            murat = true;
            doorSound.play();
            amir.body.setTransform(390, 1210, 0);
        }
        else if (isOnZone(890, 700, 940, 720))
        {
            doorSound.play();
            amir.body.setTransform(390, 1210, 0);
        }



        if (isOnZone(360, 1200, 400, 1209))
        {
            doorSound.play();
            amir.body.setTransform(925, 699, 0);
        }


        if (isOnZone(230, 160, 280, 180))
        {
            doorSound.play();
            amir.body.setTransform(1350, 20, 0);
        }
        //doors


        if (joystickArea.isJoystickDown())
        {
            menWalk.setVolume(1);
            if (!menWalk.isPlaying()) menWalk.play();
        }
        else menWalk.setVolume(0);


        mana.setWidth(preferences.getFloat("Mana") * 2);
        hitpoints.setWidth(preferences.getFloat("Hp") * 2);
        doPhysicsStep(dt);
        bcgStage.act(dt);
        uiStage.act(dt);
        amir.update(dt);
        cameraBcg.position.set(amir.getPositionX() + amir.getWidth() / 2, amir.getPositionY() + amir.getHeight() / 2, 0);
        cameraBcg.update();

        if (preferences.getFloat("flag") == 1)
        {
            preferences.putFloat("flag", 0);
            preferences.flush();
            updateMultiplexer();
        }
    }


    @Override
    public void render(SpriteBatch batch) {
        if (joystickArea.isOnCenter() || stDialog){
            amir.setAnimationStay();
            amir.setVelocity(0, 0);
        }
        else if (joystickArea.getSin() <= -1 * crtwo) {
            amir.setAnimationGoVp();
        }
        else if (joystickArea.getSin() >= crtwo) {
            amir.setAnimationGoNz();
        }
        else if (joystickArea.getCos() > crtwo){
            amir.setAnimationGoRight();
        }
        else if (joystickArea.getCos() < -1 * crtwo){
            amir.setAnimatiomGoLeft();
        }
        if (joystickArea.isJoystickDown())
        {
            float x = joystickArea.getValueX();
            float y = joystickArea.getValueY();
            if (!stDialog) amir.setVelocity(100 * x, 100 * y);
            else amir.setVelocity(0, 0);
        }


        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.setProjectionMatrix(cameraBcg.combined);

        tmr.setView(cameraBcg);

        tmr.render();
        batch.begin();
        batch.draw(amir.getFrame(), amir.getPositionX(), amir.getPositionY(), amir.getWidth(), amir.getHeight());
        batch.draw(martaAnimation.getFrame(), 1360, martaY, 128 / Constants.PPM, 160 / Constants.PPM);
        batch.draw(robertAnimator.getFrame(), 1630, 330, 128 / Constants.PPM, 160 / Constants.PPM);
        if (!murat) batch.draw(muratAnimator.getFrame(), 1735, 1600, 128 / Constants.PPM, 160 / Constants.PPM);
        else batch.draw(muratAnimator.getFrame(), 398, 1340, 128 / Constants.PPM, 160 / Constants.PPM);
        batch.end();
        bcgStage.draw();
        uiStage.draw();

        //debugRenderer.render(worldManager.getWorld(), cameraBcg.combined);
    }


    public void doPhysicsStep(float deltaTime) {
        float frameTime = Math.min(deltaTime, 0.25f);
        accumulator += frameTime;
        while (accumulator >= Constants.TIME_STEP) {
            worldManager.getWorld().step(Constants.TIME_STEP, Constants.VELOCITY_ITERATIONS, Constants.POSITION_ITERATIONS);
            accumulator -= Constants.TIME_STEP;
        }
    }


    @Override
    public void dispose() {
        uiStage.dispose();
        worldManager.dispose();
        debugRenderer.dispose();
        map.dispose();
        tmr.dispose();
        music.dispose();
        buttonSound.dispose();
        menWalk.dispose();
        doorSound.dispose();
    }
}