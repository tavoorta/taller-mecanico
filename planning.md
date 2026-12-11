# Planning — Servicio Hibernate (H6, H7, H8, H9)

Plan de implementación de las historias del servicio Hibernate del Taller mecánico:
entidades con relación bidireccional, un repositorio por entidad y un servicio que abre y
cierra la transacción de cada historia.

## Estado de partida

| Pieza | Estado |
|---|---|
| `hibernate.cfg.xml` | Hecho: MySQL `localhost:3310/ad`, `validate`, `current_session_context_class = thread`, mapeo de `Cliente` y `Cita` |
| `ServiceProvider` | Hecho: singleton con la `SessionFactory` |
| `ServiceRepository<T, ID>` | Hecho: `findById`, `findAll`, `save`, `delete` |
| `Cliente`, `Cita` | Mapeadas; falta completar la relación bidireccional |
| `ClienteRepository`, `CitaRepository`, `HibernateService` | Vacías |

## Arquitectura (3 capas)

```text
Main  →  HibernateService  →  ClienteRepository / CitaRepository  →  MySQL (ad)
                 │                         │
         abre y cierra la         usan getCurrentSession(),
         transacción              no gestionan transacciones
```

- Las dependencias se reciben por constructor.
- `Main` crea los repositorios con `ServiceProvider.getSessionFactory()` y se los pasa al servicio.
- Patrones: Repository, Singleton (`ServiceProvider`), inyección de dependencias por constructor.

## Paso 0 — Completar las entidades (commit: `Relación bidireccional Cliente-Cita`)

### `Cliente`
- Añadir la lista de citas (lado 1 de la relación 1 a N):
  ```java
  @OneToMany(mappedBy = "cliente", fetch = FetchType.EAGER)
  private List<Cita> citas = new ArrayList<>();
  ```
- Métodos que enlazan los dos lados de la relación:
  - `addCita(Cita cita)`: `cita.setCliente(this)` y `citas.add(cita)`.
  - `removeCita(Cita cita)`: `cita.setCliente(null)` y `citas.remove(cita)`.
- Sobrescribir `toString()` **sin la lista de citas** para evitar el bucle infinito
  (`StackOverflowError`) que provoca `@Data` en una relación bidireccional.

### `Cita`
- Completar el lado N:
  ```java
  @ManyToOne(fetch = FetchType.EAGER, optional = false, cascade = CascadeType.PERSIST)
  @JoinColumn(name = "cliente_id", nullable = false)
  private Cliente cliente;
  ```
- Sobrescribir `toString()` sin el cliente completo (solo id, fecha, motivo, importe).

## Paso 1 — Repositorios (incluidos en el commit de H6)

### `ClienteRepository implements ServiceRepository<Cliente, Integer>`
- Campo `private final SessionFactory sessionFactory` recibido por constructor.
- `findById(Integer id)` → `Optional.ofNullable(sessionFactory.getCurrentSession().find(Cliente.class, id))`
- `findAll()` → `createQuery("from Cliente", Cliente.class).list()`
- `save(Cliente entity)` → `merge` si ya existe, si no `persist`.
- `delete(Cliente entity)` → `remove(entity)`.

### `CitaRepository implements ServiceRepository<Cita, Integer>`
- Los mismos cuatro métodos para `Cita`.
- Consulta extra para H9 (HQL con parámetro nombrado):
  ```java
  public List<Cita> buscarCitasMayoresQue(BigDecimal importeMinimo)
  "from Cita c where c.importe > :importe order by c.importe desc"
  ```

## Paso 2 — `HibernateService`

- Campos `private final`: `SessionFactory sessionFactory`, `ClienteRepository clienteRepository`,
  `CitaRepository citaRepository`, recibidos por constructor.
- Cada método valida los datos (`NullPointerException` / `IllegalArgumentException`) y
  abre y cierra su transacción:
  ```java
  sessionFactory.getCurrentSession().beginTransaction();
  sessionFactory.getCurrentSession().getTransaction().commit();
  ```

### H6 `guardarClienteConCitas(Cliente cliente, List<Cita> citas)` — commit `H6 guardarClienteConCitas`
- Como recepcionista, guardar un cliente nuevo junto con sus citas **en una sola operación**.
- Validar: cliente y lista no nulos; nombre, tipo y persona de contacto no vacíos; cada cita con fecha e importe.
- Enlazar con `cliente.addCita(cita)` para cada cita.
- En una transacción: `clienteRepository.save(cliente)` y `citaRepository.save(cita)` para cada cita.
- Si algo falla: `getTransaction().rollback()` y relanzar la excepción.
- Devuelve el cliente guardado, ya con su id.
- **Prueba en `Main`:** crear un cliente nuevo (p. ej. "Hermanos Pardo", Empresa) con 2 citas y mostrarlo.

### H7 `buscarFichaCompleta(Integer idCliente)` — commit `H7 buscarFichaCompleta`
- Como mecánico, ver la ficha completa de un cliente con todas sus citas.
- Validar que el id no es nulo.
- En una transacción: `clienteRepository.findById(idCliente)`.
- Las citas vienen cargadas porque la relación es `EAGER`.
- Si no existe: `IllegalArgumentException`.
- **Prueba en `Main`:** mostrar la ficha del cliente guardado en H6 y recorrer `getCitas()`
  imprimiendo fecha, motivo e importe.

### H8 `moverCita(Integer idCita, Integer idClienteDestino)` — commit `H8 moverCita`
- Como recepcionista, pasar una cita al cliente correcto conservando fecha, motivo e importe.
- Validar que los dos ids no son nulos.
- En una transacción:
  1. `citaRepository.findById(idCita)` y `clienteRepository.findById(idClienteDestino)`.
  2. Si existen los dos: `cita.getCliente().removeCita(cita)` y `destino.addCita(cita)`.
  3. `commit`: Hibernate guarda el cambio de `cliente_id` sin llamar a `save` (la entidad está gestionada por la sesión).
- Si la cita o el cliente no existen: no cambia nada y se lanza `IllegalArgumentException`.
- **Prueba en `Main`:** mover una de las citas del cliente de H6 a otro cliente y mostrar el resultado.

### H9 `citasCaras(BigDecimal importeMinimo)` — commit `H9 citasCaras`
- Como gerente, listar las citas cuyo importe supere el indicado, de mayor a menor.
- Validar que el importe no es nulo.
- En una transacción: `citaRepository.buscarCitasMayoresQue(importeMinimo)`.
- **Prueba en `Main`:** con importe 200, imprimir de cada cita:
  `fecha | motivo | importe | cita.getCliente().getNombre() | cita.getCliente().getPersonaContacto()`.

## Orden de trabajo y commits

1. `Relación bidireccional Cliente-Cita` — `Cliente.java`, `Cita.java`.
2. `H6 guardarClienteConCitas` — `ClienteRepository.java`, `CitaRepository.java`, `HibernateService.java`, `Main.java`.
3. `H7 buscarFichaCompleta` — `HibernateService.java`, `Main.java`.
4. `H8 moverCita` — `HibernateService.java`, `Main.java`.
5. `H9 citasCaras` — `CitaRepository.java`, `HibernateService.java`, `Main.java`.

Después de cada historia: ejecutar `Main` partiendo de la base de datos vacía, comprobar la
salida y hacer el commit.
