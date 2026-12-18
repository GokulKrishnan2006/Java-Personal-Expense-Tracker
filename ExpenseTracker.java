import java.util.ArrayList;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;
class Expense {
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
    void displayexpense() {
        System.out.println("Expense Name: " + expensename);
        System.out.println("Amount Rs: " + amount);
        System.out.println("Category: " + category);
        System.out.println("Date: " + date);
    }
}
public class ExpenseTracker {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Expense> expenseList = new ArrayList<>();
        try {
            BufferedReader reader =
                    new BufferedReader(
                            new FileReader("expenses.txt"));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                Expense expense = new Expense(
                        data[0],
                        data[1],
                        Double.parseDouble(data[2]),
                        data[3]
                );
                expenseList.add(expense);
            }
            reader.close();
            System.out.println("Expenses Loaded Successfully!");
        } catch (Exception e) {
            System.out.println("No Previous Data Found.");
        }
        while (true) {
            System.out.println("\n===== EXPENSE TRACKER =====");
            System.out.println("1. Add Expense");
            System.out.println("2. View Expenses");
            System.out.println("3. Calculate Total");
            System.out.println("4. Search By Category");
            System.out.println("5. Delete Expense");
            System.out.println("6. Save Expenses");
            System.out.println("7. Exit");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1:
                    System.out.print("Enter Expense Name: ");
                    String expensename = sc.nextLine();
                    System.out.print("Enter Category: ");
                    String category = sc.nextLine();
                    System.out.print("Enter Amount: ");
                    double amount = sc.nextDouble();
                    sc.nextLine();
                    System.out.print("Enter Date: ");
                    String date = sc.nextLine();
                    Expense expense =
                            new Expense(
                                    expensename,
                                    category,
                                    amount,
                                    date);
                    expenseList.add(expense);
                    System.out.println(
                            "Expense Added Successfully!");
                    break;
                case 2:
                    System.out.println(
                            "\n===== Expense Details =====");
                    if (expenseList.isEmpty()) {
                        System.out.println(
                                "No Expenses Found!");
                    } else {
                        for (int i = 0;
                             i < expenseList.size();
                             i++) {
                            System.out.println(
                                    "\nExpense " + (i + 1));
                            expenseList
                                    .get(i)
                                    .displayexpense();
                            System.out.println();
                        }
                    }
                    break;
                case 3:
                    double total = 0;
                    for (Expense e : expenseList) {
                        total += e.amount;
                    }
                    System.out.println(
                            "Total Expense = Rs. "
                                    + total);
                    break;
                case 4:
                    System.out.print(
                            "Enter Category to Search: ");
                    String searchCategory =
                            sc.nextLine();
                    boolean found = false;
                    for (Expense e : expenseList) {
                        if (e.category.equalsIgnoreCase(
                                searchCategory)) {
                            e.displayexpense();
                            System.out.println();
                            found = true;
                        }
                    }
                    if (!found) {
                        System.out.println(
                                "No expense found in this category.");
                    }
                    break;
                case 5:
                    if (expenseList.isEmpty()) {
                        System.out.println(
                                "No Expenses Available To Delete!");
                    } else {
                        System.out.println(
                                "\n===== Expense List =====");
                        for (int i = 0;
                             i < expenseList.size();
                             i++) {
                            System.out.println(
                                    (i + 1) + ". "
                                            + expenseList
                                            .get(i)
                                            .expensename);
                        }

                        System.out.print(
                                "Enter Expense Number To Delete: ");
                        int deleteIndex =
                                sc.nextInt();
                        sc.nextLine();
                        if (deleteIndex >= 1
                                && deleteIndex <= expenseList.size()) {
                            expenseList.remove(
                                    deleteIndex - 1);
                            System.out.println(
                                    "Expense Deleted Successfully!");
                        } else {
                            System.out.println(
                                    "Invalid Expense Number!");
                        }
                    }
                    break;
                case 6:
                    try {
                        FileWriter writer =
                                new FileWriter(
                                        "expenses.txt");
                        for (Expense e : expenseList) {
                            writer.write(
                                    e.expensename + "," +
                                    e.category + "," +
                                    e.amount + "," +
                                    e.date + "\n");
                        }
                        writer.close();
                        System.out.println(
                                "Expenses Saved Successfully!");
                    } catch (IOException ex) {
                        System.out.println(
                                "Error Saving Expenses!");
                    }
                    break;
                case 7:
                    System.out.println("Thank You!");
                    sc.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println(
                            "Invalid Choice!");
            }
        }
    }
}