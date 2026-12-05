// RequirementService.java

import java.sql.SQLException;
import java.util.List;

public class RequirementService {
    private RequirementDAO requirementDAO;
    private UserDAO userDAO;
    private ProjectDAO projectDAO;

    public RequirementService() {
        this.requirementDAO = new RequirementDAO();
        this.userDAO = new UserDAO();
        this.projectDAO = new ProjectDAO();
    }

    public Long createRequirementWithAcquisition(Requirement requirement, String source, Long collectedBy)
            throws SQLException {
        User collector = userDAO.getUserById(collectedBy);
        if (collector == null) {
            throw new IllegalArgumentException("收集人不存在");
        }

        Project project = projectDAO.getProjectById(requirement.getProjectId());
        if (project == null) {
            throw new IllegalArgumentException("项目不存在");
        }

        Long reqId = requirementDAO.createRequirement(requirement);
        recordRequirementAcquisition(reqId, source, collectedBy);

        System.out.println("需求创建成功: " + requirement.getReqCode());
        return reqId;
    }

    public boolean confirmRequirement(Long reqId, Long confirmedBy,
                                      RequirementConfirmation.ConfirmationStatus status, String comments)
            throws SQLException {
        Requirement req = requirementDAO.getRequirementById(reqId);
        if (req == null) {
            throw new IllegalArgumentException("需求不存在");
        }

        User confirmer = userDAO.getUserById(confirmedBy);
        if (confirmer == null) {
            throw new IllegalArgumentException("确认人不存在");
        }

        if (status == RequirementConfirmation.ConfirmationStatus.ACCEPTED) {
            requirementDAO.updateRequirementStatus(reqId, Requirement.ReqStatus.CONFIRMED);
        } else if (status == RequirementConfirmation.ConfirmationStatus.REJECTED) {
            requirementDAO.updateRequirementStatus(reqId, Requirement.ReqStatus.CANCELLED);
        }

        recordRequirementConfirmation(reqId, confirmedBy, status, comments);
        System.out.println("需求确认完成: " + req.getReqCode() + " - " + status);
        return true;
    }

    public boolean assignRequirementToUser(Long reqId, Long assignedTo) throws SQLException {
        Requirement req = requirementDAO.getRequirementById(reqId);
        if (req == null) {
            throw new IllegalArgumentException("需求不存在");
        }

        User assignee = userDAO.getUserById(assignedTo);
        if (assignee == null) {
            throw new IllegalArgumentException("分配人不存在");
        }

        boolean success = requirementDAO.assignRequirement(reqId, assignedTo);
        if (success) {
            System.out.println("需求分配成功: " + req.getReqCode() + " -> " + assignee.getFullName());
        }
        return success;
    }

    public void getProjectRequirementStats(Long projectId) throws SQLException {
        List<Requirement> requirements = requirementDAO.getRequirementsByProject(projectId);

        long total = requirements.size();
        long completed = requirements.stream()
                .filter(r -> r.getStatus() == Requirement.ReqStatus.DONE)
                .count();
        long highPriority = requirements.stream()
                .filter(r -> r.getPriority() == Requirement.Priority.HIGH)
                .count();
        long inProgress = requirements.stream()
                .filter(r -> r.getStatus() == Requirement.ReqStatus.IN_DEV)
                .count();

        System.out.println("=== 项目需求统计 ===");
        System.out.printf("总需求数: %d\n", total);
        System.out.printf("已完成: %d\n", completed);
        System.out.printf("进行中: %d\n", inProgress);
        System.out.printf("高优先级: %d\n", highPriority);
        if (total > 0) {
            System.out.printf("完成进度: %.1f%%\n", (completed * 100.0 / total));
        }
    }

    public void displayRequirementsByStatus(Requirement.ReqStatus status) throws SQLException {
        List<Requirement> requirements = requirementDAO.getRequirementsByStatus(status);

        System.out.println("=== " + status + "状态的需求 ===");
        if (requirements.isEmpty()) {
            System.out.println("暂无需求");
            return;
        }

        for (Requirement req : requirements) {
            System.out.printf("- %s: %s (优先级: %s)\n",
                    req.getReqCode(), req.getTitle(), req.getPriority());
        }
    }

    private void recordRequirementAcquisition(Long reqId, String source, Long collectedBy) {
        System.out.printf("记录需求获取: 需求ID=%d, 来源=%s, 收集人ID=%d%n", reqId, source, collectedBy);
    }

    private void recordRequirementConfirmation(Long reqId, Long confirmedBy,
                                               RequirementConfirmation.ConfirmationStatus status, String comments) {
        System.out.printf("记录需求确认: 需求ID=%d, 确认人ID=%d, 状态=%s, 意见=%s%n",
                reqId, confirmedBy, status, comments);
    }
}