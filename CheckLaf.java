public class CheckLaf {
    public static void main(String[] args) {
        try {
            javax.swing.UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            System.out.println("Success");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
