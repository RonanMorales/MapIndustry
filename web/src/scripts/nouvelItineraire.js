const ajt_fav_btn = document.getElementById("ajt_fav_btn");
const list_POI_btn = document.getElementById("list_POI_btn");

const itineraryForm = document.getElementById("calcul_itineraire");

const ville1_input = document.getElementById("start");
const ville2_input = document.getElementById("end");

const ville1_datalist = document.getElementById("ville1_list");
const ville2_datalist = document.getElementById("ville2_list");

const result_container = document.getElementById("results_container");

const template_itinerary = document.getElementById("template_itinerary");

const villes1 = [];
const villes2 = [];

let generated_itinerary = []


itineraryForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    await handleSearch();
})

const handleSearch = async () => {
    let selected_city1;
    let selected_city2;
    villes1.forEach(city => {
        if (city.nom === ville1_input.value) {
            selected_city1 = city;
        }
    });
    villes2.forEach(city => {
        if (city.nom === ville2_input.value) {
            selected_city2 = city;
        }
    });
    
    if (selected_city1 && selected_city2) {
        await handleItineraryCreation(selected_city1, selected_city2);
    } else {
        alert("Erreur : Vérifiez les villes entrées");
    }
}


ville1_input.addEventListener("input", async () => {
    await handleInput(ville1_input, ville1_datalist, villes1);
})


ville2_input.addEventListener("input", async () => {
    await handleInput(ville2_input, ville2_datalist, villes2);
})

const handleInput = async (ville_input, ville_datalist, villes) => {
    result_container.innerHTML = "";
    ajt_fav_btn.disabled = true;
    list_POI_btn.disabled = true;
    const propositions_villes = await research(ville_input.value);
    generateOptions(ville_datalist, villes, propositions_villes);
    if (ville_input.value.length === 0) {
        villes.length = 0;
        ville_datalist.innerHTML = "";
    }
}


const research = async (str) => {
    const response = await authenticatedFetch("http://10.129.19.18:3000/research", {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ research: str }),
    });
    const data = await response.json();
    return data;
}

const generateOptions = (datalist, listeVille, cities) => {
    listeVille.length = 0;
    datalist.innerHTML = "";
    cities.forEach(city => {
        const option = document.createElement("option");
        option.value = city.nom;
        listeVille.push(city);
        datalist.appendChild(option);
    })
}


const handleItineraryCreation = async (ville1, ville2) => {
    const response = await authenticatedFetch("http://10.129.19.18:3000/newItinerary", {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ from: ville1.id, to: ville2.id}),
    });
    const data = await response.json();
    const { cities, routes_id: routes } = data;
    sessionStorage.setItem("routes", JSON.stringify(routes));
    sessionStorage.setItem("cities", JSON.stringify(cities));
    ajt_fav_btn.disabled = false;
    list_POI_btn.disabled = false;
    generate_cities(cities)
}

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

await handleInput(ville1_input, ville1_datalist, villes1);
await handleInput(ville2_input, ville2_datalist, villes2);

if (ville1_input.value && ville1_input.value) {
    await handleSearch();
} else {
    ajt_fav_btn.disabled = true;
    list_POI_btn.disabled = true;
}

ajt_fav_btn.addEventListener("click", () => {
    location.href = "../pages/ajoutFav.html";
})

list_POI_btn.addEventListener("click", () => {
    location.href = "../pages/listePOI.html";
})