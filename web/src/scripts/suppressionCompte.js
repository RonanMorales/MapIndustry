const delete_btn = document.getElementById("delete_btn");
const checkbox_confirmation_suppression = document.getElementById("checkbox");

checkbox_confirmation_suppression.addEventListener("click", () => {
    if (checkbox_confirmation_suppression.checked) {
        delete_btn.disabled = false;
    } else {
    delete_btn.disabled = true;
    }
})

delete_btn.addEventListener("click", async (e) => {
    e.preventDefault();
    const response = await authenticatedFetch("http://10.129.19.18:3000/deleteAccount", {
        method: 'DELETE'
    });

    const data = await response.json();
    alert(data.message);
    if (data.ok) {
        localStorage.removeItem('token');
        location.href = "../pages/connexion.html";
    }
})