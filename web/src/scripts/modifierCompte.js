const page_title = document.getElementById("page_title");
const login_input = document.getElementById("login");
const nom_input = document.getElementById("nom");
const password_input = document.getElementById("password");
const form = document.getElementById("form");

let params = new URLSearchParams(document.location.search);
let id = params.get("id");

const response = await authenticatedFetch(`http://10.129.19.18:3000/profile?idAccount=${id}`);
const data = await response.json()

page_title.innerText = `Modifier le Compte de ${data.user.nom}`

login_input.value = data.user.login
nom_input.value = data.user.nom



form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const login = login_input.value;
    const nom = nom_input.value;
    const password = password_input.value;

    const response = await authenticatedFetch("http://10.129.19.18:3000/setAccount", {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ idAccount: id, newLogin: login, newName: nom, newPassword: password }),
    });

    const data = await response.json();
    alert(data.message);
    if (data.ok) {
        location.href = "../pages/gestionComptes.html";
    }
})