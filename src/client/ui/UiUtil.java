package client.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Ham dung chung cho cac man hinh
public class UiUtil {
    // Bang chi doc (tru cac cot cho phep sua)
    public static DefaultTableModel model(String[] cols, int... editableCols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                for (int e : editableCols) if (e == c) return true;
                return false;
            }
        };
    }

    public static String money(int v) {
        return String.format("%,d đ", v);
    }

    public static void error(JComponent parent, Exception e) {
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
