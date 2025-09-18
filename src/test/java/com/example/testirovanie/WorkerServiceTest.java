package com.example.testirovanie;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import static org.junit.jupiter.api.Assertions.assertThrows;

// класс для тестирования функций сервиса и репозитория без контролера (т.е. без вызовов http-запросов)

@ExtendWith(MockitoExtension.class) // объявляет, какое расширение следует использовать для данного тестового класса
public class WorkerServiceTest {

    @InjectMocks // создание (инжектим сюда bean) реального экземпляра класса и внедрение в него заглушки, созданной с помощью аннотации @Mock.
    private WorkerService workerService;
    @Mock   // подменяем реальный объект класса заглушкой, кот иммитирует его поведение
    private WorkerRepository workerRepository;

    @Test
    void sumOfSalaries() {
        Worker worker1 = new Worker(1, "Дмитрий", 100_000);
        Worker worker2 = new Worker(1, "Дмитрий", 150_000);

        // т.к. замокали репозиторий - заполняем его тестовыми данными:
        // при вызове метода workerRepository.findAll() вернем список тестовых Worker-ов
        Mockito.when(workerRepository.findAll()).thenReturn(List.of(worker1, worker2));

        // проверяем операцию суммы всех работников
        int sumOfSalariesOfAllWorkers = workerService.getSumOfSalariesOfAllWorkers();
        Assertions.assertEquals(250000, sumOfSalariesOfAllWorkers);
    }

    // проверям, что будет вызываться "TooLowSalaryException" исключение, если у работника зарплата ниже МРОТ
    @Test
    void hire_withLowSalary_throwsException() {
        Worker worker = new Worker(1, "Алексей", 15_000);
        assertThrows(TooLowSalaryException.class, () -> workerService.hireWorker(worker));
    }

    // проверям, что будет добавлятьс в репозиторий один Worker, если у работника зарплата выше МРОТ
    // Т.е. workerRepository.save будет вызван один раз
    @Test
    void hire_withValidSalary_savesWorker() {
        Worker worker = new Worker(1, "Иван", 20_000);
        workerService.hireWorker(worker);
        Mockito.verify(workerRepository, Mockito.times(1)).save(worker);
    }
}
