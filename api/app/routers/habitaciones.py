"""Endpoints del recurso habitaciones.
Aqui permite registrar, consultar, actualizar y eliminar habitaciones."""
from typing import Annotated
from datetime import date

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import Session, select

from app.database import SessionDep
from app.models import (Habitacion, HabitacionCreate, HabitacionPublic, Reserva)



router = APIRouter(prefix="/habitaciones", tags=["Habitaciones"])

def obtener_habitacion_o_404(habitacion_id: int,session: Session) -> Habitacion:
    """Busca una habitación por su ID o responde 404 si no existe.
    Args:
        habitacion_id (int): Identificador de la habitación.
        session (Session): Sesión activa de conexión con la base de datos.
    Returns:
        Habitacion: Objeto de la habitación encontrada.
    Raises:
        HTTPException: Si la habitación no existe, genera una respuesta 404."""
    habitacion = session.get(Habitacion, habitacion_id)
    if habitacion is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe la habitacion con ID {habitacion_id}",
        )
    return habitacion

@router.get("",response_model=list[HabitacionPublic], summary="Listar habitaciones")
def listar_habitaciones(session: SessionDep,
                        offset: Annotated[int, Query(ge=0)] = 0,
                        limit: Annotated[int, Query(ge=1, le=100)] = 20):
    """Devuelve las habitaciones registradas de forma paginada.
    Args:
        session (SessionDep): Sesión activa de la base de datos.
        offset (int): Cantidad de registros que se deben omitir.
        limit (int): Cantidad máxima de registros que se deben devolver.
    Returns:
        list[HabitacionPublic]: Lista de habitaciones encontradas."""
    consulta = select(Habitacion).offset(offset).limit(limit)
    return session.exec(consulta).all()

@router.get("/{habitacion_id}",response_model=HabitacionPublic,summary="Consultar una habitación")
def consultar_habitacion( habitacion_id: int, session: SessionDep):
    """Devuelve la información de una habitación por su ID.
    Args:
        habitacion_id (int): Identificador de la habitación.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        Habitacion: Información de la habitación encontrada.
    Raises:
        HTTPException: Si la habitación no existe, genera una respuesta 404."""
    return obtener_habitacion_o_404(habitacion_id, session)

@router.get("/{habitacion_id}/disponibilidad", summary="Consultar disponibilidad de una habitación")
def consultar_disponibilidad( habitacion_id: int, fecha_entrada: date, fecha_salida: date, session: SessionDep):
    """Consulta si una habitación está disponible para determinadas fechas.
    Comprueba que la habitación exista, que las fechas sean válidas y que no tenga reservas
    pendientes o confirmadas que se crucen con el periodo solicitado.
    Args:
        habitacion_id (int): Identificador de la habitación.
        fecha_entrada (date): Fecha de llegada.
        fecha_salida (date): Fecha de salida.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        dict: Información de la habitación y su disponibilidad.
    Raises:
        HTTPException: Si la habitación no existe o las fechas son inválidas.
    """
    habitacion = session.get(Habitacion, habitacion_id)
    if habitacion is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="La habitacion solicitada no existe."
        )
    if fecha_salida <= fecha_entrada:
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail="La fecha de salida debe ser posterior a la fecha de entrada."
        )
    if habitacion.estado_fisico != "disponible":
        return { "habitacion_id": habitacion_id, "disponible": False,  "motivo": "La habitacion no se encuentra en estado disponible."}
    consulta = select(Reserva).where(Reserva.habitacion_id == habitacion_id,
                                     Reserva.estado != "cancelada", Reserva.fecha_entrada < fecha_salida,
                                     Reserva.fecha_salida > fecha_entrada)
    reserva_existente = session.exec(consulta).first()
    disponible = reserva_existente is None
    return {"habitacion_id": habitacion_id, "numero": habitacion.numero,
            "fecha_entrada": fecha_entrada, "fecha_salida": fecha_salida, "disponible": disponible,
            "motivo": ( "La habitacion está disponible para las fechas solicitadas."
            if disponible
            else "La habitacion ya tiene una reserva en esas fechas.")
    }

@router.post("",response_model=HabitacionPublic, status_code=status.HTTP_201_CREATED, summary="Crear una habitación")
def crear_habitacion( datos: HabitacionCreate,session: SessionDep):
    """Registra una nueva habitación en la base de datos.
    Args:
        datos (HabitacionCreate): Información necesaria para registrar la habitación.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        Habitacion: Habitación registrada con su identificador."""
    habitacion = Habitacion.model_validate(datos)
    session.add(habitacion)
    session.commit()
    session.refresh(habitacion)
    return habitacion

@router.put("/{habitacion_id}",response_model=HabitacionPublic,summary="Reemplazar una habitación")
def actualizar_habitacion( habitacion_id: int, datos: HabitacionCreate, session: SessionDep):
    """ Reemplaza todos los datos de una habitación existente.
    Args:
        habitacion_id (int): Identificador de la habitación que se actualizará.
        datos (HabitacionCreate): Nuevos datos completos de la habitación.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        Habitacion: Habitación actualizada.
    Raises:
        HTTPException: Si la habitación no existe, genera una respuesta 404. """
    habitacion = obtener_habitacion_o_404(habitacion_id, session)
    habitacion.sqlmodel_update(datos.model_dump())
    session.add(habitacion)
    session.commit()
    session.refresh(habitacion)
    return habitacion

@router.delete("/{habitacion_id}", status_code=status.HTTP_204_NO_CONTENT, summary="Eliminar una habitación")
def eliminar_habitacion( habitacion_id: int,session: SessionDep) -> None:
    """Elimina una habitación, siempre que no tenga reservas asociadas.
    Args:
        habitacion_id (int): Identificador de la habitación que se eliminará.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        None: No devuelve contenido después de eliminar la habitación.
    Raises:
        HTTPException: Si la habitación no existe, genera una respuesta 404.
        HTTPException: Si tiene reservas asociadas, genera una respuesta 409."""
    habitacion = obtener_habitacion_o_404(habitacion_id, session)
    consulta = select(Reserva).where( Reserva.habitacion_id == habitacion_id )
    reservas = session.exec(consulta).all()
    if reservas:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se puede eliminar una habitacion que tiene reservas registradas",
        )
    session.delete(habitacion)
    session.commit()
