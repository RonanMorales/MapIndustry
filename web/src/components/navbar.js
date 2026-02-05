const navbar = document.getElementById("navbar")

function generateNavbar() {
    const liens = [
        {
            texte: "Itinéraire",
            link: "/pages/nouvelItineraire.html",
            icon: "/images/position.webp",
            alt: "logo itinéraire",
        },
        {
            texte: "Ville",
            link: "/pages/rechercheVille.html",
            icon: "/images/recherche_Ville.webp",
            alt: "logo ville",
        },
    ]
    const user_infos = getTokenData();
    if (user_infos.estadmin) {
        liens.push({
            texte: "Gestion Comptes",
            link: "/pages/gestionComptes.html",
            icon: "/images/gestionComptes.png",
            alt: "logo gestion comptes",
        })
    }
    navbar.style.position = "relative"
    navbar.style.display = "flex"
    navbar.style.justifyContent = "space-between"
    navbar.style.alignItems = "center"
    navbar.style.fontFamily = "Noto Sans, sans-serif"
    navbar.style.backgroundColor = "#a5c9c9"
    navbar.style.paddingRight = "5em"
    navbar.style.paddingLeft = "0em"

    const navbar__leftcontainer = document.createElement("div")
    navbar__leftcontainer.style.display = "flex"
    navbar__leftcontainer.style.gap = "3em"
    navbar.appendChild(navbar__leftcontainer)
    const navbar__logo_container = document.createElement("a")
    navbar__logo_container.style.textDecoration = "none"
    navbar__logo_container.style.color = "black"
    navbar__logo_container.style.display = "flex"
    navbar__logo_container.style.alignItems = "center"
    navbar__logo_container.style.justifyContent = "space-between"
    navbar__logo_container.style.padding = "0 0.5em"
    navbar__logo_container.href = "../pages/accueil.html" // lien redirection logo
    navbar__leftcontainer.appendChild(navbar__logo_container)
    const logo = document.createElement("img")
    logo.src = "/images/logo.webp" // source logo
    logo.alt = "logo"
    logo.className = "logo"
    navbar__logo_container.appendChild(logo)
    liens.forEach((elt) => {
        const lien = document.createElement("a")
        lien.style.textDecoration = "none"
        lien.style.color = "black"
        lien.style.display = "flex"
        lien.style.alignItems = "center"
        lien.style.padding = "0 0.5em"
        lien.style.fontSize = "1.25rem"
        lien.style.gap = "0.5em"
        lien.style.cursor = "pointer"
        lien.href = elt.link
        const logo = document.createElement("img")
        logo.src = elt.icon
        logo.alt = elt.alt
        logo.className = "icon_menu"
        const texte = document.createElement("p")
        texte.style.transform = "translateY(1px)"
        texte.innerText = elt.texte
        lien.appendChild(logo)
        lien.appendChild(texte)
        navbar__leftcontainer.appendChild(lien)
    })
    const dropdown = document.createElement("a")
    dropdown.style.zIndex = "10"
    dropdown.style.height = "1.5em"
    dropdown.style.display = "flex"
    dropdown.style.alignItems = "center"
    dropdown.style.padding = "0 0.5em"
    dropdown.style.fontSize = "1.25rem"
    dropdown.style.gap = "0.5em"
    const texte_profil = document.createElement("a")
    texte_profil.style.textDecoration = "none"
    texte_profil.style.color = "black"
    texte_profil.href = "" // lien redirection profil TODO: ajouter le lien
    texte_profil.innerText = "Profil"
    texte_profil.style.transform = "translateY(1px)"
    const dropdown_logo = document.createElement("img")
    dropdown_logo.src = "/images/menu-burger.webp" // source profil burger icon
    dropdown_logo.className = "icon_menu_list"
    dropdown.appendChild(texte_profil)
    dropdown.appendChild(dropdown_logo)
    navbar.appendChild(dropdown)

    const dropdown_list = document.createElement("ul")
    dropdown_list.style.display = "none"
    dropdown_list.style.position = "absolute"
    dropdown_list.style.top = "15%"
    dropdown_list.style.right = "1em"
    dropdown_list.style.margin = "0"
    dropdown_list.style.padding = "2.25em 1em 0.75em 1em"
    dropdown_list.style.backgroundColor = "#a5c9c9"
    dropdown_list.style.fontSize = "1.25rem"
    dropdown_list.style.border = "2px solid black"
    dropdown_list.style.borderRadius = "0.5em"
    dropdown_list.style.listStyle = "none"
    dropdown_list.style.textAlign = "center"

    const liste_item2 = document.createElement("li")
    liste_item2.style.marginTop = "5px";
    liste_item2.style.cursor = "pointer"
    liste_item2.style.paddingTop = "0.5em"
    const link_item2 = document.createElement("a")
    link_item2.style.textDecoration = "none"
    link_item2.style.color = "black"
    link_item2.innerText = "Mes itinéraire"
    link_item2.href = "/pages/mesItineraires.html"
    liste_item2.appendChild(link_item2)
    dropdown_list.appendChild(liste_item2)

    const liste_item3 = document.createElement("li")
    liste_item3.style.marginTop = "5px";
    liste_item3.style.cursor = "pointer"
    liste_item3.style.paddingTop = "0.5em"
    const link_item3 = document.createElement("a")
    link_item3.style.textDecoration = "none"
    link_item3.style.color = "black"
    link_item3.innerText = "Modifier mon compte"
    link_item3.href = "/pages/modifierSonCompte.html"
    liste_item3.appendChild(link_item3)
    dropdown_list.appendChild(liste_item3)

    const liste_item4 = document.createElement("li")
    liste_item4.style.marginTop = "5px";
    liste_item4.style.cursor = "pointer"
    liste_item4.style.paddingTop = "0.5em"
    const link_item4 = document.createElement("a")
    link_item4.style.textDecoration = "none"
    link_item4.style.color = "black"
    link_item4.innerText = "Se déconnecter"
    liste_item4.appendChild(link_item4)
    dropdown_list.appendChild(liste_item4)
    navbar.appendChild(dropdown_list)

    dropdown.addEventListener("mouseenter", () => {
        dropdown_list.style.display = "block"
        dropdown_logo.src = "/images/angle-small-down.webp"
    })
    dropdown.addEventListener("mouseleave", () => {
        dropdown_list.style.display = "none"
        dropdown_logo.src = "/images/menu-burger.webp"
    })
    dropdown_list.addEventListener("mouseenter", () => {
        dropdown_list.style.display = "block"
        dropdown_logo.src = "/images/angle-small-down.webp"
    })
    dropdown_list.addEventListener("mouseleave", () => {
        dropdown_list.style.display = "none"
        dropdown_logo.src = "/images/menu-burger.webp"
    })
    const dropdown_items = [texte_profil, liste_item2, liste_item3, liste_item4];
    dropdown_items.forEach(item => {
        item.style.borderRadius = "5px";
        item.style.padding = "5px";
        item.style.display = "flex";
        item.style.justifyContent = "center";
        item.style.alignItems = "center";
        item.addEventListener("mouseenter", () => {
            // item.style.textDecoration = "underline";
            item.style.backgroundColor = "#c5dadaff";
        })

        item.addEventListener("mouseleave", () => {
            item.style.textDecoration = "none";
            item.style.backgroundColor = "#a5c9c9";
        })
    })

    link_item4.addEventListener("click", () => {
        localStorage.removeItem('token');
        location.href = "/pages/connexion.html";
    })
}

preloadImage('/images/angle-small-down.webp');
generateNavbar()


function preloadImage(url) {
  const img = new Image();
  img.src = url;
}