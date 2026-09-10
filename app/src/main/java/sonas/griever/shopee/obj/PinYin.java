package sonas.griever.shopee.obj;

public class PinYin {

    public String ShowText;
    public String ENText;
    public boolean HaveSpace;

    public PinYin() {

    }

    public PinYin(String en_text) {
        this(en_text, en_text, false);
    }

    public PinYin(String show_text, String en_text, boolean have_space) {
        ShowText = show_text;
        ENText = en_text;
        HaveSpace = have_space;
    }

}
