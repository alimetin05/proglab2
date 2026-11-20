package body;

public abstract class Body {
    public abstract String get_name();

    public boolean can_fly() { return false; }
    public boolean can_jump() { return false; }
    public boolean can_slide() { return false; }
    public boolean can_swim() { return false; }
}
