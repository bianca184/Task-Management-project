package logic;
import access.DataPersistence;
import model.ComplexTask;
import model.Employee;
import model.SimpleTask;
import model.Task;
import java.util.*;
import java.io.*;


public class TaskManagement implements Serializable {
    private Map<Employee, List<Task>> taskMap = new HashMap<>();
    private List<Employee> employees = new ArrayList<>();
    private List<Task> tasks = new ArrayList<>();

    public TaskManagement() {
        this.employees = DataPersistence.loadEmployees();
        this.tasks = DataPersistence.loadTasks();
        this.taskMap = DataPersistence.loadTaskMap();
    }

    public void assignTaskToEmployee(int idEmployee, Task task) {
        Employee employee = findEmployeeById(idEmployee);

        if (employee == null) {

            for (Employee emp : employees) {
                if (emp.getIdEmployee() == idEmployee) {
                    employee = emp;
                    break;
                }
            }
            taskMap.putIfAbsent(employee, new ArrayList<>());
        }
        taskMap.get(employee).add(task);
        saveData();
    }

    private Employee findEmployeeById(int idEmployee) {
        for (Employee emp : taskMap.keySet()) {
            if (emp.getIdEmployee() == idEmployee) {
                return emp;
            }
        }
        return null;
    }


    public void modifyTaskStatus(int idEmployee, int idTask, String status) {
        Employee employee = findEmployeeById(idEmployee);
        if (employee == null) {
            return;
        }

        List<Task> tasks = taskMap.get(employee);
        if (tasks == null) {
            return;
        }

        for (Task task : tasks) {
            if (task.getIdTask() == idTask) {
                task.setStatusTask(status);
                saveData();
                return;
            }


            if (task instanceof ComplexTask) {
                boolean updated = modifySubTaskStatus((ComplexTask) task, idTask, status);
                if (updated) {
                    saveData();
                    return;
                }
            }
        }

    }

    private boolean modifySubTaskStatus(ComplexTask complexTask, int idTask, String status) {
        for (Task subTask : complexTask.getSubTasks()) {
            if (subTask.getIdTask() == idTask) {
                subTask.setStatusTask(status);
                return true;
            }

            if (subTask instanceof ComplexTask) {
                boolean updated = modifySubTaskStatus((ComplexTask) subTask, idTask, status);
                if (updated) return true;
            }
        }
        return false;
    }


    public void addEmployee(Employee employee) {

        employees.add(employee);
        saveData();
    }


    public List<Task> getTasks(int idEmployee) {
        Employee employee = findEmployeeById(idEmployee);
        return employee != null ? taskMap.getOrDefault(employee, new ArrayList<>()) : new ArrayList<>();
    }

    public List<Task> getAllTasks() {
        return tasks;
    }

    public void saveData() {
        DataPersistence.saveEmployees(employees);
        DataPersistence.saveTasks(tasks);
        DataPersistence.saveTaskMap(taskMap);
    }

    public int calculateEmployeeWorkDuration(int idEmployee) {
        Employee employee = findEmployeeById(idEmployee);
        if (employee == null) return 0;
        int totalDuration = 0;
        List<Task> tasks = taskMap.get(employee);
        if (tasks == null) return 0;
        for (Task task : tasks) {
            totalDuration += getCompletedSimpleTaskDuration(task);
        }
        return totalDuration;
    }

    private int getCompletedSimpleTaskDuration(Task task) {
        int duration = 0;

        if (task instanceof SimpleTask && "Completed".equals(task.getStatusTask())) {
            duration += task.estimateDuration();
        }

        if (task instanceof ComplexTask) {
            for (Task subTask : ((ComplexTask) task).getSubTasks()) {
                duration += getCompletedSimpleTaskDuration(subTask);
            }
        }

        return duration;
    }

    public List<Employee> getEmployees() {
        return employees;
    }
}