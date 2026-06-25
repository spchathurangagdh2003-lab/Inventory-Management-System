package com.aiinventory.dao;

import com.aiinventory.model.User;
import com.aiinventory.util.DBConnection;
import com.aiinventory.util.PasswordUtil;
import com.aiinventory.util.LogUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    public User login(String username, String password) {

        User user = null;

        String sql = "SELECT user_id, full_name, username, password, role, status "
                + "FROM users "
                + "WHERE username = ? "
                + "AND status = 'ACTIVE'";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = DBConnection.getConnection();
            ps = con.prepareStatement(sql);

            ps.setString(1, username);

            rs = ps.executeQuery();

            if (rs.next()) {

                String storedPassword = rs.getString("password");
                boolean passwordMatched = false;

                if (PasswordUtil.isHashedPassword(storedPassword)) {

                    passwordMatched = PasswordUtil.verifyPassword(
                            password,
                            storedPassword
                    );

                } else {

                    // For old plain text passwords like admin123 and staff123
                    passwordMatched = storedPassword.equals(password);

                    if (passwordMatched) {

                        String hashedPassword =
                                PasswordUtil.hashPassword(password);

                        updatePasswordHash(
                                rs.getInt("user_id"),
                                hashedPassword
                        );
                    }
                }

                if (passwordMatched) {

                    user = new User();

                    user.setUserId(rs.getInt("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setUsername(rs.getString("username"));

                    // Do not store password in session object
                    user.setPassword("");

                    user.setRole(rs.getString("role"));
                    user.setStatus(rs.getString("status"));
                }
            }

        } catch (Exception e) {

            System.out.println("Login Error in UserDAO");
            e.printStackTrace();

        } finally {

            try {
                if (rs != null) {
                    rs.close();
                }

                if (ps != null) {
                    ps.close();
                }

                if (con != null) {
                    con.close();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return user;
    }

    private void updatePasswordHash(int userId, String hashedPassword) {

        String sql = "UPDATE users SET password = ? WHERE user_id = ?";

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = DBConnection.getConnection();
            ps = con.prepareStatement(sql);

            ps.setString(1, hashedPassword);
            ps.setInt(2, userId);

            ps.executeUpdate();

        } catch (Exception e) {

            System.out.println("Password Hash Update Error");
            e.printStackTrace();

        } finally {

            try {
                if (ps != null) {
                    ps.close();
                }

                if (con != null) {
                    con.close();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}