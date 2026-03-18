package com.bank.system;

import java.sql.*;

public class PaymentService {

    public static String makePayment(int accId, double amount) {

        Connection bankCon = null;
        Connection merchantCon = null;

        try {
            bankCon = DBConnectionPool.getConnection();
            merchantCon = DBConnectionPool.getConnection();

            bankCon.setAutoCommit(false);
            merchantCon.setAutoCommit(false);

            PreparedStatement check = bankCon.prepareStatement(
                    "SELECT balance FROM accounts WHERE account_id=?");
            check.setInt(1, accId);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                bankCon.rollback();
                merchantCon.rollback();
                return "Error: Account not found";
            }

            double balance = rs.getDouble(1);

            if (balance < amount) {
                bankCon.rollback();
                merchantCon.rollback();
                return "Error: Insufficient Balance";
            }

            PreparedStatement debit = bankCon.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE account_id=?");
            debit.setDouble(1, amount);
            debit.setInt(2, accId);
            int r1 = debit.executeUpdate();

            PreparedStatement insert = merchantCon.prepareStatement(
                    "INSERT INTO merchant_transactions(account_id, amount, status) VALUES(?,?,?)");
            insert.setInt(1, accId);
            insert.setDouble(2, amount);
            insert.setString(3, "SUCCESS");
            int r2 = insert.executeUpdate();

            if (r1 == 1 && r2 == 1) {
                bankCon.commit();
                merchantCon.commit();

                String msg = "Payment Successful (2PC)\nMerchant Payment Completed: User "
                        + accId + " Amount: " + amount;
                System.out.println(msg);
                return msg;
            } else {
                bankCon.rollback();
                merchantCon.rollback();
                return "Error occurred - Transaction rolled back";
            }

        } catch (Exception e) {
            try {
                if (bankCon != null) bankCon.rollback();
                if (merchantCon != null) merchantCon.rollback();
            } catch (Exception ex) {}

            return "Error occurred - Transaction rolled back";

        } finally {
            try {
                if (bankCon != null) {
                    bankCon.setAutoCommit(true);
                    DBConnectionPool.releaseConnection(bankCon);
                }
                if (merchantCon != null) {
                    merchantCon.setAutoCommit(true);
                    DBConnectionPool.releaseConnection(merchantCon);
                }
            } catch (Exception e) {}
        }
    }
}