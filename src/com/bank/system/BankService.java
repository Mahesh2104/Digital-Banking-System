package com.bank.system;

import java.sql.*;

public class BankService {

    public static String transferMoney(int fromId, int toId, double amount) {

        Connection con = null;

        try {
            con = DBConnectionPool.getConnection();
            con.setAutoCommit(false);

            PreparedStatement check = con.prepareStatement(
                    "SELECT balance FROM accounts WHERE account_id=?");
            check.setInt(1, fromId);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                con.rollback();
                return "Error: Sender not found";
            }

            double balance = rs.getDouble(1);

            if (balance < amount) {
                con.rollback();
                return "Error: Insufficient Balance";
            }

            PreparedStatement debit = con.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE account_id=?");
            debit.setDouble(1, amount);
            debit.setInt(2, fromId);
            int r1 = debit.executeUpdate();

            PreparedStatement credit = con.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE account_id=?");
            credit.setDouble(1, amount);
            credit.setInt(2, toId);
            int r2 = credit.executeUpdate();

            if (r1 == 1 && r2 == 1) {
                con.commit();
                String msg = "Transfer Successful\nBank Transfer Completed: "
                        + fromId + " -> " + toId + " Amount: " + amount;
                System.out.println(msg);
                return msg;
            } else {
                con.rollback();
                return "Error occurred - Transaction rolled back";
            }

        } catch (Exception e) {
            try { if (con != null) con.rollback(); } catch (Exception ex) {}
            return "Error occurred - Transaction rolled back";

        } finally {
            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    DBConnectionPool.releaseConnection(con);
                }
            } catch (Exception e) {}
        }
    }
}