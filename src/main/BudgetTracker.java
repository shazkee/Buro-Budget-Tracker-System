package main;

import java.util.*;
import config.config;
import java.sql.Connection;

public class BudgetTracker {

    static class User {
        int userId;
        String name;
        String email;
        String password;

        User(int userId, String name, String email, String password) {
            this.userId = userId;
            this.name = name;
            this.email = email;
            this.password = password;
        }
    }

    static User user;
    static ArrayList<Income> incomes = new ArrayList<>();
    static ArrayList<Expense> expenses = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);
    static config db = new config();

    static class Income {
        int incomeId;
        double amount;
        String source;
        String date;
        int userId;

        Income(int incomeId, double amount, String source, String date, int userId) {
            this.incomeId = incomeId;
            this.amount = amount;
            this.source = source;
            this.date = date;
            this.userId = userId;
        }
    }

    static class Expense {
        int expenseId;
        double amount;
        String category;
        String date;
        int userId;

        Expense(int expenseId, double amount, String category, String date, int userId) {
            this.expenseId = expenseId;
            this.amount = amount;
            this.category = category;
            this.date = date;
            this.userId = userId;
        }
    }

    static void registerUser() {
        System.out.println("\n👤 === User Registration ===");
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        while (true) {
            String qry = "SELECT * FROM Users WHERE email = ?";
            List<Map<String, Object>> result = db.fetchRecords(qry, email);
            if (result.isEmpty()) {
                break;
            } else {
                System.out.print("⚠️ Email already exists, please enter another email: ");
                email = sc.nextLine();
            }
        }
        System.out.print("Enter Password: ");
        String pass = sc.nextLine();

        String sql = "INSERT INTO Users (name, email, password) VALUES (?, ?, ?)";
        db.addRecord(sql, name, email, pass);

        System.out.println("✅ Registration successful! You can now login.\n");
    }

    static boolean loginUser() {
        System.out.println("\n🔐 === User Login ===");
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Password: ");
        String pass = sc.nextLine();

        String qry = "SELECT * FROM Users WHERE email = ? AND password = ?";
        List<Map<String, Object>> result = db.fetchRecords(qry, email, pass);

        if (result.isEmpty()) {
            System.out.println("❌ Invalid email or password!\n");
            return false;
        } else {
            Map<String, Object> u = result.get(0);
            int id = Integer.parseInt(u.get("user_id").toString());
            String name = u.get("name").toString();
            String em = u.get("email").toString();
            String pw = u.get("password").toString();
            user = new User(id, name, em, pw);
            System.out.println("✅ Login successful! Welcome, " + name + "!\n");
            return true;
        }
    }

    static void addIncome() {
        System.out.print("Enter Income ID: ");
        int id = sc.nextInt();
        System.out.print("Enter Amount: ₱");
        double amount = sc.nextDouble();
        sc.nextLine();
        System.out.print("Enter Source: ");
        String source = sc.nextLine();
        String date = new Date().toString();

        incomes.add(new Income(id, amount, source, date, user.userId));

        String sql = "INSERT INTO Income (income_id, amount, source, date, user_id) VALUES (?, ?, ?, ?, ?)";
        db.addRecord(sql, id, amount, source, date, user.userId);

        System.out.println("✅ Income added successfully!\n");
    }

    static void addExpense() {
        System.out.print("Enter Expense ID: ");
        int id = sc.nextInt();
        System.out.print("Enter Amount: ₱");
        double amount = sc.nextDouble();
        sc.nextLine();
        System.out.print("Enter Category: ");
        String category = sc.nextLine();
        String date = new Date().toString();

        expenses.add(new Expense(id, amount, category, date, user.userId));

        String sql = "INSERT INTO Expense (expense_id, amount, category, date, user_id) VALUES (?, ?, ?, ?, ?)";
        db.addRecord(sql, id, amount, category, date, user.userId);

        System.out.println("✅ Expense added successfully!\n");
    }

