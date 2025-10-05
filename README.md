# Pruebas para un Sistema de Tareas

Se aplican los conocimientos adquiridos sobre pruebas unitarias, buenas prácticas de testing y herramientas como Junit y Hamcrest, desarrollando un pequeño programa que permita administrar tareas y evaluar su funcionalidad mediante pruebas automatizadas.

## Tecnologías Utilizadas

- **Java** - Lenguaje de programación principal
- **JUnit 5** - Framework de testing unitario
- **Hamcrest** - Biblioteca de aserciones para tests más legibles
- **Maven** - Gestión de dependencias y construcción del proyecto

### Ciclo TDD
CÓDIGO DE ZONA ROJA 
```java
package cl.kibernumacademy.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assumptions.*;

public class TaskTrackerTest {

    private TaskTrackerManager service;

    @BeforeEach
    void setUp() {
        service = new TaskTrackerManager();
    }

    @AfterEach
    void tearDown() {
        service.clearTasks();
    }

    // Test que valida agregar una tarea
    @Test
    void testAddTask() {
        service.addTask("Tarea 1", "Descripción de la tarea 1");
        assertEquals(1, service.getPendingTasks().size());
        assertFalse(service.getPendingTasks().get(0).isCompleted());
    }

    // Test que marca como completada una tarea existente
    @Test
    void testCompleteTaskSuccess() {
        service.addTask("Tarea 1", "Descripción de la tarea 1");
        boolean result = service.completeTask("Tarea 1");
        assertTrue(result);
        assertEquals(0, service.getPendingTasks().size());
    }

    // Test que intenta completar una tarea inexistente
    @Test
    void testCompleteTaskFail() {
        boolean result = service.completeTask("Inexistente");
        assertFalse(result);
    }

    // Test usando Hamcrest para validar propiedades
    @Test
    void testValidatePendingTask() {
        service.addTask("Tarea A", "Algo");
        List<Task> pending = service.getPendingTasks();
        assertThat(pending, hasSize(1));
        assertThat(pending.get(0).getTitle(), equalTo("Tarea A"));
    }

    // Test que solo se ejecuta si la condición es verdadera
    @Test
    void testAssumptionTrue() {
        assumeTrue(System.getProperty("env", "dev").equals("dev"));
        service.addTask("Tarea Condicional", "Prueba");
        assertFalse(service.getPendingTasks().isEmpty());
    }

    // Test parametrizado con múltiples títulos
    @ParameterizedTest
    @ValueSource(strings = { "T1", "T2", "T3" })
    void testParametrizedAddTasks(String title) {
        service.addTask(title, "Desc");
        assertTrue(service.getPendingTasks().stream()
                .anyMatch(t -> t.getTitle().equals(title)));
    }
}

```
RESULTADOS DE MVN TEST EN TERMINAL
![RESULTADOS DE MVN TEST EN TERMINAL](src/img/Terminal-Red.png)

CODIGO DE MODELO DE ZONA VERDE
```java
package cl.kibernumacademy.model;

public class TaskTracker {
    private String title;
    private String description;
    private boolean completed;

    public TaskTracker(String title, String description) {
        this.title = title;
        this.description = description;
        this.completed = false;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void markCompleted() {
        this.completed = true;
    }
}
```

CODIGO DE MANAGER DE ZONA VERDE
```java
package cl.kibernumacademy.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import cl.kibernumacademy.model.TaskTracker;

public class TaskTrackerManager {
    private List<TaskTracker> tasks = new ArrayList<>();

    public void addTask(String title, String description) {
        tasks.add(new TaskTracker(title, description));
    }

    public boolean completeTask(String title) {
        for (TaskTracker task : tasks) {
            if (task.getTitle().equals(title)) {
                task.markCompleted();
                return true;
            }
        }
        return false;
    }

    public List<TaskTracker> getPendingTasks() {
        return tasks.stream()
                .filter(t -> !t.isCompleted())
                .collect(Collectors.toList());
    }

    public void clearTasks() {
        tasks.clear();
    }
}
```

RESULTADOS DE MVN TEST EN TERMINAL
![RESULTADOS DE MVN TEST EN TERMINAL](src/img/Terminal-Green.png)


CÓDIGO DE ZONA REFACTOR - MANAGER
 ```java
 package cl.kibernumacademy.service;

import cl.kibernumacademy.model.TaskTracker;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TaskTrackerManager {

    private final List<TaskTracker> tasks = new ArrayList<>();

    public void addTask(String title, String description) {
        tasks.add(new TaskTracker(title, description));
    }

    public boolean completeTask(String title) {
        TaskTracker task = findTaskByTitle(title);
        if (task != null) {
            task.markCompleted();
            return true;
        }
        return false;
    }

    public List<TaskTracker> getPendingTasks() {
        return tasks.stream()
                .filter(task -> !task.isCompleted())
                .collect(Collectors.toList());
    }

    public void clearTasks() {
        tasks.clear();
    }

    // Método auxiliar privado para encapsular la lógica de búsqueda
    private TaskTracker findTaskByTitle(String title) {
        return tasks.stream()
                .filter(task -> title.equals(task.getTitle()))
                .findFirst()
                .orElse(null);
    }
}
```

RESULTADOS DE MVN TEST EN TERMINAL
![RESULTADOS DE MVN TEST EN TERMINAL](src/img/Terminal-Refactor.png)