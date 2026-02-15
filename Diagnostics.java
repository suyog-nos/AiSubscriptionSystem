import javax.swing.*;

public class Diagnostics {
    public static void main(String[] args) {
        System.out.println("Starting Diagnostics Test...");

        try {
            JFrame frame = new JFrame("TEST WINDOW");
            frame.setSize(500, 500);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new JLabel("IF YOU SEE THIS REJOICE!"));
            frame.setVisible(true);
            System.out.println("Frame set to visible.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
