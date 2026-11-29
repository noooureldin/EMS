package ems.gui;

import ems.service.AuthService;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * Screen 1 (Login wireframe): centered 520 x 580 card, fixed size.
 * All messages go through JOptionPane. Enter = Login.
 */
public class LoginFrame extends JFrame {

    private static final int FIELD_WIDTH = 360;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton exitButton;
    private final AuthService authService;
    private final Runnable onLoginSuccess;

    public LoginFrame(AuthService authService, Runnable onLoginSuccess) {
        super("EMS Login");
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.SURFACE);
        root.setPreferredSize(new Dimension(520, 548));   // 580 in the wireframe includes its fake title bar
        setContentPane(root);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        Theme.styleField(usernameField);
        Theme.styleField(passwordField);
        usernameField.setPreferredSize(new Dimension(FIELD_WIDTH, 38));
        passwordField.setPreferredSize(new Dimension(FIELD_WIDTH, 38));
        Theme.clearInvalidOnEdit(usernameField);
        Theme.clearInvalidOnEdit(passwordField);

        loginButton = new JButton("Login");
        exitButton = new JButton("Exit");
        Theme.styleButton(loginButton, "primary");
        Theme.styleButton(exitButton, "secondary");
        loginButton.setPreferredSize(new Dimension(FIELD_WIDTH, 40));
        exitButton.setPreferredSize(new Dimension(FIELD_WIDTH, 40));
        loginButton.addActionListener(e -> handleLogin());
        exitButton.addActionListener(e -> handleExit());
        getRootPane().setDefaultButton(loginButton);

        JLabel title = Theme.createTitle("Employee Management System");
        title.setFont(Theme.font(Font.BOLD, 20f));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel subtitle = new JLabel("Sign in to continue", SwingConstants.CENTER);
        subtitle.setFont(Theme.font(Font.PLAIN, 13f));
        subtitle.setForeground(Theme.MUTED);

        int row = 0;
        row = addRow(form, new Logo(), row, GridBagConstraints.CENTER, GridBagConstraints.NONE, 18);
        row = addRow(form, title, row, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, 4);
        row = addRow(form, subtitle, row, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, 30);
        row = addRow(form, Theme.createFieldLabel("Username"), row, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, 4);
        row = addRow(form, usernameField, row, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, 18);
        row = addRow(form, Theme.createFieldLabel("Password"), row, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, 4);
        row = addRow(form, passwordField, row, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, 30);
        row = addRow(form, loginButton, row, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, 12);
        addRow(form, exitButton, row, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, 0);

        root.add(form);   // no constraints: GridBagLayout centers it

        setResizable(false);   // before pack(): otherwise the window size changes after packing on Windows
        pack();
        setLocationRelativeTo(null);
    }

    private static int addRow(JPanel panel, JComponent c, int row, int anchor, int fill, int bottomGap) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 1;
        gc.anchor = anchor;
        gc.fill = fill;
        gc.insets = new Insets(0, 0, bottomGap, 0);
        panel.add(c, gc);
        return row + 1;
    }

    /** Both fields must be filled. Shows the message, highlights and focuses the empty field. */
    private boolean validateInput() {
        boolean userEmpty = usernameField.getText().trim().isEmpty();
        boolean passEmpty = passwordField.getPassword().length == 0;
        if (!userEmpty && !passEmpty) {
            return true;
        }
        if (userEmpty) {
            Theme.markInvalid(usernameField);
        }
        if (passEmpty) {
            Theme.markInvalid(passwordField);
        }
        JOptionPane.showMessageDialog(this, "Please enter both username and password",
                "Login", JOptionPane.ERROR_MESSAGE);
        (userEmpty ? usernameField : passwordField).requestFocusInWindow();
        return false;
    }

    private void handleLogin() {
        if (!validateInput()) {
            return;
        }
        String username = usernameField.getText().trim();   // username is trimmed here; AuthService itself compares exactly
        String password = new String(passwordField.getPassword());
        if (authService.authenticate(username, password)) {
            dispose();
            onLoginSuccess.run();
        } else {
            JOptionPane.showMessageDialog(this, "Incorrect username or password",
                    "Login", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }

    private void handleExit() {
        System.exit(0);
    }

    /** The round "EMS" logo above the title. */
    private static class Logo extends JComponent {
        Logo() {
            setPreferredSize(new Dimension(64, 64));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Theme.PRIMARY);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 16f));
            FontMetrics fm = g2.getFontMetrics();
            String text = "EMS";
            g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
