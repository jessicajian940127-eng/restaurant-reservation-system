import util.DBUtil;
import view.MainFrame;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            if (configureDatabase()) {
                new MainFrame().setVisible(true);
            }
        });
    }

    private static boolean configureDatabase() {
        JTextField urlField = new JTextField(DBUtil.getDefaultUrl());
        JTextField userField = new JTextField(DBUtil.getDefaultUser());
        JPasswordField passwordField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.add(new JLabel("資料庫 URL"));
        panel.add(urlField);
        panel.add(new JLabel("帳號"));
        panel.add(userField);
        panel.add(new JLabel("密碼"));
        panel.add(passwordField);

        int option = JOptionPane.showConfirmDialog(
                null,
                panel,
                "連線 MySQL",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (option != JOptionPane.OK_OPTION) {
            return false;
        }
        DBUtil.configure(urlField.getText(), userField.getText(), new String(passwordField.getPassword()));
        return true;
    }
}
