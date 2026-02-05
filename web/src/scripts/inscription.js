document.addEventListener('submit', async (e) => {
    e.preventDefault();
    const login = document.getElementById("login").value;
    const password = document.getElementById("password").value;
    
    const response = await fetch('http://10.129.19.18:3000/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ login, password }),
    });
    const data = await response.json();
    if (data.ok) {
        alert("Compte créé !");
        location.href="../pages/connexion.html";
    } else {
        showDialogBox(data.message);
    }
});


const showDialogBox = (text) => {
    const msg = document.getElementById("dialogMsg");
    msg.innerText = text;
    const dialog = document.getElementById("dialog");
    dialog.showModal();
}

const hideDialogBox = () => {
    const dialog = document.getElementById("dialog");
    dialog.close();
}



// pour gérer l'affichage du mdp ou pas
const inputPassword = document.getElementById('password');
const showPasswordCheckbox = document.getElementById('showPwd');
showPasswordCheckbox.addEventListener("click", () => {
    if (showPasswordCheckbox.checked) {
        inputPassword.type = "text";
    } else {
        inputPassword.type = "password";
    }
})