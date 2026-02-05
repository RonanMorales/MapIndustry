import cities from "./cities.js"

// // Heuristique : Distance euclidienne
// function heuristique(idActuel, idArrivee) {
//     const a = cities[idActuel];
//     const b = cities[idArrivee];
//     return Math.sqrt(Math.pow(a.latitude - b.latitude, 2) + Math.pow(a.longitude - b.longitude, 2));
// }

function heuristique(idActuel, idArrivee) {
    const a = cities[idActuel];
    const b = cities[idArrivee];

    // 1. On calcule la différence de latitude et longitude
    const dLat = a.latitude - b.latitude;
    const dLong = a.longitude - b.longitude;

    // On calcule la distance en "degrés"
    const distanceEnDegres = Math.sqrt((dLat * dLat) + (dLong * dLong));

    // On multiplie par 100 pour mettre à l'échelle du graphe
    return distanceEnDegres * 100; 
}


export function aStar(graphe, depart, arrivee, critere = "distance") {
    const dist = {}; // Coût réel depuis le départ (g(n))
    const fScore = {}; // Coût estimé total (f(n) = g(n) + h(n))
    const prev = {};
    const openSet = new Set([depart]); // Ensemble des noeuds à explorer

    let nb_nodesVisited = 0;

    for (const n in graphe) {
        dist[n] = Infinity;
        fScore[n] = Infinity;
        prev[n] = null;
    }

    dist[depart] = 0;
    fScore[depart] = heuristique(depart, arrivee);

    while (openSet.size > 0) {
        nb_nodesVisited++;
        
        // Trouver le noeud dans openSet avec le plus petit fScore
        let current = null;
        let minF = Infinity;
        for (const node of openSet) {
            if (fScore[node] < minF) {
                minF = fScore[node];
                current = node;
            }
        }

        if (current === null) {
            break; 
        }

        if (current === arrivee) {
            // Reconstruction du chemin
            const pathCities = [];
            let temp = current;
            while (temp) {
                pathCities.unshift(temp);
                temp = prev[temp];
            }
            return { path: pathCities, visited: nb_nodesVisited };
        }

        openSet.delete(current);

        const adjacents = graphe[current];

        // Si la ville actuelle n'a pas de voisins définis dans le graphe, on passe à la suivante
        if (!adjacents) {
            continue; // termine le tour de cette boucle -> tour suivant
        }

        for (const [neighbor, props] of Object.entries(adjacents)) {
            const tentativeG = dist[current] + props[critere];

            if (tentativeG < dist[neighbor]) {
                prev[neighbor] = current;
                dist[neighbor] = tentativeG;
                fScore[neighbor] = dist[neighbor] + heuristique(neighbor, arrivee);
                
                if (!openSet.has(neighbor)) {
                    openSet.add(neighbor);
                }
            }
        }
    }
    return null; // Pas de chemin trouvé
}