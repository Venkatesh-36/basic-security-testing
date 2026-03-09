const form = document.getElementById("signupform");
form.addEventListener("submit",(event)=>{
     event.preventDefault();
     const name = form.name.value.trim();
     const email = form.email.value.trim();
     const pass = form.pass.value.trim();
	 let valid = true;
	 if(email === "" || name === "" || pass === "" || name.length < 3 || pass.length < 8){
		valid = false;
		alert("Enter the correct values");
	 }
	 else if(!/^[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}$/i.test(email)){
		valid = false;
		alert("Enter the correct email");
	 }
	 else if(!/^[a-zA-Z ]+$/.test(name)){
		valid = false;
		alert("Enter the correct name");
	 }
	 else if(!/^(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,}$/.test(pass)){
		 valid = false;
		 alert("Minimum 8 characters, including 1 uppercase letter, 1 number, and 1 special character.");
	 }
	 if(valid){
        fetch("auth/signup",{
             method:"POST",
			 headers: {
				 "Content-Type": "application/x-www-form-urlencoded"
			 },
			 body: new URLSearchParams({
				 name: name,
				 email:email,
				 password: pass
		     }),
			 credentials: "include"
        })
		.then(res=>res.json())
        .then(data=>{
			console.log(data);
             alert(data.status);
             window.location.href = "form";
        })
        .catch(err=>{
             alert(err.message);
        });
     }
});