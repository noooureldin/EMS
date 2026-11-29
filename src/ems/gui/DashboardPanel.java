package ems.gui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** The first screen shown after a successful login. */
public class DashboardPanel extends JPanel {

    private JLabel welcomeLabel;

    public DashboardPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JPanel card = Theme.createCard();
        card.setLayout(new GridBagLayout());

        welcomeLabel = new JLabel("Welcome, Admin", SwingConstants.CENTER);
        welcomeLabel.setFont(Theme.font(java.awt.Font.BOLD, 22f));
        welcomeLabel.setForeground(Theme.TEXT);

        JLabel message = new JLabel("Use the menu on the left to manage employees and departments.",
                SwingConstants.CENTER);
        message.setFont(Theme.font(java.awt.Font.PLAIN, 13f));
        message.setForeground(Theme.MUTED);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 10, 0);
        card.add(welcomeLabel, constraints);
        constraints.gridy = 1;
        constraints.insets = new Insets(0, 0, 0, 0);
        card.add(message, constraints);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(card);
        add(center, BorderLayout.CENTER);
    }
}
