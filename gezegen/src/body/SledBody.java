package body;

public class SledBody extends Body {
    @Override
    public String get_name() {
        return "KIZAKLI";
    }

    @Override
    public boolean can_slide() {
        return true;
    }
}
