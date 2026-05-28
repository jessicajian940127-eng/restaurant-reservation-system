package view;

import dao.PaymentDAO;
import model.Payment;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;
import java.math.BigDecimal;

public class PaymentPanel extends JPanel {
    private static final String[] COLUMNS = {
            "訂位編號", "姓名", "電話", "日期", "開始", "結束", "金額", "付款狀態"
    };

    private final MainFrame frame;
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final JTextField paymentIdField = new JTextField(5);
    private final JTextField reservationIdField = new JTextField(5);
    private final JTextField amountField = new JTextField("0", 7);
    private final JComboBox<String> methodBox =
            new JComboBox<>(new String[]{"現金", "信用卡", "行動支付", "轉帳"});
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"未付款", "已付款"});

    public PaymentPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new FlowLayout(FlowLayout.LEFT));
        add(new JLabel("付款ID"));
        add(paymentIdField);
        add(new JLabel("訂位ID"));
        add(reservationIdField);
        add(new JLabel("方式"));
        add(methodBox);
        add(new JLabel("金額"));
        add(amountField);
        add(new JLabel("狀態"));
        add(statusBox);
        add(button("新增付款", this::insert));
        add(button("修改付款", this::update));
        add(button("刪除付款", this::delete));
        add(button("未付款訂位", this::loadUnpaid));
        loadUnpaid();
    }

    private void insert() {
        try {
            paymentDAO.insert(readPayment(false));
            loadUnpaid();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void update() {
        try {
            paymentDAO.update(readPayment(true));
            loadUnpaid();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void delete() {
        try {
            paymentDAO.delete(Integer.parseInt(paymentIdField.getText().trim()));
            loadUnpaid();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void loadUnpaid() {
        try {
            frame.showRows(COLUMNS, paymentDAO.findUnpaidReservations());
        } catch (Exception e) {
            showError(e);
        }
    }

    private Payment readPayment(boolean includePaymentId) {
        Payment payment = new Payment();
        if (includePaymentId) {
            payment.setPaymentId(Integer.parseInt(paymentIdField.getText().trim()));
        }
        payment.setReservationId(Integer.parseInt(reservationIdField.getText().trim()));
        payment.setPaymentMethod((String) methodBox.getSelectedItem());
        payment.setAmount(new BigDecimal(amountField.getText().trim()));
        payment.setPaymentStatus((String) statusBox.getSelectedItem());
        return payment;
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
