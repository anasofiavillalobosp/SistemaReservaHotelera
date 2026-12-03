"""Endpoints del recurso pagos.
Permite registrar, consultar, actualizar y eliminar pagos,
así como filtrar por estado y controlar los abonos de cada reserva."""
from decimal import Decimal
from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, Response, status
from sqlmodel import select

from app.database import SessionDep
from app.models import Habitacion, Pago, PagoCreate, PagoPublic, Reserva

router = APIRouter( prefix="/pagos", tags=["Pagos"])

def obtener_pago_o_404(pago_id: int, session: SessionDep):
    """ Busca un pago mediante su identificador.
    Args:
        pago_id: Identificador del pago.
        session: Sesión activa de la base de datos.
    Returns:
        Pago: Pago encontrado.
    Raises:
        HTTPException: Si el pago no existe."""
    pago = session.get(Pago, pago_id)
    if pago is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="El pago solicitado no existe."
        )
    return pago


def calcular_total_reserva(reserva: Reserva, session: SessionDep):
    """ Calcula el valor total de una reserva según sus noches.
    Args:
        reserva: Reserva cuyo valor se calculará.
        session: Sesión activa de la base de datos.
    Returns:
        Decimal: Valor total de la reserva."""
    habitacion = session.get(Habitacion, reserva.habitacion_id)
    if habitacion is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="La habitacion asociada no existe."
        )
    noches = (reserva.fecha_salida - reserva.fecha_entrada).days
    if noches <= 0:
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail="La fecha de salida debe ser posterior a la entrada."
        )
    return habitacion.precio_por_noche * Decimal(noches)

def validar_monto_acumulado(
    reserva: Reserva,
    monto_nuevo: Decimal,
    estado_nuevo: str,
    session: SessionDep,
    pago_id: int | None = None):
    """Comprueba que los pagos recibidos no superen el valor de la reserva.
    Args:
        reserva: Reserva a la que pertenece el pago.
        monto_nuevo: Monto que se desea registrar.
        estado_nuevo: Estado que tendrá el pago.
        session: Sesión activa de la base de datos.
        pago_id: Pago que se excluye al actualizar.
    Raises:
        HTTPException: Si los pagos superan el valor de la reserva."""
    if estado_nuevo != "pagado":
        return
    consulta = select(Pago).where( Pago.reserva_id == reserva.id, Pago.estado_pago == "pagado")
    if pago_id is not None:
        consulta = consulta.where(Pago.id != pago_id)
    pagos_existentes = session.exec(consulta).all()
    total_pagado = sum((pago.monto for pago in pagos_existentes), Decimal("0.00"))
    total_pagado += monto_nuevo
    total_reserva = calcular_total_reserva(reserva, session)
    if total_pagado > total_reserva:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="Los pagos acumulados superan el valor de la reserva."
        )

def actualizar_estado_reserva(reserva: Reserva, session: SessionDep):
    """Actualiza el estado de una reserva según sus pagos recibidos.
    Una reserva se confirma si tiene al menos un pago pagado.
    Si no tiene pagos pagados, queda pendiente, excepto si está cancelada.
    Args:
        reserva: Reserva cuyo estado se actualizará.
        session: Sesión activa de la base de datos."""
    if reserva.estado == "cancelada":
        return
    consulta = select(Pago).where(Pago.reserva_id == reserva.id, Pago.estado_pago == "pagado")
    pagos_pagados = session.exec(consulta).all()
    if pagos_pagados:
        reserva.estado = "confirmada"
    else:
        reserva.estado = "pendiente"
    session.add(reserva)

@router.get("", response_model=list[PagoPublic])
def listar_pagos( session: SessionDep, offset: Annotated[int, Query(ge=0)] = 0,
                 limit: Annotated[int, Query(ge=1, le=100)] = 100, estado_pago: str | None = None):
    """Lista los pagos y permite filtrarlos por estado.
    Args:
        session: Sesión activa de la base de datos.
        offset: Cantidad de registros que se omiten.
        limit: Cantidad máxima de registros devueltos.
        estado_pago: Estado por el cual se filtran los pagos.
    Returns:
        list[Pago]: Pagos encontrados."""
    consulta = select(Pago)
    if estado_pago is not None:
        consulta = consulta.where(Pago.estado_pago == estado_pago)
    consulta = consulta.offset(offset).limit(limit)
    return session.exec(consulta).all()

