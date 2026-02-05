const form = document.getElementById("form");
const nom = document.getElementById("nom");
const submit_btn = document.getElementById("submit_btn");

submit_btn.disabled = true;

nom.addEventListener("input", () => {
    if (nom.value) {
        submit_btn.disabled = false;
    } else {
        submit_btn.disabled = true;
    }
})

form.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (nom.value) {
        const routes = JSON.parse(sessionStorage.getItem("routes"))
        await addItineraryToFav(routes, nom.value)
    }
})


const addItineraryToFav = async (routes, name) => {
    const response = await authenticatedFetch("http://10.129.19.18:3000/saveFav", {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ itinerary: routes, name: name }),
    });
    const data = await response.json();
    if (data.ok) {
        alert("Itinéraire enregistré");
        location.href = "../pages/mesItineraires.html"
    } else {
        alert("Erreur lors de l'enregistrement");
    }
}