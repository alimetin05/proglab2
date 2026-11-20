package body;

public class JumperBody extends Body {
    @Override
    public String get_name() {
        return "SICRAYAN";
    }

    @Override
    public boolean can_jump() {
        return true;
    }
}
