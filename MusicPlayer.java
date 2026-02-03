import static javax.swing.JOptionPane.showMessageDialog;

public class MusicPlayer {
   public static void main(String[] args) {
      try {
         GUI gui = new GUI();
      } catch (Exception e) {
         System.out.println("ERROR: " + e);
         System.out.println("At line " + e.getStackTrace()[0].getLineNumber());
         showMessageDialog(null, "Error: " + e);
      }
   }
}