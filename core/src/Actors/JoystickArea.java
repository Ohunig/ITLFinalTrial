package Actors;


import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;

public class JoystickArea extends Group {


    private final Vector2 tmp = new Vector2();

    private class AreaListener extends InputListener {

        public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
            joystick.setCenterPosition(x, y);
            joystick.parentToLocalCoordinates(tmp.set(x, y));
            jlistener.touchDown(event, tmp.x, tmp.y, pointer, button);
            return true;
        }

        public void touchUp (InputEvent event, float x, float y, int pointer, int button) {
            joystick.setDefaultXY();
            joystick.resetCur();
            joystick.parentToLocalCoordinates(tmp.set(x, y));
            jlistener.touchUp(event, tmp.x, tmp.y, pointer, button);
        }

        public void touchDragged (InputEvent event, float x, float y, int pointer) {
            joystick.parentToLocalCoordinates(tmp.set(x, y));
            jlistener.touchDragged(event, tmp.x, tmp.y, pointer);
        }
    }

    private Joystick joystick;
    JoystickInputListener jlistener;

    public JoystickArea(Texture circle, Texture curJoystick){
        joystick = new Joystick(circle, curJoystick);
        addActor(joystick);
        jlistener = new JoystickInputListener(joystick);

        addListener(new AreaListener());

        setX(10);
        setY(10);
        setHeight(750);
        setWidth(510);
    }

    public boolean isOnCenter(){
        return joystick.isOnCenter();
    }

    public float getValueX(){
        return joystick.getValueX();
    }

    public float getValueY(){
        return joystick.getValueY();
    }

    public float getSin(){return joystick.getSin();}

    public float getCos(){return joystick.getCos();}

    public boolean isJoystickDown(){
        return joystick.isJoystickDown();
    }

    public void setDefaultWH(){
        joystick.setDefaultWH();
    }

    public void setDefaultXY(){
        joystick.setDefaultXY();
    }
}
