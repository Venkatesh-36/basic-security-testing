document.getElementById("simpleForm").addEventListener("submit",(event)=>{
	event.preventDefault()
    let data = new FormData();
	let name = document.getElementById("name").value.trim();
	let age = document.getElementById("age").value.trim();
	let email = document.getElementById("email").value.trim();
	let password= document.getElementById("password").value.trim();
	let msg = document.getElementById("msg").value.trim();
	let mobile = document.getElementById("mobile").value.trim();
	let file =document.getElementById("file").files[0];
	let valid = true;
	let max = 20*1024*1024;
	if(name === "" || age === "" || email === "" || password === "" || msg === "" || mobile === "" || name.length < 3 ){
		alert("enter the data");
		valid = false;
	}
	else if(!file){
		alert("select the file");
		valid = false;
	}
	else if(password.length < 8){
		alert("Enter the valid password");
		valid = false;
	}
	else if(!/^(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,}$/.test(password)){
	    valid = false;
	    alert("Minimum 8 characters, including 1 uppercase letter, 1 number, and 1 special character.");
	}
	else if(!/\d{10}/.test(mobile)){
		alert("Enter the valid mobile Number");
		valid = false;
	}
	else if(!/^[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}$/i.test(email)){
	    valid = false;
		alert("Enter the correct email");
    }
	else if(!/^[a-zA-Z ]+$/.test(name)){
		valid = false;
		alert("Enter the correct name");
	}
	else if(file.size > max){
		valid = false;
		alert("File size is large.");
	}
	else if(!file.type.startsWith("image/")){
	    alert("Please select a valid image file");
	    valid = false;
	}
	data.append("name",name);
	data.append("age",age);
	data.append("mobile",mobile);
	data.append("email",email);
	data.append("password",password);
	data.append("message",msg);
	data.append("file",file);
	if(valid){
	    fetch("auth/register",{
			 method:"POST",
		     body:data,
			 credentials: "include"
		})
		.then(res => {
			 if(res.status === 401){
			     window.location.href = "/Testing/login.html"; 
			 } 
			 else{
			     return res.json();
			 }
		})
		.then(result=>{
			console.log(result)
			if(result.status == "success"){
				alert("success");
			}
			else{
				alert("error: ");
				document.getElementById("simpleForm").reset();
			}
			console.log(result);
		})
		.catch(error=>{
			console.log(error);
		})
	}
});
document.getElementById("show").addEventListener("click",(event)=>{
	event.preventDefault();
	fetch("auth/register",{
	    method:"GET",
		credentials: "include"
	})
	.then(res => {
	    if(res.status === 401){
	        window.location.href = "login.html"; 
	    } else {
	        return res.json();
	    }
	})
	.then(res=>{
		console.log(res);
		display(res);
	})
	.catch(err=>{
		console.log(err);
	})
})
function display(result){
	document.body.innerHTML = "";
	for(let i=0;i<result.length;i++){
		let main = document.createElement("div");
		main.className = "main";
		let id = document.createElement("h3");
		let name = document.createElement("h3");
		let age = document.createElement("h3");
		let mobile = document.createElement("h3");
		let email = document.createElement("h3");
		let password = document.createElement("h3");
		let message = document.createElement("h3");
		let file = document.createElement("a");
		id.innerText = result[i].id;
		name.innerText = result[i].name;
		age.innerText = result[i].age;
		mobile.innerText = result[i].mobile;
		email.innerText = result[i].email;
		password.innerText = result[i].password;
		message.innerText = result[i].message;
		file.innerText = result[i].file;
		file.setAttribute("href", file.innerText);
		main.appendChild(id);
		main.appendChild(name);
		main.appendChild(age);
		main.appendChild(mobile);
		main.appendChild(email);
		main.appendChild(password);
		main.appendChild(message);
		main.appendChild(file);
		document.body.append(main);
	}
	let box = document.createElement("div");
	box.className = "boxbtn";
	let btnlog = document.createElement("button");
	btnlog.id="logbtn";
	btnlog.innerText = "Log Out";
	let btnform = document.createElement("button");
	btnform.id="formbtn";
	btnform.innerText = "Form Page";
	box.append(btnlog);
	box.append(btnform);
	document.body.append(box);	
	document.getElementById("logbtn").addEventListener("click",(event)=>{
		event.preventDefault();
			fetch("auth/logout",{
			    method:"GET",
				credentials: "include"
			})
			.then(() => {
				window.location.href="/Testing/login.html";
			})
	})
	document.getElementById("formbtn").addEventListener("click",(event)=>{
		event.preventDefault();
		window.location.href="form";
	})
}