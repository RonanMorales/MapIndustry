const footer = document.getElementById("footer")

function generateFooter() {
    const liens = [
        {
            texte: "Conditions d'utilisation",
            link: "./CGU.html",
        },
        {
            texte: "Politique de confidentialité",
            link: "./PDC.html",
        },
    ]

    liens.forEach((link) => {
        const lien = document.createElement("a")
        lien.style.textDecoration = "none"
        lien.style.color = "black"
        lien.style.display = "flex"
        lien.style.alignItems = "center"
        lien.style.padding = "0 0.5em"
        lien.style.fontSize = "1.25rem"
        lien.style.gap = "0.5em"
        lien.style.cursor = "pointer"
        lien.href = link.link
        lien.innerText = link.texte
        footer.appendChild(lien)
    })
    
    footer.style.backgroundColor = "#a5c9c9"
    footer.style.display = "flex"
    footer.style.gap = "1rem"
    footer.style.padding = "3rem"
}

generateFooter()