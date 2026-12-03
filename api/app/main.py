"""Punto de entrada de la API de la Reserva de Hotel."""
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app import models
from app.database import crear_tablas
from app.routers import huespedes, habitaciones, reservas, pagos

@asynccontextmanager
async def lifespan(app: FastAPI):
    """ Gestiona el ciclo de vida de la aplicación.
    Crea las tablas de la base de datos antes de iniciar la API. """
    crear_tablas()
    yield

app = FastAPI(
    title="Sistema de Gestión de Reservas hoteleras",
    description="API REST para gestionar huéspedes, habitaciones, reservas y pagos.",
    version="1.0.0",
    lifespan=lifespan
)

@app.get("/")
def inicio():
    """ Muestra un mensaje de bienvenida al consultar la ruta principal.
    Returns:
        dict: Mensaje de bienvenida del sistema."""
    return { "mensaje": "Bienvenido al Sistema de Gestión de Reservas hoteleras"}

# Registrar los routers de cada recurso.
app.include_router(huespedes.router)
app.include_router(habitaciones.router)
app.include_router(reservas.router)
app.include_router(pagos.router)
