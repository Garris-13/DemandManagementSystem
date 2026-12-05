import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.*;

final class PermissionChecks {
    private final RequirementManagementGUI window;
    boolean canManageUsers = false;
    boolean canManageProjects = false;
    boolean canManageRequirements = false;
    boolean canConfirmRequirements = false;

    PermissionChecks(RequirementManagementGUI window) {
        this.window = window;
    }

    boolean checkPermission(String module, String operation) {
        try {
            return window.rbacService.hasPermission(window.currentUser.getUserId(), module, operation);
        } catch (SQLException e) {
            System.err.println("权限检查失败: " + e.getMessage());
            return false;
        }
    }

    private String applyDataScopeFilter(String baseSql, String module) {
        try {
            return window.rbacService.applyDataScope(baseSql, module, window.currentUser.getUserId());
        } catch (SQLException e) {
            System.err.println("数据范围过滤失败: " + e.getMessage());
            return baseSql;
        }
    }

    private void resetPermissions() {
        canManageUsers = false;
        canManageProjects = false;
        canManageRequirements = false;
        canConfirmRequirements = false;
    }

    private void setDefaultPermissions() {
        canManageUsers = false;
        canManageProjects = false;
        canManageRequirements = false;
        canConfirmRequirements = false;
    }

    private void printPermissionStatus() {
        System.out.println("最终权限状态:");
        System.out.println("  - 用户管理: " + canManageUsers);
        System.out.println("  - 项目管理: " + canManageProjects);
        System.out.println("  - 需求管理: " + canManageRequirements);
        System.out.println("  - 需求确认: " + canConfirmRequirements);
    }

    void printPermissionSummary() {
        System.out.println("\n🔐 === 用户权限摘要 ===");
        System.out.println("用户: " + window.currentUser.getFullName() + " (" + window.currentUser.getUsername() + ")");
        System.out.println("角色: " + window.currentUser.getRole().getRoleName());

        try {
            // 检查主要模块权限
            String[] modules = {"REQUIREMENT", "USER", "PROJECT", "SYSTEM"};
            String[] operations = {"view", "create", "update", "delete", "confirm"};

            for (String module : modules) {
                System.out.println("\n" + module + "模块权限:");
                for (String operation : operations) {
                    String permissionName = module.toLowerCase() + "_" + operation;
                    boolean hasPermission = checkPermission(module, permissionName);
                    System.out.println("  - " + operation + ": " + (hasPermission ? "✅" : "❌"));
                }
            }

            // 检查数据范围
            String reqScope = window.rbacService.getDataScope(window.currentUser.getUserId(), "REQUIREMENT");
            String userScope = window.rbacService.getDataScope(window.currentUser.getUserId(), "USER");
            String projectScope = window.rbacService.getDataScope(window.currentUser.getUserId(), "PROJECT");

            System.out.println("\n数据范围:");
            System.out.println("  - 需求数据: " + reqScope);
            System.out.println("  - 用户数据: " + userScope);
            System.out.println("  - 项目数据: " + projectScope);

        } catch (SQLException e) {
            System.err.println("权限摘要生成失败: " + e.getMessage());
        }

        System.out.println("==========================================\n");
    }

    void setUserPermissions() {
        // 重置所有权限
        resetPermissions();

        // 使用RBAC检查各个权限
        canManageUsers = checkPermission("USER", "create_user") ||
                checkPermission("USER", "update_user") ||
                checkPermission("USER", "delete_user");

        canManageProjects = checkPermission("PROJECT", "create_project") ||
                checkPermission("PROJECT", "update_project") ||
                checkPermission("PROJECT", "delete_project");

        canManageRequirements = checkPermission("REQUIREMENT", "create_requirement") ||
                checkPermission("REQUIREMENT", "update_requirement") ||
                checkPermission("REQUIREMENT", "delete_requirement");

        canConfirmRequirements = checkPermission("REQUIREMENT", "confirm_requirement");

        System.out.println("🔑 RBAC权限设置完成:");
        System.out.println("  - 用户管理: " + canManageUsers);
        System.out.println("  - 项目管理: " + canManageProjects);
        System.out.println("  - 需求管理: " + canManageRequirements);
        System.out.println("  - 需求确认: " + canConfirmRequirements);

    }

    private boolean canManagePermissions() {
        return checkPermission("SYSTEM", "manage_permissions");
    }
}
