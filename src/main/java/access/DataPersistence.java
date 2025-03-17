package access;
import model.Employee;
import model.Task;
import java.io.*;
import java.util.*;

public class DataPersistence {
    private static final String EMPLOYEES = "employees.txt";
    private static final String TASKS = "tasks.txt";
    private static final String TASK_MAP = "task_map.txt";

    public static void saveEmployees(List<Employee> employees) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(EMPLOYEES))) {
            oos.writeObject(employees);
        } catch (IOException e) {
            System.out.println("Error");
        }
    }

    public static List<Employee> loadEmployees() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(EMPLOYEES))) {
            return (List<Employee>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new ArrayList<>();
        }
    }

    public static void saveTasks(List<Task> tasks) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(TASKS))) {
            oos.writeObject(tasks);
        } catch (IOException e) {
            System.out.println("Error");
        }
    }

    public static List<Task> loadTasks() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(TASKS))) {
            List<Task> tasks = (List<Task>) ois.readObject();
            return tasks;
        } catch (IOException | ClassNotFoundException e) {
            return new ArrayList<>();
        }
    }

    public static void saveTaskMap(Map<Employee, List<Task>> taskMap) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(TASK_MAP))) {
            oos.writeObject(taskMap);
        } catch (IOException e) {
            System.out.println("Error");
        }
    }

    public static Map<Employee, List<Task>> loadTaskMap() {
        File file = new File(TASK_MAP);
        if (!file.exists()) {
            return new HashMap<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof Map) {
                return (Map<Employee, List<Task>>) obj;
            } else {
                return new HashMap<>();
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error " + e.getMessage());
            return new HashMap<>();
        }
    }

}
