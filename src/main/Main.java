package main;

import model.Employee;
import model.Priority;
import model.Task;
import model.TaskStatus;
import service.TaskService;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final TaskService service = new TaskService();
    private static int nextTaskId = 1;
    private static int nextEmployeeId = 1;

    public static void main(String[] args) {
        System.out.println("=== КОНСОЛЬНЫЙ МЕНЕДЖЕР ЗАДАЧ ===");

        while (true) {
            printMenu();
            int choice = readInt("Ваш выбор: ");

            switch (choice) {
                case 1 -> addEmployee();
                case 2 -> createTask();
                case 3 -> assignTask();
                case 4 -> updateStatus();
                case 5 -> tasksByEmployee();
                case 6 -> tasksByStatus();
                case 7 -> showStatistics();
                case 0 -> {
                    System.out.println("До свидания!");
                    return;
                }
                default -> System.out.println("Неверная команда. Введите число от 0 до 7.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Добавить сотрудника");
        System.out.println("2. Создать задачу");
        System.out.println("3. Назначить задачу");
        System.out.println("4. Изменить статус задачи");
        System.out.println("5. Задачи сотрудника");
        System.out.println("6. Задачи по статусу");
        System.out.println("7. Статистика");
        System.out.println("0. Выход");
    }

    private static void addEmployee() {
        System.out.println("-- Добавление сотрудника --");
        String name = readNonEmpty("Имя сотрудника: ");
        String role = readNonEmpty("Должность: ");
        service.addEmployee(new Employee(nextEmployeeId++, name, role));
    }

    private static void createTask() {
        System.out.println("-- Создание задачи --");
        String title = readNonEmpty("Название задачи: ");
        String desc = readNonEmpty("Описание: ");
        Priority priority = readPriority();
        int projectId = readInt("ID проекта: ");
        service.addTask(new Task(nextTaskId++, title, desc, TaskStatus.TODO, priority, projectId));
    }

    private static void assignTask() {
        System.out.println("-- Назначение задачи --");
        int taskId = readInt("ID задачи: ");
        int empId = readInt("ID сотрудника: ");
        service.assignTask(taskId, empId);
    }

    private static void updateStatus() {
        System.out.println("-- Изменение статуса --");
        int taskId = readInt("ID задачи: ");
        TaskStatus status = readStatus();
        service.updateStatus(taskId, status);
    }

    private static void tasksByEmployee() {
        System.out.println("-- Задачи сотрудника --");
        int empId = readInt("ID сотрудника: ");
        if (!service.employeeExists(empId)) {
            System.out.println("Сотрудник с ID " + empId + " не найден.");
            return;
        }
        List<Task> tasks = service.getTasksByEmployee(empId);
        System.out.println("Задачи сотрудника " + service.getEmployee(empId).getName() + ":");
        printTasks(tasks);
    }

    private static void tasksByStatus() {
        System.out.println("-- Задачи по статусу --");
        TaskStatus status = readStatus();
        printTasks(service.getTasksByStatus(status));
    }

    private static void showStatistics() {
        System.out.println("=== СТАТИСТИКА ===");

        System.out.println("\nЗадачи с приоритетом HIGH:");
        printTasks(service.getHighPriorityTasks());

        System.out.println("\nКоличество задач по статусам:");
        Map<TaskStatus, Integer> counts = service.countTasksByStatus();
        System.out.println("  TODO:        " + counts.get(TaskStatus.TODO));
        System.out.println("  IN_PROGRESS: " + counts.get(TaskStatus.IN_PROGRESS));
        System.out.println("  DONE:        " + counts.get(TaskStatus.DONE));

        System.out.println("\nСамый загруженный сотрудник:");
        Employee busiest = service.getMostLoadedEmployee();
        if (busiest == null) {
            System.out.println("  Сотрудники не добавлены.");
        } else {
            long count = service.getTasksByEmployee(busiest.getId())
                    .stream()
                    .filter(t -> t.getStatus() != TaskStatus.DONE)
                    .count();
            System.out.println("  " + busiest.getName() + " — " + count + " незавершённых задач");
        }

        System.out.println("\nПоиск по названию задачи:");
        String keyword = readNonEmpty("Ключевое слово: ");
        printTasks(service.searchByTitle(keyword));
    }

    private static void printTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("  (нет задач)");
        } else {
            for (Task t : tasks) System.out.println("  " + t);
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ожидается целое число. Попробуйте снова.");
            }
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("Поле не может быть пустым.");
        }
    }

    private static Priority readPriority() {
        while (true) {
            System.out.println("Приоритет: 1-LOW  2-MEDIUM  3-HIGH");
            switch (readInt("Выбор: ")) {
                case 1 -> { return Priority.LOW; }
                case 2 -> { return Priority.MEDIUM; }
                case 3 -> { return Priority.HIGH; }
                default -> System.out.println("Введите 1, 2 или 3.");
            }
        }
    }

    private static TaskStatus readStatus() {
        while (true) {
            System.out.println("Статус: 1-TODO  2-IN_PROGRESS  3-DONE");
            switch (readInt("Выбор: ")) {
                case 1 -> { return TaskStatus.TODO; }
                case 2 -> { return TaskStatus.IN_PROGRESS; }
                case 3 -> { return TaskStatus.DONE; }
                default -> System.out.println("Введите 1, 2 или 3.");
            }
        }
    }
}