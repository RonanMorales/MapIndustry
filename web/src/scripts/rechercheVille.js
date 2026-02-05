const template_poi = document.getElementById("template_poi");
const recherche_input = document.getElementById("recherche_input");
const ville_datalist = document.getElementById("ville_list");
const result_container = document.getElementById("poi_result");
const villes = [];

let params = new URLSearchParams(document.location.search);
let city = params.get("city");

if (city) {
    recherche_input.value = city;
}

recherche_input.addEventListener("input", async () => {
    await handleSearch();
})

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

const generatePOIs = (listePOI) => {
    listePOI.forEach((poi) => {
        const clone = document.importNode(template_poi.content, true);
        const p = clone.querySelector('p');
        p.innerText = poi.nom;
        const container = clone.querySelector('.poi_theme_container');
        poi.themes.forEach((theme) => {
            const theme_span = document.createElement("span")
            theme_span.innerText = theme;
            container.appendChild(theme_span);
        })
        p.addEventListener("click", () => {
            sessionStorage.setItem(`poi_${poi.id}`, JSON.stringify(poi));
            location.href = `../pages/infoPOI.html?id=${poi.id}`
        })
        result_container.appendChild(clone);
    })
}

const handleSearch = async () => {
    const propositions_villes = await research(recherche_input.value);
    generateOptions(ville_datalist, villes, propositions_villes);
    if (recherche_input.value.length === 0) {
        villes.length = 0;
        ville_datalist.innerHTML = "";
    }
    let selected_city;
    villes.forEach(async (city) => {
        if (city.nom === recherche_input.value) {
            selected_city = city;
        }
    });
    if (selected_city) {
        const response = await authenticatedFetch(`http://10.129.19.18:3000/pointsOfInterest?city_id=${selected_city.id}`);
        const data = await response.json();
        generatePOIs(data);
    } else {
        result_container.innerHTML = "";
    }
}

await handleSearch();