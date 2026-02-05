// import graphe_villes from "./graphe.js"
// import dijkstra from "./dijkstra.js"


// const start_time = process.hrtime();
// console.log("Start Time:", start_time);

// // dijkstra(graphe_villes, "1", "70")
// bfs(graphe_villes, "1", "70")

// let duration = process.hrtime(start_time);
// console.log("Duration:", duration);


import graphe_villes from "./graphe.js";
import { dijkstra } from "./dijkstra_compare.js";
import { aStar } from "./astar.js"; 
import bfs from "./bfs.js"

function compareAlgo() {
    const villeIds = Object.keys(graphe_villes);
    let totalTimeDijkstra = 0;
    let totalNodesDijkstra = 0;
    let totalTimeAStar = 0;
    let totalNodesAStar = 0;
    let totalTimeBFS = 0;
    let totalNodesBFS = 0;
    
    const iterations = 100;

    console.log(`Lancement de ${iterations} tests aléatoires.`);

    for (let i = 0; i < iterations; i++) {
        const start = villeIds[Math.floor(Math.random() * villeIds.length)];
        const end = villeIds[Math.floor(Math.random() * villeIds.length)];

        if (start === end) continue;

        // Mesure Dijkstra
        let t0 = performance.now();
        let resDijkstra = dijkstra(graphe_villes, start, end); 
        let t1 = performance.now();
        
        totalTimeDijkstra += (t1 - t0);
        totalNodesDijkstra += resDijkstra.visited;

        // Mesure A*
        t0 = performance.now();
        let resAStar = aStar(graphe_villes, start, end); 
        t1 = performance.now();
        
        totalTimeAStar += (t1 - t0);
        totalNodesAStar += resAStar.visited;
        
        // Mesure BFS
        t0 = performance.now();
        let resBFS = bfs(graphe_villes, start, end); 
        t1 = performance.now();
        
        totalTimeBFS += (t1 - t0);
        totalNodesBFS += resBFS.visited;
    }

    console.log("--- RÉSULTATS MOYENS ---");
    console.log(`BFS Temps moyen : ${(totalTimeBFS / iterations).toFixed(5)} ms`);
    console.log(`BFS Nombre de Noeud moyen : ${(totalNodesBFS/ iterations)} noeuds`);
    console.log(`Dijkstra Temps moyen : ${(totalTimeDijkstra / iterations).toFixed(5)} ms`);
    console.log(`Dijkstra Nombre de Noeud moyen : ${(totalNodesDijkstra / iterations)} noeuds`);
    console.log(`A* Temps moyen : ${(totalTimeAStar / iterations).toFixed(5)} ms`);
    console.log(`A* Nombre de Noeud moyen : ${(totalNodesAStar/ iterations)} noeuds`);
}

compareAlgo();

/*
Ces chiffres montrent la puissance de l'algorithme A* :

Pourquoi A* est-il plus rapide en temps (ms) ?
    Dijkstra : À chaque tour, parcoure tous les noeuds du graphe pour trouver le minimum. C'est lent.
    A* : À chaque tour, parcourez que les noeuds de l'OpenSet (la liste des noeuds découverts mais non visités). Cette liste est beaucoup plus petite que le graphe entier, plus rapide.

Pourquoi A* parcours moins de noeuds ?

    Dijkstra (Aveugle) : Il visite ~40 nœoeds. Comme le graphe contient environ 80 villes, cela signifie que Dijkstra doit explorer la moitié de la carte avant de trouver l'arrivée. Il s'étend en "cercle" uniforme.

    A (Guidé)* : Il visite ~6 noeuds. C'est quasiment le nombre de villes sur le chemin optimal ! Il ne perd pas de temps à regarder ailleurs, il fonce droit vers la cible.

*/
