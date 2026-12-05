import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.*;

final class SystemAdminView {
    private final RequirementManagementGUI window;

    SystemAdminView(RequirementManagementGUI window) {
        this.window = window;
    }

    JPanel createSystemAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 使用RBAC权限检查替代硬编码
        if (!window.permissions.checkPermission("SYSTEM", "manage_permissions")) {
            JLabel accessDeniedLabel = new JLabel("❌ 您没有系统管理权限", JLabel.CENTER);
            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
            accessDeniedLabel.setForeground(Color.RED);
            panel.add(accessDeniedLabel, BorderLayout.CENTER);
            return panel;
        }

        JLabel titleLabel = new JLabel("系统管理功能", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel functionsPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        functionsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton roleManageButton = window.controls.createPrimaryButton("角色权限管理（旧版）");
        JButton permissionManageButton = window.controls.createPrimaryButton("权限管理系统");
        JButton systemConfigButton = window.controls.createPrimaryButton("系统配置");
        JButton dataBackupButton = window.controls.createPrimaryButton("数据备份");
        JButton auditLogButton = window.controls.createPrimaryButton("审计日志");

        // 检查审计日志权限
        boolean canViewAuditLogs = window.permissions.checkPermission("SYSTEM", "view_audit_logs");

        roleManageButton.addActionListener(e -> window.roles.showRoleManagementDialog());
        permissionManageButton.addActionListener(e -> showPermissionManagementDialog());
        systemConfigButton.addActionListener(e -> showSystemConfigDialog());
        dataBackupButton.addActionListener(e -> performDataBackup());

        if (canViewAuditLogs) {
            auditLogButton.addActionListener(e -> showAuditLog());
        } else {
            auditLogButton.setEnabled(false);
            auditLogButton.setToolTipText("没有审计日志查看权限");
        }

        functionsPanel.add(roleManageButton);
        functionsPanel.add(permissionManageButton);
        functionsPanel.add(systemConfigButton);
        functionsPanel.add(dataBackupButton);
        functionsPanel.add(auditLogButton);

        panel.add(functionsPanel, BorderLayout.CENTER);

        return panel;
    }

    private void showPermissionManagementDialog() {
        if (!window.permissions.canManageUsers) {
            window.controls.showError("您没有权限管理系统权限!");
            return;
        }

        JDialog dialog = new JDialog(window.mainFrame, "权限管理系统", true);
        dialog.setSize(1200, 800);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();

        // 角色权限管理标签页
        tabbedPane.addTab("角色权限", window.rolePermissions.createRolePermissionPanel());

        // 数据范围管理标签页
        tabbedPane.addTab("数据范围", window.rolePermissions.createDataScopePanel());

        // 角色约束管理标签页
        tabbedPane.addTab("角色约束", window.roleRules.createRoleConstraintPanel());

        // 权限分配统计标签页
        tabbedPane.addTab("权限统计", window.rolePermissions.createPermissionStatsPanel());

        dialog.add(tabbedPane, BorderLayout.CENTER);

        // 添加关闭按钮
        JPanel buttonPanel = new JPanel();
        JButton closeButton = window.controls.createSecondaryButton("关闭");
        closeButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeButton);

        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    void recordSystemChange(String changeType, String description) {
        try {
            String sql = "INSERT INTO SystemChange (changed_by, change_type, reason) VALUES (?, ?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setLong(1, window.currentUser.getUserId());
                pstmt.setString(2, changeType);
                pstmt.setString(3, description);
                pstmt.executeUpdate();
            }
            System.out.println("✅ 记录系统变更: " + description);
        } catch (SQLException e) {
            System.err.println("❌ 记录系统变更日志失败: " + e.getMessage());
        }
    }

    private void showSystemConfigDialog() {
        window.controls.showInfo("系统配置功能开发中...");
    }

    private void performDataBackup() {
        window.controls.showInfo("数据备份功能开发中...");
    }

    private void showAuditLog() {
        window.controls.showInfo("审计日志功能开发中...");
    }
}
