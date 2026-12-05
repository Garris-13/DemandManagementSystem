import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class AcquisitionView {
    private final RequirementManagementGUI window;

    AcquisitionView(RequirementManagementGUI window) {
        this.window = window;
    }

    void showRequirementAcquisitionDialog(Long reqId) {
        // 使用RBAC权限检查
        if (!window.permissions.checkPermission("REQUIREMENT", "update_requirement")) {
            window.controls.showError("您没有权限管理需求获取记录!");
            return;
        }

        JDialog dialog = new JDialog(window.mainFrame, "需求获取记录管理", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(window.mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            RequirementAcquisitionDAO acquisitionDAO = new RequirementAcquisitionDAO();
            List<RequirementAcquisition> acquisitions = acquisitionDAO.getAcquisitionsByRequirementId(reqId);

            // 创建表格
            String[] columnNames = {"记录ID", "需求ID", "来源", "收集人", "收集时间", "备注"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable acquisitionTable = new JTable(model);

            // 填充数据
            for (RequirementAcquisition acquisition : acquisitions) {
                String collectorName = window.getUserName(acquisition.getCollectedBy());
                model.addRow(new Object[]{
                        acquisition.getAcqId(),
                        acquisition.getReqId(),
                        acquisition.getSource(),
                        collectorName,
                        acquisition.getCollectedDate().toString().substring(0, 16),
                        acquisition.getNotes()
                });
            }

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = window.controls.createPrimaryButton("添加获取记录");
            JButton editButton = window.controls.createPrimaryButton("编辑记录");
            JButton deleteButton = window.controls.createDangerButton("删除记录");
            JButton refreshButton = window.controls.createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddAcquisitionDialog(reqId, dialog));
            editButton.addActionListener(e -> showEditAcquisitionDialog(acquisitionTable, dialog));
            deleteButton.addActionListener(e -> showDeleteAcquisitionDialog(acquisitionTable, dialog));
            refreshButton.addActionListener(e -> refreshAcquisitionTable(reqId, model));

            toolbar.add(addButton);
            toolbar.add(editButton);
            toolbar.add(deleteButton);
            toolbar.add(refreshButton);

            dialog.add(toolbar, BorderLayout.NORTH);
            dialog.add(new JScrollPane(acquisitionTable), BorderLayout.CENTER);
            dialog.setVisible(true);

        } catch (SQLException e) {
            window.controls.showError("加载需求获取记录失败: " + e.getMessage());
        }

    }

    private void showAddAcquisitionDialog(Long reqId, JDialog parentDialog) {
        JDialog dialog = new JDialog(parentDialog, "添加需求获取记录", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(parentDialog);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField sourceField = new JTextField();
        JTextArea notesArea = new JTextArea(4, 20);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);

        formPanel.add(new JLabel("来源:*"));
        formPanel.add(sourceField);
        formPanel.add(new JLabel("备注:"));
        formPanel.add(new JScrollPane(notesArea));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = window.controls.createPrimaryButton("保存");
        JButton cancelButton = window.controls.createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String source = sourceField.getText().trim();
            String notes = notesArea.getText().trim();

            if (source.isEmpty()) {
                window.controls.showWarning("来源不能为空!");
                return;
            }

            try {
                RequirementAcquisition acquisition = new RequirementAcquisition(
                        reqId, source, window.currentUser.getUserId(), notes
                );

                RequirementAcquisitionDAO acquisitionDAO = new RequirementAcquisitionDAO();
                Long acqId = acquisitionDAO.createAcquisition(acquisition);

                if (acqId != null) {
                    window.controls.showInfo("需求获取记录添加成功!");
                    dialog.dispose();
                    parentDialog.dispose();
                    showRequirementAcquisitionDialog(reqId); // 重新打开刷新数据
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

    private void refreshAcquisitionTable(Long reqId, DefaultTableModel model) {
        try {
            model.setRowCount(0);
            RequirementAcquisitionDAO acquisitionDAO = new RequirementAcquisitionDAO();
            List<RequirementAcquisition> acquisitions = acquisitionDAO.getAcquisitionsByRequirementId(reqId);

            for (RequirementAcquisition acquisition : acquisitions) {
                String collectorName = window.getUserName(acquisition.getCollectedBy());
                model.addRow(new Object[]{
                        acquisition.getAcqId(),
                        acquisition.getReqId(),
                        acquisition.getSource(),
                        collectorName,
                        acquisition.getCollectedDate().toString().substring(0, 16),
                        acquisition.getNotes()
                });
            }
        } catch (SQLException e) {
            window.controls.showError("刷新获取记录失败: " + e.getMessage());
        }
    }

    private void showEditAcquisitionDialog(JTable acquisitionTable, JDialog parentDialog) {
        int selectedRow = acquisitionTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要编辑的获取记录!");
            return;
        }

        Long acqId = (Long) acquisitionTable.getValueAt(selectedRow, 0);
        Long reqId = (Long) acquisitionTable.getValueAt(selectedRow, 1);

        try {
            RequirementAcquisitionDAO acquisitionDAO = new RequirementAcquisitionDAO();
            RequirementAcquisition acquisition = acquisitionDAO.getAcquisitionById(acqId);

            if (acquisition == null) {
                window.controls.showError("未找到获取记录信息!");
                return;
            }

            JDialog dialog = new JDialog(parentDialog, "编辑需求获取记录", true);
            dialog.setSize(500, 400);
            dialog.setLocationRelativeTo(parentDialog);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField sourceField = new JTextField(acquisition.getSource());
            JTextArea notesArea = new JTextArea(acquisition.getNotes(), 4, 20);
            notesArea.setLineWrap(true);
            notesArea.setWrapStyleWord(true);

            formPanel.add(new JLabel("来源:*"));
            formPanel.add(sourceField);
            formPanel.add(new JLabel("备注:"));
            formPanel.add(new JScrollPane(notesArea));

            JPanel buttonPanel = new JPanel();
            JButton saveButton = window.controls.createPrimaryButton("保存");
            JButton cancelButton = window.controls.createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                String source = sourceField.getText().trim();
                String notes = notesArea.getText().trim();

                if (source.isEmpty()) {
                    window.controls.showWarning("来源不能为空!");
                    return;
                }

                try {
                    acquisition.setSource(source);
                    acquisition.setNotes(notes);

                    boolean success = acquisitionDAO.updateAcquisition(acquisition);
                    if (success) {
                        window.controls.showInfo("需求获取记录更新成功!");
                        dialog.dispose();
                        parentDialog.dispose();
                        showRequirementAcquisitionDialog(reqId);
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
            window.controls.showError("加载获取记录失败: " + e.getMessage());
        }
    }

    private void showDeleteAcquisitionDialog(JTable acquisitionTable, JDialog parentDialog) {
        int selectedRow = acquisitionTable.getSelectedRow();
        if (selectedRow == -1) {
            window.controls.showWarning("请先选择要删除的获取记录!");
            return;
        }

        Long acqId = (Long) acquisitionTable.getValueAt(selectedRow, 0);
        Long reqId = (Long) acquisitionTable.getValueAt(selectedRow, 1);
        String source = (String) acquisitionTable.getValueAt(selectedRow, 2);

        // 确认删除对话框
        int result = JOptionPane.showConfirmDialog(parentDialog,
                "确定要删除获取记录吗？\n来源: " + source + "\n此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                RequirementAcquisitionDAO acquisitionDAO = new RequirementAcquisitionDAO();
                boolean success = acquisitionDAO.deleteAcquisition(acqId);

                if (success) {
                    window.controls.showInfo("获取记录删除成功!");
                    parentDialog.dispose();
                    showRequirementAcquisitionDialog(reqId);
                } else {
                    window.controls.showError("删除失败!");
                }
            } catch (SQLException e) {
                window.controls.showError("删除失败: " + e.getMessage());
            }
        }
    }
}
