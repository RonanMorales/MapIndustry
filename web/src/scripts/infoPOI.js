let params = new URLSearchParams(document.location.search);
let poi_id = params.get("id");

const page_title = document.getElementById("title");
const result_container = document.getElementById("POI_result");
const result_template = document.getElementById("template_POI");
const clone = document.importNode(result_template.content, true);
const latitude = clone.getElementById("latitude");
const longitude = clone.getElementById("longitude");
const distancedepuislecentre = clone.getElementById("distancedepuislecentre");
const PMR = clone.getElementById("PMR");
const theme_container = clone.getElementById("theme_container");


const poi = JSON.parse(sessionStorage.getItem(`poi_${poi_id}`));

page_title.innerText = poi.nom;

latitude.innerHTML = `<span>Latitude :</span> ${poi.latitude}`;
longitude.innerHTML = `<span>Longitude :</span> ${poi.longitude}`;
distancedepuislecentre.innerHTML = `<span>Distance depuis le centre :</span> ${poi.distancedepuislecentre} km`;
PMR.innerHTML = `<span>Accessible PMR :</span> ${poi.accessiblepmr ? "Oui" : "Non"}`;
poi.themes.forEach(theme => {
    const div = document.createElement("div");
    div.innerText = theme;
    theme_container.appendChild(div);
});

result_container.appendChild(clone);

const noter = document.getElementById("noter");
const noteSelect = document.getElementById("noteSelect");

noter.addEventListener("click", async () => {
    const note = parseInt(noteSelect.value)
    if (0 < note && note <= 5) {
        const response = await authenticatedFetch("http://10.129.19.18:3000/ratePOI", {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ rating: note, idPOI: poi_id }),
        });
        const data = await response.json();
        if (data.ok) {
            alert(`Vous avez bien noté le POI : ${"⭐".repeat(note)}`)
        } else {
            alert(data.message)
        }
    }
})

noter.disabled = true;
noteSelect.addEventListener("change", () => {
    if (noteSelect.value) {
        noter.disabled = false;
    }
})