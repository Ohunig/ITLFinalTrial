package Characters;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public abstract class Character {
    protected String name;
    protected float width;
    protected float height;
    protected float x, y;

    public Character(String name, float x, float y, float width, float height){
        this.name = name;
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;
    }

    public abstract TextureRegion getFrame();
    public abstract float getWidth();
    public abstract float getHeight();
    public abstract float getPositionX();
    public abstract float getPositionY();
    public abstract void resize(float width, float height);
    public abstract void update(float dt);
    public abstract void setPosition(float x, float y);
}
