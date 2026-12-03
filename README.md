
# Sistema de Reservas Hoteleras

Sistema de gestión hotelera desarrollado mediante una arquitectura cliente-servidor. Permite administrar huéspedes, habitaciones, reservas y pagos mediante una API REST construida con FastAPI y un cliente Java que consume los servicios HTTP.

## Descripción del proyecto

El sistema permite gestionar el proceso de reservas de un hotel, desde el registro de huéspedes y habitaciones hasta la creación de reservas y el registro de pagos.

La solución está dividida en dos componentes principales:

- **API REST:** desarrollada en Python con FastAPI y SQLModel, encargada de la lógica de negocio y la persistencia de información en SQLite.
- **Cliente Java:** desarrollado con Maven y organizado bajo el patrón arquitectónico MVC, encargado de interactuar con el usuario y consumir los servicios de la API.

## Información del proyecto

| **Datos de identificación** | **Detalle** |
|:---|:---|
| **Nombre del proyecto** | Sistema de Reservas Hoteleras |
| **Autora** | Ana Sofía Villalobos Pérez|
| **Codigo** | 20242020063 |
| **Versión** | 1.0 |
| **Tipo de proyecto** | Aplicación cliente-servidor |
| **Arquitectura** | Modelo-Vista-Controlador (MVC) |
| **Entorno Java** | NetBeans IDE 28 |
| **Entorno Python** | PyCharm 2026.2.1 |
| **Lenguaje del cliente** | Java JDK 25 |
| **Lenguaje de la API** | Python 3.14.7 |
| **Framework** | FastAPI |
| **ORM** | SQLModel |
| **Base de datos** | SQLite |

## Objetivos

- Implementar un sistema de gestión de reservas hoteleras.
- Aplicar el patrón Modelo-Vista-Controlador (MVC) en el cliente Java.
- Desarrollar una API REST para la administración de los recursos del sistema.
- Implementar persistencia de datos mediante SQLite.
- Establecer relaciones entre huéspedes, habitaciones, reservas y pagos.
- Aplicar validaciones y reglas de negocio para garantizar la consistencia de la información.

## Funcionalidades principales

### 1. Gestión de huéspedes

Permite:

- Registrar huéspedes.
- Consultar huéspedes por identificador.
- Listar los huéspedes registrados.
- Actualizar la información de un huésped.
- Eliminar huéspedes.
- Consultar las reservas asociadas a un huésped.

### 2. Gestión de habitaciones

Permite:

- Registrar habitaciones.
- Consultar habitaciones por identificador.
- Listar las habitaciones disponibles en el sistema.
- Actualizar la información de una habitación.
- Eliminar habitaciones.
- Consultar la disponibilidad de una habitación para un intervalo de fechas.

### 3. Gestión de reservas

Permite:

- Registrar reservas.
- Consultar reservas por identificador.
- Listar las reservas registradas.
- Actualizar reservas.
- Cancelar reservas.
- Consultar los pagos asociados a una reserva.

### 4. Gestión de pagos

Permite:

- Registrar pagos asociados a una reserva.
- Consultar pagos por identificador.
- Listar los pagos registrados.
- Actualizar pagos.
- Eliminar pagos.

### 5. Consultas adicionales

El sistema incorpora consultas relacionadas con los recursos:

- Reservas realizadas por un huésped.
- Disponibilidad de una habitación entre dos fechas.
- Pagos asociados a una reserva.

Estas consultas se ejecutan desde el módulo correspondiente del cliente Java.

## Reglas de negocio

El sistema implementa las siguientes reglas:

- Cada reserva debe estar asociada a un huésped y a una habitación existentes.
- La cantidad de huéspedes de una reserva no puede superar la capacidad de la habitación.
- La fecha de salida debe ser posterior a la fecha de entrada.
- Una habitación no puede tener reservas activas con fechas superpuestas.
- Las reservas canceladas no bloquean la disponibilidad de las habitaciones.
- Una reserva cancelada no puede recibir nuevos pagos.
- Los pagos parciales están permitidos.
- El total de pagos realizados no puede superar el valor total de la reserva.
- El primer pago registrado como pagado confirma la reserva.
- Los pagos pendientes y reembolsados no se consideran pagos realizados.
- Si no existen pagos confirmados, la reserva puede regresar al estado pendiente, siempre que no esté cancelada.
- El estado físico de una habitación es independiente de su disponibilidad para determinadas fechas.

## Estados del sistema

### Estado de las habitaciones

| Estado | Descripción |
|---|---|
| disponible | La habitación se encuentra habilitada para su uso. |
| ocupada | La habitación se encuentra ocupada físicamente. |
| mantenimiento | La habitación está en mantenimiento. |
| limpieza | La habitación está en proceso de limpieza. |
| fuera_servicio | La habitación no está habilitada para su uso. |

### Estado de las reservas

| Estado | Descripción |
|---|---|
| pendiente | La reserva está registrada, pero aún no está confirmada mediante un pago. |
| confirmada | La reserva cuenta con al menos un pago realizado. |
| cancelada | La reserva ha sido cancelada. |

### Estado de los pagos

| Estado | Descripción |
|---|---|
| pendiente | El pago está registrado, pero no se ha completado. |
| pagado | El pago ha sido realizado. |
| reembolsado | El pago ha sido devuelto. |

## Arquitectura del sistema

El proyecto utiliza una arquitectura cliente-servidor.

### Cliente Java

Implementa el patrón MVC:

