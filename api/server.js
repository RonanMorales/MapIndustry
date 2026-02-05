import express from 'express';
import cors from "cors"
import 'dotenv/config'
import jwt from 'jsonwebtoken';
import bcrypt from 'bcrypt'
import { authenticateToken } from "./utils.js"
import * as db from "./db_utils.js"
import dijkstra from './pathfinding_algorithms/dijkstra.js';
import path from 'path';

const { JWT_SECRET, EXPIRATION_DURATION, PORT, HOST } = process.env;

if (!JWT_SECRET || !EXPIRATION_DURATION || !PORT) {
    console.error("Variables d'environnement manquantes");
    process.exit();
}

const app = express();
const webPath = '/var/www/maps_industry/web/src';

app.use(express.json());
app.use(express.urlencoded({ extended: true }));
app.use(express.static(webPath));

// app.use(
//     cors({
//         origin: "http://127.0.0.1:5500", // L'url de votre frontend
//         methods: ["GET", "POST", "PUT", "DELETE"], // Les méthodes acceptées
//         allowedHeaders: ["Content-Type", "Authorization"], // Les headers autorisés
//     })
// )

app.get('/', (req, res) => {
    res.sendFile(path.join(webPath, '/pages/accueil.html'));
});


app.post("/login", async (req, res) => {
    const req_login = req.body.login;
    const req_password = req.body.password;
    const user = await db.findUserByLogin(req_login);
    if (user) {
        if (await bcrypt.compare(req_password, user.motdepasse)) {
            const token = jwt.sign({ user_id: user.id, estadmin: user.estadmin }, JWT_SECRET, {
                expiresIn: EXPIRATION_DURATION,
            })
            return res.status(200).json({ ok: true, token: token });
        } else {
            return res.status(400).json({ ok: false, message: "Le mot de passe est incorrect" });
        }
    } else {
        return res.status(400).json({ ok: false, message: "Ce compte n'existe pas" });
    }
});

app.post("/research", authenticateToken, async (req, res) => {
    const research = req.body.research;
    const nb_results = req.body.nb_results || 5;
    const every_corresponding_cities = await db.findCorrespondingCities(research) || [];
    const city_array = every_corresponding_cities.slice(0, nb_results);
    return res.status(200).json(city_array);
});

app.post("/register", async (req, res) => {
    const login = req.body.login;
    if (!login.match(/^((?!\.)[\w\-_.]*[^.])(@\w+)(\.\w+(\.\w+)?[^.\W])$/gm)) {  // trouvé à https://regex101.com/library/SOgUIV
        return res.status(400).json({ message: 'Le login doit être un e-mail valide', ok: false });
    }
    const password = req.body.password;

    if (!login || !password) {
        return res.status(400).json({ message: 'Le mail ou le mot de passe est manquant', ok: false });
    }

    if (await db.findUserByLogin(login)) {
        return res.status(409).json({ message: 'Ce compte existe déjà', ok: false });
    } else {
        const response = await db.addUser(login, password);
        if (response.ok) {
            return res.status(201).json({ message: 'Compte créé', ok: true });
        } else {
            return res.status(400).json({ message: 'Erreur lors de la création du compte', ok: false });
        }
    }

});

app.delete("/deleteAccount", authenticateToken, async (req, res) => {
    const requester = await db.findUserById(req.user_id);

    if (req.body.idAccount && requester.estadmin) { // si param + est admin
        const result = await db.deleteUserById(req.body.idAccount);
        if (result.ok) {
            return res.status(200).json({ ok: true, message: "Compte supprimé" });
        } else {
            return res.status(400).json({ ok: false, message: "Erreur lors de la suppression du compte" });
        }
    } else if (!req.body.idAccount) { // si pas de param + estadmin ou pas
        const result = await db.deleteUserById(req.user_id)
        if (result.ok) {
            return res.status(200).json({ ok: true, message: "Compte supprimé" });
        } else {
            return res.status(400).json({ ok: false, message: "Erreur lors de la suppression du compte" });
        }
    } else { // si param + est pas admin
        return res.status(403).json({ ok: false, message: "Vous devez être admin" });
    }
});

app.put("/setAccount", authenticateToken, async (req, res) => {
    const requester = await db.findUserById(req.user_id);
    let result
    if (req.body.idAccount && !requester.estadmin) {
        return res.status(403).json({ ok: false, message: "Vous devez être admin" });
    } else if (req.body.idAccount) {
        result = await db.setAccountById(req.body.idAccount, req.body.newLogin, req.body.newName, req.body.newPassword);
    } else {
        result = await db.setAccountById(req.user_id, req.body.newLogin, req.body.newName, req.body.newPassword);
    }

    if (result.ok) {
        return res.status(200).json({ ok: true, message: "Compte modifié" });
    } else {
        return res.status(400).json({ ok: false, message: "Erreur lors de la modification" });
    }
});

