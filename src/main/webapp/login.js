const form = document.getElementById("formlogin");
form.addEventListener("submit",(event)=>{
    event.preventDefault();
    const email =form.email.value;
    const password = form.pass.value;
    let valid = true;
    if(email === "" || pass === "" || pass.length < 8){
	    valid = false;
		alert("Enter the correct value");
		form.reset();
	}
	else if(!/^[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}$/i.test(email)){
		valid = false;
		alert("Enter the correct value");
		form.reset();
	}
	if(valid){
        fetch("auth/signin",{
            method:"POST",
			headers: {
			     "Content-Type": "application/x-www-form-urlencoded"
		    },
		    body: new URLSearchParams({
				  email: email,
				  password: password
			}),
			credentials: "include"
        })
		.then(res=>res.json())
        .then(data=>{
            console.log(data);
            alert(data.status);
			if(data.status != "error"){
				window.location.href = "form";
			}
         }).catch(error=>{
            console.log(error);
            alert("error");
         })
	}
})