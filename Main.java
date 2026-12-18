import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
public class Main extends JFrame {
    static class Expense {
        String expensename;
        String category;
        double amount;
        String date;
        Expense(String expensename, String category,
                double amount, String date) {
            this.expensename = expensename;
            this.category = category;
            this.amount = amount;
            this.date = date;
        }
    }
    private ArrayList<Expense> expenseList = new ArrayList<>();
    private JTextField nameField;
    private JTextField categoryField;
    private JTextField amountField;
    private JTextField dateField;
    private JTable table;
    private DefaultTableModel model;
    private JLabel totalLabel;
    private static final String FILE_NAME = "expenses.txt";
    private boolean unsavedChanges = false;
    public Main() {
        setTitle("Personal Expense Tracker");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        JPanel inputPanel = new JPanel(
                new GridLayout(4, 2, 10, 10));
        inputPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Enter Expense Details"));
        nameField = new JTextField();
        categoryField = new JTextField();
        amountField = new JTextField();
        dateField = new JTextField();
        inputPanel.add(new JLabel("Expense Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryField);
        inputPanel.add(new JLabel("Amount (Rs):"));
        inputPanel.add(amountField);
        inputPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        inputPanel.add(dateField);
        JPanel buttonPanel = new JPanel(
                new GridLayout(2, 4, 10, 10));
        JButton addButton = new JButton("Add Expense");
        JButton viewButton = new JButton("View Expenses");
        JButton totalButton = new JButton("Calculate Total");
        JButton searchButton = new JButton("Search Category");
        JButton deleteButton = new JButton("Delete Expense");
        JButton saveButton = new JButton("Save Expenses");
        JButton exitButton = new JButton("Exit");
        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(totalButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(exitButton);
        JPanel topPanel = new JPanel(
                new BorderLayout(10, 10));
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);
        String[] columns = {
                "Expense Name",
                "Category",
                "Amount",
                "Date"
        };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
        totalLabel = new JLabel(
                "Total Expense: Rs. 0.00");
        totalLabel.setFont(
                new Font("Arial", Font.BOLD, 20));
        totalLabel.setHorizontalAlignment(
                SwingConstants.CENTER);
        totalLabel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(totalLabel, BorderLayout.SOUTH);
        addButton.addActionListener(e -> addExpense());
        viewButton.addActionListener(e -> viewExpenses());
        totalButton.addActionListener(e -> {
            double total = calculateTotal();
            JOptionPane.showMessageDialog(
                    this,
                    String.format(
                            "Your Total Expense is Rs. %.2f", total),
                    "Total Expense",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });
        searchButton.addActionListener(e -> searchCategory());
        deleteButton.addActionListener(e -> deleteExpense());
        saveButton.addActionListener(e -> saveExpenses());
        exitButton.addActionListener(e -> exitApplication());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
             exitApplication();
            }
        });
        loadExpenses();
        setVisible(true);
    }
    private void addExpense() {
        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        String amountText = amountField.getText().trim();
        String date = dateField.getText().trim();
        if (name.isEmpty() || category.isEmpty()
                || amountText.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please fill all fields!");
            return;
        }
        if (containsInvalidCharacters(name)
                || containsInvalidCharacters(category)
                || containsInvalidCharacters(date)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Commas and line breaks are not allowed!");
            return;
        }
        try {
            double amount = Double.parseDouble(amountText);
            if (!Double.isFinite(amount) || amount <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Amount must be greater than zero!");
                return;
            }
            try {
                LocalDate.parse(date);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Enter a valid date in YYYY-MM-DD format!");
                return;
            }
            Expense expense = new Expense(
                    name,
                    category,
                    amount,
                    date
            );
            expenseList.add(expense);
            model.addRow(new Object[]{
                    name,
                    category,
                    amount,
                    date
            });
            unsavedChanges = true;
            calculateTotal();
            JOptionPane.showMessageDialog(
                    this,
                    "Expense Added Successfully!");
            nameField.setText("");
            categoryField.setText("");
            amountField.setText("");
            dateField.setText("");
            nameField.requestFocusInWindow();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid amount!");
        }
    }
    private boolean containsInvalidCharacters(String text) {
        return text.contains(",")
                || text.contains("\n")
                || text.contains("\r");
    }
    private void viewExpenses() {
        model.setRowCount(0);
        for (Expense e : expenseList) {
            model.addRow(new Object[]{
                    e.expensename,
                    e.category,
                    e.amount,
                    e.date
            });
        }
        if (expenseList.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No Expenses Found!");
        }
    }
    private double calculateTotal() {
        double total = 0;
        for (Expense e : expenseList) {
            total += e.amount;
        }
        totalLabel.setText(
                String.format(
                        "Total Expense: Rs. %.2f", total));
        return total;
    }
    private void searchCategory() {
        String searchCategory =
                JOptionPane.showInputDialog(
                        this,
                        "Enter Category to Search:");
        if (searchCategory == null) {
            return;
        }
        searchCategory = searchCategory.trim();
        if (searchCategory.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a category!");
            return;
        }
        StringBuilder result = new StringBuilder();
        int count = 0;
        for (Expense e : expenseList) {
            if (e.category.equalsIgnoreCase(searchCategory)) {
                result.append("Expense Name: ")
                        .append(e.expensename)
                        .append("\n");
                result.append("Category: ")
                        .append(e.category)
                        .append("\n");
                result.append("Amount: Rs. ")
                        .append(e.amount)
                        .append("\n");
                result.append("Date: ")
                        .append(e.date)
                        .append("\n\n");
                count++;
            }
        }
        if (count == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "No expense found in this category.");
        } else {
            JTextArea resultArea =
                    new JTextArea(result.toString(), 12, 35);
            resultArea.setEditable(false);
            resultArea.setLineWrap(true);
            resultArea.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(resultArea),
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
    private void deleteExpense() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an expense to delete!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this expense?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int index = table.convertRowIndexToModel(selectedRow);
            expenseList.remove(index);
            model.removeRow(index);
            unsavedChanges = true;
            calculateTotal();
            JOptionPane.showMessageDialog(
                    this,
                    "Expense Deleted Successfully!");
        }
    }
    private void saveExpenses() {
        try (FileWriter writer =
                     new FileWriter(FILE_NAME)) {
            for (Expense e : expenseList) {
                writer.write(
                        e.expensename + "," +
                        e.category + "," +
                        e.amount + "," +
                        e.date + "\n"
                );
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error Saving Expenses: " + ex.getMessage());
            return;
        }
        unsavedChanges = false;
        JOptionPane.showMessageDialog(
                this,
                "Expenses Saved Successfully!");
    }
    private void loadExpenses() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }
        int skipped = 0;
        ArrayList<Expense> loadedExpenses = new ArrayList<>();
        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);
                if (data.length != 4) {
                    skipped++;
                    continue;
                }
                try {
                    double amount =
                            Double.parseDouble(data[2].trim());
                    if (!Double.isFinite(amount) || amount <= 0) {
                        skipped++;
                        continue;
                    }
                    LocalDate.parse(data[3]);
                    if (data[0].trim().isEmpty()
                            || data[1].trim().isEmpty()) {
                        skipped++;
                        continue;
                    }
                    Expense expense = new Expense(
                            data[0],
                            data[1],
                            amount,
                            data[3]
                    );
                    loadedExpenses.add(expense);
                } catch (NumberFormatException
                         | DateTimeParseException ex) {
                    skipped++;
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error Loading Expenses: " + ex.getMessage());
            return;
        }
        expenseList.clear();
        expenseList.addAll(loadedExpenses);
        viewExpenses();
        calculateTotal();
        String message = "Expenses Loaded Successfully!";
        if (skipped > 0) {
            message += "\nSkipped invalid records: " + skipped;
        }
        JOptionPane.showMessageDialog(
                this,
                message);
    }
    private void exitApplication() {
        if (unsavedChanges) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "You have unsaved changes. Exit without saving?",
                    "Unsaved Expenses",
                    JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                Main::new);
    }
}