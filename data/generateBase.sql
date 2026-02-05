CREATE TABLE Compte(
   id SERIAL,
   login VARCHAR(320) NOT NULL,
   nom VARCHAR(50),
   motdepasse CHAR(60) NOT NULL,
   estAdmin BOOLEAN NOT NULL,
   PRIMARY KEY(id),
   UNIQUE(login)
);

CREATE TABLE Itineraire(
   id SERIAL,
   nom VARCHAR(50) NOT NULL,
   id_compte INT NOT NULL,
   PRIMARY KEY(id),
   FOREIGN KEY(id_compte) REFERENCES Compte(id) ON DELETE CASCADE
);

CREATE TABLE Ville(
   id INT,
   nom VARCHAR(50) NOT NULL,
   latitude DOUBLE PRECISION NOT NULL,
   longitude DOUBLE PRECISION NOT NULL,
   PRIMARY KEY(id)
);

CREATE TABLE Route(
   id INT,
   distance DOUBLE PRECISION NOT NULL,
   temps DOUBLE PRECISION NOT NULL,
   cout DOUBLE PRECISION NOT NULL,
   PRIMARY KEY(id)
);

CREATE TABLE Categorie(
   theme VARCHAR(50),
   PRIMARY KEY(theme)
);

CREATE TABLE POI(
   id INT,
   nom VARCHAR(50) NOT NULL,
   latitude DOUBLE PRECISION NOT NULL,
   longitude DOUBLE PRECISION NOT NULL,
   distanceDepuisLeCentre DOUBLE PRECISION NOT NULL,
   accessiblePMR BOOLEAN NOT NULL,
   id_ville INT NOT NULL,
   PRIMARY KEY(id),
   FOREIGN KEY(id_ville) REFERENCES Ville(id)
);

CREATE TABLE Relier(
   id_ville INT,
   id_route INT,
   PRIMARY KEY(id_ville, id_route),
   FOREIGN KEY(id_ville) REFERENCES Ville(id),
   FOREIGN KEY(id_route) REFERENCES Route(id)
);

CREATE TABLE Appartenir(
   id INT,
   theme VARCHAR(50),
   PRIMARY KEY(id, theme),
   FOREIGN KEY(id) REFERENCES POI(id),
   FOREIGN KEY(theme) REFERENCES Categorie(theme)
);

CREATE TABLE Inclure(
   id_itineraire INT,
   id_route INT,
   ordre INT NOT NULL,
   PRIMARY KEY(id_itineraire, id_route),
   FOREIGN KEY(id_itineraire) REFERENCES Itineraire(id) ON DELETE CASCADE,
   FOREIGN KEY(id_route) REFERENCES Route(id)
);

CREATE TABLE Noter(
   id_POI INT,
   id_compte INT,
   note INT NOT NULL,
   PRIMARY KEY(id_POI, id_compte),
   FOREIGN KEY(id_POI) REFERENCES POI(id),
   FOREIGN KEY(id_compte) REFERENCES Compte(id) ON DELETE CASCADE
);
