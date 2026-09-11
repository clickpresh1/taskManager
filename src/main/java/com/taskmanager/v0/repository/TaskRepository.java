package com.taskmanager.v0.repository;

import com.taskmanager.v0.model.Task;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TaskRepository {
    private final Map<Long, Task> database = new ConcurrentHashMap<>();
    private final AtomicLong idCnt = new AtomicLong(1);

    public Task saveTask(Task task) {
        if (task.getId() == null) {
            task.setId(idCnt.getAndIncrement());
        }

        database.put(task.getId(), task);

        return task;
    }

    public Task findById(Long id) {

        return database.get(id);
    }

    public List<Task> findAll() {

        return new ArrayList<>(database.values());
    }

    public void deleteById(Long id) {
        database.remove(id);
    }
}
