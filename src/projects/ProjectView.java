import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class ProjectView {
    private final RequirementManagementGUI window;
    private JTable projectTable;

    ProjectView(RequirementManagementGUI window) {
        this.window = window;
    }

    JPanel createProjectPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 使用RBAC权限检查替代硬编码
        if (!window.permissions.checkPermission("PROJECT", "view_projects")) {
            JLabel accessDeniedLabel = new JLabel("❌ 您没有项目管理权限", JLabel.CENTER);
            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
            accessDeniedLabel.setForeground(Color.RED);
            panel.add(accessDeniedLabel, BorderLayout.CENTER);
            return panel;
        }

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // 检查具体操作权限
        boolean canCreateProject = window.permissions.checkPermission("PROJECT", "create_project");
        boolean canEditProject = window.permissions.checkPermission("PROJECT", "update_project");
        boolean canDeleteProject = window.permissions.checkPermission("PROJECT", "delete_project");

        if (canCreateProject) {
            JButton addButton = window.controls.createPrimaryButton("新建项目");
            addButton.addActionListener(e -> showAddProjectDialog());
            toolbar.add(addButton);
        }

        if (canEditProject) {
            JButton editButton = window.controls.createPrimaryButton("编辑项目");
            editButton.addActionListener(e -> showEditProjectDialog());
            toolbar.add(editButton);
        }

        if (canDeleteProject) {
            JButton deleteButton = window.controls.createDangerButton("删除项目");
            deleteButton.addActionListener(e -> showDeleteProjectDialog());
            toolbar.add(deleteButton);
        }

        // 模块和版本管理权限（需要编辑权限）
        if (canEditProject) {
            JButton moduleButton = window.controls.createPrimaryButton("模块管理");
            JButton versionButton = window.controls.createPrimaryButton("版本管理");

            moduleButton.addActionListener(e -> {
                int selectedRow = projectTable.getSelectedRow();
                if (selectedRow == -1) {
                    window.controls.showWarning("请先选择一个项目!");
                    return;
                }
                Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);
                String projectName = (String) projectTable.getValueAt(selectedRow, 1);
                window.modules.showModuleManagementDialog(projectId, projectName);
            });

            versionButton.addActionListener(e -> {
                int selectedRow = projectTable.getSelectedRow();
                if (selectedRow == -1) {
                    window.controls.showWarning("请先选择一个项目!");
                    return;
                }
                Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);
                String projectName = (String) projectTable.getValueAt(selectedRow, 1);
                window.versions.showVersionManagementDialog(projectId, projectName);
            });

            toolbar.add(moduleButton);
            toolbar.add(versionButton);
        }

        JButton refreshButton = window.controls.createSecondaryButton("刷新");
        refreshButton.addActionListener(e -> refreshProjectTable());
        toolbar.add(refreshButton);

        panel.add(toolbar, BorderLayout.NORTH);

        projectTable = createEmptyProjectTable();
        JScrollPane scrollPane = new JScrollPane(projectTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::refreshProjectTable);

        return panel;
    }

    private JTable createEmptyProjectTable() {
        String[] columnNames = {"项目ID", "项目名称", "描述", "开始日期", "结束日期", "状态"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        return new JTable(model);
    }

    void refreshProjectTable() {
        if (projectTable == null) {
            System.err.println("projectTable 为 null，无法刷新");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) projectTable.getModel();
        model.setRowCount(0);

        try {
            List<Project> projects = window.projectDAO.getAllProjects();
            for (Project project : projects) {
                String description = project.getDescription();
                String shortDesc = description != null ?
                        (description.length() > 30 ? description.substring(0, 30) + "..." : description) : "";

                model.addRow(new Object[]{
                        project.getProjectId(),
                        project.getName(),
                        shortDesc,
                        project.getStartDate(),
                        project.getEndDate() != null ? project.getEndDate() : "未设置",
                        project.getStatus().toString()
                });
            }
            System.out.println("✅ 刷新项目表格，共 " + projects.size() + " 条记录");
        } catch (SQLException e) {
            window.controls.showError("加载项目数据失败: " + e.getMessage());
        }
    }

    private void showAddProjectDialog() {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("PROJECT", "create_project")) {
            window.controls.showError("您没有权限创建项目!");
            return;
        }

        JDialog dialog = new JDialog(window.mainFrame, "新建项目", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField();
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        // 日期选择器
        JTextField startDateField = new JTextField();
        startDateField.setText(java.time.LocalDate.now().toString());

        JTextField endDateField = new JTextField();

        // 状态选择框
        JComboBox<Project.ProjectStatus> statusCombo = new JComboBox<>(Project.ProjectStatus.values());
        statusCombo.setSelectedItem(Project.ProjectStatus.ACTIVE);

        formPanel.add(new JLabel("项目名称:*"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("项目描述:"));
        formPanel.add(new JScrollPane(descArea));
        formPanel.add(new JLabel("开始日期:*"));
        formPanel.add(startDateField);
        formPanel.add(new JLabel("结束日期:"));
        formPanel.add(endDateField);
        formPanel.add(new JLabel("状态:*"));
        formPanel.add(statusCombo);

        // 添加日期格式提示
        JLabel dateHint = new JLabel("日期格式: YYYY-MM-DD (例如: 2024-01-15)");
        dateHint.setForeground(Color.GRAY);
        dateHint.setFont(new Font("微软雅黑", Font.PLAIN, 10));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = window.controls.createPrimaryButton("保存");
        JButton cancelButton = window.controls.createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            // 验证输入
            String name = nameField.getText().trim();
            String description = descArea.getText().trim();
            String startDateStr = startDateField.getText().trim();
            String endDateStr = endDateField.getText().trim();

            if (name.isEmpty() || startDateStr.isEmpty()) {
                window.controls.showWarning("项目名称和开始日期为必填项!");
                return;
            }

            try {
                // 检查项目名称是否已存在
                if (window.projectDAO.isProjectNameExists(name)) {
                    window.controls.showError("项目名称已存在!");
                    return;
                }

                // 解析日期
                java.time.LocalDate startDate = java.time.LocalDate.parse(startDateStr);
                java.time.LocalDate endDate = null;

                if (!endDateStr.isEmpty()) {
                    endDate = java.time.LocalDate.parse(endDateStr);

                    // 检查结束日期是否早于开始日期
                    if (endDate.isBefore(startDate)) {
                        window.controls.showError("结束日期不能早于开始日期!");
                        return;
                    }
                }

                // 创建新项目
                Project project = new Project(name, description, startDate, endDate);
                project.setStatus((Project.ProjectStatus) statusCombo.getSelectedItem());

                // 保存项目
                Long projectId = window.projectDAO.createProject(project);
                if (projectId != null) {
                    window.controls.showInfo("项目创建成功! 项目ID: " + projectId);
                    dialog.dispose();
                    refreshProjectTable();

                    // 记录操作日志
                    recordProjectChange(projectId, "新建项目",
                            "用户 " + window.currentUser.getFullName() + " 创建了新项目: " + name);
                } else {
                    window.controls.showError("创建项目失败!");
                }
            } catch (java.time.format.DateTimeParseException ex) {
                window.controls.showError("日期格式错误! 请使用 YYYY-MM-DD 格式");
            } catch (SQLException ex) {
                window.controls.showError("创建失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(dateHint, BorderLayout.SOUTH);

        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);

    }

    private void showEditProjectDialog() {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("PROJECT", "update_project")) {
            window.controls.showError("您没有权限编辑项目!");
            return;
        }

        int selectedRow = projectTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要编辑的项目!");
            return;
        }

        Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);

        try {
            // 获取项目详情
            Project project = window.projectDAO.getProjectById(projectId);
            if (project == null) {
                window.controls.showError("未找到项目信息!");
                return;
            }

            // 创建编辑对话框
            JDialog dialog = new JDialog(window.mainFrame, "编辑项目 - " + project.getName(), true);
            dialog.setSize(500, 450);
            dialog.setLocationRelativeTo(window.mainFrame);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField nameField = new JTextField(project.getName());
            JTextArea descArea = new JTextArea(project.getDescription(), 3, 20);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);

            // 日期字段
            JTextField startDateField = new JTextField();
            if (project.getStartDate() != null) {
                startDateField.setText(project.getStartDate().toString().replace("T"," "));
            }

            JTextField endDateField = new JTextField();
            if (project.getEndDate() != null) {
                endDateField.setText(project.getEndDate().toString().replace("T"," "));
            }

            // 状态选择框
            JComboBox<Project.ProjectStatus> statusCombo = new JComboBox<>(Project.ProjectStatus.values());
            statusCombo.setSelectedItem(project.getStatus());

            formPanel.add(new JLabel("项目名称:*"));
            formPanel.add(nameField);
            formPanel.add(new JLabel("项目描述:"));
            formPanel.add(new JScrollPane(descArea));
            formPanel.add(new JLabel("开始日期:*"));
            formPanel.add(startDateField);
            formPanel.add(new JLabel("结束日期:"));
            formPanel.add(endDateField);
            formPanel.add(new JLabel("状态:*"));
            formPanel.add(statusCombo);

            // 显示只读信息和统计
            JPanel infoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
            infoPanel.setBorder(BorderFactory.createTitledBorder("项目信息"));

            int requirementCount = window.projectDAO.getRequirementCountByProject(projectId);

            infoPanel.add(new JLabel("项目ID:"));
            infoPanel.add(new JLabel(project.getProjectId().toString()));
            infoPanel.add(new JLabel("需求数量:"));
            infoPanel.add(new JLabel(String.valueOf(requirementCount)));

            // 日期格式提示
            JLabel dateHint = new JLabel("日期格式: YYYY-MM-DD (例如: 2024-01-15)");
            dateHint.setForeground(Color.GRAY);
            dateHint.setFont(new Font("微软雅黑", Font.PLAIN, 10));

            JPanel buttonPanel = new JPanel();
            JButton saveButton = window.controls.createPrimaryButton("保存修改");
            JButton cancelButton = window.controls.createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                // 验证输入
                String name = nameField.getText().trim();
                String description = descArea.getText().trim();
                String startDateStr = startDateField.getText().trim();
                String endDateStr = endDateField.getText().trim();

                if (name.isEmpty() || startDateStr.isEmpty()) {
                    window.controls.showWarning("项目名称和开始日期为必填项!");
                    return;
                }

                try {
                    // 检查项目名称是否已存在（排除当前项目）
                    if (window.projectDAO.isProjectNameExists(name, projectId)) {
                        window.controls.showError("项目名称已存在!");
                        return;
                    }

                    // 解析日期
                    java.time.LocalDate startDate = java.time.LocalDate.parse(startDateStr);
                    java.time.LocalDate endDate = null;

                    if (!endDateStr.isEmpty()) {
                        endDate = java.time.LocalDate.parse(endDateStr);

                        // 检查结束日期是否早于开始日期
                        if (endDate.isBefore(startDate)) {
                            window.controls.showError("结束日期不能早于开始日期!");
                            return;
                        }
                    }

                    // 更新项目信息
                    project.setName(name);
                    project.setDescription(description);
                    project.setStartDate(startDate);
                    project.setEndDate(endDate);
                    project.setStatus((Project.ProjectStatus) statusCombo.getSelectedItem());

                    // 更新项目
                    boolean success = window.projectDAO.updateProject(project);
                    if (success) {
                        window.controls.showInfo("项目信息更新成功!");
                        dialog.dispose();
                        refreshProjectTable();

                        // 记录操作日志
                        recordProjectChange(projectId, "编辑项目",
                                "用户 " + window.currentUser.getFullName() + " 修改了项目信息: " + name);
                    } else {
                        window.controls.showError("更新失败!");
                    }
                } catch (java.time.format.DateTimeParseException ex) {
                    window.controls.showError("日期格式错误! 请使用 YYYY-MM-DD 格式");
                } catch (SQLException ex) {
                    window.controls.showError("更新失败: " + ex.getMessage());
                    ex.printStackTrace();
                }
            });

            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            JPanel centerPanel = new JPanel(new BorderLayout());
            centerPanel.add(formPanel, BorderLayout.CENTER);

            JPanel southPanel = new JPanel(new BorderLayout());
            southPanel.add(infoPanel, BorderLayout.NORTH);
            southPanel.add(dateHint, BorderLayout.SOUTH);

            centerPanel.add(southPanel, BorderLayout.SOUTH);

            dialog.add(centerPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (SQLException e) {
            window.controls.showError("加载项目信息失败: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private void showDeleteProjectDialog() {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("PROJECT", "delete_project")) {
            window.controls.showError("您没有权限删除项目!");
            return;
        }

        int selectedRow = projectTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要删除的项目!");
            return;
        }

        Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);
        String projectName = (String) projectTable.getValueAt(selectedRow, 1);

        try {
            // 检查项目是否有关联的需求
            if (window.projectDAO.hasProjectRelatedRequirements(projectId)) {
                int requirementCount = window.projectDAO.getRequirementCountByProject(projectId);
                window.controls.showError("该项目有 " + requirementCount + " 个关联的需求记录，无法删除！\n请先处理相关需求再尝试删除项目。");
                return;
            }

            // 显示详细确认对话框
            JPanel messagePanel = new JPanel(new BorderLayout(10, 10));

            JLabel warningLabel = new JLabel("⚠️ 确定要删除以下项目吗？此操作不可恢复！", JLabel.CENTER);
            warningLabel.setForeground(Color.RED);
            warningLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

            JPanel detailPanel = new JPanel(new GridLayout(4, 1, 5, 5));
            detailPanel.setBorder(BorderFactory.createTitledBorder("项目详情"));
            detailPanel.add(new JLabel("项目ID: " + projectId));
            detailPanel.add(new JLabel("项目名称: " + projectName));
            detailPanel.add(new JLabel("开始日期: " + projectTable.getValueAt(selectedRow, 3)));
            detailPanel.add(new JLabel("状态: " + projectTable.getValueAt(selectedRow, 5)));

            messagePanel.add(warningLabel, BorderLayout.NORTH);
            messagePanel.add(detailPanel, BorderLayout.CENTER);

            int result = JOptionPane.showConfirmDialog(window.mainFrame,
                    messagePanel,
                    "确认删除项目",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (result == JOptionPane.YES_OPTION) {
                // 执行删除
                boolean success = window.projectDAO.deleteProject(projectId);
                if (success) {
                    window.controls.showInfo("项目删除成功！");
                    refreshProjectTable();

                    // 记录操作日志
                    recordProjectChange(projectId, "删除项目",
                            "用户 " + window.currentUser.getFullName() + " 删除了项目: " + projectName);
                } else {
                    window.controls.showError("删除失败！");
                }
            }
        } catch (SQLException e) {
            window.controls.showError("删除失败: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private void recordProjectChange(Long projectId, String changeType, String description) {
        try {
            String sql = "INSERT INTO ProjectChange (project_id, changed_by, change_type, reason) VALUES (?, ?, ?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setLong(1, projectId);
                pstmt.setLong(2, window.currentUser.getUserId());
                pstmt.setString(3, changeType);
                pstmt.setString(4, description);
                pstmt.executeUpdate();
            }
            System.out.println("✅ 记录项目变更: " + description);
        } catch (SQLException e) {
            System.err.println("❌ 记录项目变更日志失败: " + e.getMessage());
        }
    }
}
