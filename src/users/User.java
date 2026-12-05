import java.time.LocalDateTime;

public class User {
    private Long userId;
    private String username;
    private String fullName;
    private String email;
    private String passwordHash;
    private String department;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    public enum UserStatus {
        ACTIVE, DISABLED
    }
    // 在User.java中添加
    private Role role;
    private Long roleId;

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }

    public User() {}

    public User(String username, String fullName, String email, String passwordHash, String department) {
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.department = department;
        this.status = UserStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
    }

    // Getter和Setter方法
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    @Override
    public String toString() {
        return String.format("User{userId=%d, username='%s', fullName='%s', email='%s', department='%s'}",
                userId, username, fullName, email, department);
    }
}