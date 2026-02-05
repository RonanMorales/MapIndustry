const template_compte = document.getElementById("template_compte");
const result_container = document.getElementById("compte_result");


const getAllAccounts = async () => {
    const response = await authenticatedFetch("http://10.129.19.18:3000/dashboard");
    const data = await response.json();
    return data;
}

const generateUsersRows = (users) => {
    users.forEach((user) => {
        const clone = document.importNode(template_compte.content, true);
        const compte_id = clone.querySelector('.compte_id');
        const compte_login = clone.querySelector('.compte_login');
        const compte_name = clone.querySelector('.compte_name');
        const compte_est_admin = clone.querySelector('.compte_est_admin');
        const edit_account_btn = clone.querySelector('.edit_account');
        const delete_account_btn = clone.querySelector('.delete_account');
        compte_id.innerText = user.id;
        compte_login.innerText = user.login;
        compte_name.innerText = user.nom;
        compte_est_admin.innerText = user.estadmin ? "Oui" : "Non";

        edit_account_btn.addEventListener("click", async () => {
            location.href = `../pages/modifierCompte.html?id=${user.id}`;
        })
        
        delete_account_btn.addEventListener("click", async () => {
            location.href = `../pages/suppressionCompteAdmin.html?id=${user.id}`;
        })

        result_container.appendChild(clone);
    })
}

const users = await getAllAccounts();
generateUsersRows(users);