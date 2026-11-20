package body;

public class SwimmerBody extends Body {
    @Override
    public String get_name() {
        return "YUZEN";
    }

    @Override
    public boolean can_swim() {
        return true;
    }
}
