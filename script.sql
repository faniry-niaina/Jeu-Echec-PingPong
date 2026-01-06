-- Active: 1751895011768@@localhost@1521@FREEPDB1@FANIRY
CREATE TABLE joueur (
    id_joueur NUMBER PRIMARY KEY,
    joueur VARCHAR2(50),
    tour NUMBER
);

CREATE TABLE piece (
    id_piece NUMBER PRIMARY KEY,
    nom VARCHAR2(20),
    type_piece VARCHAR2(20),
    couleur VARCHAR2(10),
    position_x NUMBER,
    position_y NUMBER,
    pv NUMBER,
    image VARCHAR2(100),
    id_joueur NUMBER,
    FOREIGN KEY (id_joueur) REFERENCES joueur (id_joueur)
);


TRUNCATE Table piece;
TRUNCATE Table joueur;

-- Drop Table piece;
-- Drop Table joueur;

SELECT * FROM joueur;
SELECT * FROM piece;