app.get("/profile", authenticateToken, async (req, res) => {
    const requester = await db.findUserById(req.user_id);

    if (req.query.idAccount && requester.estadmin) { // si param + est admin
        const user = await db.findUserById(req.query.idAccount);
        if (user) {
            return res.status(200).json({ ok: true, user: { login: user.login, nom: user.nom } });
        } else {
            return res.status(400).json({ ok: false, message: "Impossible de récupérer les informations utilisateur" });
        }
    } else if (!req.query.idAccount) { // si pas de param + estadmin ou pas
        const user = await db.findUserById(req.user_id);
        if (user) {
            return res.status(200).json({ ok: true, user: { login: user.login, nom: user.nom} });
        } else {
            return res.status(400).json({ ok: false, message: "Impossible de récupérer les informations utilisateur" });
        }
    } else { // si param + est pas admin
        return res.status(403).json({ ok: false, message: "Vous devez être admin" });
    }
});

app.get("/dashboard", authenticateToken, async (req, res) => {
    const requester = await db.findUserById(req.user_id);
    if (requester.estadmin) {
        const users = await db.getAllAccounts();
        return res.status(200).json(users);
    } else {
        return res.sendStatus(403); // pas de réponse car un utilisateur ne tombera jamais sur ce cas sauf si il modifie le front-end
    }
});

app.post("/newItinerary", authenticateToken, async (req, res) => {
    const from = req.body.from;
    const to = req.body.to;
    const criteria = req.body.criteria ?? "distance";
    if (!from || !to) {
        return res.status(400).json({ ok: false, message: "Il manque au moins 1 paramètre" });
    }
    const graphe = await db.getAllRoutes();
    const { cities_id, routes_id } = dijkstra(graphe, from.toString(), to.toString(), criteria)
    const cities = []
    for (let i = 0; i < cities_id.length; i++) {
        const city = await db.getCityById(cities_id[i]);
        cities.push(city)
    }
    return res.status(200).json({ cities, routes_id });
});

app.get("/pointsOfInterest", authenticateToken, async (req, res) => {
    const city_id = req.query.city_id;
    if (city_id) {
        const POIs = await db.getPOIByCityId(city_id);
        return res.status(200).json(POIs);
    } else {
        return res.status(400).json({ ok: false, message: "Id de la ville manquant" });
    }
});

app.post("/saveFav", authenticateToken, async (req, res) => {
    const requester_id = req.user_id;
    const itinerary = req.body.itinerary; // doit être une liste d'id de routes
    const itinerary_name = req.body.name;

    if (itinerary.length <= 1) { // pour eviter une erreur dans la fonction db.addItinerary() (mais dcp impossible de sauvegarder un itinéraire de longueur 1, j'ai réfléchi ça me parait impossible sans modifier la base)
        return res.status(400).json({ ok: false, message: "L'itinéraire est vide ou trop court" });
    }
    const response = await db.addItinerary(requester_id, itinerary_name, itinerary);
    if (response.ok) {
        return res.status(200).json({ ok: true });
    } else {
        return res.status(400).json({ ok: false });
    }
});

app.get("/listFav", authenticateToken, async (req, res) => {
    const requester_id = req.user_id;
    const itineraries = await db.getItinerariesByUserId(requester_id);

    if (!itineraries || itineraries.length === 0) {
        return res.status(200).json([]);
    }

    for (const itinerary of itineraries) {
        itinerary.cities = await db.getOrderedCitiesFromItineraryId(itinerary.id);
    }

    return res.status(200).json(itineraries);
});

app.delete("/deleteFav", authenticateToken, async (req, res) => {
    const itineraryId = req.body.itineraryId;
    const requesterId = req.user_id;

    if (!itineraryId) {
        return res.status(400).json({ ok: false, message: "Erreur lors de la suppression: l'ID d'itinéraire est nécéssaire" });
    }

    const itinerary = await db.findItineraryById(itineraryId);
    if (!itinerary) {
        return res.status(400).json({ ok: false, message: "Erreur lors de la suppression: l'ID d'itinéraire est invalide" });
    }

    if (itinerary.id_compte !== requesterId) { // Cas ou l'utilisateur n'est pas le propriétaire de l'itinéraire
        return res.status(400).json({ ok: false, message: "Erreur lors de la suppression" }); // peu d'info données pour la sécurité
    }

    try {
        await db.deleteItinerary(itineraryId)
        return res.status(200).json({ ok: true });
    } catch {
        return res.status(400).json({ ok: false, message: "Erreur lors de la suppression" });
    }
});

app.post("/meetingPoint", authenticateToken, (req, res) => {
    const city_1 = req.body.city_1;
    const city_2 = req.body.city_2;
    if (!city_1 || !city_2) {
        return res.status(400).json({ ok: false, message: "Il manque une ou les deux villes" });
    }
    const middle_latitude = (city_1.latitude + city_2.latitude) / 2;
    const middle_longitude = (city_1.longitude + city_2.longitude) / 2;
    return res.status(200).json({ ok: true, latitude: middle_latitude, longitude: middle_longitude });
});

app.post("/ratePOI", authenticateToken, async (req, res) => {
    const note = req.body.rating;
    const idPOI = req.body.idPOI;
    const requester_id = req.user_id;
    if (note < 0 || note > 5) {
        return res.status(400).json({ message: "La note devrait être entre 0 et 5", ok: false });
    } else {
        const response = await db.addRatingToPOI(idPOI, requester_id, note);
        if (response.ok) {
            return res.status(200).json({ ok: true });
        } else {
            return res.status(400).json({ message: response.message, ok: false });
        }
    }
});




app.listen(PORT, HOST, () => {
    console.log(`Serveur lancé sur http://${HOST}:${PORT}/`);
});
