package servlets;
public class User {
	int id;
	String name;
	String email;
	String password;
	User(String name,String email,String password){
		this.name = name;
		this.email = email;
		this.password = password;
	}
	public String display() {
		return "Name : "+name+"Email : "+email+"Password : "+password;
	}
}