"""Endpoints del recurso huéspedes.
Aquí permite registrar, consultar, actualizar y eliminar huéspedes,
así como consultar las reservas asociadas a cada uno."""
from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import Session, select

from app.database import SessionDep
from app.models import (Huesped, HuespedCreate, HuespedPublic, Reserva, ReservaPublic)

router = APIRouter(prefix="/huespedes", tags=["Huéspedes"])

def obtener_huesped_o_404(huesped_id: int, session: Session) -> Huesped:
    """Busca un huésped por su ID o responde 404 si no existe.
    Args:
        huesped_id (int): Identificador del huésped que se desea buscar.
        session (Session): Sesión activa de conexión con la base de datos.
    Returns:
        Huesped: Objeto del huésped encontrado.
    Raises:
        HTTPException: Si el huésped no existe, genera una respuesta 404.
    """
    huesped = session.get(Huesped, huesped_id)
    if huesped is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe el huesped con ID {huesped_id}",
        )
    return huesped

def validar_documento_disponible(
    documento: str,
    session: Session,
    huesped_id: int | None = None
) -> None:
    """Comprueba que el documento no pertenezca a otro huésped.
    Args:
        documento (str): Documento que se desea registrar.
        session (Session): Sesión activa de la base de datos.
        huesped_id (int | None): ID del huésped que se está actualizando.
    Raises:
        HTTPException: Si el documento ya está registrado.
    """
    consulta = select(Huesped).where(Huesped.documento == documento)
    if huesped_id is not None:
        consulta = consulta.where(Huesped.id != huesped_id)
    huesped_existente = session.exec(consulta).first()
    if huesped_existente:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="Ya existe un huesped registrado con ese documento."
        )

@router.get("", response_model=list[HuespedPublic], summary="Listar huéspedes")
def listar_huespedes( session: SessionDep, offset: Annotated[int, Query(ge=0)] = 0, limit: Annotated[int, Query(ge=1, le=100)] = 20):
    """Devuelve los huéspedes registrados de forma paginada.
    Args:
        session (SessionDep): Sesión activa de la base de datos.
        offset (int): Cantidad de registros que se deben omitir.
        limit (int): Cantidad máxima de registros que se deben devolver.
    Returns:
        list[HuespedPublic]: Lista de huéspedes encontrados.
    """
    consulta = select(Huesped).offset(offset).limit(limit)
    return session.exec(consulta).all()

@router.get("/{huesped_id}", response_model=HuespedPublic, summary="Consultar un huésped")
def consultar_huesped(huesped_id: int, session: SessionDep):
    """Devuelve la información de un huésped por su ID.
    Args:
        huesped_id (int): Identificador del huésped que se desea consultar.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        Huesped: Información del huésped encontrado.
    """
    return obtener_huesped_o_404(huesped_id, session)

@router.get("/{huesped_id}/reservas", response_model=list[ReservaPublic],
            summary="Listar las reservas de un huésped")
def listar_reservas_de_huesped(huesped_id: int, session: SessionDep):
    """Devuelve las reservas asociadas a un huésped.
    Args:
        huesped_id (int): Identificador del huésped.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        list[ReservaPublic]: Reservas asociadas al huésped.
    Raises:
        HTTPException: Si el huésped no existe, genera una respuesta 404.
    """
    obtener_huesped_o_404(huesped_id, session)
    consulta = select(Reserva).where( Reserva.huesped_id == huesped_id)
    return session.exec(consulta).all()

@router.post("", response_model=HuespedPublic, status_code=status.HTTP_201_CREATED, summary="Crear un huésped")
def crear_huesped(datos: HuespedCreate, session: SessionDep):
    """Registra un huésped nuevo.
    Args:
        datos (HuespedCreate): Información necesaria para registrar el huésped.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        Huesped: Huésped registrado con su identificador.
    Raises:
        HTTPException: Si el documento ya está registrado, genera una respuesta 409.
    """
    validar_documento_disponible(datos.documento, session)
    huesped = Huesped.model_validate(datos)
    session.add(huesped)
    session.commit()
    session.refresh(huesped)
    return huesped

@router.put("/{huesped_id}", response_model=HuespedPublic,summary="Reemplazar un huésped")
def actualizar_huesped( huesped_id: int,datos: HuespedCreate, session: SessionDep):
    """Reemplaza todos los datos de un huésped existente.
    Args:
        huesped_id (int): Identificador del huésped que se actualizará.
        datos (HuespedCreate): Nuevos datos completos del huésped.
        session (SessionDep): Sesión activa de la base de datos.
    Returns:
        Huesped: Huésped actualizado.
    Raises:
        HTTPException: Si el huésped no existe o el documento pertenece
        a otro huésped.
    """
    huesped = obtener_huesped_o_404(huesped_id, session)
    validar_documento_disponible( datos.documento, session,  huesped_id)
    huesped.sqlmodel_update(datos.model_dump())
    session.add(huesped)
    session.commit()
    session.refresh(huesped)
    return huesped


@router.delete("/{huesped_id}",status_code=status.HTTP_204_NO_CONTENT,summary="Eliminar un huésped")
def eliminar_huesped(huesped_id: int, session: SessionDep) -> None:
    """Elimina un huésped, siempre que no tenga reservas asociadas.
    Args:
        huesped_id (int): Identificador del huésped que se eliminará.
        session (SessionDep): Sesión activa de la base de datos.
    Raises:
        HTTPException: Si el huésped no existe o tiene reservas asociadas.
    """
    huesped = obtener_huesped_o_404(huesped_id, session)
    consulta = select(Reserva).where( Reserva.huesped_id == huesped_id)
    reservas = session.exec(consulta).all()
    if reservas:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se puede eliminar un huesped que tiene reservas registradas",
        )
    session.delete(huesped)
    session.commit()
