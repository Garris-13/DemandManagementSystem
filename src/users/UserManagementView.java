import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class UserManagementView {
    private final RequirementManagementGUI window;
    private JTable userTable;

    UserManagementView(RequirementManagementGUI window) {
        this.window = window;
    }

    JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 使用RBAC权限检查替代硬编码
        if (!window.permissions.checkPermission("USER", "view_users")) {
            JLabel accessDeniedLabel = new JLabel("❌ 您没有用户管理权限", JLabel.CENTER);
            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
            accessDeniedLabel.setForeground(Color.RED);
            panel.add(accessDeniedLabel, BorderLayout.CENTER);
            return panel;
        }

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // 检查具体操作权限
        boolean canCreateUser = window.permissions.checkPermission("USER", "create_user");
        boolean canEditUser = window.permissions.checkPermission("USER", "update_user");
        boolean canDeleteUser = window.permissions.checkPermission("USER", "delete_user");

        if (canCreateUser) {
            JButton addButton = window.controls.createPrimaryButton("新建用户");
            addButton.addActionListener(e -> showAddUserDialog());
            toolbar.add(addButton);
        }

        if (canEditUser) {
            JButton editButton = window.controls.createPrimaryButton("编辑用户");
            editButton.addActionListener(e -> showEditUserDialog());
            toolbar.add(editButton);
        }

        if (canDeleteUser) {
            JButton deleteButton = window.controls.createDangerButton("删除用户");
            deleteButton.addActionListener(e -> showDeleteUserDialog());
            toolbar.add(deleteButton);
        }

        JButton refreshButton = window.controls.createSecondaryButton("刷新");
        refreshButton.addActionListener(e -> refreshUserTable());
        toolbar.add(refreshButton);

        panel.add(toolbar, BorderLayout.NORTH);

        userTable = createEmptyUserTable();
        JScrollPane scrollPane = new JScrollPane(userTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::refreshUserTable);

        return panel;
    }

    private JTable createEmptyUserTable() {
        String[] columnNames = {"用户ID", "用户名", "姓名", "邮箱", "部门", "角色", "状态", "创建时间"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        return new JTable(model);
    }

    void refreshUserTable() {
        if (userTable == null) {
            System.err.println("userTable 为 null，无法刷新");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) userTable.getModel();
        model.setRowCount(0);

        try {
            List<User> users = window.userDAO.getAllUsers();

            // 使用批量查询获取用户角色信息
            Map<Long, String> userRoleMap = window.userDAO.getUserRolesForUsers(users);

            for (User user : users) {
                String roleName = userRoleMap.getOrDefault(user.getUserId(), "未知角色");

                model.addRow(new Object[]{
                        user.getUserId(),
                        user.getUsername(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getDepartment(),
                        roleName, // 角色列
                        user.getStatus().toString(),
                        user.getCreatedAt().toString().substring(0, 16)
                });
            }
            System.out.println("✅ 刷新用户表格，共 " + users.size() + " 条记录，包含角色信息");
        } catch (SQLException e) {
            window.controls.showError("加载用户数据失败: " + e.getMessage());
        }
    }

    private void showAddUserDialog() {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("USER", "create_user")) {
            window.controls.showError("您没有权限创建用户!");
            return;
        }

        JDialog dialog = new JDialog(window.mainFrame, "新建用户", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();
        JTextField fullNameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField departmentField = new JTextField();

        // 角色选择框
        JComboBox<String> roleCombo = new JComboBox<>();
        try {
            List<Role> roles = window.userDAO.getAllRoles();
            for (Role role : roles) {
                roleCombo.addItem(role.getRoleId() + " - " + role.getRoleName());
            }
        } catch (SQLException e) {
            window.controls.showError("加载角色列表失败: " + e.getMessage());
            return;
        }

        // 状态选择框
        JComboBox<User.UserStatus> statusCombo = new JComboBox<>(User.UserStatus.values());
        statusCombo.setSelectedItem(User.UserStatus.ACTIVE);

        formPanel.add(new JLabel("用户名:*"));
        formPanel.add(usernameField);
        formPanel.add(new JLabel("密码:*"));
        formPanel.add(passwordField);
        formPanel.add(new JLabel("确认密码:*"));
        formPanel.add(confirmPasswordField);
        formPanel.add(new JLabel("真实姓名:*"));
        formPanel.add(fullNameField);
        formPanel.add(new JLabel("邮箱:*"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("部门:"));
        formPanel.add(departmentField);
        formPanel.add(new JLabel("角色:*"));
        formPanel.add(roleCombo);
        formPanel.add(new JLabel("状态:"));
        formPanel.add(statusCombo);

        JPanel buttonPanel = new JPanel();
        JButton saveButton = window.controls.createPrimaryButton("保存");
        JButton cancelButton = window.controls.createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            // 验证输入
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String department = departmentField.getText().trim();
            String selectedRole = (String) roleCombo.getSelectedItem();

            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
                window.controls.showWarning("带*的字段为必填项!");
                return;
            }

            if (!password.equals(confirmPassword)) {
                window.controls.showWarning("两次输入的密码不一致!");
                return;
            }

            if (password.length() < 6) {
                window.controls.showWarning("密码长度至少6位!");
                return;
            }

            try {
                // 检查用户名和邮箱是否已存在
                if (window.userDAO.isUsernameExists(username, null)) {
                    window.controls.showError("用户名已存在!");
                    return;
                }

                if (window.userDAO.isEmailExists(email, null)) {
                    window.controls.showError("邮箱已被注册!");
                    return;
                }

                // 创建新用户
                User newUser = new User(username, fullName, email, password, department);
                newUser.setStatus((User.UserStatus) statusCombo.getSelectedItem());

                // 保存用户
                Long userId = window.userDAO.createUser(newUser);
                if (userId != null) {
                    // 分配角色
                    Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
                    window.userDAO.assignRoleToUser(userId, roleId);

                    window.controls.showInfo("用户创建成功! 用户ID: " + userId);
                    dialog.dispose();
                    refreshUserTable();

                    // 记录操作日志
                    recordUserChange(userId, "新建用户",
                            "用户 " + window.currentUser.getFullName() + " 创建了新用户: " + username);
                } else {
                    window.controls.showError("创建用户失败!");
                }
            } catch (SQLException ex) {
                window.controls.showError("创建失败: " + ex.getMessage());
                ex.printStackTrace();
            } catch (NumberFormatException ex) {
                window.controls.showError("数据格式错误: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);

    }

    private void showEditUserDialog() {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("USER", "update_user")) {
            window.controls.showError("您没有权限编辑用户!");
            return;
        }

        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要编辑的用户!");
            return;
        }

        Long userId = (Long) userTable.getValueAt(selectedRow, 0);

        try {
            // 获取用户详情
            User user = window.userDAO.getUserById(userId);
            if (user == null) {
                window.controls.showError("未找到用户信息!");
                return;
            }

            // 获取用户当前角色
            Long currentRoleId = window.userDAO.getUserRoleId(userId);

            // 创建编辑对话框
            JDialog dialog = new JDialog(window.mainFrame, "编辑用户 - " + user.getUsername(), true);
            dialog.setSize(500, 500);
            dialog.setLocationRelativeTo(window.mainFrame);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField usernameField = new JTextField(user.getUsername());
            JTextField fullNameField = new JTextField(user.getFullName());
            JTextField emailField = new JTextField(user.getEmail());
            JTextField departmentField = new JTextField(user.getDepartment());

            // 角色选择框
            JComboBox<String> roleCombo = new JComboBox<>();
            List<Role> roles = window.userDAO.getAllRoles();
            int selectedIndex = 0;
            for (int i = 0; i < roles.size(); i++) {
                Role role = roles.get(i);
                roleCombo.addItem(role.getRoleId() + " - " + role.getRoleName());
                if (currentRoleId != null && currentRoleId.equals(role.getRoleId())) {
                    selectedIndex = i;
                }
            }
            roleCombo.setSelectedIndex(selectedIndex);

            // 状态选择框
            JComboBox<User.UserStatus> statusCombo = new JComboBox<>(User.UserStatus.values());
            statusCombo.setSelectedItem(user.getStatus());

            // 密码字段（可选修改）
            JPasswordField passwordField = new JPasswordField();
            JPasswordField confirmPasswordField = new JPasswordField();

            formPanel.add(new JLabel("用户名:*"));
            formPanel.add(usernameField);
            formPanel.add(new JLabel("密码（留空不修改）:"));
            formPanel.add(passwordField);
            formPanel.add(new JLabel("确认密码:"));
            formPanel.add(confirmPasswordField);
            formPanel.add(new JLabel("真实姓名:*"));
            formPanel.add(fullNameField);
            formPanel.add(new JLabel("邮箱:*"));
            formPanel.add(emailField);
            formPanel.add(new JLabel("部门:"));
            formPanel.add(departmentField);
            formPanel.add(new JLabel("角色:*"));
            formPanel.add(roleCombo);
            formPanel.add(new JLabel("状态:"));
            formPanel.add(statusCombo);

            // 显示只读信息
            JPanel readOnlyPanel = new JPanel(new GridLayout(3, 2, 5, 5));
            readOnlyPanel.setBorder(BorderFactory.createTitledBorder("只读信息"));
            readOnlyPanel.add(new JLabel("用户ID:"));
            readOnlyPanel.add(new JLabel(user.getUserId().toString()));
            readOnlyPanel.add(new JLabel("创建时间:"));
            readOnlyPanel.add(new JLabel(user.getCreatedAt().toString().substring(0, 16)));
            readOnlyPanel.add(new JLabel("最后登录:"));
            String lastLogin = user.getLastLogin() != null ? user.getLastLogin().toString().substring(0, 16) : "从未登录";
            readOnlyPanel.add(new JLabel(lastLogin));

            JPanel buttonPanel = new JPanel();
            JButton saveButton = window.controls.createPrimaryButton("保存修改");
            JButton cancelButton = window.controls.createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                // 验证输入
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword());
                String confirmPassword = new String(confirmPasswordField.getPassword());
                String fullName = fullNameField.getText().trim();
                String email = emailField.getText().trim();
                String department = departmentField.getText().trim();
                String selectedRole = (String) roleCombo.getSelectedItem();

                if (username.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
                    window.controls.showWarning("带*的字段为必填项!");
                    return;
                }

                if (!password.isEmpty() && !password.equals(confirmPassword)) {
                    window.controls.showWarning("两次输入的密码不一致!");
                    return;
                }

                if (!password.isEmpty() && password.length() < 6) {
                    window.controls.showWarning("密码长度至少6位!");
                    return;
                }

                try {
                    // 检查用户名和邮箱是否已存在（排除当前用户）
                    if (window.userDAO.isUsernameExists(username, userId)) {
                        window.controls.showError("用户名已存在!");
                        return;
                    }

                    if (window.userDAO.isEmailExists(email, userId)) {
                        window.controls.showError("邮箱已被注册!");
                        return;
                    }

                    // 更新用户信息
                    user.setUsername(username);
                    user.setFullName(fullName);
                    user.setEmail(email);
                    user.setDepartment(department);
                    user.setStatus((User.UserStatus) statusCombo.getSelectedItem());

                    // 如果密码不为空，更新密码
                    if (!password.isEmpty()) {
                        user.setPasswordHash(password);
                        boolean updateSuccess = window.userDAO.updateUser(user);

                        if (updateSuccess) {
                            // 更新角色
                            Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
                            window.userDAO.assignRoleToUser(userId, roleId);

                            window.controls.showInfo("用户信息更新成功!");
                            dialog.dispose();
                            refreshUserTable();

                            // 记录操作日志
                            recordUserChange(userId, "编辑用户",
                                    "用户 " + window.currentUser.getFullName() + " 修改了用户信息: " + username);
                        } else {
                            window.controls.showError("更新失败!");
                        }
                    } else {
                        // 不更新密码，只更新基本信息
                        boolean updateSuccess = window.userDAO.updateUserBasicInfo(user);

                        if (updateSuccess) {
                            // 更新角色
                            Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
                            window.userDAO.assignRoleToUser(userId, roleId);

                            window.controls.showInfo("用户信息更新成功!");
                            dialog.dispose();
                            refreshUserTable();

                            // 记录操作日志
                            recordUserChange(userId, "编辑用户",
                                    "用户 " + window.currentUser.getFullName() + " 修改了用户信息: " + username);
                        } else {
                            window.controls.showError("更新失败!");
                        }
                    }
                } catch (SQLException ex) {
                    window.controls.showError("更新失败: " + ex.getMessage());
                    ex.printStackTrace();
                } catch (NumberFormatException ex) {
                    window.controls.showError("数据格式错误: " + ex.getMessage());
                }
            });

            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            JPanel centerPanel = new JPanel(new BorderLayout());
            centerPanel.add(formPanel, BorderLayout.CENTER);
            centerPanel.add(readOnlyPanel, BorderLayout.SOUTH);

            dialog.add(centerPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (SQLException e) {
            window.controls.showError("加载用户信息失败: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private void showDeleteUserDialog() {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("USER", "delete_user")) {
            window.controls.showError("您没有权限删除用户!");
            return;
        }

        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要删除的用户!");
            return;
        }

        Long userId = (Long) userTable.getValueAt(selectedRow, 0);
        String username = (String) userTable.getValueAt(selectedRow, 1);
        String fullName = (String) userTable.getValueAt(selectedRow, 2);

        // 防止删除当前登录用户
        if (userId.equals(window.currentUser.getUserId())) {
            window.controls.showError("不能删除当前登录的用户!");
            return;
        }

        try {
            // 检查用户是否有关联的需求
            if (hasUserRelatedRequirements(userId)) {
                window.controls.showError("该用户有关联的需求记录，无法删除！\n请先处理相关需求再尝试删除用户。");
                return;
            }

            // 显示详细确认对话框
            JPanel messagePanel = new JPanel(new BorderLayout(10, 10));

            JLabel warningLabel = new JLabel("⚠️ 确定要删除以下用户吗？此操作不可恢复！", JLabel.CENTER);
            warningLabel.setForeground(Color.RED);
            warningLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

            JPanel detailPanel = new JPanel(new GridLayout(4, 1, 5, 5));
            detailPanel.setBorder(BorderFactory.createTitledBorder("用户详情"));
            detailPanel.add(new JLabel("用户ID: " + userId));
            detailPanel.add(new JLabel("用户名: " + username));
            detailPanel.add(new JLabel("姓名: " + fullName));
            detailPanel.add(new JLabel("创建时间: " + userTable.getValueAt(selectedRow, 6)));

            messagePanel.add(warningLabel, BorderLayout.NORTH);
            messagePanel.add(detailPanel, BorderLayout.CENTER);

            int result = JOptionPane.showConfirmDialog(window.mainFrame,
                    messagePanel,
                    "确认删除用户",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (result == JOptionPane.YES_OPTION) {
                // 执行删除
                boolean success = window.userDAO.deleteUser(userId);
                if (success) {
                    window.controls.showInfo("用户删除成功！");
                    refreshUserTable();

                    // 记录操作日志
                    recordUserChange(userId, "删除用户",
                            "用户 " + window.currentUser.getFullName() + " 删除了用户: " + username);
                } else {
                    window.controls.showError("删除失败！");
                }
            }
        } catch (SQLException e) {
            window.controls.showError("删除失败: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private boolean hasUserRelatedRequirements(Long userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Requirement WHERE created_by = ? OR assigned_to = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setLong(2, userId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private void recordUserChange(Long userId, String changeType, String description) {
        try {
            String sql = "INSERT INTO UserChange (user_id, changed_by, change_type, reason) VALUES (?, ?, ?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setLong(1, userId);
                pstmt.setLong(2, window.currentUser.getUserId());
                pstmt.setString(3, changeType);
                pstmt.setString(4, description);
                pstmt.executeUpdate();
            }
            System.out.println("✅ 记录用户变更: " + description);
        } catch (SQLException e) {
            System.err.println("❌ 记录用户变更日志失败: " + e.getMessage());
        }
    }
}
