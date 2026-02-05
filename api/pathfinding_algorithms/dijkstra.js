function dijkstra(graphe, depart, arrivee, critere = "distance") {
    const dist = {}
    const prev = {}
    const done = new Set()

    for (const n in graphe) {
        dist[n] = Infinity
        prev[n] = null
    }

    dist[depart] = 0

    let current = depart

    while (current != arrivee) {
        const adjacents = graphe[current]
        for (const [key, value] of Object.entries(adjacents)) {
            const newDistance = dist[current] + value[critere]
            if (newDistance < dist[key]) {
                dist[key] = newDistance
                prev[key] = current
            }
        }
        done.add(current)
        let min = { id: undefined, distance: Infinity }
        for (const [id, distance] of Object.entries(dist)) {
            if (!done.has(id) && distance < min.distance) {
                min.id = id
                min.distance = distance
            }
        }
        current = min.id
    }

    const pathCities = []
    let node = arrivee

    while (node) {
        pathCities.unshift(node)
        node = prev[node]
    }

    const pathRoutes = []
    for (let i = 0; i < pathCities.length - 1; i++) {
        const from = pathCities[i]
        const to = pathCities[i + 1]

        const route = graphe[from][to].route
        pathRoutes.push(route)
    }

    return { cities_id: pathCities, routes_id: pathRoutes }
}

export default dijkstra
