const page_title = document.getElementById("page_title");
const delete_btn = document.getElementById("delete_btn");
const checkbox_confirmation_suppression = document.getElementById("checkbox");

let params = new URLSearchParams(document.location.search);
let id = params.get("id");

checkbox_confirmation_suppression.addEventListener("click", () => {
    if (checkbox_confirmation_suppression.checked) {
        delete_btn.disabled = false;
    } else {
    delete_btn.disabled = true;
    }
})

delete_btn.addEventListener("click", async (e) => {
    e.preventDefault();
    const data = await deleteAccount(id);
    alert(data.message);
    if (data.ok) {
        location.href = "../pages/gestionComptes.html";
    }
})

const deleteAccount = async (id_compte) => {
    const response = await authenticatedFetch("http://10.129.19.18:3000/deleteAccount", {
        method: 'DELETE',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ idAccount: id_compte }),
    });
    const data = await response.json();
    return data;
}

const response = await authenticatedFetch(`http://10.129.19.18:3000/profile?idAccount=${id}`);
const data = await response.json()

page_title.innerText = `Supprimer le Compte de ${data.user.nom}`