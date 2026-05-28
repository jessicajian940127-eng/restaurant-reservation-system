package view;

import dao.CustomerDAO;
import dao.PaymentDAO;
import dao.ReservationDAO;
import dao.RestaurantTableDAO;
import model.Customer;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;
import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class QueryPanel extends JPanel {
    private final MainFrame frame;
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RestaurantTableDAO tableDAO = new RestaurantTableDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final JTextField dateField = new JTextField("2026-05-29", 9);
    private final JTextField startField = new JTextField("19:00:00", 7);
    private final JTextField endField = new JTextField("20:00:00", 7);
    private final JTextField peopleField = new JTextField("4", 4);
    private final JTextField keywordField = new JTextField("王", 8);

    public QueryPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new FlowLayout(FlowLayout.LEFT));
        add(new JLabel("日期"));
        add(dateField);
        add(new JLabel("開始"));
        add(startField);
        add(new JLabel("結束"));
        add(endField);
        add(new JLabel("人數"));
        add(peopleField);
        add(new JLabel("顧客"));
        add(keywordField);
        add(button("1顧客", this::queryCustomers));
        add(button("2空桌", this::queryEmptyTables));
        add(button("3今日訂位", this::queryToday));
        add(button("4指定日期", this::queryByDate));
        add(button("5顧客訂位", this::queryCustomerReservations));
        add(button("6未付款", this::queryUnpaid));
        add(button("7時段空桌", this::queryAvailableTables));
        queryCustomers();
    }

    private void queryCustomers() {
        try {
            List<Object[]> rows = new ArrayList<>();
            for (Customer customer : customerDAO.findAll()) {
                rows.add(new Object[]{
                        customer.getCustomerId(),
                        customer.getName(),
                        customer.getPhone()
                });
            }
            frame.showRows(new String[]{"顧客編號", "姓名", "電話"}, rows);
        } catch (Exception e) {
            showError(e);
        }
    }

    private void queryEmptyTables() {
        try {
            frame.showRows(new String[]{"餐桌編號", "桌型", "容量", "狀態"}, tableDAO.findEmptyTables());
        } catch (Exception e) {
            showError(e);
        }
    }

    private void queryToday() {
        try {
            frame.showRows(reservationColumns(), reservationDAO.findToday());
        } catch (Exception e) {
            showError(e);
        }
    }

    private void queryByDate() {
        try {
            frame.showRows(reservationColumns(),
                    reservationDAO.findByDate(Date.valueOf(dateField.getText().trim())));
        } catch (Exception e) {
            showError(e);
        }
    }

    private void queryCustomerReservations() {
        try {
            frame.showRows(reservationColumns(),
                    reservationDAO.findByCustomerKeyword(keywordField.getText().trim()));
        } catch (Exception e) {
            showError(e);
        }
    }

    private void queryUnpaid() {
        try {
            frame.showRows(
                    new String[]{"訂位編號", "姓名", "電話", "日期", "開始", "結束", "金額", "付款狀態"},
                    paymentDAO.findUnpaidReservations()
            );
        } catch (Exception e) {
            showError(e);
        }
    }

    private void queryAvailableTables() {
        try {
            frame.showRows(
                    new String[]{"餐桌編號", "桌型", "容量", "狀態"},
                    tableDAO.findAvailableTables(
                            Date.valueOf(dateField.getText().trim()),
                            Time.valueOf(startField.getText().trim()),
                            Time.valueOf(endField.getText().trim()),
                            Integer.parseInt(peopleField.getText().trim())
                    )
            );
        } catch (Exception e) {
            showError(e);
        }
    }

    private String[] reservationColumns() {
        return new String[]{"訂位編號", "姓名", "電話", "餐桌", "日期", "開始", "結束", "人數", "狀態"};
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
