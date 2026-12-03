"""Modelos de tabla y esquemas de entrada y salida de la API."""

from datetime import date
from decimal import Decimal

from sqlmodel import SQLModel, Field, Relationship

class HuespedBase(SQLModel):
    """Define los atributos y validaciones comunes de un huésped."""
    nombres: str = Field(min_length=2, max_length=100)
    apellidos: str = Field(min_length=2, max_length=100)
    documento: str = Field(min_length=5, max_length=30)
    correo: str = Field(min_length=5, max_length=100)
    telefono: str = Field(min_length=7, max_length=30)

class Huesped(HuespedBase, table=True):
    """Representa la tabla de huéspedes en la base de datos."""
    id: int | None = Field(default=None, primary_key=True)
    documento: str = Field(min_length=5, max_length=30, unique=True, index=True)
    reservas: list["Reserva"] = Relationship(back_populates="huesped")


class HuespedCreate(HuespedBase):
    """Define los datos necesarios para crear o reemplazar un huésped."""
    pass


class HuespedPublic(HuespedBase):
    """Define los datos que la API devuelve de un huésped."""
    id: int

class HabitacionBase(SQLModel):
    """Define los atributos y validaciones comunes de una habitación."""
    numero: int = Field(gt=0)
    tipo: str = Field(min_length=3, max_length=30)
    capacidad: int = Field(ge=1)
    precio_por_noche: Decimal = Field(gt=0, max_digits=10, decimal_places=2)
    estado_fisico: str = Field(min_length=5, max_length=20,regex="^(disponible|ocupada|mantenimiento|limpieza|fuera_servicio)$")

class Habitacion(HabitacionBase, table=True):
    """Representa la tabla de habitaciones en la base de datos."""
    id: int | None = Field(default=None, primary_key=True)
    reservas: list["Reserva"] = Relationship(back_populates="habitacion")

class HabitacionCreate(HabitacionBase):
    """Define los datos necesarios para crear o reemplazar una habitación."""
    pass

class HabitacionPublic(HabitacionBase):
    """Define los datos que la API devuelve de una habitación."""
    id: int

class ReservaBase(SQLModel):
    """Define los atributos y validaciones comunes de una reserva."""
    fecha_entrada: date
    fecha_salida: date
    numero_huespedes: int = Field(ge=1)
    estado: str = Field( min_length=5, max_length=20, regex ="^(pendiente|confirmada|cancelada)$")

class Reserva(ReservaBase, table=True):
    """Representa la tabla de reservas y sus relaciones."""
    id: int | None = Field(default=None, primary_key=True)
    huesped_id: int = Field(foreign_key="huesped.id")
    habitacion_id: int = Field(foreign_key="habitacion.id")
    huesped: Huesped | None = Relationship(back_populates="reservas")
    habitacion: Habitacion | None = Relationship(back_populates="reservas")
    pagos: list["Pago"] = Relationship(back_populates="reserva")

class ReservaCreate(ReservaBase):
    """Define los datos necesarios para crear o reemplazar una reserva."""
    huesped_id: int
    habitacion_id: int

class ReservaPublic(ReservaBase):
    """Define los datos que la API devuelve de una reserva."""
    id: int
    huesped_id: int
    habitacion_id: int

class PagoBase(SQLModel):
    """Define los atributos y validaciones comunes de un pago."""
    monto: Decimal = Field( gt=0, max_digits=10, decimal_places=2)
    metodo_pago: str = Field(min_length=3, max_length=30)
    estado_pago: str = Field(min_length=5, max_length=20,  regex="^(pendiente|pagado|reembolsado)$")
    fecha_pago: date | None = None

class Pago(PagoBase, table=True):
    """Representa la tabla de pagos asociados a una reserva."""
    id: int | None = Field(default=None, primary_key=True)
    reserva_id: int = Field(foreign_key="reserva.id")
    reserva: Reserva | None = Relationship(back_populates="pagos")

class PagoCreate(PagoBase):
    """Define los datos necesarios para registrar o reemplazar un pago."""
    reserva_id: int

class PagoPublic(PagoBase):
    """Define los datos de un pago que devuelve la API."""
    id: int
    reserva_id: int
