package Main;

import config.dbConnect;
import java.util.*;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        dbConnect conf = new dbConnect();
        dbConnect.connectDB();

        int action;

        while (true) {
            System.out.println("\n===== LOAN TRACKING SYSTEM =====");
            System.out.println("[1] Register User");
            System.out.println("[2] Login");
            System.out.println("[3] View Users");
            System.out.println("[4] Update User");
            System.out.println("[5] Delete User");
            System.out.println("--------------------------------");
            System.out.println("[6] Add Loan Type");
            System.out.println("[7] View Loan Types");
            System.out.println("[8] Update Loan Type");
            System.out.println("[9] Delete Loan Type");
            System.out.println("--------------------------------");
            System.out.println("[10] Apply Loan");
            System.out.println("[11] View Loans");
            System.out.println("[12] Update Loan");
            System.out.println("[13] Delete Loan");
            System.out.println("--------------------------------");
            System.out.println("[14] Add Payment");
            System.out.println("[15] View Payments");
            System.out.println("[16] Update Payment");
            System.out.println("[17] Delete Payment");
            System.out.println("[0] Exit");
            System.out.print("Enter Action: ");

            while (!sc.hasNextInt()) {
                System.out.print("Please enter a valid number: ");
                sc.next();
            }
            action = sc.nextInt();
            sc.nextLine();

            switch (action) {

           
                case 1:
                    System.out.println("\n--- REGISTER NEW USER ---");
                    System.out.print("Enter Full Name: ");
                    String fullName = sc.nextLine();
                    System.out.print("Enter Email: ");
                    String email = sc.nextLine();
                    System.out.print("Enter Password: ");
                    String password = sc.nextLine();
                    System.out.print("Enter User Type (Client/Admin): ");
                    String userType = sc.nextLine();
                    System.out.print("Enter Status (Active/Inactive): ");
                    String status = sc.nextLine();

                
                    List<Map<String, Object>> existing = conf.fetchRecords(
                            "SELECT * FROM tbl_users WHERE email = ?", email
                    );
                    if (!existing.isEmpty()) {
                        System.out.println("Email already exists!");
                    } else {
                        String sql = "INSERT INTO tbl_users (full_name, email, password, user_type, status) VALUES (?, ?, ?, ?, ?)";
                        conf.addRecord(sql, fullName, email, password, userType, status);
                        System.out.println("User registered successfully!");
                    }
                    break;

                case 2:
                    System.out.println("\n--- USER LOGIN ---");
                    System.out.print("Enter Email: ");
                    String emailLogin = sc.nextLine();
                    System.out.print("Enter Password: ");
                    String passwordLogin = sc.nextLine();

                    List<Map<String, Object>> result = conf.fetchRecords(
                            "SELECT * FROM tbl_users WHERE email = ? AND password = ?",
                            emailLogin, passwordLogin
                    );

                    if (result.isEmpty()) {
                        System.out.println("Invalid email or password.");
                    } else {
                        Map<String, Object> user = result.get(0);
                        if (user.get("status") == null || !user.get("status").toString().equalsIgnoreCase("Active")) {
                            System.out.println("Your account is not Active.");
                            break;
                        }
                        System.out.println("Login successful! Welcome, " + user.get("full_name") + " (" + user.get("user_type") + ")");
                    }
                    break;

                case 3:
                    System.out.println("\n--- VIEW ALL USERS ---");
                    String viewSql = "SELECT * FROM tbl_users ORDER BY user_id";
                    String[] headers = {"User ID", "Full Name", "Email", "User Type", "Status"};
                    String[] columns = {"user_id", "full_name", "email", "user_type", "status"};
                    conf.viewRecords(viewSql, headers, columns);
                    break;

                case 4:
                    System.out.println("\n--- UPDATE USER ---");
                    System.out.print("Enter User ID to Update: ");
                    int uid = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter New Full Name: ");
                    String newName = sc.nextLine();
                    System.out.print("Enter New Email: ");
                    String newEmail = sc.nextLine();
                    System.out.print("Enter New Password: ");
                    String newPass = sc.nextLine();
                    System.out.print("Enter New User Type: ");
                    String newUserType = sc.nextLine();
                    System.out.print("Enter New Status (Active/Inactive): ");
                    String newStatus = sc.nextLine();

                    String updateSQL = "UPDATE tbl_users SET full_name=?, email=?, password=?, user_type=?, status=? WHERE user_id=?";
                    conf.updateRecord(updateSQL, newName, newEmail, newPass, newUserType, newStatus, uid);
                    System.out.println("User updated successfully!");
                    break;

                case 5:
                    System.out.println("\n--- DELETE USER ---");
                    System.out.print("Enter User ID to Delete: ");
                    int delId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Are you sure you want to delete user with ID " + delId + "? (y/n): ");
                    String confirm = sc.nextLine();
                    if (confirm.equalsIgnoreCase("y")) {
                        String delSQL = "DELETE FROM tbl_users WHERE user_id=?";
                        conf.deleteRecord(delSQL, delId);
                        System.out.println("User deleted successfully!");
                    } else {
                        System.out.println("Deletion cancelled.");
                    }
                    break;

            
                case 6:
                    System.out.println("\n--- ADD LOAN TYPE ---");
                    System.out.print("Enter Type Name: ");
                    String typeName = sc.nextLine();
                    System.out.print("Enter Interest Rate (eg 5 for 5%): ");
                    double interestRate = 0;
                    try { interestRate = Double.parseDouble(sc.nextLine()); } catch (Exception e) {}
                    System.out.print("Enter Max Amount: ");
                    double maxAmount = 0;
                    try { maxAmount = Double.parseDouble(sc.nextLine()); } catch (Exception e) {}

                    conf.addRecord("INSERT INTO loan_type(type_name, interest_rate, max_amount) VALUES (?, ?, ?)",
                            typeName, interestRate, maxAmount);
                    System.out.println("Loan type added.");
                    break;

                case 7:
                    System.out.println("\n--- VIEW LOAN TYPES ---");
                    conf.viewRecords("SELECT * FROM loan_type ORDER BY loan_type_id",
                            new String[]{"ID", "Type Name", "Interest Rate", "Max Amount"},
                            new String[]{"loan_type_id", "type_name", "interest_rate", "max_amount"});
                    break;

                case 8:
                    System.out.println("\n--- UPDATE LOAN TYPE ---");
                    System.out.print("Enter Loan Type ID to Update: ");
                    int ltid = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter New Type Name: ");
                    String newTypeName = sc.nextLine();
                    System.out.print("Enter New Interest Rate: ");
                    double newInterest = 0;
                    try { newInterest = Double.parseDouble(sc.nextLine()); } catch (Exception e) {}
                    System.out.print("Enter New Max Amount: ");
                    double newMax = 0;
                    try { newMax = Double.parseDouble(sc.nextLine()); } catch (Exception e) {}

                    conf.updateRecord("UPDATE loan_type SET type_name=?, interest_rate=?, max_amount=? WHERE loan_type_id=?",
                            newTypeName, newInterest, newMax, ltid);
                    System.out.println("Loan type updated.");
                    break;

                case 9:
                    System.out.println("\n--- DELETE LOAN TYPE ---");
                    System.out.print("Enter Loan Type ID to Delete: ");
                    int delLtid = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Confirm delete (y/n): ");
                    String confDelLt = sc.nextLine();
                    if (confDelLt.equalsIgnoreCase("y")) {
                        conf.deleteRecord("DELETE FROM loan_type WHERE loan_type_id=?", delLtid);
                        System.out.println("Loan type deleted.");
                    } else {
                        System.out.println("Cancelled.");
                    }
                    break;

                case 10:
                    System.out.println("\n--- APPLY LOAN ---");
                    System.out.print("Enter User ID: ");
                    int loanUserId = Integer.parseInt(sc.nextLine());

                  
                    System.out.println("Available Loan Types:");
                    conf.viewRecords("SELECT * FROM loan_type ORDER BY loan_type_id",
                            new String[]{"ID", "Type Name", "Interest Rate", "Max Amount"},
                            new String[]{"loan_type_id", "type_name", "interest_rate", "max_amount"});

                    System.out.print("Enter Loan Type ID: ");
                    int chosenType = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter Loan Amount: ");
                    double loanAmount = Double.parseDouble(sc.nextLine());
                    System.out.print("Enter Start Date (YYYY-MM-DD): ");
                    String startDate = sc.nextLine();
                    System.out.print("Enter End Date (YYYY-MM-DD): ");
                    String endDate = sc.nextLine();

                 
                    conf.addRecord("INSERT INTO loan(user_id, amount, start_date, end_date, status) VALUES (?, ?, ?, ?, ?)",
                            loanUserId, loanAmount, startDate, endDate, "Active");
                    System.out.println("Loan applied successfully.");
                    break;

                case 11:
                    System.out.println("\n--- VIEW LOANS ---");
                    conf.viewRecords("SELECT * FROM loan ORDER BY loan_id",
                            new String[]{"Loan ID", "User ID", "Amount", "Start Date", "End Date", "Status"},
                            new String[]{"loan_id", "user_id", "amount", "start_date", "end_date", "status"});
                    break;

                case 12:
                    System.out.println("\n--- UPDATE LOAN ---");
                    System.out.print("Enter Loan ID to Update: ");
                    int upLoanId = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter New Amount (balance): ");
                    double updAmount = Double.parseDouble(sc.nextLine());
                    System.out.print("Enter New Start Date (YYYY-MM-DD): ");
                    String updStart = sc.nextLine();
                    System.out.print("Enter New End Date (YYYY-MM-DD): ");
                    String updEnd = sc.nextLine();
                    System.out.print("Enter New Status (Active/Paid/Cancelled): ");
                    String updStatus = sc.nextLine();

                    conf.updateRecord("UPDATE loan SET amount=?, start_date=?, end_date=?, status=? WHERE loan_id=?",
                            updAmount, updStart, updEnd, updStatus, upLoanId);
                    System.out.println("Loan updated.");
                    break;

                case 13:
                    System.out.println("\n--- DELETE LOAN ---");
                    System.out.print("Enter Loan ID to Delete: ");
                    int delLoanId = Integer.parseInt(sc.nextLine());
                    System.out.print("Confirm delete (y/n): ");
                    String confDelLoan = sc.nextLine();
                    if (confDelLoan.equalsIgnoreCase("y")) {
                        conf.deleteRecord("DELETE FROM loan WHERE loan_id=?", delLoanId);
                        System.out.println("Loan deleted.");
                    } else {
                        System.out.println("Cancelled.");
                    }
                    break;

          
                case 14:
                    System.out.println("\n--- ADD PAYMENT ---");
                    System.out.print("Enter Loan ID: ");
                    int payLoanId = Integer.parseInt(sc.nextLine());

           
                    List<Map<String, Object>> loanRows = conf.fetchRecords("SELECT * FROM loan WHERE loan_id = ?", payLoanId);
                    if (loanRows.isEmpty()) {
                        System.out.println("Loan not found.");
                        break;
                    }
                    Map<String, Object> loanRow = loanRows.get(0);
                    double currentBalance = 0;
                    Object amtObj = loanRow.get("amount");
                    if (amtObj != null) {
                        try { currentBalance = Double.parseDouble(amtObj.toString()); } catch (Exception e) {}
                    }

                    System.out.print("Enter Payment Amount: ");
                    double payAmt = Double.parseDouble(sc.nextLine());
                    if (payAmt <= 0) {
                        System.out.println("Invalid amount.");
                        break;
                    }

                    double newBalance = currentBalance - payAmt;
                    if (newBalance < 0) newBalance = 0; 

                
                    conf.addRecord("INSERT INTO payment(loan_id, amount_paid, payment_date, balance_after) VALUES (?, ?, datetime('now'), ?)",
                            payLoanId, payAmt, newBalance);

                 
                    String newStatusLoan = (newBalance <= 0) ? "Paid" : "Active";
                    conf.updateRecord("UPDATE loan SET amount=?, status=? WHERE loan_id=?", newBalance, newStatusLoan, payLoanId);

                    System.out.println("Payment recorded. New balance: " + newBalance);
                    break;

                case 15:
                    System.out.println("\n--- VIEW PAYMENTS ---");
                    conf.viewRecords("SELECT * FROM payment ORDER BY payment_id",
                            new String[]{"Payment ID", "Loan ID", "Amount Paid", "Payment Date", "Balance After"},
                            new String[]{"payment_id", "loan_id", "amount_paid", "payment_date", "balance_after"});
                    break;

                case 16:
                    System.out.println("\n--- UPDATE PAYMENT ---");
                    System.out.print("Enter Payment ID to Update: ");
                    int updPayId = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter New Amount Paid: ");
                    double newPaid = Double.parseDouble(sc.nextLine());

                    
                    List<Map<String, Object>> pRows = conf.fetchRecords("SELECT * FROM payment WHERE payment_id = ?", updPayId);
                    if (pRows.isEmpty()) {
                        System.out.println("Payment not found.");
                        break;
                    }
                    Map<String, Object> pRow = pRows.get(0);
                    int relatedLoanId = Integer.parseInt(pRow.get("loan_id").toString());

                  
                    List<Map<String, Object>> loanForUpdate = conf.fetchRecords("SELECT * FROM loan WHERE loan_id = ?", relatedLoanId);
                    double loanBal = 0;
                    if (!loanForUpdate.isEmpty()) {
                        Object o = loanForUpdate.get(0).get("amount");
                        if (o != null) {
                            try { loanBal = Double.parseDouble(o.toString()); } catch (Exception e) {}
                        }
                    }

                   
                    double oldPaid = 0;
                    if (pRow.get("amount_paid") != null) {
                        try { oldPaid = Double.parseDouble(pRow.get("amount_paid").toString()); } catch (Exception e) {}
                    }

                    double adjustedBalance = loanBal + oldPaid - newPaid;
                    if (adjustedBalance < 0) adjustedBalance = 0;

             
                    conf.updateRecord("UPDATE payment SET amount_paid=?, payment_date=datetime('now'), balance_after=? WHERE payment_id=?",
                            newPaid, adjustedBalance, updPayId);

                    
                    String loanStatusAfter = (adjustedBalance <= 0) ? "Paid" : "Active";
                    conf.updateRecord("UPDATE loan SET amount=?, status=? WHERE loan_id=?", adjustedBalance, loanStatusAfter, relatedLoanId);

                    System.out.println("Payment updated and loan balance adjusted.");
                    break;

                case 17:
                    System.out.println("\n--- DELETE PAYMENT ---");
                    System.out.print("Enter Payment ID to Delete: ");
                    int delPayId = Integer.parseInt(sc.nextLine());

                
                    List<Map<String, Object>> payToDel = conf.fetchRecords("SELECT * FROM payment WHERE payment_id = ?", delPayId);
                    if (payToDel.isEmpty()) {
                        System.out.println("Payment not found.");
                        break;
                    }
                    Map<String, Object> payRow = payToDel.get(0);
                    int loanIdRef = Integer.parseInt(payRow.get("loan_id").toString());
                    double deletedAmt = 0;
                    if (payRow.get("amount_paid") != null) {
                        try { deletedAmt = Double.parseDouble(payRow.get("amount_paid").toString()); } catch (Exception e) {}
                    }

                   
                    List<Map<String, Object>> loanRefRows = conf.fetchRecords("SELECT * FROM loan WHERE loan_id = ?", loanIdRef);
                    if (!loanRefRows.isEmpty()) {
                        Object o = loanRefRows.get(0).get("amount");
                        double currentBal = 0;
                        if (o != null) {
                            try { currentBal = Double.parseDouble(o.toString()); } catch (Exception e) {}
                        }
                        double newBalAfterDelete = currentBal + deletedAmt;
                        String statusAfterDelete = (newBalAfterDelete <= 0) ? "Paid" : "Active";
                        conf.updateRecord("UPDATE loan SET amount=?, status=? WHERE loan_id=?", newBalAfterDelete, statusAfterDelete, loanIdRef);
                    }

                  
                    conf.deleteRecord("DELETE FROM payment WHERE payment_id=?", delPayId);
                    System.out.println("Payment deleted and loan balance adjusted.");
                    break;

                case 0:
                    System.out.println("Exiting system... Goodbye!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid Action! Try again.");
            }
        }
    }
}
