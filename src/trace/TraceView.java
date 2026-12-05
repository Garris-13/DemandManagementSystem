import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class TraceView {
    private final RequirementManagementGUI window;

    TraceView(RequirementManagementGUI window) {
        this.window = window;
    }

    void showRequirementTraceDialog(Long reqId) {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("REQUIREMENT", "update_requirement")) {
            window.controls.showError("您没有权限管理需求追踪记录!");
            return;
        }

        JDialog dialog = new JDialog(window.mainFrame, "需求追踪记录管理", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            RequirementTraceDAO traceDAO = new RequirementTraceDAO();
            List<RequirementTrace> traces = traceDAO.getTracesByRequirementId(reqId);

            // 创建表格
            String[] columnNames = {"记录ID", "需求ID", "关联工件", "工件类型", "关联人", "关联时间"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable traceTable = new JTable(model);

            // 填充数据
            for (RequirementTrace trace : traces) {
                String linkerName = window.getUserName(trace.getLinkedBy());
                model.addRow(new Object[]{
                        trace.getTraceId(),
                        trace.getReqId(),
                        trace.getRelatedArtifact(),
                        trace.getArtifactType().toString(),
                        linkerName,
                        trace.getLinkedAt().toString().substring(0, 16)
                });
            }

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = window.controls.createPrimaryButton("添加追踪记录");
            JButton editButton = window.controls.createPrimaryButton("编辑记录");
            JButton deleteButton = window.controls.createDangerButton("删除记录");
            JButton refreshButton = window.controls.createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddTraceDialog(reqId, dialog));
            editButton.addActionListener(e -> showEditTraceDialog(traceTable, dialog));
            deleteButton.addActionListener(e -> showDeleteTraceDialog(traceTable, dialog));
            refreshButton.addActionListener(e -> refreshTraceTable(reqId, model));

            toolbar.add(addButton);
            toolbar.add(editButton);
            toolbar.add(deleteButton);
            toolbar.add(refreshButton);

            dialog.add(toolbar, BorderLayout.NORTH);
            dialog.add(new JScrollPane(traceTable), BorderLayout.CENTER);
            dialog.setVisible(true);

        } catch (SQLException e) {
            window.controls.showError("加载需求追踪记录失败: " + e.getMessage());
        }

    }

    private void showAddTraceDialog(Long reqId, JDialog parentDialog) {
        JDialog dialog = new JDialog(parentDialog, "添加需求追踪记录", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(parentDialog);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField artifactField = new JTextField();
        JComboBox<RequirementTrace.ArtifactType> typeCombo =
                new JComboBox<>(RequirementTrace.ArtifactType.values());

        formPanel.add(new JLabel("关联工件:*"));
        formPanel.add(artifactField);
        formPanel.add(new JLabel("工件类型:*"));
        formPanel.add(typeCombo);

        JPanel buttonPanel = new JPanel();
        JButton saveButton = window.controls.createPrimaryButton("保存");
        JButton cancelButton = window.controls.createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String artifact = artifactField.getText().trim();
            RequirementTrace.ArtifactType artifactType =
                    (RequirementTrace.ArtifactType) typeCombo.getSelectedItem();

            if (artifact.isEmpty()) {
                window.controls.showWarning("关联工件不能为空!");
                return;
            }

            try {
                RequirementTrace trace = new RequirementTrace(
                        reqId, artifact, artifactType, window.currentUser.getUserId()
                );

                RequirementTraceDAO traceDAO = new RequirementTraceDAO();
                Long traceId = traceDAO.createTrace(trace);

                if (traceId != null) {
                    window.controls.showInfo("需求追踪记录添加成功!");
                    dialog.dispose();
                    parentDialog.dispose();
                    showRequirementTraceDialog(reqId); // 重新打开刷新数据
                }
            } catch (SQLException ex) {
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

    private void refreshTraceTable(Long reqId, DefaultTableModel model) {
        try {
            model.setRowCount(0);
            RequirementTraceDAO traceDAO = new RequirementTraceDAO();
            List<RequirementTrace> traces = traceDAO.getTracesByRequirementId(reqId);

            for (RequirementTrace trace : traces) {
                String linkerName = window.getUserName(trace.getLinkedBy());
                model.addRow(new Object[]{
                        trace.getTraceId(),
                        trace.getReqId(),
                        trace.getRelatedArtifact(),
                        trace.getArtifactType().toString(),
                        linkerName,
                        trace.getLinkedAt().toString().substring(0, 16)
                });
            }
        } catch (SQLException e) {
            window.controls.showError("刷新追踪记录失败: " + e.getMessage());
        }
    }

    private void showEditTraceDialog(JTable traceTable, JDialog parentDialog) {
        int selectedRow = traceTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要编辑的追踪记录!");
            return;
        }

        Long traceId = (Long) traceTable.getValueAt(selectedRow, 0);
        Long reqId = (Long) traceTable.getValueAt(selectedRow, 1);

        try {
            RequirementTraceDAO traceDAO = new RequirementTraceDAO();
            RequirementTrace trace = traceDAO.getTraceById(traceId);

            if (trace == null) {
                window.controls.showError("未找到追踪记录信息!");
                return;
            }

            JDialog dialog = new JDialog(parentDialog, "编辑需求追踪记录", true);
            dialog.setSize(500, 400);
            dialog.setLocationRelativeTo(parentDialog);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField artifactField = new JTextField(trace.getRelatedArtifact());
            JComboBox<RequirementTrace.ArtifactType> typeCombo =
                    new JComboBox<>(RequirementTrace.ArtifactType.values());
            typeCombo.setSelectedItem(trace.getArtifactType());

            formPanel.add(new JLabel("关联工件:*"));
            formPanel.add(artifactField);
            formPanel.add(new JLabel("工件类型:*"));
            formPanel.add(typeCombo);

            JPanel buttonPanel = new JPanel();
            JButton saveButton = window.controls.createPrimaryButton("保存");
            JButton cancelButton = window.controls.createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                String artifact = artifactField.getText().trim();
                RequirementTrace.ArtifactType artifactType =
                        (RequirementTrace.ArtifactType) typeCombo.getSelectedItem();

                if (artifact.isEmpty()) {
                    window.controls.showWarning("关联工件不能为空!");
                    return;
                }

                try {
                    trace.setRelatedArtifact(artifact);
                    trace.setArtifactType(artifactType);

                    boolean success = traceDAO.updateTrace(trace);
                    if (success) {
                        window.controls.showInfo("需求追踪记录更新成功!");
                        dialog.dispose();
                        parentDialog.dispose();
                        showRequirementTraceDialog(reqId);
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
            window.controls.showError("加载追踪记录失败: " + e.getMessage());
        }
    }

    private void showDeleteTraceDialog(JTable traceTable, JDialog parentDialog) {
        int selectedRow = traceTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要删除的追踪记录!");
            return;
        }

        Long traceId = (Long) traceTable.getValueAt(selectedRow, 0);
        Long reqId = (Long) traceTable.getValueAt(selectedRow, 1);
        String artifact = (String) traceTable.getValueAt(selectedRow, 2);
        String artifactType = (String) traceTable.getValueAt(selectedRow, 3);

        // 确认删除对话框
        int result = JOptionPane.showConfirmDialog(parentDialog,
                "确定要删除追踪记录吗？\n工件: " + artifact + "\n类型: " + artifactType + "\n此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                RequirementTraceDAO traceDAO = new RequirementTraceDAO();
                boolean success = traceDAO.deleteTrace(traceId);

                if (success) {
                    window.controls.showInfo("追踪记录删除成功!");
                    parentDialog.dispose();
                    showRequirementTraceDialog(reqId);
                } else {
                    window.controls.showError("删除失败!");
                }
            } catch (SQLException e) {
                window.controls.showError("删除失败: " + e.getMessage());
            }
        }
    }
}
