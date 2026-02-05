import pool from "./db_connexion.js"
import { hashPassword } from "./utils.js"

export async function findUserByLogin(userLogin) {
    try {
        const query = "SELECT * FROM Compte WHERE login = $1";
        const res = await pool.query(query, [userLogin]);
        return res.rows[0];
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

export async function findUserById(userId) {
    try {
        const query = "SELECT * FROM Compte WHERE id = $1";
        const res = await pool.query(query, [userId]);
        return res.rows[0];
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

export async function deleteUserById(userId) {
    try {
        const query = "DELETE FROM Compte WHERE id = $1";
        const res = await pool.query(query, [userId]);
        if (res.rowCount === 0) {
            return { ok: false };
        } else {
            return { ok: true };
        }
    } catch (error) {
        console.error(error);
        return { ok: false };
    }
}

export async function addUser(login, password) {
    try {
        const hashed = await hashPassword(password);
        const nom = login.split('@')[0];
        const query = "INSERT INTO Compte (login, nom, motdepasse, estAdmin) VALUES ($1, $2, $3, false)";
        const res = await pool.query(query, [login, nom, hashed]);
        if (res.rowCount === 0) {
            return { ok: false };
        } else {
            return { ok: true };
        }
    } catch (error) {
        console.error(error);
        return { ok: false };
    }
}

export async function findCorrespondingCities(research) {
    try {
        const query = "SELECT * FROM Ville WHERE nom ILIKE $1";
        const res = await pool.query(query, [`%${research}%`]);
        if (res.rows.length === 0) {
            return undefined;
        } else {
            return res.rows;
        }
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

export async function getCityById(cityId) {
    try {
        const query = "SELECT * FROM Ville WHERE id = $1";
        const res = await pool.query(query, [cityId]);
        if (res.rows.length !== 1) {
            return undefined;
        } else {
            return res.rows[0];
        }
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

export async function setAccountById(userId, newLogin, newName, newPassword) {
    try {
        let res
        if (newPassword) {
            const query = "UPDATE Compte SET login = $2, nom = $3, motdepasse = $4 WHERE id = $1";
            res = await pool.query(query, [userId, newLogin, newName, await hashPassword(newPassword)]);
        } else {
            const query = "UPDATE Compte SET login = $2, nom = $3 WHERE id = $1";
            res = await pool.query(query, [userId, newLogin, newName]);
        }
        if (res.rowCount === 0) {
            return { ok: false };
        } else {
            return { ok: true };
        }
    } catch (error) {
        console.error(error);
        return { ok: false };
    }
}

export async function getAllAccounts() {
    try {
        const query = "SELECT id, login, nom, estadmin FROM COMPTE ORDER BY id";
        const res = await pool.query(query);
        return res.rows;
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

export async function getPOIByCityId(cityId) {
    try {
        const query = "SELECT * FROM POI WHERE id_ville = $1";
        const res = await pool.query(query, [cityId]);
        for (let i = 0; i < res.rows.length; i++) {
            const POI = res.rows[i];
            const categories = await getCategoriesFromPOI(POI.id)
            POI.themes = categories.map(categorie => categorie.theme);
        }
        if (res.rows.length === 0) {
            return undefined;
        } else {
            return res.rows;
        }
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

async function getCategoriesFromPOI(idPOI) {
    try {
        const query = "SELECT * FROM APPARTENIR a, CATEGORIE c WHERE a.id = $1 AND a.theme = c.theme";
        const res = await pool.query(query, [idPOI]);
        if (res.rows.length === 0) {
            return undefined;
        } else {
            return res.rows;
        }
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

export async function getItinerariesByUserId(userId) {
    try {
        const query = "SELECT id, nom FROM Itineraire WHERE id_compte = $1";
        const res = await pool.query(query, [userId]);
        if (res.rows.length === 0) {
            return undefined;
        } else {
            return res.rows;
        }
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

// J'AI RECODÉ UN TRUC QUE J'AVAIS DEJA FAIT MDR
// export async function getRoutesFromItineraryId(idItineraire) {
//     try {
//         const query = "SELECT * FROM public.route r, public.itineraire it, public.inclure i WHERE r.id = i.id_route AND it.id = i.id_itineraire AND it.id = $1";
//         const res = await pool.query(query, [idItineraire]);
//         if (res.rows.length === 0) {
//             return undefined;
//         } else {
//             return res.rows;
//         }
//     } catch (error) {
//         console.error(error);
//         return undefined;
//     }
// }

export async function addItinerary(userId, name, itinerary) {
    try {
        const query_itineraire = "INSERT INTO Itineraire (nom, id_compte) VALUES ($1, $2) RETURNING id;";
        const res = await pool.query(query_itineraire, [name, userId]);
        const itineraryId = res.rows[0].id;
        let i = 1;
        for (const route of itinerary) {
            const query_inclure = "INSERT INTO Inclure (id_itineraire, id_route, ordre) VALUES ($1, $2, $3);";
            await pool.query(query_inclure, [itineraryId, route, i++]);
        };
        return { ok: true };
    } catch (error) {
        console.error(error);
        return { ok: false };
    }
}

export async function deleteItinerary(itineraryId) {
    const client = await pool.connect();

    try {
        await client.query("BEGIN");

        const query_inclure = "DELETE FROM Inclure WHERE id_itineraire = $1;";
        await client.query(query_inclure, [itineraryId]);

        const query_itineraire = "DELETE FROM Itineraire WHERE id = $1;";
        await client.query(query_itineraire, [itineraryId]);

        await client.query("COMMIT");
    } catch (error) {
        await client.query("ROLLBACK");
        console.error(err);
    } finally {
        client.release();
    }
}


export async function findItineraryById(itineraryId) {
    try {
        const query = "SELECT * FROM Itineraire WHERE id = $1";
        const res = await pool.query(query, [itineraryId]);
        return res.rows[0];
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

export async function addRatingToPOI(idPOI, userId, rating) {
    try {
        const query_itineraire = "INSERT INTO Noter (id_POI, id_compte, note) VALUES ($1, $2, $3);";
        const res = await pool.query(query_itineraire, [idPOI, userId, rating]);
        return { ok: true };
    } catch (error) {
        if (error.constraint === "noter_pkey") {
            return { ok: false, message: "Vous avez déjà noté ce POI" };
        } else {
            return { ok: false, message: "L'ID du POI est invalide" };
        }
    }
}

export async function getBothCitiesFromIdRoute(idRoute) {
    try {
        const query =   `SELECT vi.*
                        FROM Route ro, Relier re, Ville vi
                        WHERE ro.id = re.id_route AND re.id_ville = vi.id AND ro.id = $1`;
        const res = await pool.query(query, [idRoute]);
        if (res.rows.length === 0) {
            return undefined;
        } else {
            return res.rows;
        }
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

export async function getAllOrderedRoutesFromItineraryId(itineraryId) {
    try {
        const query = "SELECT id_route FROM Inclure WHERE id_itineraire = $1 ORDER BY ordre";
        const res = await pool.query(query, [itineraryId]);
        if (res.rows.length === 0) {
            return undefined;
        } else {
            res.rows = res.rows.map((routeObj) => routeObj.id_route)
            return res.rows;
        }
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

export async function getOrderedCitiesFromItineraryId(itineraryId) {
    try {
        const citiesArray = [];
        const routesId = await getAllOrderedRoutesFromItineraryId(itineraryId); // je pense que la fonction plante si routesId est de longueur 1 (donc à éviter)
        for(let i = 0; i < routesId.length; i++) {
            const bothCities = await getBothCitiesFromIdRoute(routesId[i]);
            if (citiesArray.length === 0) {
                const nextBothCities = await getBothCitiesFromIdRoute(routesId[i+1]); // plante ici si routesId est de longueur 1
                if (nextBothCities.some(c => c.id === bothCities[0].id)) {
                    [bothCities[0], bothCities[1]] = [bothCities[1], bothCities[0]];
                }
                citiesArray.push(bothCities[0]);
                citiesArray.push(bothCities[1]);
            } else {
                const lastCity = citiesArray[citiesArray.length - 1];
                if (bothCities[0].id === lastCity.id) {
                    citiesArray.push(bothCities[1]);
                } else {
                    citiesArray.push(bothCities[0]);
                }
            }
        }
        return citiesArray;
    } catch (error) {
        console.error(error);
        return undefined;
    }
}

export async function getAllRoutes() {
    try {
        const query = `SELECT r1.id_ville as ville1, r2.id_ville as ville2, r1.id_route, distance, temps, cout
                        FROM public.relier r1, public.relier r2, public.route
                        WHERE r1.id_route = id and r1.id_route = r2.id_route and r1.id_ville != r2.id_ville`;
        const res = await pool.query(query);

        const dictVilles = {};
        for (const elt of res.rows) {
          const { ville1, ville2, id_route, distance, temps, cout } = elt;

          if (!dictVilles[ville1]) {
            dictVilles[ville1] = {};
          }

          dictVilles[ville1][ville2] = { route: id_route, distance, temps, cout };
        }
        return dictVilles;
    } catch (error) {
        console.error(error);
        return undefined;
    }
}
