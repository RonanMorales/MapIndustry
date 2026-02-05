const template_itinerary = document.getElementById("template_itinerary");
const template_no_itinerary = document.getElementById("template_no_itinerary");
const container = document.getElementById("results_container");

const response = await authenticatedFetch("http://10.129.19.18:3000/listFav");

const itineraires = await response.json();

if (itineraires.length === 0) {
    const clone = document.importNode(template_no_itinerary.content, true);
    const p = clone.querySelector('p');
    p.innerText = "Vous n'avez pas d'itinéraire enregistré";
    container.appendChild(clone);
} else {
    itineraires.forEach(itineraire => {
        const clone = document.importNode(template_itinerary.content, true);
        const a = clone.querySelector('a');
        a.innerText = itineraire.nom;
        a.href = `../pages/itineraire.html?id=${itineraire.id}`
        sessionStorage.setItem(`itineraire_${itineraire.id}`, JSON.stringify(itineraire))
        container.appendChild(clone);
    });
}


