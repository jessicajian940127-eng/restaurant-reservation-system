package view;

import dao.ReservationDAO;
import model.Reservation;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;
import java.sql.Date;
import java.sql.Time;

public class ReservationPanel extends JPanel {
    private static final String[] COLUMNS = {
            "訂位編號", "姓名", "電話", "餐桌", "日期", "開始", "結束", "人數", "狀態"
    };

    private final MainFrame frame;
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final JTextField reservationIdField = new JTextField(5);
    private final JTextField customerIdField = new JTextField(5);
    private final JTextField tableIdField = new JTextField(5);
    private final JTextField dateField = new JTextField("2026-05-29", 9);
    private final JTextField startField = new JTextField("19:00:00", 7);
    private final JTextField endField = new JTextField("20:00:00", 7);
    private final JTextField peopleField = new JTextField("4", 4);

    public ReservationPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new FlowLayout(FlowLayout.LEFT));
        add(new JLabel("訂位ID"));
        add(reservationIdField);
        add(new JLabel("顧客ID"));
        add(customerIdField);
        add(new JLabel("餐桌ID"));
        add(tableIdField);
        add(new JLabel("日期"));
        add(dateField);
        add(new JLabel("開始"));
        add(startField);
        add(new JLabel("結束"));
        add(endField);
        add(new JLabel("人數"));
        add(peopleField);
        add(button("今日訂位", this::loadToday));
        add(button("指定日期", this::loadByDate));
        add(button("新增訂位", this::insert));
        add(button("取消訂位", this::cancel));
        add(button("已報到", () -> updateStatus("已報到")));
        add(button("已完成", () -> updateStatus("已完成")));
        loadToday();
    }

    private void loadToday() {
        try {
            frame.showRows(COLUMNS, reservationDAO.findToday());
        } catch (Exception e) {
            showError(e);
        }
    }

    private void loadByDate() {
        try {
            frame.showRows(COLUMNS, reservationDAO.findByDate(Date.valueOf(dateField.getText().trim())));
        } catch (Exception e) {
            showError(e);
        }
    }

    private void insert() {
        try {
            Reservation reservation = new Reservation();
            reservation.setCustomerId(Integer.parseInt(customerIdField.getText().trim()));
            reservation.setTableId(Integer.parseInt(tableIdField.getText().trim()));
            reservation.setReservationDate(Date.valueOf(dateField.getText().trim()));
            reservation.setStartTime(Time.valueOf(startField.getText().trim()));
            reservation.setEndTime(Time.valueOf(endField.getText().trim()));
            reservation.setPeopleCount(Integer.parseInt(peopleField.getText().trim()));
            reservation.setReservationStatus("已訂位");
            reservationDAO.insert(reservation);
            loadByDate();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void cancel() {
        try {
            reservationDAO.cancel(Integer.parseInt(reservationIdField.getText().trim()));
            loadToday();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void updateStatus(String status) {
        try {
            reservationDAO.updateStatus(Integer.parseInt(reservationIdField.getText().trim()), status);
            loadToday();
        } catch (Exception e) {
            showError(e);
        }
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
