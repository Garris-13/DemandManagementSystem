import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class RoleManagementView {
    private final RequirementManagementGUI window;

    RoleManagementView(RequirementManagementGUI window) {
        this.window = window;
    }

    void showEditRoleDialog(JList<String> roleList, DefaultListModel<String> roleListModel, Map<Long, Role> roleMap) {
        if (roleList.getSelectedValue() == null) {
            window.controls.showWarning("请先选择要编辑的角色!");
            return;
        }

        String selectedRole = roleList.getSelectedValue();
        Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
        Role role = roleMap.get(roleId);

        if (role == null) {
            window.controls.showError("未找到角色信息!");
            return;
        }

        JDialog dialog = new JDialog(window.mainFrame, "编辑角色", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField(role.getRoleName());
        JTextArea descArea = new JTextArea(role.getDescription() != null ? role.getDescription() : "", 3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        formPanel.add(new JLabel("角色名称:*"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("角色描述:"));
        formPanel.add(new JScrollPane(descArea));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = window.controls.createPrimaryButton("保存");
        JButton cancelButton = window.controls.createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String roleName = nameField.getText().trim();
            String description = descArea.getText().trim();

            if (roleName.isEmpty()) {
                window.controls.showWarning("角色名称不能为空!");
                return;
            }

            try {
                // 检查角色名称是否已存在（排除当前角色）
                if (isRoleNameExists(roleName, roleId)) {
                    window.controls.showError("角色名称已存在!");
                    return;
                }

                // 更新角色信息
                role.setRoleName(roleName);
                role.setDescription(description);

                boolean success = updateRole(role);
                if (success) {
                    window.controls.showInfo("角色信息更新成功!");

                    // 更新列表显示
                    int selectedIndex = roleList.getSelectedIndex();
                    roleListModel.set(selectedIndex, role.getRoleId() + " - " + role.getRoleName());
                    roleMap.put(roleId, role);

                    dialog.dispose();

                    // 记录操作日志
                    window.systemAdmin.recordSystemChange("编辑角色",
                            "用户 " + window.currentUser.getFullName() + " 编辑了角色: " + roleName);
                } else {
                    window.controls.showError("更新失败!");
                }
            } catch (SQLException ex) {
                window.controls.showError("更新失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    void showDeleteRoleDialog(JList<String> roleList, DefaultListModel<String> roleListModel, Map<Long, Role> roleMap) {
        if (roleList.getSelectedValue() == null) {
            window.controls.showWarning("请先选择要删除的角色!");
            return;
        }

        String selectedRole = roleList.getSelectedValue();
        Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
        String roleName = selectedRole.split(" - ")[1];
        Role role = roleMap.get(roleId);

        if (role == null) {
            window.controls.showError("未找到角色信息!");
            return;
        }

        // 检查是否有用户使用该角色
        try {
            if (hasUsersWithRole(roleId)) {
                window.controls.showError("该角色已被用户使用，无法删除!\n请先修改相关用户的角色再尝试删除。");
                return;
            }
        } catch (SQLException ex) {
            window.controls.showError("检查角色使用情况失败: " + ex.getMessage());
            return;
        }

        // 显示确认对话框
        JPanel messagePanel = new JPanel(new BorderLayout(10, 10));
        JLabel warningLabel = new JLabel("⚠️ 确定要删除以下角色吗？此操作不可恢复！", JLabel.CENTER);
        warningLabel.setForeground(Color.RED);
        warningLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

        JPanel detailPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        detailPanel.setBorder(BorderFactory.createTitledBorder("角色详情"));
        detailPanel.add(new JLabel("角色ID: " + roleId));
        detailPanel.add(new JLabel("角色名称: " + roleName));
        detailPanel.add(new JLabel("角色描述: " + (role.getDescription() != null ? role.getDescription() : "无")));

        messagePanel.add(warningLabel, BorderLayout.NORTH);
        messagePanel.add(detailPanel, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(window.mainFrame,
                messagePanel,
                "确认删除角色",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                boolean success = deleteRole(roleId);
                if (success) {
                    window.controls.showInfo("角色删除成功!");

                    // 从列表中移除
                    int selectedIndex = roleList.getSelectedIndex();
                    roleListModel.remove(selectedIndex);
                    roleMap.remove(roleId);

                    // 记录操作日志
                    window.systemAdmin.recordSystemChange("删除角色",
                            "用户 " + window.currentUser.getFullName() + " 删除了角色: " + roleName);
                } else {
                    window.controls.showError("删除失败!");
                }
            } catch (SQLException ex) {
                window.controls.showError("删除失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private boolean isRoleNameExists(String roleName, Long excludeRoleId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Role WHERE role_name = ?";
        if (excludeRoleId != null) {
            sql += " AND role_id != ?";
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, roleName);
            if (excludeRoleId != null) {
                pstmt.setLong(2, excludeRoleId);
            }

            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private boolean hasUsersWithRole(Long roleId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM UserRole WHERE role_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, roleId);
            ResultSet rs = pstmt.executeQuery();

            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private boolean updateRole(Role role) throws SQLException {
        String sql = "UPDATE Role SET role_name = ?, description = ? WHERE role_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role.getRoleName());
            pstmt.setString(2, role.getDescription());
            pstmt.setLong(3, role.getRoleId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    private boolean deleteRole(Long roleId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            // 1. 先删除角色权限关联
            String deleteRolePermSql = "DELETE FROM RolePermission WHERE role_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteRolePermSql)) {
                pstmt.setLong(1, roleId);
                pstmt.executeUpdate();
            }

            // 2. 删除角色数据范围关联
            String deleteRoleScopeSql = "DELETE FROM RoleDataScope WHERE role_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteRoleScopeSql)) {
                pstmt.setLong(1, roleId);
                pstmt.executeUpdate();
            }

            // 3. 删除角色约束
            String deleteConstraintSql = "DELETE FROM RoleConstraint WHERE role_id = ? OR related_role_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteConstraintSql)) {
                pstmt.setLong(1, roleId);
                pstmt.setLong(2, roleId);
                pstmt.executeUpdate();
            }

            // 4. 删除角色继承关系
            String deleteInheritanceSql = "DELETE FROM RoleInheritance WHERE parent_role_id = ? OR child_role_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteInheritanceSql)) {
                pstmt.setLong(1, roleId);
                pstmt.setLong(2, roleId);
                pstmt.executeUpdate();
            }

            // 5. 最后删除角色
            String deleteRoleSql = "DELETE FROM Role WHERE role_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteRoleSql)) {
                pstmt.setLong(1, roleId);
                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    conn.commit();
                    System.out.println("✅ 角色删除成功，角色ID: " + roleId);
                    return true;
                } else {
                    conn.rollback();
                    System.out.println("❌ 角色删除失败，未找到角色ID: " + roleId);
                    return false;
                }
            }

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("回滚事务失败: " + ex.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("关闭连接失败: " + e.getMessage());
                }
            }
        }
    }

    private boolean createRole(String roleName, String description) throws SQLException {
        String sql = "INSERT INTO Role (role_name, description) VALUES (?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, roleName);
            pstmt.setString(2, description);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("创建角色失败");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long roleId = generatedKeys.getLong(1);
                    System.out.println("✅ 角色创建成功，角色ID: " + roleId);
                    return true;
                } else {
                    throw new SQLException("创建角色失败，未获取到ID");
                }
            }
        }
    }

    void showRoleManagementDialog() {
        if (!window.permissions.canManageUsers) {
            window.controls.showError("您没有系统管理权限!");
            return;
        }

        JDialog dialog = new JDialog(window.mainFrame, "角色权限管理", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            // 获取所有角色和权限
            List<Role> roles = window.userDAO.getAllRoles();
            List<Permission> allPermissions = window.userDAO.getAllPermissions();

            // 主面板
            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // 左侧角色列表
            JPanel rolePanel = new JPanel(new BorderLayout());
            rolePanel.setBorder(BorderFactory.createTitledBorder("角色列表"));

            DefaultListModel<String> roleListModel = new DefaultListModel<>();
            Map<Long, Role> roleMap = new HashMap<>(); // 用于快速查找角色

            for (Role role : roles) {
                roleListModel.addElement(role.getRoleId() + " - " + role.getRoleName());
                roleMap.put(role.getRoleId(), role);
            }

            JList<String> roleList = new JList<>(roleListModel);
            roleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            roleList.setFont(new Font("微软雅黑", Font.PLAIN, 12));

            JScrollPane roleScrollPane = new JScrollPane(roleList);
            roleScrollPane.setPreferredSize(new Dimension(200, 0));
            rolePanel.add(roleScrollPane, BorderLayout.CENTER);

            // 右侧权限面板
            JPanel permissionPanel = new JPanel(new BorderLayout());
            permissionPanel.setBorder(BorderFactory.createTitledBorder("权限设置"));

            // 权限表格 - 修正列定义
            String[] columnNames = {"选择", "模块", "操作", "描述", "权限ID"}; // 添加权限ID列但隐藏
            DefaultTableModel permissionModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    return columnIndex == 0 ? Boolean.class : String.class;
                }

                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 0; // 只有选择列可编辑
                }
            };

            JTable permissionTable = new JTable(permissionModel);

            // 设置列宽并隐藏权限ID列
            permissionTable.getColumnModel().getColumn(0).setPreferredWidth(50);
            permissionTable.getColumnModel().getColumn(1).setPreferredWidth(100);
            permissionTable.getColumnModel().getColumn(2).setPreferredWidth(80);
            permissionTable.getColumnModel().getColumn(3).setPreferredWidth(200);
            permissionTable.getColumnModel().getColumn(4).setMinWidth(0); // 隐藏权限ID列
            permissionTable.getColumnModel().getColumn(4).setMaxWidth(0);
            permissionTable.getColumnModel().getColumn(4).setWidth(0);

            JScrollPane permissionScrollPane = new JScrollPane(permissionTable);
            permissionPanel.add(permissionScrollPane, BorderLayout.CENTER);

            // 角色信息面板
            JPanel roleInfoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
            roleInfoPanel.setBorder(BorderFactory.createTitledBorder("角色信息"));

            JLabel roleIdLabel = new JLabel("角色ID:");
            JLabel roleIdValue = new JLabel("未选择");
            JLabel roleNameLabel = new JLabel("角色名称:");
            JLabel roleNameValue = new JLabel("未选择");
            JLabel roleDescLabel = new JLabel("角色描述:");
            JLabel roleDescValue = new JLabel("未选择");
            JLabel permCountLabel = new JLabel("权限数量:");
            JLabel permCountValue = new JLabel("0");

            roleInfoPanel.add(roleIdLabel);
            roleInfoPanel.add(roleIdValue);
            roleInfoPanel.add(roleNameLabel);
            roleInfoPanel.add(roleNameValue);
            roleInfoPanel.add(roleDescLabel);
            roleInfoPanel.add(roleDescValue);
            roleInfoPanel.add(permCountLabel);
            roleInfoPanel.add(permCountValue);

            permissionPanel.add(roleInfoPanel, BorderLayout.NORTH);

            // 按钮面板
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton saveButton = window.controls.createPrimaryButton("保存权限设置");
            JButton selectAllButton = window.controls.createSecondaryButton("全选");
            JButton clearAllButton = window.controls.createSecondaryButton("清空");
            JButton closeButton = window.controls.createSecondaryButton("关闭");

            buttonPanel.add(selectAllButton);
            buttonPanel.add(clearAllButton);
            buttonPanel.add(saveButton);
            buttonPanel.add(closeButton);

            // 布局组合
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, rolePanel, permissionPanel);
            splitPane.setDividerLocation(250);
            splitPane.setResizeWeight(0.3);

            mainPanel.add(splitPane, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            // 存储权限映射，用于快速查找
            Map<Integer, Long> rowToPermIdMap = new HashMap<>();

            // 初始化权限表格
            window.rolePermissions.refreshPermissionTable(permissionModel, allPermissions, null, rowToPermIdMap);

            // 事件处理
            roleList.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && roleList.getSelectedValue() != null) {
                    String selectedRole = roleList.getSelectedValue();
                    Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);

                    try {
                        // 更新角色信息
                        Role role = roleMap.get(roleId);

                        if (role != null) {
                            roleIdValue.setText(role.getRoleId().toString());
                            roleNameValue.setText(role.getRoleName());
                            roleDescValue.setText(role.getDescription() != null ? role.getDescription() : "无描述");

                            // 获取角色权限
                            List<Permission> rolePermissions = window.userDAO.getPermissionsByRole(roleId);
                            Map<String, Integer> stats = window.userDAO.getRolePermissionStats(roleId);
                            permCountValue.setText(stats.getOrDefault("total", 0) + " 个权限");

                            // 更新权限表格
                            window.rolePermissions.refreshPermissionTable(permissionModel, allPermissions, rolePermissions, rowToPermIdMap);
                        }
                    } catch (SQLException ex) {
                        window.controls.showError("加载角色权限失败: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }
            });

            selectAllButton.addActionListener(e -> {
                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    permissionModel.setValueAt(true, i, 0);
                }
            });

            clearAllButton.addActionListener(e -> {
                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    permissionModel.setValueAt(false, i, 0);
                }
            });

            // 修正保存按钮的事件处理
            saveButton.addActionListener(e -> {
                if (roleList.getSelectedValue() == null) {
                    window.controls.showWarning("请先选择一个角色!");
                    return;
                }

                String selectedRole = roleList.getSelectedValue();
                Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
                String roleName = selectedRole.split(" - ")[1];

                try {
                    // 收集选中的权限ID - 修正索引问题
                    List<Long> selectedPermissionIds = new ArrayList<>();
                    for (int i = 0; i < permissionModel.getRowCount(); i++) {
                        Boolean isSelected = (Boolean) permissionModel.getValueAt(i, 0);
                        if (isSelected != null && isSelected) {
                            // 从映射中获取权限ID，而不是直接从表格获取
                            Long permId = rowToPermIdMap.get(i);
                            if (permId != null) {
                                selectedPermissionIds.add(permId);
                            }
                        }
                    }

                    System.out.println("为角色 " + roleName + " 选中的权限数量: " + selectedPermissionIds.size());

                    // 更新权限
                    boolean success = window.userDAO.updateRolePermissions(roleId, selectedPermissionIds, window.currentUser.getUserId());
                    if (success) {
                        window.controls.showInfo("角色 '" + roleName + "' 的权限设置已保存!");

                        // 刷新显示
                        List<Permission> rolePermissions = window.userDAO.getPermissionsByRole(roleId);
                        Map<String, Integer> stats = window.userDAO.getRolePermissionStats(roleId);
                        permCountValue.setText(stats.getOrDefault("total", 0) + " 个权限");
                        window.rolePermissions.refreshPermissionTable(permissionModel, allPermissions, rolePermissions, rowToPermIdMap);

                        // 记录操作日志
                        window.systemAdmin.recordSystemChange("角色权限管理",
                                "用户 " + window.currentUser.getFullName() + " 更新了角色 '" + roleName + "' 的权限");
                    } else {
                        window.controls.showError("保存失败!");
                    }
                } catch (SQLException ex) {
                    window.controls.showError("保存失败: " + ex.getMessage());
                    ex.printStackTrace();
                }
            });

            closeButton.addActionListener(e -> dialog.dispose());

            dialog.add(mainPanel);
            dialog.setVisible(true);

        } catch (SQLException e) {
            window.controls.showError("加载角色权限数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    Long getRoleIdByName(String roleName, List<Role> roles) {
        for (Role role : roles) {
            if (role.getRoleName().equals(roleName)) {
                return role.getRoleId();
            }
        }
        return null;
    }

    int getUserCountByRole(Long roleId) throws SQLException {
        String sql = "SELECT COUNT(*) as user_count FROM UserRole WHERE role_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roleId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? rs.getInt("user_count") : 0;
        }
    }

    String getDataScopeInfo(Long roleId) throws SQLException {
        String[] modules = {"USER", "REQUIREMENT", "PROJECT"};
        StringBuilder info = new StringBuilder();

        for (String module : modules) {
            DataScope scope = window.userDAO.getRoleDataScope(roleId, module);
            if (scope != null) {
                if (info.length() > 0) info.append(", ");
                info.append(module).append(":").append(scope.getScopeCode());
            }
        }

        return info.length() > 0 ? info.toString() : "默认";
    }

    void showAddRoleDialog(DefaultListModel<String> roleListModel, Map<Long, Role> roleMap) {
        JDialog dialog = new JDialog(window.mainFrame, "新增角色", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 表单面板
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));

        JTextField nameField = new JTextField();
        JTextArea descArea = new JTextArea(4, 30);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        // 权限选择面板
        JPanel permissionPanel = new JPanel(new BorderLayout());
        permissionPanel.setBorder(BorderFactory.createTitledBorder("选择权限"));

        try {
            // 获取所有权限
            List<Permission> allPermissions = window.userDAO.getAllPermissions();

            // 按模块分组
            Map<String, List<Permission>> modulePermissions = new HashMap<>();
            for (Permission perm : allPermissions) {
                modulePermissions
                        .computeIfAbsent(perm.getModuleName(), k -> new ArrayList<>())
                        .add(perm);
            }

            // 创建权限选择表格
            String[] columnNames = {"选择", "模块", "操作", "描述"};
            DefaultTableModel permissionModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    return columnIndex == 0 ? Boolean.class : String.class;
                }

                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 0;
                }
            };

            // 填充权限数据
            for (Map.Entry<String, List<Permission>> entry : modulePermissions.entrySet()) {
                for (Permission perm : entry.getValue()) {
                    permissionModel.addRow(new Object[]{
                            false,
                            entry.getKey(),
                            perm.getAction(),
                            perm.getDescription()
                    });
                }
            }

            JTable permissionTable = new JTable(permissionModel);
            permissionTable.getColumnModel().getColumn(0).setPreferredWidth(50);
            permissionTable.getColumnModel().getColumn(1).setPreferredWidth(100);
            permissionTable.getColumnModel().getColumn(2).setPreferredWidth(80);
            permissionTable.getColumnModel().getColumn(3).setPreferredWidth(200);

            JScrollPane permissionScrollPane = new JScrollPane(permissionTable);
            permissionScrollPane.setPreferredSize(new Dimension(450, 200));
            permissionPanel.add(permissionScrollPane, BorderLayout.CENTER);

            // 权限操作按钮
            JPanel permButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton selectAllButton = window.controls.createSecondaryButton("全选");
            JButton clearAllButton = window.controls.createSecondaryButton("清空");

            selectAllButton.addActionListener(e -> {
                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    permissionModel.setValueAt(true, i, 0);
                }
            });

            clearAllButton.addActionListener(e -> {
                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    permissionModel.setValueAt(false, i, 0);
                }
            });

            permButtonPanel.add(selectAllButton);
            permButtonPanel.add(clearAllButton);
            permissionPanel.add(permButtonPanel, BorderLayout.SOUTH);

        } catch (SQLException e) {
            window.controls.showError("加载权限数据失败: " + e.getMessage());
            permissionPanel.add(new JLabel("加载权限失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        // 基本信息表单
        formPanel.add(new JLabel("角色名称:*"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("角色描述:"));
        formPanel.add(new JScrollPane(descArea));

        // 数据范围选择
        JPanel dataScopePanel = new JPanel(new BorderLayout());
        dataScopePanel.setBorder(BorderFactory.createTitledBorder("数据范围设置"));

        try {
            List<DataScope> dataScopes = window.userDAO.getAllDataScopes();
            String[] modules = {"USER", "REQUIREMENT", "PROJECT", "SYSTEM"};

            JPanel scopePanel = new JPanel(new GridLayout(modules.length + 1, 2, 5, 5));
            scopePanel.add(new JLabel("模块"));
            scopePanel.add(new JLabel("数据范围"));

            Map<String, JComboBox<DataScope>> scopeComboBoxes = new HashMap<>();

            for (String module : modules) {
                scopePanel.add(new JLabel(module + ":"));
                JComboBox<DataScope> scopeCombo = new JComboBox<>(dataScopes.toArray(new DataScope[0]));
                // 默认选择个人数据范围
                for (int i = 0; i < dataScopes.size(); i++) {
                    if ("SELF".equals(dataScopes.get(i).getScopeCode())) {
                        scopeCombo.setSelectedIndex(i);
                        break;
                    }
                }
                scopeComboBoxes.put(module, scopeCombo);
                scopePanel.add(scopeCombo);
            }

            dataScopePanel.add(scopePanel, BorderLayout.CENTER);

        } catch (SQLException e) {
            dataScopePanel.add(new JLabel("加载数据范围失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = window.controls.createPrimaryButton("保存角色");
        JButton cancelButton = window.controls.createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String roleName = nameField.getText().trim();
            String description = descArea.getText().trim();

            if (roleName.isEmpty()) {
                window.controls.showWarning("角色名称不能为空!");
                nameField.requestFocus();
                return;
            }

            if (roleName.length() > 50) {
                window.controls.showWarning("角色名称不能超过50个字符!");
                nameField.requestFocus();
                return;
            }

            try {
                // 检查角色名称是否已存在
                if (window.userDAO.isRoleNameExists(roleName, null)) {
                    window.controls.showError("角色名称已存在!");
                    nameField.requestFocus();
                    return;
                }

                // 收集选中的权限
                List<Long> selectedPermissionIds = new ArrayList<>();
                DefaultTableModel permissionModel = (DefaultTableModel) ((JTable) ((JScrollPane) permissionPanel.getComponent(0)).getViewport().getView()).getModel();

                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    Boolean isSelected = (Boolean) permissionModel.getValueAt(i, 0);
                    if (isSelected != null && isSelected) {
                        // 获取权限ID - 需要从数据库中查找对应的权限ID
                        String module = (String) permissionModel.getValueAt(i, 1);
                        String action = (String) permissionModel.getValueAt(i, 2);

                        // 在实际应用中，这里应该根据模块和操作查找权限ID
                        // 为了简化，我们暂时使用一个占位符方法
                        Long permId = findPermissionId(module, action);
                        if (permId != null) {
                            selectedPermissionIds.add(permId);
                        }
                    }
                }

                // 创建新角色
                Long roleId = window.userDAO.createRole(roleName, description);
                if (roleId != null) {
                    // 为角色分配权限
                    if (!selectedPermissionIds.isEmpty()) {
                        window.userDAO.updateRolePermissions(roleId, selectedPermissionIds, window.currentUser.getUserId());
                    }

                    // 设置数据范围
                    try {
                        setRoleDataScopes(roleId, dataScopePanel);
                    } catch (SQLException ex) {
                        System.err.println("设置数据范围失败: " + ex.getMessage());
                    }

                    window.controls.showInfo("角色 '" + roleName + "' 创建成功! 角色ID: " + roleId);

                    // 刷新角色列表
                    refreshRoleList(roleListModel, roleMap);

                    dialog.dispose();

                    // 记录操作日志
                    window.systemAdmin.recordSystemChange("新增角色",
                            "用户 " + window.currentUser.getFullName() + " 创建了新角色: " + roleName +
                                    " (权限数量: " + selectedPermissionIds.size() + ")");
                } else {
                    window.controls.showError("创建角色失败!");
                }
            } catch (SQLException ex) {
                window.controls.showError("创建失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        // 布局组合
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.add(formPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.add(formContainer);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(permissionPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(dataScopePanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private Long findPermissionId(String module, String action) {
        try {
            List<Permission> allPermissions = window.userDAO.getAllPermissions();
            for (Permission perm : allPermissions) {
                if (perm.getModuleName().equals(module) && perm.getAction().equals(action)) {
                    return perm.getPermId();
                }
            }
        } catch (SQLException e) {
            System.err.println("查找权限ID失败: " + e.getMessage());
        }
        return null;
    }

    private void setRoleDataScopes(Long roleId, JPanel dataScopePanel) throws SQLException {
        // 从数据范围面板中获取设置
        JPanel scopePanel = (JPanel) ((BorderLayout) dataScopePanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);

        if (scopePanel instanceof JPanel) {
            Component[] components = scopePanel.getComponents();
            for (int i = 2; i < components.length; i += 2) {
                if (components[i] instanceof JLabel) {
                    JLabel moduleLabel = (JLabel) components[i];
                    String module = moduleLabel.getText().replace(":", "");

                    if (i + 1 < components.length && components[i + 1] instanceof JComboBox) {
                        @SuppressWarnings("unchecked")
                        JComboBox<DataScope> scopeCombo = (JComboBox<DataScope>) components[i + 1];
                        DataScope selectedScope = (DataScope) scopeCombo.getSelectedItem();

                        if (selectedScope != null) {
                            window.userDAO.updateRoleDataScope(roleId, module, selectedScope.getScopeId());
                        }
                    }
                }
            }
        }
    }

    private void refreshRoleList(DefaultListModel<String> roleListModel, Map<Long, Role> roleMap) {
        try {
            roleListModel.clear();
            roleMap.clear();

            List<Role> roles = window.userDAO.getAllRoles();
            for (Role role : roles) {
                String displayText = String.format("%d - %s", role.getRoleId(), role.getRoleName());
                roleListModel.addElement(displayText);
                roleMap.put(role.getRoleId(), role);
            }

            System.out.println("✅ 角色列表刷新完成，共 " + roles.size() + " 个角色");
        } catch (SQLException e) {
            System.err.println("❌ 刷新角色列表失败: " + e.getMessage());
            window.controls.showError("刷新角色列表失败: " + e.getMessage());
        }
    }
}
