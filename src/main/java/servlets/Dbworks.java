package servlets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;
public class Dbworks {
	Connection con = Dbconnection.getInstance().getConnection();
	PreparedStatement ps;
	public boolean addPerson(Person p,String user) throws SQLException {
		String query = "INSERT INTO person (name,age,mobile,email,password,message,file_path) VALUES (?,?,?,?,?,?,?)";
		String query1 = "INSERT INTO relations (pid,uid) VALUES (?,?)";
		try {
			ps = con.prepareStatement(query,Statement.RETURN_GENERATED_KEYS);
			ps.setString(1,p.name);
			ps.setInt(2,p.age);
			ps.setString(3,String.valueOf(p.mobile));
			ps.setString(4,p.email);
			ps.setString(5,p.password);
			ps.setString(6,p.message);
			ps.setString(7,p.file);
			ps.executeUpdate();
			try{
                ResultSet rs = ps.getGeneratedKeys();
            	if(rs.next()) {
            		p.id = rs.getInt(1);
            	}
            }catch(SQLException e) {
            	e.printStackTrace();
            }
			int uid = getId(user);
			ps = con.prepareStatement(query1);
			ps.setInt(1,p.id);
			ps.setInt(2,uid);
			ps.executeUpdate();
		}catch(SQLException e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}
	public int getId(String email) {
		String query = "SELECT uid from user where email = '"+email+"'";
		int uid = 0;
		try {
	   		ps = con.prepareStatement(query);
			ResultSet rs = ps.executeQuery();
   	        while (rs.next()) {
                uid = rs.getInt("uid");
   			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return uid;
	}
	public boolean addUser(User u) throws SQLException {
		Argon2 argon2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
		String hashed = argon2.hash(3, 65536, 1, u.password.toCharArray());
		argon2.wipeArray(u.password.toCharArray());
		String query = "INSERT INTO user (name,email,password) VALUES (?,?,?)";
		try {
			ps = con.prepareStatement(query,Statement.RETURN_GENERATED_KEYS);
			ps.setString(1,u.name);
			ps.setString(2,u.email);
			ps.setString(3,hashed);
			ps.executeUpdate();
			try{
                ResultSet rs = ps.getGeneratedKeys();
            	if(rs.next()) {
            		u.id = rs.getInt(1);
            	}
            }catch(SQLException e) {
            	e.printStackTrace();
            }
		}catch(SQLException e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}
	public boolean loguser(String email,String pass) throws SQLException {
		Argon2 argon2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
		String hashed = argon2.hash(3, 65536, 1,pass.toCharArray());
		argon2.wipeArray(pass.toCharArray());
		String query = "SELECT 1 FROM user WHERE email = ? AND password = ?";
		try {
	   		ps = con.prepareStatement(query);
			ps.setString(1,email);
			ps.setString(2,hashed);
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	public List<Person> getPerson(String mail) {
		List<Person> persons = new ArrayList<>();
		String query = "SELECT p.pid,p.name,p.age,p.mobile,p.email,p.password,p.message,p.file_path from person p join relations r on p.pid=r.pid join user u on u.uid=r.uid where u.email = '"+mail+"'";
		try {
	   		ps = con.prepareStatement(query);
			ResultSet rs = ps.executeQuery();
   	        while (rs.next()) {
                int pid = rs.getInt("pid");
   				String name = rs.getString("name");
   				int age = rs.getInt("age");
   				String mobilestr = rs.getString("mobile");
   				long mobile = Long.parseLong(mobilestr);
   				String email = rs.getString("email");
   				String password = rs.getString("password");
   				String msg = rs.getString("message");
   				String file_path = rs.getString("file_path");
   				Person p = new Person(name,age,mobile,email,password,msg,file_path);
   				p.id = pid;
   				persons.add(p);
   			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return persons;
	}
}