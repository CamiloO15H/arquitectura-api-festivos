/* Crear tabla TIPO (catalogo de clasificacion de los dias) */
CREATE TABLE Tipo(
	Id INTEGER PRIMARY KEY,
	Tipo VARCHAR(50) NOT NULL
	);

/* Crear tabla CALENDARIO (un registro por cada dia del anio) */
CREATE TABLE Calendario(
	Id SERIAL PRIMARY KEY,
	Fecha DATE NOT NULL,
	IdTipo INTEGER NOT NULL,
	CONSTRAINT fkCalendario_IdTipo FOREIGN KEY (IdTipo)
		REFERENCES Tipo(Id),
	Descripcion VARCHAR(100) NULL
	);

/* Crear indice para CALENDARIO
	ordenado por FECHA */
CREATE UNIQUE INDEX ixCalendario_Fecha
	ON Calendario(Fecha);
