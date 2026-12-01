import java.awt.*;
public class Fonts {
  public static void main(String[] a){
    for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
      System.out.println(f);
    }
  }
}
