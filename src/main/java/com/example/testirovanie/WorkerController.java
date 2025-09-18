package com.example.testirovanie;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/worker")
@RequiredArgsConstructor
@Slf4j
public class WorkerController {

    private final WorkerService workerService;

    @GetMapping("/salary-sum")
    public ResponseEntity<Integer> getSumOfSalariesOfAllWorkers() {
        int sum = workerService.getSumOfSalariesOfAllWorkers();
        return new ResponseEntity<>(sum, HttpStatus.OK);
    }

    @PostMapping("/hire")
    public ResponseEntity<Void> hire(@RequestBody Worker worker) {
        workerService.hireWorker(worker);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Worker> getWorkerById(@PathVariable long id) {
        log.info("1) ########### id = " + id);
        Worker worker = workerService.findWorkerById(id);
        log.info("2) ########### worker = " + worker.getName());
        return new ResponseEntity<>(worker, HttpStatus.OK);
    }

    @PutMapping("/update")
    public ResponseEntity<Void> updateWorker(@RequestBody Worker updatedWorker) {
        workerService.updateWorker(updatedWorker);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
