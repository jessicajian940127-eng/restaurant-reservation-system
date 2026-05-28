package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

public class MainFrame extends JFrame {
    private final JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
    private final DefaultTableModel tableModel = new DefaultTableModel();
    private final JTable resultTable = new JTable(tableModel);

    public MainFrame() {
        setTitle("餐廳訂位系統");
        setSize(1120, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        contentPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contentPanel.add(new JScrollPane(resultTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildMenuPanel(), contentPanel);
        splitPane.setDividerLocation(220);
        add(splitPane);

        showPanel(new CustomerPanel(this));
    }

    public void showPanel(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.NORTH);
        contentPanel.add(new JScrollPane(resultTable), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showRows(String[] columns, List<Object[]> rows) {
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        for (String column : columns) {
            tableModel.addColumn(column);
        }
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
    }

    private JPanel buildMenuPanel() {
        JPanel menu = new JPanel(new GridLayout(0, 1, 8, 8));
        menu.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        menu.add(menuButton("顧客管理", () -> showPanel(new CustomerPanel(this))));
        menu.add(menuButton("餐桌管理", () -> showPanel(new TablePanel(this))));
        menu.add(menuButton("訂位管理", () -> showPanel(new ReservationPanel(this))));
        menu.add(menuButton("付款紀錄", () -> showPanel(new PaymentPanel(this))));
        menu.add(menuButton("常用查詢", () -> showPanel(new QueryPanel(this))));
        return menu;
    }

    private JButton menuButton(String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(event -> action.run());
        return button;
    }
}
