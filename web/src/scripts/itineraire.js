const params = new URLSearchParams(document.location.search);
const id_itineraire = params.get("id");

const itinerary_name = document.getElementById("itinerary_name");
const from = document.getElementById("from");
const to = document.getElementById("to");
const template_itinerary = document.getElementById("template_itinerary");
const result_container = document.getElementById("results_container");
const suppr_fav_btn = document.getElementById("suppr_fav_btn");

const itineraire = JSON.parse(sessionStorage.getItem(`itineraire_${id_itineraire}`));

itinerary_name.innerHTML = `&nbsp${itineraire.nom}&nbsp`;
from.innerHTML = `&nbsp${itineraire.cities[0].nom}&nbsp`;
to.innerHTML = `&nbsp${itineraire.cities[itineraire.cities.length-1].nom}&nbsp`;


const generate_cities = (cities) => {
    result_container.innerHTML = "";
    cities.forEach((city) => {
        const clone = document.importNode(template_itinerary.content, true);
        const link = clone.querySelector("a");
        link.innerText = city.nom;
        link.href = `../pages/rechercheVille.html?city=${city.nom}`
        result_container.appendChild(link);
    })
}

generate_cities(itineraire.cities);

suppr_fav_btn.addEventListener("click", async () => {
    const user_response = confirm("Voulez-vous vraiment supprimer cet itinéraire ?");
    if (user_response) {
        const response = await authenticatedFetch("http://10.129.19.18:3000/deleteFav", {
            method: 'DELETE',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ itineraryId: itineraire.id }),
        });
        const data = await response.json();
        if (!data.ok) {
            alert("Erreur lors de la suppression de l'itinéraire");
        } else {
            alert("L'itinéraire a été supprimé");
            location.href = "../pages/mesItineraires.html";
        }
    }
})