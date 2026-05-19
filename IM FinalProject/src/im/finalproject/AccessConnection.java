/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package im.finalproject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class AccessConnection {

    public static Connection getConnection() throws SQLException {

        // path to MS Access .accdb file
        String dbPath = "C:\\Users\\User\\Documents\\Student Record System UPDATED (1).accdb";
        String url = "jdbc:ucanaccess://" + dbPath;
        return DriverManager.getConnection(url);
    }
}
