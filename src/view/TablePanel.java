package view;

import dao.RestaurantTableDAO;
import dao.TableTypeDAO;
import model.RestaurantTable;
import model.TableType;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TablePanel extends JPanel {
    private static final String[] TABLE_COLUMNS = {"餐桌編號", "桌型", "容量", "狀態"};
    private static final String[] TYPE_COLUMNS = {"桌型編號", "桌型名稱", "容量"};

    private final MainFrame frame;
    private final RestaurantTableDAO tableDAO = new RestaurantTableDAO();
    private final TableTypeDAO typeDAO = new TableTypeDAO();
    private final JTextField tableIdField = new JTextField(5);
    private final JTextField typeIdField = new JTextField(5);
    private final JTextField typeNameField = new JTextField(8);
    private final JTextField capacityField = new JTextField(5);
    private final JTextField statusField = new JTextField("空位", 6);

    public TablePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new FlowLayout(FlowLayout.LEFT));
        add(new JLabel("餐桌ID"));
        add(tableIdField);
        add(new JLabel("桌型ID"));
        add(typeIdField);
        add(new JLabel("桌型名"));
        add(typeNameField);
        add(new JLabel("容量"));
        add(capacityField);
        add(new JLabel("狀態"));
        add(statusField);
        add(button("所有餐桌", this::loadTables));
        add(button("目前空桌", this::loadEmptyTables));
        add(button("所有桌型", this::loadTypes));
        add(button("新增桌型", this::insertType));
        add(button("新增餐桌", this::insertTable));
        add(button("改餐桌狀態", this::updateTableStatus));
        loadTables();
    }

    private void loadTables() {
        try {
            frame.showRows(TABLE_COLUMNS, tableDAO.findAllWithType());
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void loadEmptyTables() {
        try {
            frame.showRows(TABLE_COLUMNS, tableDAO.findEmptyTables());
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void loadTypes() {
        try {
            List<Object[]> rows = new ArrayList<>();
            for (TableType type : typeDAO.findAll()) {
                rows.add(new Object[]{
                        type.getTableTypeId(),
                        type.getTableTypeName(),
                        type.getCapacity()
                });
            }
            frame.showRows(TYPE_COLUMNS, rows);
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void insertType() {
        try {
            typeDAO.insert(new TableType(
                    0,
                    typeNameField.getText().trim(),
                    Integer.parseInt(capacityField.getText().trim())
            ));
            loadTypes();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void insertTable() {
        try {
            tableDAO.insert(new RestaurantTable(
                    0,
                    Integer.parseInt(typeIdField.getText().trim()),
                    statusField.getText().trim()
            ));
            loadTables();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void updateTableStatus() {
        try {
            tableDAO.updateStatus(
                    Integer.parseInt(tableIdField.getText().trim()),
                    statusField.getText().trim()
            );
            loadTables();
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
