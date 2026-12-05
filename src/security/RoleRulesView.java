import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class RoleRulesView {
    private final RequirementManagementGUI window;

    RoleRulesView(RequirementManagementGUI window) {
        this.window = window;
    }

    JPanel createRoleConstraintPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        try {
            List<RoleConstraint> constraints = window.userDAO.getAllRoleConstraints();
            List<Role> roles = window.userDAO.getAllRoles();

            // 约束表格
            String[] columnNames = {"约束ID", "约束类型", "角色", "相关角色", "最大数量", "开始时间", "结束时间", "描述", "操作"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 8; // 只有操作列可编辑
                }
            };

            for (RoleConstraint constraint : constraints) {
                model.addRow(new Object[]{
                        constraint.getConstraintId(),
                        constraint.getConstraintType(),
                        constraint.getRoleName(),
                        constraint.getRelatedRoleName(),
                        constraint.getMaxCount(),
                        constraint.getStartTime(),
                        constraint.getEndTime(),
                        constraint.getDescription(),
                        "删除"
                });
            }

            JTable constraintTable = new JTable(model);

            // 添加删除按钮的事件处理
            constraintTable.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    int row = constraintTable.rowAtPoint(evt.getPoint());
                    int col = constraintTable.columnAtPoint(evt.getPoint());
                    if (row >= 0 && col == 8) {
                        Long constraintId = (Long) constraintTable.getValueAt(row, 0);
                        deleteRoleConstraint(constraintId, constraintTable, model);
                    }
                }
            });

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = window.controls.createPrimaryButton("添加约束");
            JButton refreshButton = window.controls.createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddConstraintDialog(roles, constraintTable, model));
            refreshButton.addActionListener(e -> refreshConstraintTable(model));

            toolbar.add(addButton);
            toolbar.add(refreshButton);

            panel.add(toolbar, BorderLayout.NORTH);
            panel.add(new JScrollPane(constraintTable), BorderLayout.CENTER);

            // 添加说明面板
            JPanel infoPanel = new JPanel(new BorderLayout());
            infoPanel.setBorder(BorderFactory.createTitledBorder("约束类型说明"));
            JTextArea infoArea = new JTextArea(
                    "• 互斥约束(MUTUAL_EXCLUSION): 用户不能同时拥有这两个角色\n" +
                            "• 基数约束(CARDINALITY): 限制角色的最大用户数量\n" +
                            "• 时间约束(TEMPORAL): 限制角色在特定时间段内有效"
            );
            infoArea.setEditable(false);
            infoArea.setBackground(panel.getBackground());
            infoPanel.add(new JScrollPane(infoArea), BorderLayout.CENTER);

            panel.add(infoPanel, BorderLayout.SOUTH);

        } catch (SQLException e) {
            window.controls.showError("加载角色约束失败: " + e.getMessage());
            panel.add(new JLabel("加载失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        return panel;
    }

    private JPanel createRoleInheritancePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        try {
            List<RoleInheritance> inheritances = window.userDAO.getAllRoleInheritances();
            List<Role> roles = window.userDAO.getAllRoles();

            // 继承关系表格
            String[] columnNames = {"继承ID", "父角色", "子角色", "操作"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 3; // 只有操作列可编辑
                }
            };

            for (RoleInheritance inheritance : inheritances) {
                model.addRow(new Object[]{
                        inheritance.getInheritanceId(),
                        inheritance.getParentRoleName(),
                        inheritance.getChildRoleName(),
                        "删除"
                });
            }

            JTable inheritanceTable = new JTable(model);

            // 添加删除按钮的事件处理
            inheritanceTable.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    int row = inheritanceTable.rowAtPoint(evt.getPoint());
                    int col = inheritanceTable.columnAtPoint(evt.getPoint());
                    if (row >= 0 && col == 3) {
                        Long inheritanceId = (Long) inheritanceTable.getValueAt(row, 0);
                        deleteRoleInheritance(inheritanceId, inheritanceTable, model);
                    }
                }
            });

            // 工具栏和表单
            JPanel topPanel = new JPanel(new BorderLayout());

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = window.controls.createPrimaryButton("添加继承关系");
            JButton refreshButton = window.controls.createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddInheritanceDialog(roles, inheritanceTable, model));
            refreshButton.addActionListener(e -> refreshInheritanceTable(model));

            toolbar.add(addButton);
            toolbar.add(refreshButton);
            topPanel.add(toolbar, BorderLayout.NORTH);

            panel.add(topPanel, BorderLayout.NORTH);
            panel.add(new JScrollPane(inheritanceTable), BorderLayout.CENTER);

            // 添加说明面板
            JPanel infoPanel = new JPanel(new BorderLayout());
            infoPanel.setBorder(BorderFactory.createTitledBorder("角色继承说明"));
            JTextArea infoArea = new JTextArea(
                    "角色继承允许子角色自动获得父角色的所有权限。\n" +
                            "例如：系统管理员角色可以继承需求管理人员角色，\n" +
                            "这样系统管理员就自动拥有需求管理人员的所有权限。"
            );
            infoArea.setEditable(false);
            infoArea.setBackground(panel.getBackground());
            infoPanel.add(new JScrollPane(infoArea), BorderLayout.CENTER);

            panel.add(infoPanel, BorderLayout.SOUTH);

        } catch (SQLException e) {
            window.controls.showError("加载角色继承失败: " + e.getMessage());
            panel.add(new JLabel("加载失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        return panel;
    }

    private void showAddConstraintDialog(List<Role> roles, JTable constraintTable, DefaultTableModel model) {
        JDialog dialog = new JDialog(window.mainFrame, "添加角色约束", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JComboBox<Role> roleCombo = new JComboBox<>(roles.toArray(new Role[0]));
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"MUTUAL_EXCLUSION", "CARDINALITY", "TEMPORAL"});
        JComboBox<Role> relatedRoleCombo = new JComboBox<>(roles.toArray(new Role[0]));
        JTextField maxCountField = new JTextField();
        JTextField startTimeField = new JTextField("09:00:00");
        JTextField endTimeField = new JTextField("17:00:00");
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        formPanel.add(new JLabel("约束类型:*"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("角色:*"));
        formPanel.add(roleCombo);
        formPanel.add(new JLabel("相关角色:"));
        formPanel.add(relatedRoleCombo);
        formPanel.add(new JLabel("最大数量:"));
        formPanel.add(maxCountField);
        formPanel.add(new JLabel("开始时间:"));
        formPanel.add(startTimeField);
        formPanel.add(new JLabel("结束时间:"));
        formPanel.add(endTimeField);
        formPanel.add(new JLabel("描述:"));
        formPanel.add(new JScrollPane(descArea));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = window.controls.createPrimaryButton("保存");
        JButton cancelButton = window.controls.createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            try {
                Role selectedRole = (Role) roleCombo.getSelectedItem();
                String constraintType = (String) typeCombo.getSelectedItem();
                Role relatedRole = (Role) relatedRoleCombo.getSelectedItem();

                RoleConstraint constraint = new RoleConstraint();
                constraint.setRoleId(selectedRole.getRoleId());
                constraint.setConstraintType(RoleConstraint.ConstraintType.valueOf(constraintType));

                if (relatedRole != null) {
                    constraint.setRelatedRoleId(relatedRole.getRoleId());
                }

                if (!maxCountField.getText().trim().isEmpty()) {
                    constraint.setMaxCount(Integer.parseInt(maxCountField.getText().trim()));
                }

                if (!startTimeField.getText().trim().isEmpty()) {
                    constraint.setStartTime(Time.valueOf(startTimeField.getText().trim()));
                }

                if (!endTimeField.getText().trim().isEmpty()) {
                    constraint.setEndTime(Time.valueOf(endTimeField.getText().trim()));
                }

                constraint.setDescription(descArea.getText().trim());

                boolean success = window.userDAO.createRoleConstraint(constraint);
                if (success) {
                    window.controls.showInfo("角色约束添加成功!");
                    dialog.dispose();
                    refreshConstraintTable(model);
                } else {
                    window.controls.showError("添加失败!");
                }
            } catch (Exception ex) {
                window.controls.showError("添加失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showAddInheritanceDialog(List<Role> roles, JTable inheritanceTable, DefaultTableModel model) {
        JDialog dialog = new JDialog(window.mainFrame, "添加角色继承", true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JComboBox<Role> parentRoleCombo = new JComboBox<>(roles.toArray(new Role[0]));
        JComboBox<Role> childRoleCombo = new JComboBox<>(roles.toArray(new Role[0]));

        formPanel.add(new JLabel("父角色:*"));
        formPanel.add(parentRoleCombo);
        formPanel.add(new JLabel("子角色:*"));
        formPanel.add(childRoleCombo);

        JPanel buttonPanel = new JPanel();
        JButton saveButton = window.controls.createPrimaryButton("保存");
        JButton cancelButton = window.controls.createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            try {
                Role parentRole = (Role) parentRoleCombo.getSelectedItem();
                Role childRole = (Role) childRoleCombo.getSelectedItem();

                if (parentRole.getRoleId().equals(childRole.getRoleId())) {
                    window.controls.showWarning("父角色和子角色不能相同!");
                    return;
                }

                boolean success = window.userDAO.createRoleInheritance(parentRole.getRoleId(), childRole.getRoleId());
                if (success) {
                    window.controls.showInfo("角色继承关系添加成功!");
                    dialog.dispose();
                    refreshInheritanceTable(model);
                } else {
                    window.controls.showError("添加失败!");
                }
            } catch (Exception ex) {
                window.controls.showError("添加失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void deleteRoleConstraint(Long constraintId, JTable table, DefaultTableModel model) {
        int result = JOptionPane.showConfirmDialog(window.mainFrame,
                "确定要删除这个角色约束吗？此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                boolean success = window.userDAO.deleteRoleConstraint(constraintId);
                if (success) {
                    window.controls.showInfo("角色约束删除成功!");
                    refreshConstraintTable(model);
                } else {
                    window.controls.showError("删除失败!");
                }
            } catch (SQLException e) {
                window.controls.showError("删除失败: " + e.getMessage());
            }
        }
    }

    private void deleteRoleInheritance(Long inheritanceId, JTable table, DefaultTableModel model) {
        int result = JOptionPane.showConfirmDialog(window.mainFrame,
                "确定要删除这个角色继承关系吗？此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                boolean success = window.userDAO.deleteRoleInheritance(inheritanceId);
                if (success) {
                    window.controls.showInfo("角色继承关系删除成功!");
                    refreshInheritanceTable(model);
                } else {
                    window.controls.showError("删除失败!");
                }
            } catch (SQLException e) {
                window.controls.showError("删除失败: " + e.getMessage());
            }
        }
    }

    private void refreshConstraintTable(DefaultTableModel model) {
        try {
            model.setRowCount(0);
            List<RoleConstraint> constraints = window.userDAO.getAllRoleConstraints();

            for (RoleConstraint constraint : constraints) {
                model.addRow(new Object[]{
                        constraint.getConstraintId(),
                        constraint.getConstraintType(),
                        constraint.getRoleName(),
                        constraint.getRelatedRoleName(),
                        constraint.getMaxCount(),
                        constraint.getStartTime(),
                        constraint.getEndTime(),
                        constraint.getDescription(),
                        "删除"
                });
            }
        } catch (SQLException e) {
            window.controls.showError("刷新约束数据失败: " + e.getMessage());
        }
    }

    private void refreshInheritanceTable(DefaultTableModel model) {
        try {
            model.setRowCount(0);
            List<RoleInheritance> inheritances = window.userDAO.getAllRoleInheritances();

            for (RoleInheritance inheritance : inheritances) {
                model.addRow(new Object[]{
                        inheritance.getInheritanceId(),
                        inheritance.getParentRoleName(),
                        inheritance.getChildRoleName(),
                        "删除"
                });
            }
        } catch (SQLException e) {
            window.controls.showError("刷新继承数据失败: " + e.getMessage());
        }
    }
}
