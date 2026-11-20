package body;

public class HoverBody extends Body {
    @Override
    public String get_name() {
        return "HAVALI";
    }

    @Override
    public boolean can_fly() {
        return true;
    }
}
