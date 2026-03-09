package servlets;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
@WebFilter("/*")
public class AuthFilter extends HttpFilter implements Filter {
	public void destroy() {}
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		String path = ((HttpServletRequest) request).getServletPath();
		System.out.println(path);
		if (path.startsWith("/auth") || path.contains("/login.html") || path.contains("/signup.html") || path.endsWith("login.js") || path.endsWith("signup.js") || path.endsWith(".css")) {
			System.out.println("log");
			chain.doFilter(request, response);
			return;
		}
		HttpSession session = ((HttpServletRequest) request).getSession(false);
		System.out.println("\n\n\n\n\n\n\n\n\n\n\n");
		System.out.println(session);
		try {
			System.out.println(session.getAttribute("email"));
		}catch(Exception e) {}
		if (session == null || session.getAttribute("email") == null) {
			System.out.println("pro");
			((HttpServletResponse) response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write("{\"error\": \"User not logged in\"}");
			return;
		}
		chain.doFilter(request, response);
	}
	public void init(FilterConfig fConfig) throws ServletException {}
}