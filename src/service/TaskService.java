package service;

import model.Employee;
import model.Priority;
import model.Task;
import model.TaskStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskService {

    private ArrayList<Task> tasks = new ArrayList<>();
    private ArrayList<Employee> employees = new ArrayList<>();
    private HashMap<Integer, Task> taskMap = new HashMap<>();
    private HashMap<Integer, Employee> employeeMap = new HashMap<>();

    public void addEmployee(Employee employee) {
        if (employeeMap.containsKey(employee.getId())) {
            System.out.println("Сотрудник с ID " + employee.getId() + " уже существует.");
            return;
        }
        employees.add(employee);
        employeeMap.put(employee.getId(), employee);
        System.out.println("Сотрудник добавлен: " + employee);
    }

    public void addTask(Task task) {
        if (taskMap.containsKey(task.getId())) {
            System.out.println("Задача с ID " + task.getId() + " уже существует.");
            return;
        }
        tasks.add(task);
        taskMap.put(task.getId(), task);
        System.out.println("Задача создана: " + task);
    }

    public void assignTask(int taskId, int employeeId) {
        Task task = taskMap.get(taskId);
        if (task == null) {
            System.out.println("Задача с ID " + taskId + " не найдена.");
            return;
        }
        if (!employeeMap.containsKey(employeeId)) {
            System.out.println("Сотрудник с ID " + employeeId + " не найден. Назначение невозможно.");
            return;
        }
        task.setAssigneeId(employeeId);
        System.out.println("Задача #" + taskId + " назначена сотруднику " + employeeMap.get(employeeId).getName());
    }

    public void updateStatus(int taskId, TaskStatus newStatus) {
        Task task = taskMap.get(taskId);
        if (task == null) {
            System.out.println("Задача с ID " + taskId + " не найдена.");
            return;
        }
        TaskStatus old = task.getStatus();
        task.setStatus(newStatus);
        System.out.println("Статус задачи #" + taskId + " изменён: " + old + " -> " + newStatus);
    }

    public List<Task> getTasksByEmployee(int employeeId) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getAssigneeId() == employeeId) result.add(t);
        }
        return result;
    }

    public List<Task> getTasksByStatus(TaskStatus status) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getStatus() == status) result.add(t);
        }
        return result;
    }

    public List<Task> getHighPriorityTasks() {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getPriority() == Priority.HIGH) result.add(t);
        }
        return result;
    }

    public Map<TaskStatus, Integer> countTasksByStatus() {
        Map<TaskStatus, Integer> counts = new HashMap<>();
        counts.put(TaskStatus.TODO, 0);
        counts.put(TaskStatus.IN_PROGRESS, 0);
        counts.put(TaskStatus.DONE, 0);
        for (Task t : tasks) {
            counts.put(t.getStatus(), counts.get(t.getStatus()) + 1);
        }
        return counts;
    }

    public Employee getMostLoadedEmployee() {
        if (employees.isEmpty()) return null;
        Employee busiest = null;
        int maxCount = -1;
        for (Employee emp : employees) {
            int count = 0;
            for (Task t : tasks) {
                if (t.getAssigneeId() == emp.getId()
                        && (t.getStatus() == TaskStatus.TODO || t.getStatus() == TaskStatus.IN_PROGRESS)) {
                    count++;
                }
            }
            if (count > maxCount) {
                maxCount = count;
                busiest = emp;
            }
        }
        return busiest;
    }

    public List<Task> searchByTitle(String keyword) {
        List<Task> result = new ArrayList<>();
        String lower = keyword.toLowerCase();
        for (Task t : tasks) {
            if (t.getTitle().toLowerCase().contains(lower)) result.add(t);
        }
        return result;
    }

    public boolean employeeExists(int id) { return employeeMap.containsKey(id); }
    public boolean taskExists(int id) { return taskMap.containsKey(id); }
    public Employee getEmployee(int id) { return employeeMap.get(id); }
    public List<Employee> getAllEmployees() { return employees; }
    public List<Task> getAllTasks() { return tasks; }
}