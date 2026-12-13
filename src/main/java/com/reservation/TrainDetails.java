
package com.reservation;

import java.sql.*;

public class TrainDetails {

    public static String getTrainName(int trainNumber) {

        String sql = "SELECT train_name FROM trains WHERE train_number=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, trainNumber);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("train_name");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return null;
    }
}
