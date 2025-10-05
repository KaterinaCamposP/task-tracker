package cl.kibernumacademy.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import cl.kibernumacademy.model.TaskTracker;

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
        List<TaskTracker> pending = service.getPendingTasks();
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
