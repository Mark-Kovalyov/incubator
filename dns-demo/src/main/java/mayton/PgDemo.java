package mayton;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class PgDemo {

    public static void main(String[] args) throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:postgresql://172.20.80.1:5432/dht", "mayton", "cyberman");
        Statement st=connection.createStatement();
        st.execute("create table test(id int)");
        connection.close();
    }

}
