# Momentum — Sistema Modular de Productividad y Gestión Personal

**Universidad CENFOTEC | Diseño y Construcción de Componentes**
**Estudiante:** Pablo Valverde
**Profesor:** Mario Jimenez

---

## Tecnologías

| Capa          | Tecnología         |
|---------------|--------------------|
| Lenguaje      | Java 17            |
| Interfaz      | Swing + FlatLaf    |
| Base de datos | MySQL 8            |
| Acceso datos  | JDBC               |
| Arquitectura  | MVC                |
| Build         | Maven              |

---

## Requisitos previos

- JDK 17 o superior
- Apache Maven 3.8+
- MySQL 8.x corriendo en `localhost:3306`

---

## Configuración de la base de datos

1. Abre tu cliente MySQL (MySQL Workbench, DBeaver, terminal, etc.)
2. Ejecuta el script:

```sql
source database/momentum_db.sql
```

O copia y pega el contenido del archivo `database/momentum_db.sql`.

Esto crea la base de datos `momentum_db` con las tablas:
- `tasks` — tareas del usuario
- `habits` — hábitos configurados
- `habit_logs` — registro diario de cumplimiento
- `focus_sessions` — sesiones de concentración

---

## Configurar credenciales

Edita `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/momentum_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=TU_PASSWORD_AQUI
```

---

## Compilar y ejecutar

```bash
# 1. Compilar y empaquetar (genera target/momentum.jar)
mvn clean package

# 2. Ejecutar
java -jar target/momentum.jar
```

O desde el IDE: ejecutar `momentum.Main`.

---

## Estructura del proyecto (Arquitectura MVC)

```
src/main/java/momentum/
├── Main.java                        ← Punto de entrada
├── model/                           ← MODELO: entidades de negocio
│   ├── Task.java
│   ├── Habit.java
│   ├── HabitLog.java
│   └── FocusSession.java
├── repository/                      ← MODELO: acceso a datos (JDBC)
│   ├── TaskRepository.java
│   ├── HabitRepository.java
│   ├── HabitLogRepository.java
│   └── FocusSessionRepository.java
├── service/                         ← MODELO: lógica de negocio
│   ├── ITaskService.java            ← interfaces (contratos)
│   ├── IHabitService.java
│   ├── IFocusService.java
│   ├── TaskService.java             ← implementaciones
│   ├── HabitService.java
│   └── FocusService.java
├── controller/                      ← CONTROLADOR
│   ├── TaskController.java
│   ├── HabitController.java
│   └── FocusController.java
├── view/                            ← VISTA (Swing)
│   ├── MainFrame.java
│   ├── TaskPanel.java
│   ├── HabitPanel.java
│   ├── FocusPanel.java
│   └── ReportPanel.java
└── util/
    └── DatabaseConnection.java      ← Singleton JDBC
```

---

## Componentes del sistema

### Componente de Tareas
- CRUD completo de tareas
- Prioridad (Alta / Media / Baja) y categoría
- Fecha límite
- Marcar como completada / reabrirla
- Filtros por estado y prioridad
- Búsqueda por texto

### Componente de Hábitos
- Crear y activar hábitos
- Checkbox de cumplimiento diario
- Barra de progreso con % semanal (últimos 7 días)
- CRUD de hábitos

### Componente de Enfoque
- Temporizador configurable (1 – 120 minutos)
- Controles: Iniciar / Pausar / Reanudar / Reiniciar
- Registro automático de sesiones completadas
- Historial del día con tiempo total

### Reporte Diario
- Resumen: tareas completadas, hábitos cumplidos, minutos de enfoque
- Detalle de cada módulo para el día actual
