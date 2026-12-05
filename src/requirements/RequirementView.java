import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class RequirementView {
    private final RequirementManagementGUI window;
    JTable requirementTable;

    RequirementView(RequirementManagementGUI window) {
        this.window = window;
    }

    JPanel createRequirementPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // 所有角色都有的按钮 - 需求查看
        JButton viewButton = window.controls.createPrimaryButton("需求查看");
        viewButton.addActionListener(e -> showViewRequirementDialog());

        // 使用RBAC权限检查替代角色硬编码
        // 检查各种权限
        boolean canCreateReq = window.permissions.checkPermission("REQUIREMENT", "create_requirement");
        boolean canEditReq = window.permissions.checkPermission("REQUIREMENT", "update_requirement");
        boolean canDeleteReq = window.permissions.checkPermission("REQUIREMENT", "delete_requirement");
        boolean canConfirmReq = window.permissions.checkPermission("REQUIREMENT", "confirm_requirement");
        boolean canViewReq = window.permissions.checkPermission("REQUIREMENT", "view_requirements");

        if (!canViewReq) {
            // 没有查看权限的用户显示提示
            JLabel accessDeniedLabel = new JLabel("❌ 您没有需求查看权限", JLabel.CENTER);
            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
            accessDeniedLabel.setForeground(Color.RED);
            panel.add(accessDeniedLabel, BorderLayout.CENTER);
            return panel;
        }

        // 根据权限显示按钮
        if (canCreateReq) {
            JButton addButton = window.controls.createPrimaryButton("新建需求");
            addButton.addActionListener(e -> window.requirementEditor.showAddRequirementDialog());
            toolbar.add(addButton);
        }

        if (canEditReq) {
            JButton editButton = window.controls.createPrimaryButton("编辑需求");
            editButton.addActionListener(e -> window.requirementEditor.showEditRequirementDialog());
            toolbar.add(editButton);
        }

        if (canDeleteReq) {
            JButton deleteButton = window.controls.createDangerButton("删除需求");
            deleteButton.addActionListener(e -> window.requirementEditor.showDeleteRequirementDialog());
            toolbar.add(deleteButton);
        }

        toolbar.add(viewButton);

        if (canConfirmReq) {
            JButton confirmButton = window.controls.createPrimaryButton("确认需求");
            confirmButton.addActionListener(e -> window.requirementEditor.showConfirmRequirementDialog());
            toolbar.add(confirmButton);
        }

        // 添加需求获取和追踪管理按钮（需要相应权限）
        if (canEditReq) {
            JButton acquisitionButton = window.controls.createPrimaryButton("需求获取记录");
            JButton traceButton = window.controls.createPrimaryButton("需求追踪记录");

            acquisitionButton.addActionListener(e -> {
                int selectedRow = requirementTable.getSelectedRow();
                if (selectedRow == -1) {
                    window.controls.showWarning("请先选择一个需求!");
                    return;
                }
                Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
                window.acquisitions.showRequirementAcquisitionDialog(reqId);
            });

            traceButton.addActionListener(e -> {
                int selectedRow = requirementTable.getSelectedRow();
                if (selectedRow == -1) {
                    window.controls.showWarning("请先选择一个需求!");
                    return;
                }
                Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
                window.traces.showRequirementTraceDialog(reqId);
            });

            toolbar.add(acquisitionButton);
            toolbar.add(traceButton);

            // 添加变更历史按钮
            JButton changeHistoryButton = window.controls.createPrimaryButton("变更历史");
            changeHistoryButton.addActionListener(e -> {
                int selectedRow = requirementTable.getSelectedRow();
                if (selectedRow == -1) {
                    window.controls.showWarning("请先选择一个需求!");
                    return;
                }
                Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
                window.requirementEditor.showRequirementChangeHistoryDialog(reqId);
            });
            toolbar.add(changeHistoryButton);
        }

        JButton refreshButton = window.controls.createSecondaryButton("刷新");
        refreshButton.addActionListener(e -> refreshRequirementTable());
        toolbar.add(refreshButton);

        panel.add(toolbar, BorderLayout.NORTH);

        requirementTable = createEmptyRequirementTable();
        JScrollPane scrollPane = new JScrollPane(requirementTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::refreshRequirementTable);

        return panel;
    }

    private void showViewRequirementDialog() {
        int selectedRow = requirementTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要查看的需求!");
            return;
        }

        Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);

        try {
            Requirement requirement = window.requirementDAO.getRequirementById(reqId);
            if (requirement == null) {
                window.controls.showError("未找到需求信息!");
                return;
            }

            JDialog dialog = new JDialog(window.mainFrame, "查看需求 - " + requirement.getReqCode(), true);
            dialog.setSize(750, 650);
            dialog.setLocationRelativeTo(window.mainFrame);
            dialog.setLayout(new BorderLayout());

            // 使用GridBagLayout实现更灵活的布局
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // 基本信息区域
            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
            formPanel.add(new JLabel("需求编号:"), gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            JTextField reqCodeField = window.controls.createReadOnlyField(requirement.getReqCode());
            formPanel.add(reqCodeField, gbc);

            gbc.gridx = 0; gbc.gridy = 1;
            formPanel.add(new JLabel("标题:"), gbc);
            gbc.gridx = 1;
            JTextField titleField = window.controls.createReadOnlyField(requirement.getTitle());
            formPanel.add(titleField, gbc);

            // 描述区域 - 占用更多空间
            gbc.gridx = 0; gbc.gridy = 2;
            formPanel.add(new JLabel("描述:"), gbc);
            gbc.gridx = 1; gbc.gridy = 2;
            gbc.gridheight = 3; // 描述框跨越3行
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weighty = 0.4; // 描述框占40%的垂直空间

            JTextArea descArea = new JTextArea(requirement.getDescription(), 10, 50);
            descArea.setEditable(false);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);
            descArea.setBackground(Color.WHITE);
            JScrollPane descScrollPane = new JScrollPane(descArea);
            descScrollPane.setPreferredSize(new Dimension(400, 200));
            formPanel.add(descScrollPane, gbc);

            // 重置gridheight和weighty
            gbc.gridheight = 1;
            gbc.weighty = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // 其他属性区域
            gbc.gridx = 0; gbc.gridy = 5;
            formPanel.add(new JLabel("类型:"), gbc);
            gbc.gridx = 1;
            formPanel.add(window.controls.createReadOnlyField(requirement.getType().toString()), gbc);

            gbc.gridx = 0; gbc.gridy = 6;
            formPanel.add(new JLabel("优先级:"), gbc);
            gbc.gridx = 1;
            formPanel.add(window.controls.createReadOnlyField(requirement.getPriority().toString()), gbc);

            gbc.gridx = 0; gbc.gridy = 7;
            formPanel.add(new JLabel("严重程度:"), gbc);
            gbc.gridx = 1;
            formPanel.add(window.controls.createReadOnlyField(requirement.getSeverity().toString()), gbc);

            gbc.gridx = 0; gbc.gridy = 8;
            formPanel.add(new JLabel("状态:"), gbc);
            gbc.gridx = 1;
            formPanel.add(window.controls.createReadOnlyField(requirement.getStatus().toString()), gbc);

            // 负责人和项目信息
            String assignedToName = requirement.getAssignedTo() != null ?
                    window.getUserName(requirement.getAssignedTo()) : "未分配";
            gbc.gridx = 0; gbc.gridy = 9;
            formPanel.add(new JLabel("负责人:"), gbc);
            gbc.gridx = 1;
            formPanel.add(window.controls.createReadOnlyField(assignedToName), gbc);

            String projectName = "未知项目";
            try {
                Project project = window.projectDAO.getProjectById(requirement.getProjectId());
                if (project != null) projectName = project.getName();
            } catch (SQLException e) {
                System.err.println("获取项目信息失败: " + e.getMessage());
            }
            gbc.gridx = 0; gbc.gridy = 10;
            formPanel.add(new JLabel("项目:"), gbc);
            gbc.gridx = 1;
            formPanel.add(window.controls.createReadOnlyField(projectName), gbc);

            // 模块和版本信息
            String moduleName = "未分配";
            if (requirement.getModuleId() != null) {
                try {
                    ModuleDAO moduleDAO = new ModuleDAO();
                    Module module = moduleDAO.getModuleById(requirement.getModuleId());
                    if (module != null) moduleName = module.getName();
                } catch (SQLException e) {
                    System.err.println("获取模块信息失败: " + e.getMessage());
                }
            }
            gbc.gridx = 0; gbc.gridy = 11;
            formPanel.add(new JLabel("模块:"), gbc);
            gbc.gridx = 1;
            formPanel.add(window.controls.createReadOnlyField(moduleName), gbc);

            String versionName = "未分配";
            if (requirement.getVersionId() != null) {
                try {
                    VersionDAO versionDAO = new VersionDAO();
                    Version version = versionDAO.getVersionById(requirement.getVersionId());
                    if (version != null) versionName = version.getVersionNumber();
                } catch (SQLException e) {
                    System.err.println("获取版本信息失败: " + e.getMessage());
                }
            }
            gbc.gridx = 0; gbc.gridy = 12;
            formPanel.add(new JLabel("版本:"), gbc);
            gbc.gridx = 1;
            formPanel.add(window.controls.createReadOnlyField(versionName), gbc);

            // 创建人信息
            String creatorName = window.getUserName(requirement.getCreatedBy());
            gbc.gridx = 0; gbc.gridy = 13;
            formPanel.add(new JLabel("创建人:"), gbc);
            gbc.gridx = 1;
            formPanel.add(window.controls.createReadOnlyField(creatorName), gbc);

            // 系统信息面板
            JPanel systemInfoPanel = new JPanel(new GridLayout(3, 2, 5, 5));
            systemInfoPanel.setBorder(BorderFactory.createTitledBorder("系统信息"));
            systemInfoPanel.add(new JLabel("需求ID:"));
            systemInfoPanel.add(new JLabel(requirement.getReqId().toString()));
            systemInfoPanel.add(new JLabel("创建时间:"));
            systemInfoPanel.add(new JLabel(requirement.getCreatedAt().toString().replace("T"," ")));//不显示T
            systemInfoPanel.add(new JLabel("最后更新时间:"));
            systemInfoPanel.add(new JLabel(requirement.getUpdatedAt().toString().replace("T"," ")));//不显示T

            JPanel buttonPanel = new JPanel();
            JButton closeButton = window.controls.createSecondaryButton("关闭");
            closeButton.addActionListener(e -> dialog.dispose());
            buttonPanel.add(closeButton);

            JPanel centerPanel = new JPanel(new BorderLayout());
            centerPanel.add(formPanel, BorderLayout.CENTER);
            centerPanel.add(systemInfoPanel, BorderLayout.SOUTH);

            dialog.add(centerPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setResizable(true);
            dialog.setVisible(true);

        } catch (SQLException e) {
            window.controls.showError("加载需求信息失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private JTable createEmptyRequirementTable() {
        String[] columnNames = {"需求ID", "需求编号", "标题", "类型", "优先级", "状态", "项目", "创建人", "负责人", "创建时间"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 所有单元格不可编辑
            }
        };
        return new JTable(model);
    }

    void refreshRequirementTable() {
        if (requirementTable == null) {
            System.err.println("requirementTable 为 null，无法刷新");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) requirementTable.getModel();
        model.setRowCount(0);

        try {
            List<Requirement> requirements;

            // 使用RBAC权限检查替代角色硬编码
            if (window.permissions.checkPermission("REQUIREMENT", "view_requirements")) {
                // 有查看需求权限，根据数据范围决定显示哪些需求
                String dataScope = window.rbacService.getDataScope(window.currentUser.getUserId(), "REQUIREMENT");

                switch (dataScope) {
                    case "ALL":
                        // 可以查看所有需求
                        requirements = window.requirementDAO.getAllRequirements();
                        System.out.println("✅ 显示所有需求 (" + requirements.size() + " 条)");
                        break;
                    case "DEPARTMENT":
                        // 只能查看本部门的需求
                        requirements = window.requirementDAO.getRequirementsByUserDepartment(window.currentUser.getUserId());
                        System.out.println("✅ 显示本部门需求 (" + requirements.size() + " 条)");
                        break;
                    case "SELF":
                        // 只能查看自己的需求
                        requirements = window.requirementDAO.getRequirementsByUser(window.currentUser.getUserId());
                        System.out.println("✅ 显示个人需求 (" + requirements.size() + " 条)");
                        break;
                    case "PROJECT":
                        // 只能查看相关项目的需求
                        requirements = window.requirementDAO.getRequirementsByUserProjects(window.currentUser.getUserId());
                        System.out.println("✅ 显示项目需求 (" + requirements.size() + " 条)");
                        break;
                    default:
                        // 默认个人数据
                        requirements = window.requirementDAO.getRequirementsByUser(window.currentUser.getUserId());
                        System.out.println("✅ 显示默认个人需求 (" + requirements.size() + " 条)");
                }
            } else {
                window.controls.showError("您没有权限查看需求!");
                return;
            }

            // 批量获取项目信息
            Map<Long, String> projectMap = window.requirementDAO.getProjectNamesForRequirements(requirements);
            Map<Long, String> moduleMap = getModuleNamesForRequirements(requirements);
            Map<Long, String> versionMap = getVersionNamesForRequirements(requirements);

            for (Requirement req : requirements) {
                String projectName = projectMap.getOrDefault(req.getProjectId(), "未知项目");
                String moduleName = moduleMap.getOrDefault(req.getModuleId(), "未分配");
                String versionName = versionMap.getOrDefault(req.getVersionId(), "未分配");

                model.addRow(new Object[]{
                        req.getReqId(),
                        req.getReqCode(),
                        req.getTitle(),
                        req.getType().toString(),
                        req.getPriority().toString(),
                        req.getStatus().toString(),
                        projectName,
                        window.getUserName(req.getCreatedBy()),
                        req.getAssignedTo() != null ? window.getUserName(req.getAssignedTo()) : "未分配",
                        req.getCreatedAt().toString().substring(0, 16)
                });
            }
        } catch (SQLException e) {
            window.controls.showError("加载需求数据失败: " + e.getMessage());
        }
    }

    private Map<Long, String> getModuleNamesForRequirements(List<Requirement> requirements) throws SQLException {
        Map<Long, String> moduleMap = new HashMap<>();
        if (requirements.isEmpty()) {
            return moduleMap;
        }

        // 收集所有模块ID
        Set<Long> moduleIds = new HashSet<>();
        for (Requirement req : requirements) {
            if (req.getModuleId() != null) {
                moduleIds.add(req.getModuleId());
            }
        }

        if (moduleIds.isEmpty()) {
            return moduleMap;
        }

        try {
            ModuleDAO moduleDAO = new ModuleDAO();
            List<Module> modules = moduleDAO.getAllModules();
            for (Module module : modules) {
                if (moduleIds.contains(module.getModuleId())) {
                    moduleMap.put(module.getModuleId(), module.getName());
                }
            }
        } catch (SQLException e) {
            System.err.println("批量获取模块信息失败: " + e.getMessage());
        }

        return moduleMap;
    }

    private Map<Long, String> getVersionNamesForRequirements(List<Requirement> requirements) throws SQLException {
        Map<Long, String> versionMap = new HashMap<>();
        if (requirements.isEmpty()) {
            return versionMap;
        }

        // 收集所有版本ID
        Set<Long> versionIds = new HashSet<>();
        for (Requirement req : requirements) {
            if (req.getVersionId() != null) {
                versionIds.add(req.getVersionId());
            }
        }

        if (versionIds.isEmpty()) {
            return versionMap;
        }

        try {
            VersionDAO versionDAO = new VersionDAO();
            List<Version> versions = versionDAO.getAllVersions();
            for (Version version : versions) {
                if (versionIds.contains(version.getVersionId())) {
                    versionMap.put(version.getVersionId(), version.getVersionNumber());
                }
            }
        } catch (SQLException e) {
            System.err.println("批量获取版本信息失败: " + e.getMessage());
        }

        return versionMap;
    }
}
