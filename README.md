# Ruta Andina - Sistema de Transporte (Java)

Sistema de gestión de viajes, pasajeros y tarifas por tramos para la ruta **Pampas - Huancavelica** (ida y vuelta), desarrollado en Java con persistencia en ficheros binarios (`datos_transporte.dat`).

## Características Principales

### Menú Principal por Roles
1. **Entrar como Pasajero**
   - Ver viajes publicados y tarifas por cada tramo.
   - Registrarse en un tramo específico (con reutilización inteligente de asientos).
   - Enviar comentarios o peticiones/reclamos al chofer.
   - Cancelar su registro mediante su número de teléfono.
2. **Entrar como Chofer**
   - Publicar nuevos viajes (Pampas → Huancavelica o Huancavelica → Pampas) y definir el precio por tramo.
   - Consultar cuántos pasajeros tiene registrados, detalle de cada uno y total recaudado (protegido con DNI/PIN).
   - Ver reclamos/peticiones de los pasajeros y ajustar tarifas.
   - Cancelar un viaje completo.
3. **Salir**

## Estructuras de Datos Utilizadas

| Estructura | Uso en el proyecto |
| :--- | :--- |
| `List<Viaje>` (`ArrayList`) | Almacena todos los viajes publicados en memoria. |
| `List<Pasajero>` (`ArrayList`) | Lista dinámica de pasajeros registrados dentro de cada viaje. |
| `List<String>` (`Arrays.asList` + `Collections.reverse`) | Almacena la ruta de paraderos e invierte el orden para el viaje de vuelta. |
| `double[] preciosTramos` | Arreglo fijo que guarda la tarifa individual entre cada par de paraderos consecutivos. |
| `List<String> reclamos` | Guarda los comentarios o peticiones enviadas por los pasajeros al chofer. |

## Diagrama de Clases (UML)

```mermaid
classDiagram
    class Viaje {
        +String chofer
        +String pin
        +String fecha
        +String hora
        +int capacidad
        +List~String~ ruta
        +double[] preciosTramos
        +List~Pasajero~ pasajeros
        +List~String~ reclamos
        +asientosLibres(int sub, int baj) int
        +calcularPrecio(int sub, int baj) double
    }
    class Pasajero {
        +String nombre
        +String telefono
        +int subida
        +int bajada
        +String origen
        +String destino
        +double precio
        +String comentario
        +toString() String
    }
    class sistemaTransport {
        +main(String[] args)
        +menuPasajero()
        +menuChofer()
        +guardarDatos()
        +cargarDatos()
    }
    Viaje "1" *-- "*" Pasajero
    sistemaTransport --> Viaje
