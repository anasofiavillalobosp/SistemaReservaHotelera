"""Configuración de la conexión con la base de datos SQLite."""
from typing import Annotated

from fastapi import Depends
from sqlmodel import SQLModel, create_engine, Session

DATABASE_URL = "sqlite:///./reservas_hotel.db"

engine = create_engine( DATABASE_URL,connect_args={"check_same_thread": False})

def crear_tablas():
    """ Crea las tablas definidas en los modelos dentro de la base de datos SQLite. """
    SQLModel.metadata.create_all(engine)

def get_session():
    """ Crea y proporciona una sesión para realizar operaciones con la base de datos.
    Yields:
        Session: Sesión activa de conexión con SQLite. """
    with Session(engine) as session:
        yield session

SessionDep = Annotated[Session, Depends(get_session)]
