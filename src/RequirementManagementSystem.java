// RequirementManagementSystem.java

import java.sql.SQLException;
import java.time.LocalDate;

public class RequirementManagementSystem {

    public static void main(String[] args) {
        try {
            // 初始化服务
            UserDAO userDAO = new UserDAO();
            ProjectDAO projectDAO = new ProjectDAO();
            RequirementService reqService = new RequirementService();

            System.out.println("=== 需求管理系统启动 ===\n");

            // 1. 创建测试用户
            System.out.println("1. 创建用户...");
            User user1 = new User("zhangsan", "张三", "zhangsan@company.com",
                    "hashed_password", "研发部");
            Long userId1 = userDAO.createUser(user1);

            User user2 = new User("lisi", "李四", "lisi@company.com",
                    "hashed_password", "产品部");
            Long userId2 = userDAO.createUser(user2);

            // 2. 创建测试项目
            System.out.println("2. 创建项目...");
            Project project = new Project("电商平台", "开发新一代电商平台",
                    LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31));
            Long projectId = projectDAO.createProject(project);

            // 3. 创建需求
            System.out.println("3. 创建需求...");
            Requirement req1 = new Requirement("REQ-2024-001", "用户登录功能",
                    "实现用户手机号登录、第三方登录功能", userId2, projectId);
            req1.setPriority(Requirement.Priority.HIGH);
            Long reqId1 = reqService.createRequirementWithAcquisition(req1, "客户需求", userId2);

            Requirement req2 = new Requirement("REQ-2024-002", "商品搜索功能",
                    "实现商品关键字搜索、分类筛选功能", userId2, projectId);
            req2.setSeverity(Requirement.Severity.CRITICAL);
            Long reqId2 = reqService.createRequirementWithAcquisition(req2, "市场调研", userId2);

            // 4. 确认需求
            System.out.println("4. 确认需求...");
            reqService.confirmRequirement(reqId1, userId1,
                    RequirementConfirmation.ConfirmationStatus.ACCEPTED, "需求合理，可以开发");

            // 5. 分配需求
            System.out.println("5. 分配需求...");
            reqService.assignRequirementToUser(reqId1, userId1);

            // 6. 显示统计信息
            System.out.println("6. 项目统计...");
            reqService.getProjectRequirementStats(projectId);

            // 7. 按状态显示需求
            reqService.displayRequirementsByStatus(Requirement.ReqStatus.NEW);
            reqService.displayRequirementsByStatus(Requirement.ReqStatus.CONFIRMED);

            // 8. 显示所有用户
            System.out.println("7. 所有用户列表:");
            userDAO.getAllUsers().forEach(System.out::println);

            System.out.println("\n=== 系统运行完成 ===");

        } catch (SQLException e) {
            System.err.println("数据库错误: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("系统错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}