package Characters;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.mygdx.game.Animator;
import com.mygdx.game.MainActivity;

import Actors.JoystickArea;
import Utils.Constants;
import map.WorldManager;

public class AmirCharacter extends Character {

    private Animator mainAnimation;
    private Animator animationStay;
    private Animator animationGoVp;
    private Animator animationGoNz;
    private Animator animationGoLeft;
    private Animator animationGoRight;
    private float hitpoint = 100;
    private float mana = 100;
    private float money = 0;

    public Body body;


    public AmirCharacter(String name, float x, float y, float width, float height, WorldManager worldManager) {
        super(name, x, y, width, height);

        body = worldManager.createDynamicBox(25 / Constants.PPM, 25 / Constants.PPM, 10000, 0, 0).getBody();
        body.setTransform(x, y, 0);

        //animation stay begin
        animationStay = new Animator(new Texture("animations/Amir/Amir_stay.png"), 2, 1, 0.5f);
        //animation stay end

        //animation goVp begin
        animationGoVp = new Animator(new Texture("animations/Amir/Amir_go_vp.png"), 2, 2, 0.25f);
        //animation goVp end

        //animation goNz begin
        animationGoNz = new Animator(new Texture("animations/Amir/Amir_go_nz.png"), 2, 2, 0.25f);
        //animation goNz end

        //animation goLeft begin
        animationGoLeft = new Animator(new Texture("animations/Amir/Amir_go_left.png"), 2, 2, 0.25f);
        //animation goLeft end

        //animation goRight begin
        animationGoRight = new Animator(new Texture("animations/Amir/Amir_go_right.png"), 2, 2, 0.25f);
        //animation goRight end

        mainAnimation = animationStay; // Временная заглушка


    }


    @Override
    public TextureRegion getFrame() {
        return mainAnimation.getFrame();
    }

    public void setAnimationStay() {
        mainAnimation = animationStay;
    }

    public void setAnimationGoVp() {
        mainAnimation = animationGoVp;
    }

    public void setAnimationGoNz() {
        mainAnimation = animationGoNz;
    }

    public void setAnimatiomGoLeft(){
        mainAnimation = animationGoLeft;
    }

    public void setAnimationGoRight(){
        mainAnimation = animationGoRight;
    }

    public void setHitpoint(float hitpoint) {this.hitpoint = hitpoint;}

    public void setMana(float mana) {this.mana = mana;}

    public Vector2 getVelocity() {
        return body.getLinearVelocity();
    }

    @Override
    public float getWidth() {
        return width;
    }

    @Override
    public float getHeight() {
        return height;
    }

    @Override
    public float getPositionX() {
        return x;
    }

    @Override
    public float getPositionY() {
        return y;
    }

    public float getHitpoint() {return hitpoint;}

    public float getMana() {return mana;}

    @Override
    public void resize(float width, float height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public void update(float dt) {
        setPosition(body.getPosition().x - 11, body.getPosition().y);
    }

    @Override
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void setVelocity(float x, float y) {
        body.setLinearVelocity(x, y);
    }
}
