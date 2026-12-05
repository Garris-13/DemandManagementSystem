import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.*;

final class WindowControls {
    private final RequirementManagementGUI window;
    private final Font BUTTON_FONT = new Font("微软雅黑", Font.BOLD, 13);
    private final Color BUTTON_TEXT_COLOR = Color.BLACK;
    private final Color PRIMARY_BUTTON_COLOR = new Color(40, 167, 69);
    private final Color SECONDARY_BUTTON_COLOR = new Color(108, 117, 125);
    private final Color DANGER_BUTTON_COLOR = new Color(220, 53, 69);

    WindowControls(RequirementManagementGUI window) {
        this.window = window;
    }

    private JPanel createAccessDeniedPanel(String moduleName, String message) {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel accessDeniedLabel = new JLabel("❌ " + message, JLabel.CENTER);
        accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        accessDeniedLabel.setForeground(Color.RED);

        JLabel detailLabel = new JLabel(
                "<html><div style='text-align: center;'>" +
                        "当前用户: " + window.currentUser.getFullName() + "<br>" +
                        "用户角色: " + window.currentUser.getRole().getRoleName() + "<br>" +
                        "所需权限: " + moduleName + "模块的查看权限" +
                        "</div></html>", JLabel.CENTER);
        detailLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.add(accessDeniedLabel);
        centerPanel.add(detailLabel);

        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setForeground(BUTTON_TEXT_COLOR); // 黑色字体
        button.setBackground(PRIMARY_BUTTON_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 147, 59), 1),
                BorderFactory.createEmptyBorder(6, 15, 6, 15)
        ));
        return button;
    }

    JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setForeground(BUTTON_TEXT_COLOR); // 黑色字体
        button.setBackground(SECONDARY_BUTTON_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(88, 107, 115), 1),
                BorderFactory.createEmptyBorder(6, 15, 6, 15)
        ));
        return button;
    }

    JButton createDangerButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setForeground(BUTTON_TEXT_COLOR); // 黑色字体
        button.setBackground(DANGER_BUTTON_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 35, 51), 1),
                BorderFactory.createEmptyBorder(6, 15, 6, 15)
        ));
        return button;
    }

    JTextField createReadOnlyField(String text) {
        JTextField field = new JTextField(text);
        field.setEditable(false);
        field.setBackground(Color.WHITE);
        return field;
    }

    void showError(String message) {
        JOptionPane.showMessageDialog(window.mainFrame, message, "错误", JOptionPane.ERROR_MESSAGE);
    }

    void showWarning(String message) {
        JOptionPane.showMessageDialog(window.mainFrame, message, "警告", JOptionPane.WARNING_MESSAGE);
    }

    void showInfo(String message) {
        JOptionPane.showMessageDialog(window.mainFrame, message, "提示", JOptionPane.INFORMATION_MESSAGE);
    }
}
