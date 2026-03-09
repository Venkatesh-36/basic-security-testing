<% if ((session == null || session.getAttribute("email") == null)){response.sendRedirect("login.html");} %>
<!DOCTYPE html>
<html>
	<head>
		<meta charset="UTF-8">
		<title>Insert title here</title>
		<link rel="stylesheet" href="form.css">
		<script src="form.js" defer></script>
	</head>
	<body>
		<div id="container">
			<div id="content">
			    <center><h1>Simple Form</h1></center>
				<form id="simpleForm" enctype="multipart/form-data">
					<label for="name">Name :
						<br><input id="name" type="text" required minlength="3" pattern="[a-zA-Z]+" title="Plase Enter the valid name.">
					</label>
					<br>
					<label for="age">Age :
						<br><input id="age" type="number" required min="1" max="120" title="Please enter a valid age between 1 and 120">
					</label>
					<br>
					<label for="mobile">Mobile :
						<br><input id="mobile" type="tel" pattern="\d{10}" required title="Please enter a valid 10-digit mobile number">
					</label>
					<br>
					<label for="email">Email :
						<br><input id="email" type="email" required pattern="[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}$" title="Please enter a valid email address">
					</label>
					<br>
					<label for="password">Password :
						<br><input id="password" type="password" required minlength="8" pattern="^(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,}$" title="Minimum 8 characters, including 1 uppercase letter, 1 number, and 1 special character.">
					</label>
					<br>
					<label for="msg">Message :
						<br><input id="msg" type="text" required maxlength = "120">
					</label>
					<br>
					<label for="file">File :
						<input id="file" type="file" accept="image/*" required>
					</label>
					<br>
					<button id="show">Show Details</button>
					<button type="submit" id="btn">Submit</button>
				</form>
			</div>
		</div>
	</body>
</html>