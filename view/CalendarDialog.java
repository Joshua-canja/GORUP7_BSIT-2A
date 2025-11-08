package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

/**
 * A simple pop-up calendar dialog.
 * When a date is clicked, it writes it to the provided JTextField.
 */
public class CalendarDialog extends JDialog {

    private JLabel lblMonthYear;
    private JTable tblCalendar;
    private DefaultTableModel modelTblCalendar;
    private GregorianCalendar cal;
    private int currentMonth;
    private int currentYear;
    private JTextField targetDateField;

    public CalendarDialog(JFrame parent, JTextField targetDateField) {
        super(parent, "Select a Date", true); // true = modal dialog
        this.targetDateField = targetDateField;
        
        cal = new GregorianCalendar();
        currentMonth = cal.get(Calendar.MONTH);
        currentYear = cal.get(Calendar.YEAR);
        
        // --- UI Setup ---
        
        // Header Panel (Prev, Month/Year, Next)
        JPanel pnlHeader = new JPanel();
        pnlHeader.setLayout(new BorderLayout());

        JButton btnPrev = new JButton("<");
        btnPrev.addActionListener(e -> updateMonth(-1));
        pnlHeader.add(btnPrev, BorderLayout.WEST);

        JButton btnNext = new JButton(">");
        btnNext.addActionListener(e -> updateMonth(1));
        pnlHeader.add(btnNext, BorderLayout.EAST);

        lblMonthYear = new JLabel("", JLabel.CENTER);
        pnlHeader.add(lblMonthYear, BorderLayout.CENTER);

        // Calendar Table
        String[] headers = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        modelTblCalendar = new DefaultTableModel(null, headers) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make cells not editable
            }
        };
        tblCalendar = new JTable(modelTblCalendar);
        tblCalendar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Mouse click listener for the table
        tblCalendar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tblCalendar.rowAtPoint(evt.getPoint());
                int col = tblCalendar.columnAtPoint(evt.getPoint());
                if (row >= 0 && col >= 0) {
                    selectDate(row, col);
                }
            }
        });

        // Center align table cell content
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tblCalendar.getColumnCount(); i++) {
            tblCalendar.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Add components to dialog
        add(pnlHeader, BorderLayout.NORTH);
        add(tblCalendar.getTableHeader(), BorderLayout.CENTER);
        add(tblCalendar, BorderLayout.SOUTH);

        // Initial refresh
        refreshCalendar(currentMonth, currentYear);

        // Final dialog setup
        pack();
        setLocationRelativeTo(parent); // Center relative to the main window
    }

    private void refreshCalendar(int month, int year) {
        // Update month/year label
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy");
        cal.set(year, month, 1);
        lblMonthYear.setText(sdf.format(cal.getTime()));

        // Clear existing table data
        modelTblCalendar.setRowCount(0);

        // Get calendar info
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        int startOfMonth = cal.get(Calendar.DAY_OF_WEEK); // 1=Sun, 2=Mon, ...

        // Add calendar rows
        int day = 1;
        for (int i = 0; i < 6; i++) { // Max 6 rows
            String[] week = new String[7];
            for (int j = 0; j < 7; j++) {
                if (i == 0 && j < startOfMonth - 1) {
                    week[j] = ""; // Empty cell before start of month
                } else if (day > daysInMonth) {
                    week[j] = ""; // Empty cell after end of month
                } else {
                    week[j] = String.valueOf(day);
                    day++;
                }
            }
            modelTblCalendar.addRow(week);
            if (day > daysInMonth) {
                break; // Stop adding rows if all days are placed
            }
        }
    }

    private void updateMonth(int amount) {
        currentMonth += amount;
        if (currentMonth < 0) {
            currentMonth = 11;
            currentYear--;
        } else if (currentMonth > 11) {
            currentMonth = 0;
            currentYear++;
        }
        refreshCalendar(currentMonth, currentYear);
    }

    private void selectDate(int row, int col) {
        String dayStr = (String) modelTblCalendar.getValueAt(row, col);
        if (dayStr == null || dayStr.isEmpty()) {
            return; // Clicked on an empty cell
        }

        // We have the day, month, and year
        int day = Integer.parseInt(dayStr);
        
        // Format the date to MM/dd/yyyy
        Calendar selectedDate = new GregorianCalendar(currentYear, currentMonth, day);
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
        
        // Set the text in the target field
        targetDateField.setText(sdf.format(selectedDate.getTime()));
        
        // Close the dialog
        this.dispose();
    }
}