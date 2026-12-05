import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class RolePermissionsView {
    private final RequirementManagementGUI window;

    RolePermissionsView(RequirementManagementGUI window) {
        this.window = window;
    }

    JPanel createRolePermissionPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        try {
            // 获取所有角色和权限
            List<Role> roles = window.userDAO.getAllRoles();
            List<Permission> allPermissions = window.userDAO.getAllPermissions();

            // 左侧角色列表和操作面板
            JPanel leftPanel = new JPanel(new BorderLayout());
            leftPanel.setBorder(BorderFactory.createTitledBorder("角色管理"));
            leftPanel.setPreferredSize(new Dimension(300, 0));

            // 角色列表
            DefaultListModel<String> roleListModel = new DefaultListModel<>();
            JList<String> roleList = new JList<>(roleListModel);
            roleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            roleList.setFont(new Font("微软雅黑", Font.PLAIN, 12));

            Map<Long, Role> roleMap = new HashMap<>();
            for (Role role : roles) {
                roleListModel.addElement(role.getRoleId() + " - " + role.getRoleName());
                roleMap.put(role.getRoleId(), role);
            }

            JScrollPane roleScrollPane = new JScrollPane(roleList);
            leftPanel.add(roleScrollPane, BorderLayout.CENTER);

            // 角色操作按钮
            JPanel roleButtonPanel = new JPanel(new GridLayout(1, 3, 5, 5));
            JButton addRoleButton = window.controls.createPrimaryButton("新增角色");
            JButton editRoleButton = window.controls.createSecondaryButton("编辑角色");
            JButton deleteRoleButton = window.controls.createDangerButton("删除角色");

            roleButtonPanel.add(addRoleButton);
            roleButtonPanel.add(editRoleButton);
            roleButtonPanel.add(deleteRoleButton);
            leftPanel.add(roleButtonPanel, BorderLayout.SOUTH);

            // 右侧权限矩阵
            JPanel rightPanel = new JPanel(new BorderLayout());
            rightPanel.setBorder(BorderFactory.createTitledBorder("权限分配"));

            // 权限表格
            String[] columnNames = {"选择", "模块", "操作", "描述", "权限ID"};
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

            JTable permissionTable = new JTable(permissionModel);
            permissionTable.getColumnModel().getColumn(4).setMinWidth(0);
            permissionTable.getColumnModel().getColumn(4).setMaxWidth(0);
            permissionTable.getColumnModel().getColumn(4).setWidth(0);

            // 按模块分组显示权限
            Map<String, List<Permission>> modulePermissions = new HashMap<>();
            for (Permission perm : allPermissions) {
                modulePermissions
                        .computeIfAbsent(perm.getModuleName(), k -> new ArrayList<>())
                        .add(perm);
            }

            Map<Integer, Long> rowToPermIdMap = new HashMap<>();
            int rowIndex = 0;
            for (Map.Entry<String, List<Permission>> entry : modulePermissions.entrySet()) {
                for (Permission perm : entry.getValue()) {
                    permissionModel.addRow(new Object[]{
                            false,
                            entry.getKey(),
                            perm.getAction(),
                            perm.getDescription(),
                            perm.getPermId()
                    });
                    rowToPermIdMap.put(rowIndex, perm.getPermId());
                    rowIndex++;
                }
            }

            JScrollPane permissionScrollPane = new JScrollPane(permissionTable);
            rightPanel.add(permissionScrollPane, BorderLayout.CENTER);

            // 权限操作按钮
            JPanel permButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton selectAllButton = window.controls.createSecondaryButton("全选");
            JButton clearAllButton = window.controls.createSecondaryButton("清空");
            JButton savePermissionsButton = window.controls.createPrimaryButton("保存权限");

            permButtonPanel.add(selectAllButton);
            permButtonPanel.add(clearAllButton);
            permButtonPanel.add(savePermissionsButton);
            rightPanel.add(permButtonPanel, BorderLayout.SOUTH);

            // 角色信息显示
            JPanel roleInfoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
            roleInfoPanel.setBorder(BorderFactory.createTitledBorder("角色信息"));
            JLabel roleIdLabel = new JLabel("角色ID:");
            JLabel roleIdValue = new JLabel("未选择");
            JLabel roleNameLabel = new JLabel("角色名称:");
            JLabel roleNameValue = new JLabel("未选择");
            JLabel roleDescLabel = new JLabel("角色描述:");
            JLabel roleDescValue = new JLabel("未选择");

            roleInfoPanel.add(roleIdLabel);
            roleInfoPanel.add(roleIdValue);
            roleInfoPanel.add(roleNameLabel);
            roleInfoPanel.add(roleNameValue);
            roleInfoPanel.add(roleDescLabel);
            roleInfoPanel.add(roleDescValue);

            rightPanel.add(roleInfoPanel, BorderLayout.NORTH);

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

                            // 获取角色权限并更新表格
                            List<Permission> rolePermissions = window.userDAO.getPermissionsByRole(roleId);
                            refreshPermissionTable(permissionModel, allPermissions, rolePermissions, rowToPermIdMap);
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

            savePermissionsButton.addActionListener(e -> {
                if (roleList.getSelectedValue() == null) {
                    window.controls.showWarning("请先选择一个角色!");
                    return;
                }

                String selectedRole = roleList.getSelectedValue();
                Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
                String roleName = selectedRole.split(" - ")[1];

                try {
                    // 收集选中的权限ID
                    List<Long> selectedPermissionIds = new ArrayList<>();
                    for (int i = 0; i < permissionModel.getRowCount(); i++) {
                        Boolean isSelected = (Boolean) permissionModel.getValueAt(i, 0);
                        if (isSelected != null && isSelected) {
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

            // 角色操作按钮事件
            addRoleButton.addActionListener(e -> window.roles.showAddRoleDialog(roleListModel, roleMap));
            editRoleButton.addActionListener(e -> window.roles.showEditRoleDialog(roleList, roleListModel, roleMap));
            deleteRoleButton.addActionListener(e -> window.roles.showDeleteRoleDialog(roleList, roleListModel, roleMap));

            // 布局组合
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
            splitPane.setDividerLocation(300);
            splitPane.setResizeWeight(0.3);

            panel.add(splitPane, BorderLayout.CENTER);

        } catch (SQLException e) {
            window.controls.showError("加载权限数据失败: " + e.getMessage());
            e.printStackTrace();
            panel.add(new JLabel("加载失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        return panel;
    }

    JPanel createDataScopePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        try {
            List<Role> roles = window.userDAO.getAllRoles();
            List<DataScope> dataScopes = window.userDAO.getAllDataScopes();
            String[] modules = {"USER", "REQUIREMENT", "PROJECT", "SYSTEM"};

            // 主表格：显示各角色在不同模块的数据范围
            String[] columnNames = new String[modules.length + 1];
            columnNames[0] = "角色";
            for (int i = 0; i < modules.length; i++) {
                columnNames[i + 1] = modules[i];
            }

            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column > 0; // 只有数据范围列可编辑
                }
            };

            // 填充数据
            for (Role role : roles) {
                Object[] rowData = new Object[modules.length + 1];
                rowData[0] = role.getRoleName();

                for (int i = 0; i < modules.length; i++) {
                    DataScope scope = window.userDAO.getRoleDataScope(role.getRoleId(), modules[i]);
                    rowData[i + 1] = scope != null ? scope.getScopeName() : "未设置";
                }
                model.addRow(rowData);
            }

            JTable dataScopeTable = new JTable(model);

            // 设置单元格编辑器为下拉框
            for (int i = 1; i < columnNames.length; i++) {
                dataScopeTable.getColumnModel().getColumn(i).setCellEditor(new DefaultCellEditor(
                        new JComboBox<>(dataScopes.toArray(new DataScope[0]))
                ));
            }

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton saveButton = window.controls.createPrimaryButton("保存数据范围");
            JButton refreshButton = window.controls.createSecondaryButton("刷新");

            saveButton.addActionListener(e -> {
                try {
                    boolean allSuccess = true;
                    for (int row = 0; row < model.getRowCount(); row++) {
                        String roleName = (String) model.getValueAt(row, 0);
                        Long roleId = window.roles.getRoleIdByName(roleName, roles);

                        for (int col = 1; col < columnNames.length; col++) {
                            DataScope selectedScope = (DataScope) model.getValueAt(row, col);
                            String moduleName = modules[col - 1];

                            if (selectedScope != null) {
                                boolean success = window.userDAO.updateRoleDataScope(roleId, moduleName, selectedScope.getScopeId());
                                if (!success) {
                                    allSuccess = false;
                                }
                            }
                        }
                    }

                    if (allSuccess) {
                        window.controls.showInfo("数据范围设置已保存!");
                        window.systemAdmin.recordSystemChange("数据范围管理",
                                "用户 " + window.currentUser.getFullName() + " 更新了数据范围设置");
                    } else {
                        window.controls.showError("部分设置保存失败!");
                    }
                } catch (SQLException ex) {
                    window.controls.showError("保存失败: " + ex.getMessage());
                }
            });

            refreshButton.addActionListener(e -> {
                // 重新加载数据
                // 这里可以重新创建面板或刷新表格数据
            });

            toolbar.add(saveButton);
            toolbar.add(refreshButton);

            panel.add(toolbar, BorderLayout.NORTH);
            panel.add(new JScrollPane(dataScopeTable), BorderLayout.CENTER);

            // 添加说明面板
            JPanel infoPanel = new JPanel(new BorderLayout());
            infoPanel.setBorder(BorderFactory.createTitledBorder("数据范围说明"));
            JTextArea infoArea = new JTextArea(
                    "• 全部数据(ALL): 可以访问所有数据\n" +
                            "• 部门数据(DEPARTMENT): 只能访问本部门数据\n" +
                            "• 个人数据(SELF): 只能访问自己的数据\n" +
                            "• 项目数据(PROJECT): 只能访问相关项目数据"
            );
            infoArea.setEditable(false);
            infoArea.setBackground(panel.getBackground());
            infoPanel.add(new JScrollPane(infoArea), BorderLayout.CENTER);

            panel.add(infoPanel, BorderLayout.SOUTH);

        } catch (SQLException e) {
            window.controls.showError("加载数据范围失败: " + e.getMessage());
            panel.add(new JLabel("加载失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        return panel;
    }

    JPanel createPermissionStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        try {
            List<Role> roles = window.userDAO.getAllRoles();
            List<User> users = window.userDAO.getAllUsers();

            // 统计信息面板
            JPanel statsPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            statsPanel.setBorder(BorderFactory.createTitledBorder("系统权限统计"));

            // 基本统计
            statsPanel.add(new JLabel("总角色数量:"));
            statsPanel.add(new JLabel(String.valueOf(roles.size())));

            statsPanel.add(new JLabel("总用户数量:"));
            statsPanel.add(new JLabel(String.valueOf(users.size())));

            statsPanel.add(new JLabel("总权限数量:"));
            List<Permission> allPermissions = window.userDAO.getAllPermissions();
            statsPanel.add(new JLabel(String.valueOf(allPermissions.size())));

            // 角色权限统计表格
            String[] columnNames = {"角色", "用户数量", "权限数量", "数据范围"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0);

            for (Role role : roles) {
                try {
                    // 获取角色用户数量
                    int userCount = window.roles.getUserCountByRole(role.getRoleId());

                    // 获取角色权限数量
                    List<Permission> rolePermissions = window.userDAO.getPermissionsByRole(role.getRoleId());
                    int permCount = rolePermissions.size();

                    // 获取数据范围信息
                    String dataScopeInfo = window.roles.getDataScopeInfo(role.getRoleId());

                    model.addRow(new Object[]{
                            role.getRoleName(),
                            userCount,
                            permCount,
                            dataScopeInfo
                    });
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

            JTable statsTable = new JTable(model);

            JPanel centerPanel = new JPanel(new BorderLayout());
            centerPanel.add(statsPanel, BorderLayout.NORTH);
            centerPanel.add(new JScrollPane(statsTable), BorderLayout.CENTER);

            panel.add(centerPanel, BorderLayout.CENTER);

        } catch (SQLException e) {
            window.controls.showError("加载统计信息失败: " + e.getMessage());
            panel.add(new JLabel("加载失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        return panel;
    }

    private void saveRolePermissions(JList<String> roleList, JTable permissionTable) {
        // 实现保存权限的逻辑
        window.controls.showInfo("保存权限功能开发中...");
    }

    private void loadRolePermissions(JList<String> roleList, JTable permissionTable) {
        // 实现加载权限的逻辑
        window.controls.showInfo("加载权限功能开发中...");
    }

    void refreshPermissionTable(DefaultTableModel model, List<Permission> allPermissions,
                                        List<Permission> rolePermissions, Map<Integer, Long> rowToPermIdMap) {
        model.setRowCount(0);
        rowToPermIdMap.clear();

        // 创建权限映射，便于快速查找
        Map<Long, Boolean> permissionMap = new HashMap<>();
        if (rolePermissions != null) {
            for (Permission perm : rolePermissions) {
                permissionMap.put(perm.getPermId(), true);
            }
        }

        // 按模块分组显示权限
        Map<String, List<Permission>> modulePermissions = new HashMap<>();
        for (Permission perm : allPermissions) {
            modulePermissions
                    .computeIfAbsent(perm.getModuleName(), k -> new ArrayList<>())
                    .add(perm);
        }

        int rowIndex = 0;
        for (Map.Entry<String, List<Permission>> entry : modulePermissions.entrySet()) {
            for (Permission perm : entry.getValue()) {
                boolean isGranted = permissionMap.getOrDefault(perm.getPermId(), false);
                model.addRow(new Object[]{
                        isGranted,
                        entry.getKey(),
                        perm.getAction(),
                        perm.getDescription(),
                        perm.getPermId()
                });
                rowToPermIdMap.put(rowIndex, perm.getPermId());
                rowIndex++;
            }
        }
    }
}
