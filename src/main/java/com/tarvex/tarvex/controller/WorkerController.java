package com.tarvex.tarvex.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tarvex.tarvex.model.Worker;
import com.tarvex.tarvex.repository.WorkerRepository;

@RestController
@RequestMapping("/api/workers")
@CrossOrigin(origins = "*")
public class WorkerController {

    private final WorkerRepository workerRepository;

    public WorkerController(WorkerRepository workerRepository) {
        this.workerRepository = workerRepository;
    }

    // Get all workers
    @GetMapping
    public List<Worker> getAllWorkers() {
        return workerRepository.findAll();
    }

    // Add a worker
    @PostMapping
    public Worker addWorker(@RequestBody Worker worker) {
        return workerRepository.save(worker);
    }

    // Get worker by ID
    @GetMapping("/{id}")
    public Worker getWorkerById(@PathVariable Long id) {
        return workerRepository.findById(id).orElse(null);
    }

    // Update worker
  @PutMapping("/{id}")
public Worker updateWorker(@PathVariable Long id,
                           @RequestBody Worker workerDetails) {

    Worker worker = workerRepository.findById(id).orElse(null);

    if (worker == null) {
        return null;
    }

    if (workerDetails.getName() != null)
        worker.setName(workerDetails.getName());

    if (workerDetails.getEmployeeId() != null)
        worker.setEmployeeId(workerDetails.getEmployeeId());

    if (workerDetails.getPhone() != null)
        worker.setPhone(workerDetails.getPhone());

    if (workerDetails.getStatus() != null)
        worker.setStatus(workerDetails.getStatus());

    if (workerDetails.getLatitude() != null)
        worker.setLatitude(workerDetails.getLatitude());

    if (workerDetails.getLongitude() != null)
        worker.setLongitude(workerDetails.getLongitude());

    return workerRepository.save(worker);
}

    // Delete worker
    @DeleteMapping("/{id}")
    public String deleteWorker(@PathVariable Long id) {

        if (!workerRepository.existsById(id)) {
            return "Worker not found";
        }

        workerRepository.deleteById(id);
        return "Worker deleted successfully";
    }
}
