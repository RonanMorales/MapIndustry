const template_poi = document.getElementById("template_poi");
const result_container = document.getElementById("poi_result");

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

const fetchData = async () => {
    const cities = JSON.parse(sessionStorage.getItem("cities"));
    const data = await Promise.all(cities.map(async (city) => {
        const response = await authenticatedFetch(`http://10.129.19.18:3000/pointsOfInterest?city_id=${city.id}`);
        return response.json();
    }));
    const POIs = data.flat()
    console.log(POIs)
    generatePOIs(POIs);
} 

await fetchData();