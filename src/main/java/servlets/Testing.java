package servlets;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
@MultipartConfig
@WebServlet("/auth/*")
public class Testing extends HttpServlet{
	protected void doGet(HttpServletRequest req,HttpServletResponse res) throws IOException, ServletException {
        String path = req.getPathInfo(); 
        if(path == null){
            res.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        switch(path){
            case "/register":
                getdata(req,res);
                break;
            case "/logout":
                logout(req,res);
                break;
            default:
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
	protected void logout(HttpServletRequest req,HttpServletResponse res) throws IOException, ServletException {
		 HttpSession session = req.getSession(false);
	     if(session != null){
	         session.invalidate();
	     }
	     res.setStatus(HttpServletResponse.SC_OK);
	}
	protected void getdata(HttpServletRequest req,HttpServletResponse res) throws IOException, ServletException {
		 HttpSession session = req.getSession(false);
		 if(session == null || session.getAttribute("email") == null){
		      res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		      res.setContentType("application/json");
		      res.setCharacterEncoding("UTF-8");
		      res.getWriter().write("{\"error\": \"User not logged in\"}");
		      return;
		 }
		 String email = (String) session.getAttribute("email");
		 System.out.println(email);
		 List<Person> persons = new ArrayList<>();
         Dbworks dw = new Dbworks();
         persons = dw.getPerson(email);
         Gson gson = new Gson();
         String json = gson.toJson(persons);
         res.setContentType("application/json");
		 res.setCharacterEncoding("UTF-8");
		 res.getWriter().write(json);
	}
    protected void doPost(HttpServletRequest req,HttpServletResponse res) throws IOException, ServletException {
        String path = req.getPathInfo(); 
        if(path == null){
            res.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        switch(path){
            case "/signup":
                signup(req,res);
                break;
            case "/signin":
                login(req,res);
                break;
            case "/register":
                person(req,res);
                break;
            default:
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
	protected void person(HttpServletRequest req,HttpServletResponse res) throws IOException, ServletException {
		res.setContentType("application/json");
		res.setCharacterEncoding("UTF-8");
		String name = req.getParameter("name");
		String agestr = req.getParameter("age");
		String mobilestr = req.getParameter("mobile");
		String email = req.getParameter("email");
		String password = req.getParameter("password");
		String msg = req.getParameter("message");
		Part file = req.getPart("file");
		String filename = req.getPart("file").getSubmittedFileName();
		String dir = getServletContext().getRealPath("/")+"uploads/";
		File uploadDir = new File(dir);
		if(!uploadDir.exists()){
		    uploadDir.mkdirs();
		}
		String path = "uploads/"+filename;
		file.write(dir+filename);
		if(email == null || password == null || name == null || mobilestr == null || agestr == null || file == null || msg == null){
		    res.getWriter().write("{\"status\":\"error\",\"message\":\"valid data required.\"}");
		    return;
		}
		if(email.trim().isEmpty() || password.trim().isEmpty() || name.trim().isEmpty() || mobilestr.trim().isEmpty() || agestr.trim().isEmpty() || msg.trim().isEmpty()){
		     res.getWriter().write("{\"status\":\"error\",\"message\":\"Fields cannot be empty\"}");
		     return;
		}
		if(name.length() < 3 && !name.matches("[a-zA-Z]+")){
		       res.getWriter().write("{\"status\":\"error\",\"message\":\"name must be at least 3 characters\"}");
		       return;
		}
		String emailRegex ="[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$";
		if (!email.matches(emailRegex)){
		      res.getWriter().write("{\"status\":\"error\",\"message\":\"Invalid email format\"}");
		      return;
		}
		if(password.length() < 8){
		      res.getWriter().write("{\"status\":\"error\",\"message\":\"Password must be at least 8 characters\"}");
		      return;
		}
		if(!password.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$")){
		      res.getWriter().write("{\"status\":\"error\",\"message\":\"Minimum 8 characters, including 1 uppercase letter, 1 number, and 1 special character.\"}");
		      return;
		}
		if(!mobilestr.matches("\\d{10}")){
		      res.getWriter().write("{\"status\":\"error\",\"message\":\"mobile number must be 10 numbers\"}");
		      return;
		}
		String type = file.getContentType();
		if(type == null || !type.startsWith("image/")){
			res.getWriter().write("{\"status\":\"error\",\"message\":\"File Only accept Images only.\"}");
		    return;
		}
		long size = 20l*1024*1024;
		if(file.getSize() > size){
			res.getWriter().write("{\"status\":\"error\",\"message\":\"File must below 20MB.\"}");
		    return;
		}
		int age = 0;
		Long mobile = 0l;
		try{
		    age = Integer.parseInt(agestr);
		    if (age < 1 || age > 120) {
		    	res.getWriter().write("{\"status\":\"error\",\"message\":\"age must be in 1 to 120.\"}");
			    return;
	        }
		    mobile = Long.parseLong(mobilestr);
		}catch(NumberFormatException e){
		    res.getWriter().write("{\"status\":\"errorNumber\"}");
		    return;
		}
		HttpSession session = req.getSession(false); 
		if (session == null || session.getAttribute("email") == null) {
			res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		    res.getWriter().write("{\"status\":\"error\",\"message\":\"Session expired or not logged in\"}");
		    return;
		}
		String user = (String) session.getAttribute("email");
		Person p = new Person(name,age,mobile,email,password,msg,path);
		Dbworks dw = new Dbworks();
		boolean success = false;
		try{
			success = dw.addPerson(p,user);
		}catch(SQLException e){
			e.printStackTrace();
		}
		String json = success ? "{\"status\":\"success\"}" : "{\"status\":\"error\"}";
		res.getWriter().write(json);
	}
	protected void signup(HttpServletRequest req,HttpServletResponse res) throws IOException, ServletException {
		res.setContentType("application/json");
		res.setCharacterEncoding("UTF-8");
		String name = req.getParameter("name");
		String email = req.getParameter("email");
		String password = req.getParameter("password");
		if(email == null || password == null || name == null){
		    res.getWriter().write("{\"status\":\"error\",\"message\":\"Email and password are required\"}");
		    return;
		}
		if(email.trim().isEmpty() || password.trim().isEmpty() || name.trim().isEmpty()){
		     res.getWriter().write("{\"status\":\"error\",\"message\":\"Fields cannot be empty\"}");
		     return;
		}
		if(name.length() < 3 && !name.matches("[a-zA-Z]+")){
		       res.getWriter().write("{\"status\":\"error\",\"message\":\"Password must be at least 6 characters\"}");
		       return;
		}
		String emailRegex ="[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$";
		if (!email.matches(emailRegex)){
		      res.getWriter().write("{\"status\":\"error\",\"message\":\"Invalid email format\"}");
		      return;
		 }
		 if(password.length() < 8){
		       res.getWriter().write("{\"status\":\"error\",\"message\":\"Password must be at least 6 characters\"}");
		       return;
		 }
		 if(!password.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$")){
		      res.getWriter().write("{\"status\":\"error\",\"message\":\"Minimum 8 characters, including 1 uppercase letter, 1 number, and 1 special character.\"}");
		      return;
		 }
		 User u = new User(name,email,password);
		 Dbworks dw = new Dbworks();
		 boolean success = false;
		 try {
			success = dw.addUser(u);
		 }catch (SQLException e) {
			e.printStackTrace();
		 }
	     if(success){
	        HttpSession session = req.getSession(true);
	        session.setAttribute("email", email);
		    session.setMaxInactiveInterval(300);
	        res.getWriter().write("{\"status\":\"success\"}");
	     }else{
	        res.getWriter().write("{\"status\":\"error\"}");
	     }
	}
	protected void login(HttpServletRequest req,HttpServletResponse res) throws IOException, ServletException{
		String email = req.getParameter("email");
		String password = req.getParameter("password");
		System.out.println(email+"  "+password);
		res.setContentType("application/json");
		res.setCharacterEncoding("UTF-8");
		if(email == null || password == null){
		    res.getWriter().write("{\"status\":\"error\",\"message\":\"Email and password are required\"}");
		    return;
		}
		if(email.trim().isEmpty() || password.trim().isEmpty()){
		     res.getWriter().write("{\"status\":\"error\",\"message\":\"Fields cannot be empty\"}");
		     return;
		}
		String emailRegex ="[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$";
		if (!email.matches(emailRegex)){
		      res.getWriter().write("{\"status\":\"error\",\"message\":\"Invalid email format\"}");
		      return;
		 }
		 if(password.length() < 8){
		       res.getWriter().write("{\"status\":\"error\",\"message\":\"Password must be at least 6 characters\"}");
		       return;
		 }
		 Dbworks dw = new Dbworks();
		 boolean success = false;
		 try{
			 success = dw.loguser(email,password);
		 }catch (SQLException e) {
			 e.printStackTrace();
		 } 
		 if(success) {
			 HttpSession session = req.getSession(true);
		     session.setAttribute("email", email);
		     session.setMaxInactiveInterval(300);
		     String str = session.getAttribute("email").toString();
		 }
		 String json = success ? "{\"status\":\"success\"}" : "{\"status\":\"error\"}";
		 res.getWriter().write(json);
	}
}