const meetingPointForm = document.getElementById("meeting_point_form");
const ville1_input = document.getElementById("start");
const ville2_input = document.getElementById("end");
const ville1_datalist = document.getElementById("ville1_list");
const ville2_datalist = document.getElementById("ville2_list");
const result_latitude = document.getElementById("result_latitude");
const result_longitude = document.getElementById("result_longitude");
const rdv_msg = document.getElementById("rdv_msg");
const villes1 = [];
const villes2 = [];


meetingPointForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    let selected_city1;
    let selected_city2;
    villes1.forEach(city => {
        if (city.nom === ville1_input.value) {
            selected_city1 = city
        }
    });
    villes2.forEach(city => {
        if (city.nom === ville2_input.value) {
            selected_city2 = city
        }
    });

    if (selected_city1 && selected_city2) {
        await handleMeetingPoint(selected_city1, selected_city2);
        window.scrollTo(0, document.body.scrollHeight);
    } else {
        alert("Erreur : Vérifiez les villes entrées");
    }
})


ville1_input.addEventListener("input", async () => {
    const propositions_villes = await research(ville1_input.value);
    generateOptions(ville1_datalist, villes1, propositions_villes);
    if (ville1_input.value.length === 0) {
        villes1.length = 0;
        ville1_datalist.innerHTML = ""
    }
})


ville2_input.addEventListener("input", async () => {
    const propositions_villes = await research(ville2_input.value);
    generateOptions(ville2_datalist, villes2, propositions_villes);
    if (ville2_input.value.length === 0) {
        villes2.length = 0;
        ville2_datalist.innerHTML = ""
    }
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


const handleMeetingPoint = async (ville1, ville2) => {
    const response = await authenticatedFetch("http://10.129.19.18:3000/meetingPoint", {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ city_1: ville1, city_2: ville2}),
    });
    const data = await response.json();
    rdv_msg.style.display = "flex";
    result_latitude.innerText = `Latitude : ${data.latitude}`
    result_longitude.innerText = `Longitude : ${data.longitude}`
}


// Pour calculer la ville la plus proche : (en PL/SQL)

// Parcours de toutes les villes:

// pour chaque ville:
//     calculer la distance entre le point central et la ville
//     garder la ville la plus proche du point central
// renvoyer la ville la plus proche