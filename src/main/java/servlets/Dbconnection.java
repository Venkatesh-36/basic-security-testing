package servlets;
import java.sql.Connection;
import java.sql.DriverManager;
public class Dbconnection {
	static Connection con;
	private static Dbconnection db;
	private Dbconnection(){
	}
	public static Dbconnection getInstance(){
		if(con==null) {
			try {
				Class.forName("com.mysql.cj.jdbc.Driver");
			    con = DriverManager.getConnection("jdbc:mysql://localhost:3306/form","root","Venkatesh.11");
			}
			catch(Exception e) {
				throw new RuntimeException(e);
			}
		}
		if(db == null) {
			db = new Dbconnection();
		}
		return db;
	}
	public Connection getConnection() {
		return con;
	}
}