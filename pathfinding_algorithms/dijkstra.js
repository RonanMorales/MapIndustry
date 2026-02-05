// import graphe_villes from "./graphe.js"

function dijkstra(graphe, depart, arrivee, critere = "distance") {
    const dist = {}
    const prev = {}
    const done = new Set()
    
    // Initialisation
    for (const n in graphe) {
        dist[n] = Infinity
        prev[n] = null
    }
    dist[depart] = 0

    let current = depart
    let nb_nodesVisited = 0;

    while (current && current !== arrivee) {
        nb_nodesVisited++;
        
        const adjacents = graphe[current]
        
        // Mise à jour des distances des voisins
        for (const [key, value] of Object.entries(adjacents)) {
            if (graphe[key]) {
                const newDistance = dist[current] + value[critere]
                if (newDistance < dist[key]) {
                    dist[key] = newDistance
                    prev[key] = current
                }
            }
        }
        
        done.add(current)

        // Recherche du noeud non visité avec la plus petite distance
        let min = { id: undefined, distance: Infinity }
        for (const [id, distance] of Object.entries(dist)) {
            if (!done.has(id) && distance < min.distance) {
                min.id = id
                min.distance = distance
            }
        }
        current = min.id
    }

    // Si on sort de la boucle sans atteindre l'arrivée (chemin impossible)
    if (current !== arrivee && dist[arrivee] === Infinity) {
        return { cities: [], routes: [], visited: nb_nodesVisited };
    }

    // Reconstruction du chemin
    const pathCities = []
    let node = arrivee

    while (node) {
        pathCities.unshift(node)
        node = prev[node]
    }

    // Reconstruction des routes
    const pathRoutes = []
    for (let i = 0; i < pathCities.length - 1; i++) {
        const from = pathCities[i]
        const to = pathCities[i + 1]
        
        if(graphe[from] && graphe[from][to]) {
            const route = graphe[from][to].route
            pathRoutes.push(route)
        }
    }

    return { cities: pathCities, routes: pathRoutes }
}

// console.log(dijkstra(graphe_villes, "1", "70"))

export default dijkstra
// console.log(dijkstra(graphe_villes, "1", "70"));
