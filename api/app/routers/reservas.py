"""Endpoints del recurso reservas.
Aqui permite registrar, consultar, actualizar y eliminar reservas,
así como filtrar reservas y validar su disponibilidad."""
from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import Session, select

from app.database import SessionDep
from app.models import (Reserva, ReservaCreate, ReservaPublic, Huesped,  Habitacion, Pago, PagoPublic)

router = APIRouter(prefix="/reservas", tags=["Reservas"])

def obtener_reserva_o_404( reserva_id: int, session: Session) -> Reserva:
    """Busca una reserva por su ID o responde 404 si no existe.
    Args:
        reserva_id (int): Identificador de la reserva.
        session (Session): Sesión activa de conexión con la base de datos.
    Returns:
        Reserva: Objeto de la reserva encontrada.
    Raises:
        HTTPException: Si la reserva no existe, genera una respuesta 404."""
    reserva = session.get(Reserva, reserva_id)
    if reserva is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe la reserva con ID {reserva_id}",
        )
    return reserva

def validar_datos_reserva(datos: ReservaCreate, session: Session, reserva_id: int | None = None) -> None:
    """Comprueba que los datos de una reserva sean válidos.
    Verifica la existencia del huésped y de la habitación,el orden de las
    fechas y la disponibilidad de la habitación.
    Args:
        datos (ReservaCreate): Información de la reserva.
        session (Session): Sesión activa de la base de datos.
        reserva_id (int | None): ID de la reserva que se actualiza,
            para excluirla de la comprobación de disponibilidad.
    Returns:
        None: No devuelve contenido si todas las validaciones son correctas.
    Raises:
        HTTPException: Si el huésped o la habitación no existen, responde 404.
        HTTPException: Si las fechas son incorrectas, responde 422.
        HTTPException: Si la habitación ya está reservada en esas fechas,
            responde 409."""
    huesped = session.get(Huesped, datos.huesped_id)
    if huesped is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe el huesped con ID {datos.huesped_id}",
        )
    habitacion = session.get(Habitacion, datos.habitacion_id)
    if habitacion is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe la habitacion con ID {datos.habitacion_id}",
        )
    if datos.numero_huespedes > habitacion.capacidad:
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail=f"La habitacion tiene capacidad para "
                   f"{habitacion.capacidad} personas."
        )
    if datos.fecha_salida <= datos.fecha_entrada:
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail="La fecha de salida debe ser posterior a la fecha de entrada",
        )
    consulta = select(Reserva).where(Reserva.habitacion_id == datos.habitacion_id,
                                     Reserva.estado != "cancelada", Reserva.fecha_entrada < datos.fecha_salida,
                                     Reserva.fecha_salida > datos.fecha_entrada)
    if reserva_id is not None:
        consulta = consulta.where(Reserva.id != reserva_id)
    reservas_existentes = session.exec(consulta).all()
    if reservas_existentes:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="La habitacion ya tiene una reserva en esas fechas",
        )


def tiene_pagos_pagados(reserva_id: int, session: Session) -> bool:
    """ Comprueba si una reserva tiene al menos un pago registrado con estado pagado.
    Args:
        reserva_id (int): Identificador de la reserva.
        session (Session): Sesión activa de la base de datos.
    Returns:
        bool: True si existe un pago pagado; False en caso contrario."""
    consulta = select(Pago).where( Pago.reserva_id == reserva_id, Pago.estado_pago == "pagado")
    return session.exec(consulta).first() is not None

@router.get( "", response_model=list[ReservaPublic], summary="Listar reservas")
def listar_reservas(session: SessionDep,
                    offset: Annotated[int, Query(ge=0)] = 0,
                    limit: Annotated[int, Query(ge=1, le=100)] = 20,
                    estado: Annotated[str | None, Query(min_length=1, max_length=20)] = None):
    """Devuelve las reservas registradas, con paginación y filtro opcional.
    Args:
        session (SessionDep): Sesión activa de la base de datos.
        offset (int): Cantidad de registros que se deben omitir.
        limit (int): Cantidad máxima de registros que se deben devolver.
        estado (str | None): Estado por el que se desea filtrar.
    Returns:
        list[ReservaPublic]: Lista de reservas encontradas."""
    consulta = select(Reserva)
    if estado is not None:
        consulta = consulta.where(Reserva.estado == estado)
    consulta = consulta.offset(offset).limit(limit)
    return session.exec(consulta).all()

