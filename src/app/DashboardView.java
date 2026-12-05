import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

final class DashboardView {
    private final RequirementManagementGUI window;

    private JLabel userCountLabel;
    private JLabel projectCountLabel;
    private JLabel requirementCountLabel;
    private JLabel myConfirmedCountLabel;
    private JLabel newCountLabel;
    private JLabel inProgressCountLabel;
    private JLabel completedCountLabel;
    private JLabel confirmedCountLabel;

    DashboardView(RequirementManagementGUI window) {
        this.window = window;
    }

    JPanel createDashboardPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("欢迎使用需求管理系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        panel.add(titleLabel, BorderLayout.NORTH);

        // 用户信息面板
        JPanel userInfoPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        userInfoPanel.setBorder(BorderFactory.createTitledBorder("用户信息"));

        userInfoPanel.add(new JLabel("姓名: " + window.currentUser.getFullName()));
        userInfoPanel.add(new JLabel("用户名: " + window.currentUser.getUsername()));
        userInfoPanel.add(new JLabel("部门: " + window.currentUser.getDepartment()));
        userInfoPanel.add(new JLabel("角色: " + window.currentUser.getRole().getRoleName()));
        userInfoPanel.add(new JLabel("用户ID: " + window.currentUser.getUserId()));
        userInfoPanel.add(new JLabel("权限: " + getPermissionSummary()));

        // 统计信息
        JPanel statsPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("系统统计"));

        try {
            List<User> users = window.userDAO.getAllUsers();
            List<Project> projects = window.projectDAO.getAllProjects();

            // 根据角色显示不同的需求统计
            int totalRequirements = 0;
            int myConfirmedRequirements = 0;

            if (window.currentUser.getRole().getRoleName().equals("需求开发人员")) {
                // 需求开发人员：只统计分配给自己的已确认需求
                List<Requirement> myReqs = window.requirementDAO.getConfirmedRequirementsByAssignee(window.currentUser.getUserId());
                totalRequirements = myReqs.size();
                myConfirmedRequirements = totalRequirements;
            } else {
                // 其他角色：显示全部统计
                List<Requirement> requirements = window.requirementDAO.getAllRequirements();
                totalRequirements = requirements.size();

                // 需求开发人员相关的统计
                List<Requirement> myReqs = window.requirementDAO.getConfirmedRequirementsByAssignee(window.currentUser.getUserId());
                myConfirmedRequirements = myReqs.size();
            }
            userCountLabel = new JLabel("总用户数: " + users.size());
            statsPanel.add(userCountLabel);
            projectCountLabel = new JLabel("总项目数: " + projects.size());
            statsPanel.add(projectCountLabel);
            requirementCountLabel = new JLabel("总需求数: " + totalRequirements);
            statsPanel.add(requirementCountLabel);
            //statsPanel.add(new JLabel("总用户数: " + users.size()));
            //statsPanel.add(new JLabel("总项目数: " + projects.size()));
            //statsPanel.add(new JLabel("总需求数: " + totalRequirements));

            if (window.currentUser.getRole().getRoleName().equals("需求开发人员")) {
                myConfirmedCountLabel = new JLabel("我的已确认需求: " + myConfirmedRequirements);
                statsPanel.add(myConfirmedCountLabel);
                //statsPanel.add(new JLabel("我的已确认需求: " + myConfirmedRequirements));
                statsPanel.add(new JLabel(""));
                statsPanel.add(new JLabel(""));
            } else {
                // 需求状态统计（仅管理员和需求管理人员显示）
                List<Requirement> requirements = window.requirementDAO.getAllRequirements();
                long newReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.NEW).count();
                long inProgressReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.IN_DEV).count();
                long doneReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.DONE).count();
                long confirmedReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.CONFIRMED).count();

                newCountLabel = new JLabel("新需求: " + newReqs);
                statsPanel.add(newCountLabel);
                inProgressCountLabel = new JLabel("进行中: " + inProgressReqs);
                statsPanel.add(inProgressCountLabel);
                completedCountLabel = new JLabel("已完成: " + doneReqs);
                statsPanel.add(completedCountLabel);
                confirmedCountLabel = new JLabel("已确认: " + confirmedReqs);
                statsPanel.add(confirmedCountLabel);
                //statsPanel.add(new JLabel("新需求: " + newReqs));
                //statsPanel.add(new JLabel("进行中: " + inProgressReqs));
                //statsPanel.add(new JLabel("已完成: " + doneReqs));
                //statsPanel.add(new JLabel("已确认: " + confirmedReqs));
            }

        } catch (SQLException e) {
            statsPanel.add(new JLabel("统计信息加载失败"));
        }

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.add(userInfoPanel);
        centerPanel.add(statsPanel);

        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    void updateBaseInfo()
    {
        try {
            List<User> users = window.userDAO.getAllUsers();
            List<Project> projects = window.projectDAO.getAllProjects();

            // 根据角色显示不同的需求统计
            int totalRequirements = 0;
            int myConfirmedRequirements = 0;

            if (window.currentUser.getRole().getRoleName().equals("需求开发人员")) {
                // 需求开发人员：只统计分配给自己的已确认需求
                List<Requirement> myReqs = window.requirementDAO.getConfirmedRequirementsByAssignee(window.currentUser.getUserId());
                totalRequirements = myReqs.size();
                myConfirmedRequirements = totalRequirements;
            } else {
                // 其他角色：显示全部统计
                List<Requirement> requirements = window.requirementDAO.getAllRequirements();
                totalRequirements = requirements.size();

                // 需求开发人员相关的统计
                List<Requirement> myReqs = window.requirementDAO.getConfirmedRequirementsByAssignee(window.currentUser.getUserId());
                myConfirmedRequirements = myReqs.size();
            }
            userCountLabel.setText("总用户数: " + users.size());
            projectCountLabel.setText("总项目数: " + projects.size());
            requirementCountLabel.setText("总需求数: " + totalRequirements);

            if (window.currentUser.getRole().getRoleName().equals("需求开发人员")) {
                myConfirmedCountLabel.setText("我的已确认需求: " + myConfirmedRequirements);
            } else {
                // 需求状态统计（仅管理员和需求管理人员显示）
                List<Requirement> requirements = window.requirementDAO.getAllRequirements();
                long newReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.NEW).count();
                long inProgressReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.IN_DEV).count();
                long doneReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.DONE).count();
                long confirmedReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.CONFIRMED).count();

                newCountLabel.setText("新需求: " + newReqs);
                inProgressCountLabel.setText("进行中: " + inProgressReqs);
                completedCountLabel.setText("已完成: " + doneReqs);
                confirmedCountLabel.setText("已确认: " + confirmedReqs);
            }

        } catch (SQLException e) {
            System.out.println("统计信息加载失败");
        }

    }

    String getPermissionSummary() {
        StringBuilder sb = new StringBuilder();
        if (window.permissions.canManageUsers) sb.append("用户管理 ");
        if (window.permissions.canManageProjects) sb.append("项目管理 ");
        if (window.permissions.canManageRequirements) sb.append("需求管理 ");
        if (window.permissions.canConfirmRequirements) sb.append("需求确认");

        if (sb.toString().isEmpty()) {
            return "只读权限（只能查看分配给自己的已确认需求）";
        }
        return sb.toString();
    }
}
