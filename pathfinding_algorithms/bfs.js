// import graphe_villes from "./graphe.js"

function bfs(graph, start, end) {
    const queue = [[start]]

    const visited = new Set()
    visited.add(start)

    while (queue.length > 0) {
        const path = queue.pop()
        const current = path[path.length - 1]

        if (current === end) {
            return { routes: path, visited: visited.size }
        }

        for (const neighbor in graph[current]) {
            if (!visited.has(neighbor)) {
                visited.add(neighbor)
                queue.unshift([...path, neighbor])
            }
        }
    }

    return null
}

// console.log(bfs(graphe_villes, "1", "70"))

export default bfs
