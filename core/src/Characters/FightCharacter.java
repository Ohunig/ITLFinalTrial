package Characters;

public abstract class FightCharacter {
    public String name;
    public float damage, hitpoints, mana;
    public float damage_factor = 1, recovery_mana = 10, recovery_mana_factor = 1;
    public AmirCharacter amir;

    public FightCharacter(String name, float damage, float hitpoints, float mana, AmirCharacter amir)
    {
        this.name = name;
        this.damage = damage;
        this.hitpoints = hitpoints;
        this.mana = mana;
        this.amir = amir;
    }

}
