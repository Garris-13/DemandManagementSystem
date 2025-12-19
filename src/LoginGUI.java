import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;//
//无注册界面的登录
public class LoginGUI {
    private JFrame loginFrame;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginGUI() {
        initialize();
    }

    private void initialize() {
        // 设置外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 创建登录窗口
        loginFrame = new JFrame("需求管理系统 - 登录");
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(400, 300);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setResizable(false);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题
        JLabel titleLabel = new JLabel("需求管理系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 100, 200));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // 登录表单面板
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        JLabel userLabel = new JLabel("用户名:");
        userLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        usernameField = new JTextField();

        JLabel passLabel = new JLabel("密码:");
        passLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("登录");
        JButton cancelButton = new JButton("取消");

        // 设置按钮样式
        loginButton.setBackground(new Color(0, 120, 215));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("微软雅黑", Font.BOLD, 14));

        // 添加组件到表单
        formPanel.add(userLabel);
        formPanel.add(usernameField);
        formPanel.add(passLabel);
        formPanel.add(passwordField);
        formPanel.add(loginButton);
        formPanel.add(cancelButton);

        // 按钮事件处理
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });

        cancelButton.addActionListener(e -> {
            System.exit(0);
        });

        // 回车键登录
        passwordField.addActionListener(e -> performLogin());

        // 组装界面
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 版本信息
        JLabel versionLabel = new JLabel("版本 1.0.0", JLabel.CENTER);
        versionLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        versionLabel.setForeground(Color.GRAY);
        mainPanel.add(versionLabel, BorderLayout.SOUTH);

        loginFrame.add(mainPanel);
        loginFrame.setVisible(true);
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(loginFrame, "用户名和密码不能为空!", "警告", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // 验证用户登录
            User user = authenticateUser(username, password);

            if (user != null) {
                // 登录成功，打开主界面
                loginFrame.dispose();
                openMainGUI(user);
            } else {
                JOptionPane.showMessageDialog(loginFrame, "用户名或密码错误!", "登录失败", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(loginFrame, "登录失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private User authenticateUser(String username, String password) {
        // 简化认证逻辑
        try {
            UserDAO userDAO = new UserDAO();
            List<User> users = userDAO.getAllUsers();

            for (User user : users) {
                if (user.getUsername().equals(username)) {
                    // 简化密码验证
                    if (user.getPasswordHash().equals(password)) {
                        // 设置用户角色
                        setUserRole(user);
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void setUserRole(User user) {
        // 简化角色分配逻辑
        Role role = new Role();
        if (user.getUsername().equals("admin")) {
            role.setRoleId(1L);
            role.setRoleName("系统管理员");
            role.setDescription("拥有系统所有权限");
        } else if (user.getUsername().startsWith("manager")) {
            role.setRoleId(2L);
            role.setRoleName("需求管理人员");
            role.setDescription("管理需求相关功能");
        } else {
            role.setRoleId(3L);
            role.setRoleName("需求开发人员");
            role.setDescription("查看需求信息");
        }
        user.setRole(role);
    }

    private void openMainGUI(User user) {
        try {
            // 直接创建主界面，不使用SwingUtilities.invokeLater
            new RequirementManagementGUI(user);
        } catch (Exception e) {
            // 修复JOptionPane调用语法
            JOptionPane.showMessageDialog(
                    null,
                    "打开主界面失败: " + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        // 直接创建登录界面
        new LoginGUI();
    }
}