@router.get("/{reserva_id}", response_model=ReservaPublic, summary="Consultar una reserva")
def consultar_reserva( reserva_id: int,session: SessionDep):
    """ Devuelve la información de una reserva por su ID.
    Args:
        reserva_id (int): Identificador de la reserva.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        Reserva: Información de la reserva encontrada.
    Raises:
        HTTPException: Si la reserva no existe, genera una respuesta 404."""
    return obtener_reserva_o_404(reserva_id, session)


@router.post("", response_model=ReservaPublic, status_code=status.HTTP_201_CREATED, summary="Crear una reserva")
def crear_reserva(datos: ReservaCreate, session: SessionDep):
    """Registra una nueva reserva después de validar sus datos y comprobar
    la disponibilidad de la habitación.
    Args:
        datos: Información necesaria para registrar la reserva.
        session: Sesión activa de la base de datos.
    Returns:
        Reserva: Reserva registrada con su identificador.
    Raises:
        HTTPException: Si los datos no son válidos o la habitación no está disponible.
    """
    validar_datos_reserva(datos, session)
    reserva = Reserva.model_validate(datos)
    session.add(reserva)
    session.commit()
    session.refresh(reserva)
    return reserva

@router.put("/{reserva_id}", response_model=ReservaPublic, summary="Reemplazar una reserva")
def actualizar_reserva( reserva_id: int, datos: ReservaCreate,  session: SessionDep):
    """ Reemplaza todos los datos de una reserva existente.
    Comprueba que la nueva información sea válida y que la habitación
    esté disponible para las fechas indicadas.
    Args:
        reserva_id (int): Identificador de la reserva que se actualizará.
        datos (ReservaCreate): Nuevos datos completos de la reserva.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        Reserva: Reserva actualizada.
    Raises:
        HTTPException: Si la reserva no existe, genera una respuesta 404.
        HTTPException: Si los nuevos datos no son válidos o existe un conflicto de disponibilidad."""
    reserva = obtener_reserva_o_404(reserva_id, session)
    validar_datos_reserva(datos, session, reserva_id)
    pagos_pagados = tiene_pagos_pagados(reserva_id, session)
    if reserva.estado == "cancelada" and datos.estado != "cancelada":
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se puede reactivar una reserva cancelada."
        )
    if datos.estado == "cancelada" and pagos_pagados:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se puede cancelar la reserva mientras tenga pagos pagados. Primero deben reembolsarse."
        )
    if reserva.estado != "cancelada":
        if datos.estado == "cancelada":
            nuevo_estado = "cancelada"
        elif pagos_pagados:
            nuevo_estado = "confirmada"
        else:
            nuevo_estado = "pendiente"
    else:
        nuevo_estado = "cancelada"
    datos_actualizados = datos.model_dump()
    datos_actualizados["estado"] = nuevo_estado
    reserva.sqlmodel_update(datos_actualizados)
    session.add(reserva)
    session.commit()
    session.refresh(reserva)
    return reserva

@router.get("/{reserva_id}/pagos", response_model=list[PagoPublic])
def listar_pagos_reserva( reserva_id: int, session: SessionDep):
    """ Consulta todos los pagos asociados a una reserva.
    Args:
        reserva_id: Identificador de la reserva.
        session: Sesión activa de la base de datos.
    Returns:
        list[Pago]: Pagos asociados a la reserva.
    Raises:
        HTTPException: Si la reserva no existe."""
    reserva = session.get(Reserva, reserva_id)
    if reserva is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="La reserva solicitada no existe."
        )
    consulta = select(Pago).where( Pago.reserva_id == reserva_id)
    return session.exec(consulta).all()

@router.delete("/{reserva_id}", status_code=status.HTTP_204_NO_CONTENT, summary="Eliminar una reserva")
def eliminar_reserva( reserva_id: int, session: SessionDep,) -> None:
    """Elimina una reserva existente de la base de datos.
    Args:
        reserva_id (int): Identificador de la reserva que se eliminará.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        None: No devuelve contenido después de eliminar la reserva.
    Raises:
        HTTPException: Si la reserva no existe o tiene pagos asociados."""
    reserva = obtener_reserva_o_404(reserva_id, session)
    consulta = select(Pago).where(Pago.reserva_id == reserva_id)
    pagos = session.exec(consulta).first()
    if pagos is not None:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se puede eliminar una reserva que tiene pagos asociados."
        )
    session.delete(reserva)
    session.commit()