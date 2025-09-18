package com.example.testirovanie;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;

// класс для тестирования функций контролера (http-запросов)
// вариант с ручной инициализации в @BeforeEach объектов MockMvc и ObjectMapper
@ExtendWith(MockitoExtension.class)  // альтернативный вариант в сочетании с @InjectMocks
public class WorkerControllerTest {

    @Mock   // подменяем реальный объект класса заглушкой, кот иммитирует его поведение
    private WorkerService workerService;

    @InjectMocks    // инжектим сюда реальный экземпляр класса WorkerController и внедряем в него заглушку, созданную с помощью аннотации @Mock
    private WorkerController workerController;

    private MockMvc mockMvc;    // иммитирует обращение к серверу через get? post и т.п.

    private ObjectMapper objectMapper;  // используется для сериализации Java-объектов в JSON и десериализации JSON обратно в Java-объект: Worker -> json

   @BeforeEach
    void setUp() {
        // ручная инициализация объектов (альтернатива @Autowired)
        mockMvc = MockMvcBuilders.standaloneSetup(workerController).build();
        objectMapper = new ObjectMapper();
    }

    // проверка, что по пути get "/api/worker/salary-sum" происходит:
    // 1) корректный вызов getSumOfSalariesOfAllWorkers
    // 2) getSumOfSalariesOfAllWorkers вызывается один раз
    @Test
    void sumOfSalary() throws Exception {
        // чтоюы не зависить от данных бд, укажем, что при вызове getSumOfSalariesOfAllWorkers возвращается 100
        when(workerService.getSumOfSalariesOfAllWorkers()).thenReturn(100);

        // проверим: что возвращает get по пути "/api/worker/salary-sum"
        mockMvc.perform(get("/api/worker/salary-sum"))  // MockMvc иммитирует get запрос
                .andExpect(status().isOk())    // проверяем какой статус ожидаем (в заголовке)
                .andExpect(jsonPath("$").value(100))    // проверим, что в теле (json) метод возвращает ноль ($ является корневым оператором json)
                ;
        verify(workerService, times(1)).getSumOfSalariesOfAllWorkers();
    }

    // проверка:
    // a) вызов успешного заведения Worker в бд
    // b) вызов один раз
    @Test
    void hireWorker() throws Exception {
        // создадим объект Worker и сериализуем его в JSON строку, чтобы вставить в тело post-запроса
        Worker worker = new Worker(1L, "John", 500);
        String workerJson = objectMapper.writeValueAsString(worker);

        mockMvc.perform(post("/api/worker/hire")    // MockMvc иммитирует post запрос
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(workerJson))
                .andExpect(status().isCreated());   // ожидаем статус 201

        verify(workerService, times(1)).hireWorker(worker);
    }

    // проверка:
    // a) при http-запросе на поиск Worker по id контролер возвращает в заголовке статус Ok, а в теле данные Worker
    // b) делается вызов findWorkerById в репозитории один раз
    @Test
    void getWorkerById() throws Exception {
        Worker worker = new Worker(1L, "John", 500);
        // т.к. мы замокали WorkerService, то он больше не инжектит bean "WorkerRepository" - нужно симмитировать запрос к нему
        when(workerService.findWorkerById(1L)).thenReturn(worker);
        mockMvc.perform(get("/api/worker/{id}", 1L))    // MockMvc иммитирует get запрос с тестовым идентификатором = 1
                .andExpect(status().isOk()) // проверим сатус из заголовка в ответе
                // проверим данные полей в ответе
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.salary").value(500));

        verify(workerService, times(1)).findWorkerById(1L);
    }
}
