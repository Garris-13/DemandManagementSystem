import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class VersionView {
    private final RequirementManagementGUI window;

    VersionView(RequirementManagementGUI window) {
        this.window = window;
    }

    void showVersionManagementDialog(Long projectId, String projectName) {
        JDialog dialog = new JDialog(window.mainFrame, "版本管理 - " + projectName, true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            VersionDAO versionDAO = new VersionDAO();
            List<Version> versions = versionDAO.getVersionsByProjectId(projectId);

            // 创建表格
            String[] columnNames = {"版本ID", "项目ID", "版本号", "发布日期", "版本描述"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable versionTable = new JTable(model);

            // 填充数据
            for (Version version : versions) {
                model.addRow(new Object[]{
                        version.getVersionId(),
                        version.getProjectId(),
                        version.getVersionNumber(),
                        version.getReleaseDate() != null ? version.getReleaseDate().toString() : "未设置",
                        version.getDescription()
                });
            }

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = window.controls.createPrimaryButton("新建版本");
            JButton editButton = window.controls.createPrimaryButton("编辑版本");
            JButton deleteButton = window.controls.createDangerButton("删除版本");
            JButton refreshButton = window.controls.createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddVersionDialog(projectId, dialog));
            editButton.addActionListener(e -> showEditVersionDialog(versionTable, projectId, dialog));
            deleteButton.addActionListener(e -> showDeleteVersionDialog(versionTable, dialog));
            refreshButton.addActionListener(e -> refreshVersionTable(projectId, model));

            toolbar.add(addButton);
            toolbar.add(editButton);
            toolbar.add(deleteButton);
            toolbar.add(refreshButton);

            dialog.add(toolbar, BorderLayout.NORTH);
            dialog.add(new JScrollPane(versionTable), BorderLayout.CENTER);
            dialog.setVisible(true);

        } catch (SQLException e) {
            window.controls.showError("加载版本数据失败: " + e.getMessage());
        }
    }

    private void showAddVersionDialog(Long projectId, JDialog parentDialog) {
        JDialog dialog = new JDialog(parentDialog, "新建版本", true);
        dialog.setSize(500, 350);
        dialog.setLocationRelativeTo(parentDialog);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField versionNumberField = new JTextField();
        JTextField releaseDateField = new JTextField();
        releaseDateField.setText(java.time.LocalDate.now().toString());
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        formPanel.add(new JLabel("版本号:*"));
        formPanel.add(versionNumberField);
        formPanel.add(new JLabel("发布日期:*"));
        formPanel.add(releaseDateField);
        formPanel.add(new JLabel("版本描述:"));
        formPanel.add(new JScrollPane(descArea));

        // 日期格式提示
        JLabel dateHint = new JLabel("日期格式: YYYY-MM-DD (例如: 2024-01-15)");
        dateHint.setForeground(Color.GRAY);
        dateHint.setFont(new Font("微软雅黑", Font.PLAIN, 10));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = window.controls.createPrimaryButton("保存");
        JButton cancelButton = window.controls.createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String versionNumber = versionNumberField.getText().trim();
            String releaseDateStr = releaseDateField.getText().trim();
            String description = descArea.getText().trim();

            if (versionNumber.isEmpty() || releaseDateStr.isEmpty()) {
                window.controls.showWarning("版本号和发布日期不能为空!");
                return;
            }

            try {
                VersionDAO versionDAO = new VersionDAO();

                // 检查版本号是否已存在
                if (versionDAO.isVersionNumberExists(projectId, versionNumber)) {
                    window.controls.showError("该项目下已存在相同版本号!");
                    return;
                }

                // 解析日期
                java.time.LocalDate releaseDate = java.time.LocalDate.parse(releaseDateStr);

                Version version = new Version(projectId, versionNumber, releaseDate, description);
                Long versionId = versionDAO.createVersion(version);

                if (versionId != null) {
                    window.controls.showInfo("版本创建成功!");
                    dialog.dispose();
                    parentDialog.dispose();
                    showVersionManagementDialog(projectId, ""); // 重新打开刷新数据
                }
            } catch (java.time.format.DateTimeParseException ex) {
                window.controls.showError("日期格式错误! 请使用 YYYY-MM-DD 格式");
            } catch (SQLException ex) {
                window.controls.showError("创建失败: " + ex.getMessage());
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

    private void refreshVersionTable(Long projectId, DefaultTableModel model) {
        try {
            model.setRowCount(0);
            VersionDAO versionDAO = new VersionDAO();
            List<Version> versions = versionDAO.getVersionsByProjectId(projectId);

            for (Version version : versions) {
                model.addRow(new Object[]{
                        version.getVersionId(),
                        version.getProjectId(),
                        version.getVersionNumber(),
                        version.getReleaseDate() != null ? version.getReleaseDate().toString() : "未设置",
                        version.getDescription()
                });
            }
        } catch (SQLException e) {
            window.controls.showError("刷新版本数据失败: " + e.getMessage());
        }
    }

    private void showEditVersionDialog(JTable versionTable, Long projectId, JDialog parentDialog) {
        int selectedRow = versionTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要编辑的版本!");
            return;
        }

        Long versionId = (Long) versionTable.getValueAt(selectedRow, 0);

        try {
            VersionDAO versionDAO = new VersionDAO();
            Version version = versionDAO.getVersionById(versionId);

            if (version == null) {
                window.controls.showError("未找到版本信息!");
                return;
            }

            JDialog dialog = new JDialog(parentDialog, "编辑版本", true);
            dialog.setSize(500, 350);
            dialog.setLocationRelativeTo(parentDialog);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField versionNumberField = new JTextField(version.getVersionNumber());
            JTextField releaseDateField = new JTextField();
            if (version.getReleaseDate() != null) {
                releaseDateField.setText(version.getReleaseDate().toString());
            }
            JTextArea descArea = new JTextArea(version.getDescription(), 3, 20);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);

            formPanel.add(new JLabel("版本号:*"));
            formPanel.add(versionNumberField);
            formPanel.add(new JLabel("发布日期:*"));
            formPanel.add(releaseDateField);
            formPanel.add(new JLabel("版本描述:"));
            formPanel.add(new JScrollPane(descArea));

            // 日期格式提示
            JLabel dateHint = new JLabel("日期格式: YYYY-MM-DD (例如: 2024-01-15)");
            dateHint.setForeground(Color.GRAY);
            dateHint.setFont(new Font("微软雅黑", Font.PLAIN, 10));

            JPanel buttonPanel = new JPanel();
            JButton saveButton = window.controls.createPrimaryButton("保存");
            JButton cancelButton = window.controls.createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                String versionNumber = versionNumberField.getText().trim();
                String releaseDateStr = releaseDateField.getText().trim();
                String description = descArea.getText().trim();

                if (versionNumber.isEmpty() || releaseDateStr.isEmpty()) {
                    window.controls.showWarning("版本号和发布日期不能为空!");
                    return;
                }

                try {
                    // 检查版本号是否已存在
                    if (versionDAO.isVersionNumberExists(projectId, versionNumber, versionId)) {
                        window.controls.showError("该项目下已存在相同版本号!");
                        return;
                    }

                    // 解析日期
                    java.time.LocalDate releaseDate = java.time.LocalDate.parse(releaseDateStr);

                    version.setVersionNumber(versionNumber);
                    version.setReleaseDate(releaseDate);
                    version.setDescription(description);

                    boolean success = versionDAO.updateVersion(version);
                    if (success) {
                        window.controls.showInfo("版本更新成功!");
                        dialog.dispose();
                        parentDialog.dispose();
                        showVersionManagementDialog(projectId, "");
                    } else {
                        window.controls.showError("更新失败!");
                    }
                } catch (java.time.format.DateTimeParseException ex) {
                    window.controls.showError("日期格式错误! 请使用 YYYY-MM-DD 格式");
                } catch (SQLException ex) {
                    window.controls.showError("更新失败: " + ex.getMessage());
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

        } catch (SQLException e) {
            window.controls.showError("加载版本信息失败: " + e.getMessage());
        }
    }

    private void showDeleteVersionDialog(JTable versionTable, JDialog parentDialog) {
        int selectedRow = versionTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要删除的版本!");
            return;
        }

        Long versionId = (Long) versionTable.getValueAt(selectedRow, 0);
        String versionNumber = (String) versionTable.getValueAt(selectedRow, 2);
        Long projectId = (Long) versionTable.getValueAt(selectedRow, 1);

        int result = JOptionPane.showConfirmDialog(parentDialog,
                "确定要删除版本吗？\n版本号: " + versionNumber + "\n此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                VersionDAO versionDAO = new VersionDAO();
                boolean success = versionDAO.deleteVersion(versionId);

                if (success) {
                    window.controls.showInfo("版本删除成功!");
                    parentDialog.dispose();
                    showVersionManagementDialog(projectId, "");
                } else {
                    window.controls.showError("删除失败!");
                }
            } catch (SQLException e) {
                window.controls.showError("删除失败: " + e.getMessage());
            }
        }
    }
}
