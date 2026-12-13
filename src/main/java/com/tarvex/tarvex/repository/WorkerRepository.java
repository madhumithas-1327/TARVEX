package com.tarvex.tarvex.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tarvex.tarvex.model.Worker;

public interface WorkerRepository extends JpaRepository<Worker, Long> {
}
