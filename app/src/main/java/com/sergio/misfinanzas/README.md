# Mis Finanzas

**Estudiante:** [Tu nombre completo aquí]

## Descripción

Aplicación nativa de Android desarrollada en Java que funciona como un gestor de finanzas
personales. Permite registrar ingresos y gastos, visualizarlos en una lista dinámica mediante
RecyclerView, editar sus datos y eliminar los registros que ya no correspondan. La información
persiste localmente utilizando una base de datos SQLite.

## Funcionalidades

- ✅ Registro de transacciones (ingreso o gasto) con concepto y monto
- ✅ Listado dinámico con indicador visual de color (verde = ingreso, rojo = gasto)
- ✅ Edición de transacciones (toque simple sobre un ítem)
- ✅ Eliminación de transacciones con confirmación (toque prolongado sobre un ítem)
- ✅ Persistencia local de datos con SQLite (CRUD completo)

## Tecnologías

- Java
- Android SDK (Views XML, sin Jetpack Compose)
- SQLite (SQLiteOpenHelper)
- RecyclerView + ViewHolder pattern

## Capturas de pantalla

### Lista de transacciones
![Lista de transacciones](screenshots/lista.png)

### Formulario de registro
![Formulario de registro](screenshots/formulario.png)

## Estructura del proyecto

- `model/Transaccion.java` — clase modelo (POJO)
- `database/DBHelper.java` — lógica de base de datos SQLite (CRUD)
- `adapter/TransaccionAdapter.java` — Adapter y ViewHolder del RecyclerView
- `MainActivity.java` — pantalla principal (listado)
- `FormularioActivity.java` — pantalla de creación/edición