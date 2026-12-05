import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class RequirementEditor {
    private final RequirementManagementGUI window;

    RequirementEditor(RequirementManagementGUI window) {
        this.window = window;
    }

    void showAddRequirementDialog() {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("REQUIREMENT", "create_requirement")) {
            window.controls.showError("您没有权限创建需求!");
            return;
        }

        JComboBox<String> projectCombo = new JComboBox<>();
        try {
            List<Project> projects = window.projectDAO.getAllProjects();
            if (projects.isEmpty()) {
                window.controls.showError("请先建立项目！");
                return;
            }
            for (Project project : projects) {
                projectCombo.addItem(project.getProjectId() + " - " + project.getName());
            }
            projectCombo.setSelectedIndex(0);

        } catch (SQLException e) {
            window.controls.showError("加载项目列表失败: " + e.getMessage());
            return;
        }

        JDialog dialog = new JDialog(window.mainFrame, "新建需求", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField reqCodeField = new JTextField();
        JTextField titleField = new JTextField();
        JTextArea descArea = new JTextArea(3, 20);
        JComboBox<Requirement.ReqType> typeCombo = new JComboBox<>(Requirement.ReqType.values());
        JComboBox<Requirement.Priority> priorityCombo = new JComboBox<>(Requirement.Priority.values());
        JComboBox<Requirement.Severity> severityCombo = new JComboBox<>(Requirement.Severity.values());

        formPanel.add(new JLabel("项目名称:*"));
        formPanel.add(projectCombo);
        formPanel.add(new JLabel("需求编号:*"));
        formPanel.add(reqCodeField);
        formPanel.add(new JLabel("标题:*"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("描述:"));
        formPanel.add(new JScrollPane(descArea));
        formPanel.add(new JLabel("类型:"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("优先级:"));
        formPanel.add(priorityCombo);
        formPanel.add(new JLabel("严重程度:"));
        formPanel.add(severityCombo);

        JPanel buttonPanel = new JPanel();
        JButton saveButton = window.controls.createPrimaryButton("保存");
        JButton cancelButton = window.controls.createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            if (reqCodeField.getText().trim().isEmpty() || titleField.getText().trim().isEmpty()) {
                window.controls.showWarning("需求编号和标题不能为空!");
                return;
            }

            try {
                Requirement req = new Requirement(
                        reqCodeField.getText().trim(),
                        titleField.getText().trim(),
                        descArea.getText().trim(),
                        window.currentUser.getUserId(),
                        Long.parseLong(projectCombo.getSelectedItem().toString().split("-")[0].trim())
                );
                req.setType((Requirement.ReqType) typeCombo.getSelectedItem());
                req.setPriority((Requirement.Priority) priorityCombo.getSelectedItem());
                req.setSeverity((Requirement.Severity) severityCombo.getSelectedItem());

                Long reqId = window.requirementDAO.createRequirement(req);
                window.controls.showInfo("需求创建成功! ID: " + reqId);
                dialog.dispose();
                window.requirements.refreshRequirementTable();
            } catch (SQLException ex) {
                window.controls.showError("创建失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);

    }

    void showEditRequirementDialog() {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("REQUIREMENT", "update_requirement")) {
            window.controls.showError("您没有权限编辑需求!");
            return;
        }

        int selectedRow = window.requirements.requirementTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要编辑的需求!");
            return;
        }

        Long reqId = (Long) window.requirements.requirementTable.getValueAt(selectedRow, 0);

        try {
            // 从数据库获取需求详情
            Requirement requirement = window.requirementDAO.getRequirementById(reqId);
            if (requirement == null) {
                window.controls.showError("未找到需求信息!");
                return;
            }

            // 创建编辑对话框
            JDialog dialog = new JDialog(window.mainFrame, "编辑需求 - " + requirement.getReqCode(), true);
            dialog.setSize(600, 500);
            dialog.setLocationRelativeTo(window.mainFrame);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // 基本信息字段
            JTextField reqCodeField = new JTextField(requirement.getReqCode());
            JTextField titleField = new JTextField(requirement.getTitle());
            JTextArea descArea = new JTextArea(requirement.getDescription(), 4, 30);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);

            // 枚举类型选择框
            JComboBox<Requirement.ReqType> typeCombo = new JComboBox<>(Requirement.ReqType.values());
            typeCombo.setSelectedItem(requirement.getType());

            JComboBox<Requirement.Priority> priorityCombo = new JComboBox<>(Requirement.Priority.values());
            priorityCombo.setSelectedItem(requirement.getPriority());

            JComboBox<Requirement.Severity> severityCombo = new JComboBox<>(Requirement.Severity.values());
            severityCombo.setSelectedItem(requirement.getSeverity());

            // 状态选择框 - 根据权限决定是否可编辑
            JComboBox<Requirement.ReqStatus> statusCombo = new JComboBox<>(Requirement.ReqStatus.values());
            boolean canEditStatus = window.permissions.checkPermission("REQUIREMENT", "confirm_requirement");

            if (canEditStatus) {
                // 有确认权限的用户可以编辑所有状态
                statusCombo.setSelectedItem(requirement.getStatus());
            } else {
                // 没有确认权限的用户编辑需求时，状态自动变为IN_DEV，且不可编辑
                statusCombo.setSelectedItem(Requirement.ReqStatus.IN_DEV);
                statusCombo.setEnabled(false);
            }

            // 负责人选择框
            JComboBox<String> assignedToCombo = new JComboBox<>();
            assignedToCombo.addItem("未分配"); // 默认选项
            try {
                List<User> users = window.userDAO.getAllUsers();
                for (User user : users) {
                    assignedToCombo.addItem(user.getUserId() + " - " + user.getFullName() + " (" + user.getUsername() + ")");
                }
                // 设置当前负责人
                if (requirement.getAssignedTo() != null) {
                    for (int i = 0; i < assignedToCombo.getItemCount(); i++) {
                        if (assignedToCombo.getItemAt(i).startsWith(requirement.getAssignedTo().toString())) {
                            assignedToCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            } catch (SQLException e) {
                window.controls.showError("加载用户列表失败: " + e.getMessage());
            }

            // 项目选择框
            JComboBox<String> projectCombo = new JComboBox<>();
            try {
                List<Project> projects = window.projectDAO.getAllProjects();
                for (Project project : projects) {
                    projectCombo.addItem(project.getProjectId() + " - " + project.getName());
                }
                // 设置当前项目
                if (requirement.getProjectId() != null) {
                    for (int i = 0; i < projectCombo.getItemCount(); i++) {
                        if (projectCombo.getItemAt(i).startsWith(requirement.getProjectId().toString())) {
                            projectCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            } catch (SQLException e) {
                window.controls.showError("加载项目列表失败: " + e.getMessage());
            }

            // 添加表单组件
            formPanel.add(new JLabel("需求编号:*"));
            formPanel.add(reqCodeField);
            formPanel.add(new JLabel("标题:*"));
            formPanel.add(titleField);
            formPanel.add(new JLabel("描述:"));
            formPanel.add(new JScrollPane(descArea));
            formPanel.add(new JLabel("类型:"));
            formPanel.add(typeCombo);
            formPanel.add(new JLabel("优先级:"));
            formPanel.add(priorityCombo);
            formPanel.add(new JLabel("严重程度:"));
            formPanel.add(severityCombo);
            formPanel.add(new JLabel("状态:"));
            formPanel.add(statusCombo);

            // 状态编辑提示
            if (!canEditStatus) {
                JLabel statusHint = new JLabel("编辑需求时，状态自动变为'开发中'");
                statusHint.setForeground(Color.BLUE);
                statusHint.setFont(new Font("微软雅黑", Font.ITALIC, 10));
                formPanel.add(new JLabel(""));
                formPanel.add(statusHint);
            }

            formPanel.add(new JLabel("负责人:"));
            formPanel.add(assignedToCombo);
            formPanel.add(new JLabel("项目:"));
            formPanel.add(projectCombo);

            // 显示只读信息（需求ID和创建时间）
            JPanel readOnlyPanel = new JPanel(new GridLayout(2, 2, 5, 5));
            readOnlyPanel.setBorder(BorderFactory.createTitledBorder("只读信息（不可修改）"));
            readOnlyPanel.add(new JLabel("需求ID:"));
            readOnlyPanel.add(new JLabel(requirement.getReqId().toString()));
            readOnlyPanel.add(new JLabel("创建时间:"));
            readOnlyPanel.add(new JLabel(requirement.getCreatedAt().toString().replace("T"," ")));

            JPanel buttonPanel = new JPanel();
            JButton saveButton = window.controls.createPrimaryButton("保存修改");
            JButton cancelButton = window.controls.createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                // 验证输入
                if (reqCodeField.getText().trim().isEmpty() || titleField.getText().trim().isEmpty()) {
                    window.controls.showWarning("需求编号和标题不能为空!");
                    return;
                }

                try {
                    // 保存旧值用于变更记录
                    String oldReqCode = requirement.getReqCode();
                    String oldTitle = requirement.getTitle();
                    String oldDescription = requirement.getDescription();
                    String oldType = requirement.getType().toString();
                    String oldPriority = requirement.getPriority().toString();
                    String oldSeverity = requirement.getSeverity().toString();
                    String oldStatus = requirement.getStatus().toString();
                    String oldAssignedTo = requirement.getAssignedTo() != null ? window.getUserName(requirement.getAssignedTo()) : "未分配";
                    String oldProjectId = requirement.getProjectId().toString();

                    // 更新需求对象
                    requirement.setReqCode(reqCodeField.getText().trim());
                    requirement.setTitle(titleField.getText().trim());
                    requirement.setDescription(descArea.getText().trim());
                    requirement.setType((Requirement.ReqType) typeCombo.getSelectedItem());
                    requirement.setPriority((Requirement.Priority) priorityCombo.getSelectedItem());
                    requirement.setSeverity((Requirement.Severity) severityCombo.getSelectedItem());

                    // 处理状态：根据权限决定状态变更
                    if (canEditStatus) {
                        // 有确认权限的用户可以自由设置状态
                        requirement.setStatus((Requirement.ReqStatus) statusCombo.getSelectedItem());
                    } else {
                        // 没有确认权限的用户编辑时，状态自动变为开发中
                        requirement.setStatus(Requirement.ReqStatus.IN_DEV);
                        System.out.println("用户编辑需求，状态自动设置为: IN_DEV");
                    }

                    // 处理负责人
                    String assignedToStr = (String) assignedToCombo.getSelectedItem();
                    String newAssignedTo = "未分配";
                    if (assignedToStr != null && !assignedToStr.equals("未分配")) {
                        Long assignedToId = Long.parseLong(assignedToStr.split(" - ")[0]);
                        requirement.setAssignedTo(assignedToId);
                        newAssignedTo = window.getUserName(assignedToId);
                    } else {
                        requirement.setAssignedTo(null);
                    }

                    // 处理项目
                    String projectStr = (String) projectCombo.getSelectedItem();
                    String newProjectId = oldProjectId;
                    if (projectStr != null) {
                        Long projectId = Long.parseLong(projectStr.split(" - ")[0]);
                        requirement.setProjectId(projectId);
                        newProjectId = projectId.toString();
                    }

                    // 更新数据库
                    boolean success = window.requirementDAO.updateRequirement(requirement);
                    if (success) {
                        String statusMessage = canEditStatus ?
                                "状态设置为: " + requirement.getStatus() :
                                "状态自动变为: 开发中";

                        window.controls.showInfo("需求更新成功! " + statusMessage);
                        dialog.dispose();
                        window.requirements.refreshRequirementTable();

                        // 记录详细的变更日志
                        recordDetailedRequirementChanges(requirement, oldReqCode, oldTitle, oldDescription,
                                oldType, oldPriority, oldSeverity, oldStatus,
                                oldAssignedTo, oldProjectId, newAssignedTo, newProjectId);
                    } else {
                        window.controls.showError("更新失败!");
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
            window.controls.showError("加载需求信息失败: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private void recordDetailedRequirementChanges(Requirement requirement, String oldReqCode, String oldTitle,
                                                  String oldDescription, String oldType, String oldPriority,
                                                  String oldSeverity, String oldStatus, String oldAssignedTo,
                                                  String oldProjectId, String newAssignedTo, String newProjectId) {

        // 检查需求编号变更
        if (!oldReqCode.equals(requirement.getReqCode())) {
            recordRequirementChange(requirement.getReqId(), "修改需求编号",
                    oldReqCode, requirement.getReqCode(),
                    "用户 " + window.currentUser.getFullName() + " 修改了需求编号");
        }

        // 检查标题变更
        if (!oldTitle.equals(requirement.getTitle())) {
            recordRequirementChange(requirement.getReqId(), "修改标题",
                    oldTitle, requirement.getTitle(),
                    "用户 " + window.currentUser.getFullName() + " 修改了需求标题");
        }

        // 检查描述变更
        if (!oldDescription.equals(requirement.getDescription())) {
            String oldDescPreview = oldDescription.length() > 50 ? oldDescription.substring(0, 50) + "..." : oldDescription;
            String newDescPreview = requirement.getDescription().length() > 50 ? requirement.getDescription().substring(0, 50) + "..." : requirement.getDescription();
            recordRequirementChange(requirement.getReqId(), "修改描述",
                    oldDescPreview, newDescPreview,
                    "用户 " + window.currentUser.getFullName() + " 修改了需求描述");
        }

        // 检查类型变更
        if (!oldType.equals(requirement.getType().toString())) {
            recordRequirementChange(requirement.getReqId(), "修改类型",
                    oldType, requirement.getType().toString(),
                    "用户 " + window.currentUser.getFullName() + " 修改了需求类型");
        }

        // 检查优先级变更
        if (!oldPriority.equals(requirement.getPriority().toString())) {
            recordRequirementChange(requirement.getReqId(), "修改优先级",
                    oldPriority, requirement.getPriority().toString(),
                    "用户 " + window.currentUser.getFullName() + " 修改了需求优先级");
        }

        // 检查严重程度变更
        if (!oldSeverity.equals(requirement.getSeverity().toString())) {
            recordRequirementChange(requirement.getReqId(), "修改严重程度",
                    oldSeverity, requirement.getSeverity().toString(),
                    "用户 " + window.currentUser.getFullName() + " 修改了需求严重程度");
        }

        // 检查状态变更
        if (!oldStatus.equals(requirement.getStatus().toString())) {
            recordRequirementChange(requirement.getReqId(), "修改状态",
                    oldStatus, requirement.getStatus().toString(),
                    "用户 " + window.currentUser.getFullName() + " 修改了需求状态");
        }

        // 检查负责人变更
        if (!oldAssignedTo.equals(newAssignedTo)) {
            recordRequirementChange(requirement.getReqId(), "分配负责人",
                    oldAssignedTo, newAssignedTo,
                    "用户 " + window.currentUser.getFullName() + " 修改了需求负责人");
        }

        // 检查项目变更
        if (!oldProjectId.equals(newProjectId)) {
            recordRequirementChange(requirement.getReqId(), "修改项目",
                    oldProjectId, newProjectId,
                    "用户 " + window.currentUser.getFullName() + " 修改了需求所属项目");
        }
    }

    void showDeleteRequirementDialog() {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("REQUIREMENT", "delete_requirement")) {
            window.controls.showError("您没有权限删除需求!");
            return;
        }

        int selectedRow = window.requirements.requirementTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要删除的需求!");
            return;
        }

        Long reqId = (Long) window.requirements.requirementTable.getValueAt(selectedRow, 0);
        String reqCode = (String) window.requirements.requirementTable.getValueAt(selectedRow, 1);
        String title = (String) window.requirements.requirementTable.getValueAt(selectedRow, 2);

        try {
            // 检查是否可以删除
            if (!window.requirementDAO.canDeleteRequirement(reqId)) {
                window.controls.showError("该需求有关联的追踪记录，无法删除！\n请先删除相关追踪记录再尝试删除需求。");
                return;
            }

            // 显示详细确认对话框
            JPanel messagePanel = new JPanel(new BorderLayout(10, 10));

            JLabel warningLabel = new JLabel("⚠️ 确定要删除以下需求吗？此操作不可恢复！", JLabel.CENTER);
            warningLabel.setForeground(Color.RED);
            warningLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

            JPanel detailPanel = new JPanel(new GridLayout(4, 1, 5, 5));
            detailPanel.setBorder(BorderFactory.createTitledBorder("需求详情"));
            detailPanel.add(new JLabel("需求ID: " + reqId));
            detailPanel.add(new JLabel("需求编号: " + reqCode));
            detailPanel.add(new JLabel("标题: " + title));
            detailPanel.add(new JLabel("创建时间: " + window.requirements.requirementTable.getValueAt(selectedRow, 8)));

            messagePanel.add(warningLabel, BorderLayout.NORTH);
            messagePanel.add(detailPanel, BorderLayout.CENTER);

            int result = JOptionPane.showConfirmDialog(window.mainFrame,
                    messagePanel,
                    "确认删除需求",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (result == JOptionPane.YES_OPTION) {
                // 执行删除
                boolean success = window.requirementDAO.deleteRequirement(reqId);
                if (success) {
                    window.controls.showInfo("需求删除成功！");
                    window.requirements.refreshRequirementTable();

                    // 记录操作日志
                    recordRequirementChange(reqId, "删除需求",
                            "用户 " + window.currentUser.getFullName() + " 删除了需求: " + reqCode);
                } else {
                    window.controls.showError("删除失败！");
                }
            }
        } catch (SQLException e) {
            window.controls.showError("删除失败: " + e.getMessage());
            e.printStackTrace();
        }

    }

    void showConfirmRequirementDialog() {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("REQUIREMENT", "confirm_requirement")) {
            window.controls.showError("您没有权限确认需求!");
            return;
        }

        int selectedRow = window.requirements.requirementTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要确认的需求!");
            return;
        }

        Long reqId = (Long) window.requirements.requirementTable.getValueAt(selectedRow, 0);
        String reqCode = (String) window.requirements.requirementTable.getValueAt(selectedRow, 1);
        String currentStatus = (String) window.requirements.requirementTable.getValueAt(selectedRow, 5);

        try {
            // 获取需求详情
            Requirement requirement = window.requirementDAO.getRequirementById(reqId);
            if (requirement == null) {
                window.controls.showError("未找到需求信息!");
                return;
            }

            // 创建确认对话框
            JDialog dialog = new JDialog(window.mainFrame, "确认需求 - " + reqCode, true);
            dialog.setSize(500, 500);
            dialog.setLocationRelativeTo(window.mainFrame);
            dialog.setLayout(new BorderLayout());

            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // 需求信息面板
            JPanel infoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
            infoPanel.setBorder(BorderFactory.createTitledBorder("需求信息"));

            infoPanel.add(new JLabel("需求编号:"));
            infoPanel.add(new JLabel(requirement.getReqCode()));
            infoPanel.add(new JLabel("标题:"));
            infoPanel.add(new JLabel(requirement.getTitle()));
            infoPanel.add(new JLabel("当前状态:"));
            infoPanel.add(new JLabel(requirement.getStatus().toString()));
            infoPanel.add(new JLabel("优先级:"));
            infoPanel.add(new JLabel(requirement.getPriority().toString()));
            infoPanel.add(new JLabel("创建人:"));
            infoPanel.add(new JLabel(window.getUserName(requirement.getCreatedBy())));

            // 确认选项面板
            JPanel confirmPanel = new JPanel(new GridLayout(0, 1, 10, 10));
            confirmPanel.setBorder(BorderFactory.createTitledBorder("确认操作"));

            ButtonGroup group = new ButtonGroup();
            JRadioButton acceptButton = new JRadioButton("通过确认 - 将需求状态改为'已确认'");
            JRadioButton rejectButton = new JRadioButton("拒绝确认 - 将需求状态改为'已取消'");
            JRadioButton needChangeButton = new JRadioButton("需要修改 - 需求返回修改状态");

            group.add(acceptButton);
            group.add(rejectButton);
            group.add(needChangeButton);
            acceptButton.setSelected(true);

            confirmPanel.add(acceptButton);
            confirmPanel.add(rejectButton);
            confirmPanel.add(needChangeButton);

            // 意见输入面板
            JPanel commentPanel = new JPanel(new BorderLayout());
            commentPanel.setBorder(BorderFactory.createTitledBorder("确认意见"));
            JTextArea commentArea = new JTextArea(4, 30);
            commentArea.setLineWrap(true);
            commentArea.setWrapStyleWord(true);
            commentPanel.add(new JScrollPane(commentArea), BorderLayout.CENTER);

            // 确认历史面板
            JPanel historyPanel = new JPanel(new BorderLayout());
            historyPanel.setBorder(BorderFactory.createTitledBorder("确认历史"));
            JTextArea historyArea = new JTextArea(3, 30);
            historyArea.setEditable(false);
            historyArea.setBackground(UIManager.getColor("Panel.background"));

            // 加载确认历史
            List<RequirementConfirmation> confirmations = window.requirementDAO.getRequirementConfirmations(reqId);
            if (confirmations.isEmpty()) {
                historyArea.setText("暂无确认历史");
            } else {
                StringBuilder historyText = new StringBuilder();
                for (RequirementConfirmation conf : confirmations) {
                    historyText.append(String.format("%s - %s: %s\n",
                            conf.getConfirmedAt().toString().substring(0, 16),
                            window.getUserName(conf.getConfirmedBy()),
                            conf.getStatus()));
                }
                historyArea.setText(historyText.toString());
            }
            historyPanel.add(new JScrollPane(historyArea), BorderLayout.CENTER);

            // 按钮面板
            JPanel buttonPanel = new JPanel();
            JButton confirmButton = window.controls.createPrimaryButton("提交确认");
            JButton cancelButton = window.controls.createSecondaryButton("取消");

            confirmButton.addActionListener(e -> {
                if (!acceptButton.isSelected() && !rejectButton.isSelected() && !needChangeButton.isSelected()) {
                    window.controls.showWarning("请选择确认结果!");
                    return;
                }

                try {
                    RequirementConfirmation.ConfirmationStatus status;
                    if (acceptButton.isSelected()) {
                        status = RequirementConfirmation.ConfirmationStatus.ACCEPTED;
                    } else if (rejectButton.isSelected()) {
                        status = RequirementConfirmation.ConfirmationStatus.REJECTED;
                    } else {
                        status = RequirementConfirmation.ConfirmationStatus.NEEDS_CHANGE;
                    }

                    boolean success = window.requirementDAO.confirmRequirement(
                            reqId, window.currentUser.getUserId(), status, commentArea.getText().trim());

                    if (success) {
                        window.controls.showInfo("需求确认成功!");
                        dialog.dispose();
                        window.requirements.refreshRequirementTable();

                        // 记录操作日志
                        recordRequirementChange(reqId, "确认需求",
                                "用户 " + window.currentUser.getFullName() + " 将需求状态改为: " + status);
                    } else {
                        window.controls.showError("确认失败!");
                    }
                } catch (SQLException ex) {
                    window.controls.showError("确认失败: " + ex.getMessage());
                    ex.printStackTrace();
                }
            });

            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(confirmButton);
            buttonPanel.add(cancelButton);

            // 布局组合
            JPanel centerPanel = new JPanel();
            centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
            centerPanel.add(infoPanel);
            centerPanel.add(Box.createVerticalStrut(10));
            centerPanel.add(confirmPanel);
            centerPanel.add(Box.createVerticalStrut(10));
            centerPanel.add(commentPanel);
            centerPanel.add(Box.createVerticalStrut(10));
            centerPanel.add(historyPanel);

            mainPanel.add(centerPanel, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            dialog.add(mainPanel);
            dialog.setVisible(true);

        } catch (SQLException e) {
            window.controls.showError("加载需求信息失败: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private void recordRequirementChange(Long reqId, String changeType, String oldValue, String newValue, String reason) {
        try {
            RequirementChange change = new RequirementChange(reqId, window.currentUser.getUserId(), changeType, oldValue, newValue, reason);
            RequirementChangeDAO changeDAO = new RequirementChangeDAO();
            changeDAO.createChange(change);

            System.out.println("✅ 记录需求变更: " + changeType + " | 旧值: " + oldValue + " | 新值: " + newValue);
        } catch (SQLException e) {
            System.err.println("❌ 记录变更日志失败: " + e.getMessage());
        }
    }

    private void recordRequirementChange(Long reqId, String changeType, String description) {
        recordRequirementChange(reqId, changeType, "", "", description);
    }

    void showRequirementChangeHistoryDialog(Long reqId) {
        JDialog dialog = new JDialog(window.mainFrame, "需求变更历史", true);
        dialog.setSize(900, 600);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            RequirementChangeDAO changeDAO = new RequirementChangeDAO();
            List<RequirementChange> changes = changeDAO.getChangesByRequirementId(reqId);

            // 创建表格
            String[] columnNames = {"变更ID", "变更类型", "变更人", "变更时间", "旧值", "新值", "原因"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable changeTable = new JTable(model);

            // 设置列宽
            changeTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // 变更ID
            changeTable.getColumnModel().getColumn(1).setPreferredWidth(100); // 变更类型
            changeTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // 变更人
            changeTable.getColumnModel().getColumn(3).setPreferredWidth(120); // 变更时间
            changeTable.getColumnModel().getColumn(4).setPreferredWidth(150); // 旧值
            changeTable.getColumnModel().getColumn(5).setPreferredWidth(150); // 新值
            changeTable.getColumnModel().getColumn(6).setPreferredWidth(200); // 原因

            // 填充数据
            for (RequirementChange change : changes) {
                String changerName = window.getUserName(change.getChangedBy());
                model.addRow(new Object[]{
                        change.getChangeId(),
                        change.getChangeType(),
                        changerName,
                        change.getChangeDate().toString().substring(0, 16),
                        change.getOldValue(),
                        change.getNewValue(),
                        change.getReason()
                });
            }

            JScrollPane scrollPane = new JScrollPane(changeTable);
            dialog.add(scrollPane, BorderLayout.CENTER);

            // 添加关闭按钮
            JPanel buttonPanel = new JPanel();
            JButton closeButton = window.controls.createSecondaryButton("关闭");
            closeButton.addActionListener(e -> dialog.dispose());
            buttonPanel.add(closeButton);

            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (SQLException e) {
            window.controls.showError("加载变更历史失败: " + e.getMessage());
        }
    }
}
