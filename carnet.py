"""La base de données d'un carnet de maintenance. Room écrit ce SQL à ta place, mais il faut le comprendre."""
import sqlite3
b = sqlite3.connect(":memory:"); b.execute("PRAGMA foreign_keys = ON")
b.executescript("""
CREATE TABLE robot (id INTEGER PRIMARY KEY, nom TEXT NOT NULL UNIQUE);
CREATE TABLE intervention (id INTEGER PRIMARY KEY, robot INTEGER NOT NULL REFERENCES robot(id) ON DELETE CASCADE,
                           jour TEXT NOT NULL, texte TEXT NOT NULL, minutes INTEGER NOT NULL CHECK (minutes > 0));
CREATE INDEX parRobot ON intervention(robot, jour);""")
for n in ("Atlas", "Cobot 1", "Drone B"): b.execute("INSERT INTO robot(nom) VALUES (?)", (n,))
b.executemany("INSERT INTO intervention(robot, jour, texte, minutes) VALUES (?, ?, ?, ?)", [(1, "2026-11-03", "courroie changée", 45), (2, "2026-11-10", "graissage", 20), (1, "2026-12-01", "capteur recalé", 30), (2, "2026-12-15", "pince remplacée", 60)])
print("temps passé par robot, y compris ceux qui n'ont rien eu"); [print(f"  {n:8s} {k} interventions, {m} min, dernière : {d or 'jamais'}") for n, k, m, d in b.execute("SELECT nom, COUNT(i.id), COALESCE(SUM(minutes), 0), MAX(jour) FROM robot LEFT JOIN intervention i ON i.robot = robot.id GROUP BY robot.id ORDER BY 3 DESC")]
saisie = "x' OR '1'='1"; print("\nrecherche piégée :", saisie); print("  texte collé dans la requête :", len(b.execute(f"SELECT * FROM intervention WHERE texte = '{saisie}'").fetchall()), "lignes, tout est sorti"); print("  avec un paramètre           :", len(b.execute("SELECT * FROM intervention WHERE texte = ?", (saisie,)).fetchall()), "ligne")
try: b.execute("INSERT INTO intervention(robot, jour, texte, minutes) VALUES (99, '2026-12-20', 'fantôme', 5)")
except sqlite3.IntegrityError as e: print("\nintervention sur un robot qui n'existe pas : refusée (", e, ")")
b.execute("ALTER TABLE intervention ADD COLUMN pieces TEXT NOT NULL DEFAULT ''"); print("migration, une colonne de plus : les", b.execute("SELECT COUNT(*) FROM intervention").fetchone()[0], "anciennes lignes sont toujours là")
