package sonas.griever.shopee.obj;

public class IconParam {

    public String Name;
    public int Width;
    public int Height;

    public IconParam(String name, int w, int h) {
        Name = name;
        Width = w;
        Height = h;
    }

    public static int getDefWidth(String name) {
        switch (name) {
            case "go_back_page":
                return 110;
        }
        return 1;
    }

    public static int getDefHeight(String name) {
        switch (name) {
            case "go_back_page":
                return 24;
        }
        return 1;
    }

}
