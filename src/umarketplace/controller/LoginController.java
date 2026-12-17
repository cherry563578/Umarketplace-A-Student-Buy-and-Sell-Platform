package umarketplace.controller;

import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import umarketplace.model.ItemsFileStore;
import umarketplace.model.User;
import umarketplace.model.UsersFileStore;
import umarketplace.view.HomepageView;
import umarketplace.view.LoginView;

public class LoginController {
    private final LoginView view;
    private final UsersFileStore userStore;

    public LoginController(LoginView view) {
        this(view, new UsersFileStore("data/users.txt"));
    }

    public LoginController(LoginView view, UsersFileStore userStore) {
        this.view = view;
        this.userStore = (userStore != null) ? userStore : new UsersFileStore("data/users.txt");

        final Component contentPane = this.view.getContentPane();
        if (contentPane instanceof JComponent) {
            ((JComponent) contentPane).setFocusable(true);
        }

        contentPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Component clicked = e.getComponent();
                if (!(clicked instanceof JTextField) && contentPane instanceof JComponent) {
                    contentPane.requestFocusInWindow();
                }
            }
        });

        this.view.loginButton.addActionListener(e -> handleLogin());
        this.view.createAccountButton.addActionListener(e -> handleCreateAccount());

        this.view.studentIdOrEmailField.addActionListener(e -> handleIdentifierEnter());
        this.view.passwordField.addActionListener(e -> handleLogin());

        this.view.studentIdOrEmailField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    e.consume();
                    view.passwordField.requestFocusInWindow();
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    e.consume();
                }
            }
        });

        this.view.passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_UP) {
                    e.consume();
                    view.studentIdOrEmailField.requestFocusInWindow();
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    e.consume();
                }
            }
        });
    }

    private void handleIdentifierEnter() {
        String identifier = view.getStudentIdOrEmailInput().trim();
        if (!identifier.isEmpty()) {
            view.passwordField.requestFocusInWindow();
        } else {
            handleLogin();
        }
    }

    private void handleLogin() {
        String identifier = view.getStudentIdOrEmailInput().trim();
        String password = view.getPasswordInput();

        if (identifier.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                view,
                "Please enter both your Student ID or Email and Password.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        User loggedInUser = userStore.authenticate(identifier, password);
        if (loggedInUser == null) {
            JOptionPane.showMessageDialog(
                view,
                "Invalid Student ID/Email or Password.",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        HomepageView homeView = new HomepageView();
        new HomepageController(homeView, new ItemsFileStore("data/listings.txt"), userStore, loggedInUser);
        homeView.setVisible(true);
        view.dispose();
    }

    private void handleCreateAccount() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField deptField = new JTextField();
        JTextField courseField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField fbField = new JTextField();
        JPasswordField passField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Student ID:"));
        panel.add(idField);
        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Department:"));
        panel.add(deptField);
        panel.add(new JLabel("Course:"));
        panel.add(courseField);
        panel.add(new JLabel("Email (institutional email):"));
        panel.add(emailField);
        panel.add(new JLabel("Phone Number:"));
        panel.add(phoneField);
        panel.add(new JLabel("Facebook Name:"));
        panel.add(fbField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);

        int result = JOptionPane.showConfirmDialog(
            view,
            panel,
            "Create New Account",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String email = emailField.getText().trim().toLowerCase();
        if (!User.isValidUmindanaoEmail(email)) {
            JOptionPane.showMessageDialog(
                view,
                "Only @umindanao.edu.ph email addresses are allowed to create an account.",
                "Invalid Email Domain",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        User newUser = new User(
            idField.getText().trim(),
            nameField.getText().trim(),
            deptField.getText().trim(),
            courseField.getText().trim(),
            email,
            phoneField.getText().trim(),
            fbField.getText().trim(),
            new String(passField.getPassword())
        );

        String error = userStore.registerUser(newUser);
        if (error != null) {
            JOptionPane.showMessageDialog(
                view,
                error,
                "Registration Error",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JOptionPane.showMessageDialog(
            view,
            "Account created! You can now log in with your @umindanao.edu.ph email or Student ID.",
            "Registration Successful",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}