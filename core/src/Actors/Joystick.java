package Actors;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;

import java.util.ArrayList;
import java.util.List;

public class Joystick extends Actor {

    private Texture circle;
    private Texture curJoystick;
    private boolean isJoystickDown = false;
    private float rad;
    private float inverseRad = 0;
    private static final float CUR_RADIUS = 40;

    private float curX = 0;
    private float curY = 0;
    private float valueX = 0;
    private float valueY = 0;

    private List<JoystickChangeListener> listeners = new ArrayList<JoystickChangeListener>();

    public Joystick(Texture circle, Texture curJoystick){
        this.circle = circle;
        this.curJoystick = curJoystick;
        addListener(new JoystickInputListener(this));
    }

    public void addJoystickChangeListener(JoystickChangeListener listener){
        listeners.add(listener);
    }

    public void removeJoystickChangeListener(JoystickChangeListener listener){
        listeners.remove(listener);
    }

    public void clearJoystickChangeListener(){
        listeners.clear();
    }

    public void handleChangeListener(){
        for (JoystickChangeListener listener : listeners){
            listener.changed(valueX, valueY);
        }
    }

    @Override
    public Actor hit(float x, float y, boolean touchable){
        Actor actor = super.hit(x, y, touchable);
        if (actor == null) return null;
        else {
            float dx = x - rad;
            float dy = y - rad;
            if (dx * dx + dy * dy > (rad - CUR_RADIUS) * (rad - CUR_RADIUS)) return null;
            else return this;
        }
    }

    public boolean isOnCenter(){
        return curX == 0 && curY == 0;
    }

    public void setCenterPosition(float x, float y){
        setPosition(x - rad, y - rad);
    }

    public float getValueX(){
        return valueX;
    }

    public float getValueY(){
        return valueY;
    }

    public boolean isJoystickDown(){
        return isJoystickDown;
    }

    public void changeCursor(float x, float y){
        float dx = x - rad;
        float dy = y - rad;
        float length = (float)Math.sqrt(dx * dx + dy * dy);
        if (length > rad - CUR_RADIUS){
            float k = (rad - CUR_RADIUS) / length;
            curX = dx * k;
            curY = dy * k;
        }
        else{
            curX = dx;
            curY = dy;
        }
        valueX = curX * inverseRad;
        valueY = curY * inverseRad;
    }

    public float getSin()
    {
        float gp = (float) Math.sqrt(curX * curX + curY * curY);
        return curY / gp;
    }

    public float getCos()
    {
        float gp = (float) Math.sqrt(curX * curX + curY * curY);
        return curX / gp;
    }

    public void setTouched(){
        isJoystickDown = true;
    }

    public void setUntouched(){
        isJoystickDown = false;
    }

    public void resetCur(){
        curX = 0;
        curY = 0;
    }

    public void setDefaultWH(){
        setWidth(350);
        setHeight(350);
        rad = 175;
        inverseRad = 1 / rad;
    }

    public void setDefaultXY(){
        setX(70);
        setY(70);
    }

    @Override
    public void draw(Batch batch, float parentAlpha){
        batch.draw(circle, this.getX(), this.getY(), this.getWidth(), this.getHeight());
        if (isJoystickDown){
            batch.draw(curJoystick, this.getX() + rad - CUR_RADIUS + curX,
                    this.getY() + rad - CUR_RADIUS + curY, 2 * CUR_RADIUS, 2 * CUR_RADIUS);
        }
        else{
            batch.draw(curJoystick, this.getX() + rad - CUR_RADIUS,
                    this.getY() + rad - CUR_RADIUS, 2 * CUR_RADIUS, 2 * CUR_RADIUS);
        }
    }
}
