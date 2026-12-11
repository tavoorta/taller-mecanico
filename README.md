# Taller mecanico — Hibernate

## Funcionalidad
Un taller mecanico necesita una aplicacion Java para gestionar sus clientes y las citas que concierta con ellos. Los datos de partida llegan en un fichero JSON:la aplicacion los carga,
genera la agenda de un dia, los guarda en una base de datos MySQL y permite consultar y corregir las citas con Hibernate. Cada cliente puede ser un particular o una empresa, 
tiene una persona de contacto y un historial de citas con su fecha, motivo e importe

### Tecnologías utilizadas
- Java 27
- Maven
- Hibernate 7.4.17
- MySQL
- Lombok

### Historias de usuario
| Historia | Método |
|---|---|
| H1 | `leerClientes` |
| H2 | `generarAgenda` |
| H3 | `importarClientes` |
| H4 | `registrarCitas` |
| H5 | `facturacionPorClientes` |
| H6 | `guardarClientesConCitas` |
| H7 | `buscarFichaCompleta` |
| H8 | `moverCita` |
| H9 | `citasCaras` |

### Estructura
- `models`: `Cita` y `Cliente` (relación bidireccional 1 a N)
- `repository`: `ServiceRepository`, `ClienteRepository`, `CitaRepository`
- `services`: `HibernateService`,`FicherosService`,`JdbcService`
- `Main`: pruebas
