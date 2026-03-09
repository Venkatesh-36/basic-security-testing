package servlets;
public class Person {
	int id;
	String name;
	int age;
	long mobile;
	String email;
	String password;
	String message;
	String file;
	Person(String name,int age,long mobile,String email,String password,String message,String file){
		this.name = name;
		this.age = age;
		this.mobile = mobile;
		this.email = email;
		this.password = password;
		this.message = message;
		this.file = file;
	}
}