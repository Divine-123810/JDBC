package Lab2;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

   private static final String CONFIG_FILE = "db.properties";

   private static final String URL;
   private static final String USER;
   private static final String PASSWORD;

   static {
      Properties props = new Properties();
      try (InputStream in = new FileInputStream(CONFIG_FILE)) {
         props.load(in);
      } catch (IOException e) {

      }
      URL = value(props, "db.url", "DB_URL");
      USER = value(props, "db.user", "DB_USER");
      PASSWORD = value(props, "db.password", "DB_PASSWORD");
   }

   private static String value(Properties props, String key, String envName) {
      String fromFile = props.getProperty(key);
      if (fromFile != null && !fromFile.isBlank()) {
         return fromFile.trim();
      }
      String fromEnv = System.getenv(envName);
      if (fromEnv != null && !fromEnv.isBlank()) {
         return fromEnv.trim();
      }
      throw new IllegalStateException("Missing database setting '" + key
              + "'. Create " + CONFIG_FILE + " in the project folder (see db.properties.example).");
   }

   public static Connection getConnection() throws SQLException {
      return DriverManager.getConnection(URL, USER, PASSWORD);
   }
}