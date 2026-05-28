package view;

import dao.CustomerDAO;
import model.Customer;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerPanel extends JPanel {
    private static final String[] COLUMNS = {"顧客編號", "姓名", "電話"};

    private final MainFrame frame;
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final JTextField idField = new JTextField(5);
    private final JTextField nameField = new JTextField(10);
    private final JTextField phoneField = new JTextField(12);
    private final JTextField keywordField = new JTextField(12);

    public CustomerPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new FlowLayout(FlowLayout.LEFT));
        add(new JLabel("編號"));
        add(idField);
        add(new JLabel("姓名"));
        add(nameField);
        add(new JLabel("電話"));
        add(phoneField);
        add(new JLabel("查詢"));
        add(keywordField);
        add(button("全部", this::loadAll));
        add(button("搜尋", this::search));
        add(button("新增", this::insert));
        add(button("修改", this::update));
        add(button("刪除", this::delete));
        loadAll();
    }

    private void loadAll() {
        try {
            showCustomers(customerDAO.findAll());
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void search() {
        try {
            showCustomers(customerDAO.search(keywordField.getText().trim()));
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void insert() {
        try {
            customerDAO.insert(new Customer(0, nameField.getText().trim(), phoneField.getText().trim()));
            loadAll();
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void update() {
        try {
            customerDAO.update(new Customer(
                    Integer.parseInt(idField.getText().trim()),
                    nameField.getText().trim(),
                    phoneField.getText().trim()
            ));
            loadAll();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void delete() {
        try {
            customerDAO.delete(Integer.parseInt(idField.getText().trim()));
            loadAll();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void showCustomers(List<Customer> customers) {
        List<Object[]> rows = new ArrayList<>();
        for (Customer customer : customers) {
            rows.add(new Object[]{
                    customer.getCustomerId(),
                    customer.getName(),
                    customer.getPhone()
            });
        }
        frame.showRows(COLUMNS, rows);
    }

    private JButton button(String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(event -> action.run());
        return button;
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "錯誤", JOptionPane.ERROR_MESSAGE);
    }
}
