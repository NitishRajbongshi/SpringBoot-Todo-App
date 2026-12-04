package com.todo.todoapp.service;

import com.todo.todoapp.dto.TaskRequest;
import com.todo.todoapp.dto.TaskResponse;
import com.todo.todoapp.entity.Task;
import com.todo.todoapp.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TaskService {
    private final TaskRepository taskRepository;

    private TaskResponse convertToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getCompleted(),
                task.getCreatedAt()
        );
    }

    private Task convertToEntity(TaskRequest request) {
        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setTitle(request.getTitle());
        task.setCompleted(request.getCompleted() != null && request.getCompleted());

        return task;
    }

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // Get all tasks
//    public List<Task> getAllTasks() {
//        return taskRepository.findAll();
//    }

    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get task by ID
//    public Optional<Task> getTaskById(Long id) {
//        return taskRepository.findById(id);
//    }

    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Task not found with ID: " + id
                        ));
        return convertToResponse(task);
    }

    // Create task
//    public Task createTask(Task task) {
//        return taskRepository.save(task);
//    }

    public TaskResponse createTask(TaskRequest request) {
        Task task = convertToEntity(request);
        Task savedTask = taskRepository.save(task);
        return convertToResponse(savedTask);
    }

    // update a task
//    public Task updateTask(Long id, Task updatedTask) {
//        Task existingTask = taskRepository.findById(id)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found!!"));
//        existingTask.setTitle(updatedTask.getTitle());
//        existingTask.setDescription(updatedTask.getDescription());
//        existingTask.setCompleted(updatedTask.getCompleted());
//        return taskRepository.save(existingTask);
//    }

    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Task not found with ID: " + id
                        ));
        existingTask.setTitle(request.getTitle());
        existingTask.setDescription(request.getDescription());
        if (request.getCompleted() != null) {
            existingTask.setCompleted(request.getCompleted());
        }
        Task updatedTask = taskRepository.save(existingTask);
        return convertToResponse(updatedTask);
    }

    // delete a task
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Task not found with ID: " + id
            );
        }
        taskRepository.deleteById(id);
    }
}
