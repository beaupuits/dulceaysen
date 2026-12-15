# Pastelería Dulce Aysén

Aplicación de escritorio (JavaFX) para registrar y dar seguimiento a los encargos de una pastelería artesanal: tortas, cajas de cupcakes y galletas decoradas.
Evaluación Final Transversal DSY1102 – Programación Orientada a Objetos.

**Integrantes:** Ricardo Campos Meza y David Beaupuits Cid.

## Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Interfaz | JavaFX 21 (FXML, diseñable en Scene Builder) |
| Arquitectura | MVC + DAO/Repository |
| Base de datos | MySQL 8 (JDBC, sentencias parametrizadas) |
| Construcción | Maven |
| Pruebas | JUnit 5 |

## Cómo ejecutarla

1. **Crear la base de datos** (incluye tablas y datos de ejemplo):
   ```
   mysql -u root -p < sql/dulce_aysen.sql
   ```
2. **Configurar credenciales.** Por defecto la aplicación usa `root` / `root` en `localhost:3306`.
   Se pueden cambiar sin tocar el código con variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD`
   (o editando los valores por defecto en `src/main/java/cl/dulceaysen/db/ConexionBD.java`).
3. **Ejecutar:**
   ```
   mvn javafx:run
   ```
   Desde un IDE se puede ejecutar la clase `cl.dulceaysen.Launcher` (o `MainApp`).
4. **Pruebas unitarias:** `mvn test` (no necesitan base de datos).

## Estructura del proyecto

```
src/main/java/cl/dulceaysen
├── MainApp.java, Launcher.java      Clase de inicio (ciclo de vida JavaFX) y armado de capas
├── model/                           Modelo OOP: Encargo (abstracta) → Torta, Cupcakes, GalletasDecoradas
│                                    Personalizable (interfaz), Cliente, enums de dominio
├── controller/                      Controladores MVC (solo hablan con los Repository)
├── repository/                      EncargoRepository, ClienteRepository (colecciones + reglas de aplicación)
├── dao/                             Interfaces EncargoDAO y ClienteDAO (contrato)
├── dao/impl/                        Implementaciones MySQL (JDBC, PreparedStatement)
├── db/ConexionBD.java               Conexión centralizada
├── exception/                       ValidacionException, RegistroDuplicadoException, PersistenciaException
└── util/                            Validaciones, ValidadorRut, Formato, Alertas
src/main/resources/cl/dulceaysen
├── view/*.fxml                      principal, encargo-form, clientes, cliente-form
└── css/estilos.css
sql/dulce_aysen.sql                  Script de creación + datos de ejemplo
docs/MER.png (MER.mmd)               Modelo entidad-relación normalizado (3FN)
docs/GUIA_DEFENSA.md                 Guía para preparar la defensa oral
docs/PLAN_GIT.md                     Plan de commits y flujo de trabajo en Git
```

## Flujo de una operación (ejemplo: guardar un encargo)

`EncargoFormController.onGuardar()` valida y construye la `Torta`/`Cupcakes`/`GalletasDecoradas` →
`EncargoRepository.agregar()` verifica duplicados → `EncargoDAO.insertar()` (interfaz) →
`EncargoDAOMySQL` inserta en `encargo` + tabla de detalle dentro de una transacción →
el Repository actualiza su colección → `PrincipalController.refrescar()` actualiza la `ObservableList` → la `TableView` se redibuja.

## Reglas del caso implementadas

| Regla | Dónde |
|---|---|
| C1 Elemento y tipos, rangos | `Encargo`, `Torta`, `Cupcakes`, `GalletasDecoradas` (setters validan) y `CHECK` en el script SQL |
| C2 Precio por tipo | `calcularPrecio()` abstracto en `Encargo`, redefinido en cada subtipo |
| C3 Interfaz `Personalizable` | `Torta` y `GalletasDecoradas` la implementan; `Cupcakes` no |
| C4 Cliente (RUT con DV, teléfono, 1:N) | `Cliente`, `ValidadorRut`, tabla `cliente` + FK |
| C5 Código `AAA-0000` con prefijo por tipo, único, no editable | `Validaciones.validarCodigo`, `EncargoRepository`, PK en BD, campo deshabilitado al editar |
| C6 Estados, solo avanzar | `EstadoEncargo.siguiente()`, botón «Avanzar estado» |

## Decisiones de diseño

- **Herencia en la base de datos:** tabla `encargo` con los datos comunes y una tabla por tipo (`torta`, `cupcakes`, `galletas`) cuya clave primaria es también clave foránea. Evita columnas vacías (NULL) y cumple 3FN.
- **El precio no se guarda:** se calcula siempre desde el modelo, así nunca queda desactualizado.
- **El Repository mantiene la colección** (`LinkedHashMap` por código/RUT) y es la única puerta de entrada del controlador; el DAO solo conoce SQL.
- **Un encargo entregado no se puede editar**; un cliente con encargos no se puede eliminar.
