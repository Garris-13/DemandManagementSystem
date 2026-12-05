import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class ModuleView {
    private final RequirementManagementGUI window;

    ModuleView(RequirementManagementGUI window) {
        this.window = window;
    }

    void showModuleManagementDialog(Long projectId, String projectName) {
        JDialog dialog = new JDialog(window.mainFrame, "模块管理 - " + projectName, true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            ModuleDAO moduleDAO = new ModuleDAO();
            List<Module> modules = moduleDAO.getModulesByProjectId(projectId);

            // 创建表格
            String[] columnNames = {"模块ID", "项目ID", "模块名称", "模块描述"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable moduleTable = new JTable(model);

            // 填充数据
            for (Module module : modules) {
                model.addRow(new Object[]{
                        module.getModuleId(),
                        module.getProjectId(),
                        module.getName(),
                        module.getDescription()
                });
            }

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = window.controls.createPrimaryButton("新建模块");
            JButton editButton = window.controls.createPrimaryButton("编辑模块");
            JButton deleteButton = window.controls.createDangerButton("删除模块");
            JButton refreshButton = window.controls.createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddModuleDialog(projectId, dialog));
            editButton.addActionListener(e -> showEditModuleDialog(moduleTable, projectId, dialog));
            deleteButton.addActionListener(e -> showDeleteModuleDialog(moduleTable, dialog));
            refreshButton.addActionListener(e -> refreshModuleTable(projectId, model));

            toolbar.add(addButton);
            toolbar.add(editButton);
            toolbar.add(deleteButton);
            toolbar.add(refreshButton);

            dialog.add(toolbar, BorderLayout.NORTH);
            dialog.add(new JScrollPane(moduleTable), BorderLayout.CENTER);
            dialog.setVisible(true);

        } catch (SQLException e) {
            window.controls.showError("加载模块数据失败: " + e.getMessage());
        }
    }

    private void showAddModuleDialog(Long projectId, JDialog parentDialog) {
        JDialog dialog = new JDialog(parentDialog, "新建模块", true);
        dialog.setSize(500, 300);
        dialog.setLocationRelativeTo(parentDialog);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField();
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        formPanel.add(new JLabel("模块名称:*"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("模块描述:"));
        formPanel.add(new JScrollPane(descArea));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = window.controls.createPrimaryButton("保存");
        JButton cancelButton = window.controls.createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String description = descArea.getText().trim();

            if (name.isEmpty()) {
                window.controls.showWarning("模块名称不能为空!");
                return;
            }

            try {
                ModuleDAO moduleDAO = new ModuleDAO();

                // 检查模块名称是否已存在
                if (moduleDAO.isModuleNameExists(projectId, name)) {
                    window.controls.showError("该项目下已存在同名模块!");
                    return;
                }

                Module module = new Module(projectId, name, description);
                Long moduleId = moduleDAO.createModule(module);

                if (moduleId != null) {
                    window.controls.showInfo("模块创建成功!");
                    dialog.dispose();
                    parentDialog.dispose();
                    showModuleManagementDialog(projectId, ""); // 重新打开刷新数据
                }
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

    private void refreshModuleTable(Long projectId, DefaultTableModel model) {
        try {
            model.setRowCount(0);
            ModuleDAO moduleDAO = new ModuleDAO();
            List<Module> modules = moduleDAO.getModulesByProjectId(projectId);

            for (Module module : modules) {
                model.addRow(new Object[]{
                        module.getModuleId(),
                        module.getProjectId(),
                        module.getName(),
                        module.getDescription()
                });
            }
        } catch (SQLException e) {
            window.controls.showError("刷新模块数据失败: " + e.getMessage());
        }
    }

    private void showEditModuleDialog(JTable moduleTable, Long projectId, JDialog parentDialog) {
        int selectedRow = moduleTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要编辑的模块!");
            return;
        }

        Long moduleId = (Long) moduleTable.getValueAt(selectedRow, 0);

        try {
            ModuleDAO moduleDAO = new ModuleDAO();
            Module module = moduleDAO.getModuleById(moduleId);

            if (module == null) {
                window.controls.showError("未找到模块信息!");
                return;
            }

            JDialog dialog = new JDialog(parentDialog, "编辑模块", true);
            dialog.setSize(500, 300);
            dialog.setLocationRelativeTo(parentDialog);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField nameField = new JTextField(module.getName());
            JTextArea descArea = new JTextArea(module.getDescription(), 3, 20);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);

            formPanel.add(new JLabel("模块名称:*"));
            formPanel.add(nameField);
            formPanel.add(new JLabel("模块描述:"));
            formPanel.add(new JScrollPane(descArea));

            JPanel buttonPanel = new JPanel();
            JButton saveButton = window.controls.createPrimaryButton("保存");
            JButton cancelButton = window.controls.createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                String name = nameField.getText().trim();
                String description = descArea.getText().trim();

                if (name.isEmpty()) {
                    window.controls.showWarning("模块名称不能为空!");
                    return;
                }

                try {
                    // 检查模块名称是否已存在
                    if (moduleDAO.isModuleNameExists(projectId, name, moduleId)) {
                        window.controls.showError("该项目下已存在同名模块!");
                        return;
                    }

                    module.setName(name);
                    module.setDescription(description);

                    boolean success = moduleDAO.updateModule(module);
                    if (success) {
                        window.controls.showInfo("模块更新成功!");
                        dialog.dispose();
                        parentDialog.dispose();
                        showModuleManagementDialog(projectId, "");
                    } else {
                        window.controls.showError("更新失败!");
                    }
                } catch (SQLException ex) {
                    window.controls.showError("更新失败: " + ex.getMessage());
                }
            });

            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            dialog.add(formPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (SQLException e) {
            window.controls.showError("加载模块信息失败: " + e.getMessage());
        }
    }

    private void showDeleteModuleDialog(JTable moduleTable, JDialog parentDialog) {
        int selectedRow = moduleTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要删除的模块!");
            return;
        }

        Long moduleId = (Long) moduleTable.getValueAt(selectedRow, 0);
        String moduleName = (String) moduleTable.getValueAt(selectedRow, 2);
        Long projectId = (Long) moduleTable.getValueAt(selectedRow, 1);

        int result = JOptionPane.showConfirmDialog(parentDialog,
                "确定要删除模块吗？\n模块名称: " + moduleName + "\n此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                ModuleDAO moduleDAO = new ModuleDAO();
                boolean success = moduleDAO.deleteModule(moduleId);

                if (success) {
                    window.controls.showInfo("模块删除成功!");
                    parentDialog.dispose();
                    showModuleManagementDialog(projectId, "");
                } else {
                    window.controls.showError("删除失败!");
                }
            } catch (SQLException e) {
                window.controls.showError("删除失败: " + e.getMessage());
            }
        }
    }
}