- **Modelo:** contiene las clases que representan los datos del sistema: Huesped, Habitacion, Reserva y Pago.
- **Vista:** contiene la clase ConsolaView, encargada de presentar los menús y recibir los datos del usuario.
- **Controlador:** contiene HotelController, encargado de coordinar las acciones entre la vista y los repositorios.
- **Repositorio:** contiene las interfaces y clases responsables de las operaciones CRUD y de la comunicación con la API.

### API REST

Desarrollada con FastAPI y organizada mediante routers para cada recurso:

- huespedes
- habitaciones
- reservas
- pagos

La API recibe las solicitudes HTTP, ejecuta las validaciones y operaciones correspondientes y devuelve respuestas en formato JSON.

### Base de datos

Se utiliza SQLite para almacenar la información de manera persistente.

## Modelo de datos y relaciones

El sistema cuenta con cuatro tablas principales:

| Tabla | Descripción |
|---|---|
| HUESPED | Almacena la información de los huéspedes. |
| HABITACION | Almacena la información de las habitaciones. |
| RESERVA | Registra las reservas realizadas. |
| PAGO | Almacena los pagos asociados a las reservas. |

### Relaciones y cardinalidades

- Un huésped puede realizar cero o muchas reservas. Cada reserva pertenece a un único huésped.
- Una habitación puede estar asociada a cero o muchas reservas. Cada reserva corresponde a una única habitación.
- Una reserva puede registrar cero o muchos pagos. Cada pago pertenece a una única reserva.

## Tecnologías utilizadas

| **Tecnología** | **Versión / Configuración** | **Uso** |
|:---|:---|:---|
| Java | JDK 25 | Desarrollo del cliente. |
| NetBeans IDE | 28 | Entorno de desarrollo Java. |
| Maven | Según configuración del proyecto | Gestión de dependencias. |
| Jackson Databind | 2.21.4 | Serialización y deserialización JSON. |
| Jackson JSR310 | 2.21.4 | Manejo de fechas de Java. |
| Python | 3.14.7 | Desarrollo de la API. |
| PyCharm | 2026.2.1 | Entorno de desarrollo Python. |
| FastAPI | standard | Construcción de la API REST. |
| SQLModel | 0.0.50 | Modelado y persistencia de datos. |
| Uvicorn | standard | Servidor ASGI para ejecutar la API. |
| SQLite | — | Base de datos relacional. |
| Swagger UI | Integrado con FastAPI | Documentación y pruebas de endpoints. |

## Estructura general del proyecto

```text
SistemaReservaHotelera/
│
├── api/
│   ├── app/
│   │   ├── main.py
│   │   ├── database.py
│   │   ├── models.py
│   │   └── routers/
│   │       ├── huespedes.py
│   │       ├── habitaciones.py
│   │       ├── reservas.py
│   │       └── pagos.py
│   │
│   └── requirements.txt
│
└── cliente/
    ├── pom.xml
    └── src/
        └── main/
            └── java/
                └── ...
                    └── hotel/
                        ├── Main.java
                        ├── controller/
                        │   └── HotelController.java
                        ├── model/
                        │   ├── Huesped.java
                        │   ├── Habitacion.java
                        │   ├── Reserva.java
                        │   └── Pago.java
                        ├── repository/
                        │   ├── CrudRepository.java
                        │   ├── ApiCrudRepository.java
                        │   ├── ApiClient.java
                        │   ├── ApiException.java
                        │   ├── HuespedRepository.java
                        │   ├── HabitacionRepository.java
                        │   ├── ReservaRepository.java
                        │   └── PagoRepository.java
                        └── view/
                            └── ConsolaView.java
```

## Ejecución del proyecto

### 1. Iniciar la API REST

Abrir una terminal en la carpeta `api`.

Instalar las dependencias:

```bash
pip install -r requirements.txt
```

Ejecutar el servidor:

```bash
python -m uvicorn app.main:app --reload
```

La API estará disponible en:

```text
http://127.0.0.1:8000
```

### 2. Acceder a Swagger

Abrir en el navegador:

```text
http://127.0.0.1:8000/docs
```

Desde Swagger se pueden consultar y probar los endpoints de huéspedes, habitaciones, reservas y pagos.

### 3. Ejecutar el cliente Java

1. Abrir el proyecto `cliente` en NetBeans IDE 28.
2. Verificar que Maven haya cargado las dependencias.
3. Comprobar que la API REST esté ejecutándose.
4. Ejecutar la clase `Main.java`.
5. Utilizar el menú de consola para acceder a los diferentes módulos del sistema.

**Importante:** la API debe permanecer activa mientras se utiliza el cliente Java.

## Módulos del sistema

| Módulo | Responsabilidad |
|---|---|
| Main | Inicialización de los componentes del cliente. |
| HotelController | Coordinación de las operaciones del sistema. |
| ConsolaView | Presentación de menús y captura de información. |
| Model | Representación de los datos de cada recurso. |
| Repository | Operaciones CRUD y consultas adicionales. |
| ApiClient | Comunicación HTTP con la API REST. |
| FastAPI | Gestión de endpoints y lógica de negocio. |
| SQLModel | Definición de modelos y operaciones con la base de datos. |
| SQLite | Persistencia de la información. |

## Consideraciones

- El cliente Java y la API REST funcionan como componentes independientes.
- La comunicación entre ambos se realiza mediante solicitudes HTTP y respuestas JSON.
- Las operaciones de persistencia se gestionan desde la API.
- Las validaciones de negocio se ejecutan en el servidor para proteger la integridad de los datos.
- El cliente Java mantiene la separación de responsabilidades mediante MVC.

---

**Proyecto académico - Sistema de Reservas Hoteleras**