static void updateRecord() {
    System.out.println("\n✏️ Update Menu");
    System.out.println("1. Update Income");
    System.out.println("2. Update Expense");
    System.out.print("Choose option: ");
    int choice = sc.nextInt();
    sc.nextLine();

    if (choice == 1) {
        System.out.print("Enter Income ID to update: ");
        int id = sc.nextInt();
        sc.nextLine();

        Income found = null;
        for (Income i : incomes) {
            if (i.incomeId == id && i.userId == user.userId) {
                found = i;
                break;
            }
        }

        if (found == null) {
            System.out.println("⚠️ Income ID not found!");
            return;
        }

        System.out.print("Enter new Amount: ₱");
        double amount = sc.nextDouble();
        sc.nextLine();
        System.out.print("Enter new Source: ");
        String source = sc.nextLine();

        String sql = "UPDATE Income SET amount = ?, source = ? WHERE income_id = ? AND user_id = ?";
        db.updateRecord(sql, amount, source, id, user.userId);

     
        found.amount = amount;
        found.source = source;

        System.out.println("✅ Income record updated!\n");

    } else if (choice == 2) {
        System.out.print("Enter Expense ID to update: ");
        int id = sc.nextInt();
        sc.nextLine();

    
        Expense found = null;
        for (Expense e : expenses) {
            if (e.expenseId == id && e.userId == user.userId) {
                found = e;
                break;
            }
        }

        if (found == null) {
            System.out.println("⚠️ Expense ID not found!");
            return;
        }

        System.out.print("Enter new Amount: ₱");
        double amount = sc.nextDouble();
        sc.nextLine();
        System.out.print("Enter new Category: ");
        String category = sc.nextLine();

      
        String sql = "UPDATE Expense SET amount = ?, category = ? WHERE expense_id = ? AND user_id = ?";
        db.updateRecord(sql, amount, category, id, user.userId);

       
        found.amount = amount;
        found.category = category;

        System.out.println("✅ Expense record updated!\n");
    } else {
        System.out.println("⚠️ Invalid choice.\n");
    }
}


  
static void deleteRecord() {
    System.out.println("\n🗑️ Delete Menu");
    System.out.println("1. Delete Income");
    System.out.println("2. Delete Expense");
    System.out.print("Choose option: ");
    int choice = sc.nextInt();
    sc.nextLine();

    if (choice == 1) {
        System.out.print("Enter Income ID to delete: ");
        int id = sc.nextInt();
        sc.nextLine();

      
        String sql = "DELETE FROM Income WHERE income_id = ? AND user_id = ?";
        db.deleteRecord(sql, id, user.userId);

       
        incomes.removeIf(i -> i.incomeId == id && i.userId == user.userId);

        System.out.println("✅ Income record deleted!\n");

    } else if (choice == 2) {
        System.out.print("Enter Expense ID to delete: ");
        int id = sc.nextInt();
        sc.nextLine();

    
        String sql = "DELETE FROM Expense WHERE expense_id = ? AND user_id = ?";
        db.deleteRecord(sql, id, user.userId);

  
        expenses.removeIf(e -> e.expenseId == id && e.userId == user.userId);

        System.out.println("✅ Expense record deleted!\n");

    } else {
        System.out.println("⚠️ Invalid choice.\n");
    }
}


    static void viewAllRecords() {
        System.out.println("\n👤 --- User Info ---");
        System.out.println("User ID: " + user.userId);
        System.out.println("Name   : " + user.name);
        System.out.println("Email  : " + user.email);

        System.out.println("\n📥 --- Income Records ---");
        if (incomes.isEmpty()) {
            System.out.println("No income records found.");
        } else {
            for (Income i : incomes) {
                System.out.printf("Income ID: %-5d | Amount: ₱%-10.2f | Source: %-15s | Date: %-25s\n",
                        i.incomeId, i.amount, i.source, i.date);
            }
        }

        System.out.println("\n📤 --- Expense Records ---");
        if (expenses.isEmpty()) {
            System.out.println("No expense records found.");
        } else {
            for (Expense e : expenses) {
                System.out.printf("Expense ID: %-5d | Amount: ₱%-10.2f | Category: %-15s | Date: %-25s\n",
                        e.expenseId, e.amount, e.category, e.date);
            }
        }

        double totalIncome = incomes.stream().mapToDouble(i -> i.amount).sum();
        double totalExpense = expenses.stream().mapToDouble(e -> e.amount).sum();
        double balance = totalIncome - totalExpense;

        System.out.println("\n📊 --- Budget Summary ---");
        System.out.println("Total Income  : ₱" + totalIncome);
        System.out.println("Total Expense : ₱" + totalExpense);
        System.out.println("Current Balance: ₱" + balance);
        System.out.println("----------------------------\n");
    }

  
    public static void main(String[] args) {
        Connection conn = config.connectDB();
        if (conn != null) {
            System.out.println("✅ Database connected successfully!\n");
        } else {
            System.out.println("❌ Connection failed!");
        }

        while (true) {
            System.out.println("===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); 

            switch (choice) {
                case 1:
                    if (loginUser()) {
                        while (true) {
                            System.out.println("📊 ===== Budget Tracker Menu =====");
                            System.out.println("1. Add Income");
                            System.out.println("2. Add Expense");
                            System.out.println("3. View All Records");
                            System.out.println("4. Update Record");  
                            System.out.println("5. Delete Record"); 
                            System.out.println("6. Logout");
                            System.out.print("👉 Enter your choice: ");
                            int ch = sc.nextInt();
                            sc.nextLine();

                            if (ch == 1) addIncome();
                            else if (ch == 2) addExpense();
                            else if (ch == 3) viewAllRecords();
                            else if (ch == 4) updateRecord();   
                            else if (ch == 5) deleteRecord(); 
                            else if (ch == 6) {
                                System.out.println("👋 Logged out successfully.\n");
                                break;
                            } else {
                                System.out.println("⚠️ Invalid choice!\n");
                            }
                        }
                    }
                    break;

                case 2:
                    registerUser();
                    break;

                case 3:
                    System.out.println("👋 Thank you for using Budget Tracker!");
                    return;

                default:
                    System.out.println("⚠️ Invalid choice.\n");
            }
        }
    }
}