@router.get("/{pago_id}", response_model=PagoPublic)
def consultar_pago(pago_id: int, session: SessionDep):
    """Consulta un pago mediante su identificador.
    Args:
        pago_id: Identificador del pago.
        session: Sesión activa de la base de datos.
    Returns:
        Pago: Pago encontrado."""
    return obtener_pago_o_404(pago_id, session)

@router.post("/",response_model=PagoPublic, status_code=status.HTTP_201_CREATED)
def crear_pago(datos: PagoCreate, session: SessionDep):
    """Registra un pago y actualiza el estado de su reserva.
    Args:
        datos: Información necesaria para registrar el pago.
        session: Sesión activa de la base de datos.
    Returns:
        Pago: Pago creado.
    Raises:
        HTTPException: Si la reserva no existe, está cancelada
        o el monto supera el valor pendiente de la reserva."""
    reserva = session.get(Reserva, datos.reserva_id)
    if reserva is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="La reserva asociada no existe."
        )
    if reserva.estado == "cancelada":
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se pueden registrar pagos en una reserva cancelada."
        )
    validar_monto_acumulado( reserva,datos.monto, datos.estado_pago, session)
    pago = Pago.model_validate(datos)
    session.add(pago)
    session.flush()
    actualizar_estado_reserva(reserva, session)
    session.commit()
    session.refresh(pago)
    return pago

@router.put("/{pago_id}", response_model=PagoPublic)
def actualizar_pago(pago_id: int, datos: PagoCreate,  session: SessionDep):
    """ Reemplaza los datos de un pago y actualiza los estados relacionados.
    Args:
        pago_id: Identificador del pago.
        datos: Nuevos datos del pago.
        session: Sesión activa de la base de datos.
    Returns:
        Pago: Pago actualizado.
    Raises:
        HTTPException: Si el pago o la reserva no existen,
        o si el nuevo monto supera el valor de la reserva."""
    pago = obtener_pago_o_404(pago_id, session)
    reserva_anterior = session.get(Reserva, pago.reserva_id)
    reserva_nueva = session.get(Reserva, datos.reserva_id)
    if reserva_nueva is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="La reserva asociada no existe."
        )
    if ( reserva_nueva.estado == "cancelada"
            and datos.estado_pago == "pagado"
    ):
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se pueden registrar pagos en una reserva cancelada."
        )
    validar_monto_acumulado( reserva_nueva, datos.monto, datos.estado_pago,  session, pago_id)
    pago.sqlmodel_update(datos.model_dump())
    session.add(pago)
    session.flush()
    if reserva_anterior is not None:
        actualizar_estado_reserva(reserva_anterior, session)
    if (
        reserva_nueva is not None
        and ( reserva_anterior is None or reserva_nueva.id != reserva_anterior.id)
    ):
        actualizar_estado_reserva(reserva_nueva, session)
    session.commit()
    session.refresh(pago)
    return pago

@router.delete( "/{pago_id}", status_code=status.HTTP_204_NO_CONTENT)
def eliminar_pago(pago_id: int, session: SessionDep):
    """Elimina un pago y actualiza el estado de su reserva.
    Args:
        pago_id: Identificador del pago.
        session: Sesión activa de la base de datos.
    Raises:
        HTTPException: Si el pago no existe."""
    pago = obtener_pago_o_404(pago_id, session)
    reserva = session.get(Reserva, pago.reserva_id)
    session.delete(pago)
    session.flush()
    if reserva is not None:
        actualizar_estado_reserva(reserva, session)
    session.commit()
    return Response(status_code=status.HTTP_204_NO_CONTENT)
