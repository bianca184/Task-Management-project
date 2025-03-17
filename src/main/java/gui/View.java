package gui;
import logic.TaskManagement;
import model.Employee;
import model.SimpleTask;
import model.ComplexTask;
import model.Task;
import java.util.Stack;
import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;


public class View extends JFrame {
    private TaskManagement taskManagement = new TaskManagement();

    public View() {
        setTitle("Task Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));

        JButton addEmployeeBtn = new JButton("Add Employee");
        JButton addTaskBtn = new JButton("Add Task");
        JButton assignTaskBtn = new JButton("Assign Task");
        JButton modifyStatusBtn = new JButton("Modify Task Status");
        JButton viewTasksBtn = new JButton("View Employees & Tasks");
        JButton viewStatisticsBtn = new JButton("View Statistics");

        panel.add(addEmployeeBtn);
        panel.add(addTaskBtn);
        panel.add(assignTaskBtn);
        panel.add(modifyStatusBtn);
        panel.add(viewTasksBtn);
        panel.add(viewStatisticsBtn);

        add(panel, BorderLayout.CENTER);
        setLocationRelativeTo(null);

        addEmployeeBtn.addActionListener(new AddEmployeeAction());
        addTaskBtn.addActionListener(new AddTaskAction());
        modifyStatusBtn.addActionListener(new ModifyTaskStatusAction());
        assignTaskBtn.addActionListener(new AssignTaskAction());
        viewTasksBtn.addActionListener(new ViewEmployeesAndTasksAction());
        viewStatisticsBtn.addActionListener(new ViewStatisticsAction());

    }

    private class AddEmployeeAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Employee ID:"));
            String name = JOptionPane.showInputDialog("Employee name:");

            if (name != null && !name.trim().isEmpty()) {
                Employee employee = new Employee(id, name);
                taskManagement.addEmployee(employee);
                JOptionPane.showMessageDialog(null, "Employee added!");
            }
        }
    }


    private class AddTaskAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JDialog taskTypeDialog = new JDialog(View.this, "Choose Task Type", true);
            taskTypeDialog.setSize(300, 150);
            taskTypeDialog.setLayout(new GridLayout(2, 1));

            JButton simpleTaskBtn = new JButton("Simple Task");
            JButton complexTaskBtn = new JButton("Complex Task");

            simpleTaskBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    taskTypeDialog.dispose();
                    addSimpleTask(null);
                }
            });

            complexTaskBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    taskTypeDialog.dispose();
                    addComplexTask(null);
                }
            });
            taskTypeDialog.add(simpleTaskBtn);
            taskTypeDialog.add(complexTaskBtn);
            taskTypeDialog.setLocationRelativeTo(View.this);
            taskTypeDialog.setVisible(true);
        }

        private void addSimpleTask(ComplexTask parentTask) {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Task ID:"));
            String status = JOptionPane.showInputDialog("Task Status:");
            int start = Integer.parseInt(JOptionPane.showInputDialog("Start Hour:"));
            int end = Integer.parseInt(JOptionPane.showInputDialog("End Hour:"));

            Task task = new SimpleTask(id, status, start, end);

            if (parentTask != null) {
                parentTask.addTask(task);
            } else {
                taskManagement.getAllTasks().add(task);
            }

            taskManagement.saveData();
            JOptionPane.showMessageDialog(null, "Simple Task added!");
        }

        private void addComplexTask(ComplexTask parentTask) {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Task ID:"));
            String status = JOptionPane.showInputDialog("Task Status:");

            ComplexTask complexTask = new ComplexTask(id, status);

            if (parentTask != null) {
                parentTask.addTask(complexTask);
            } else {
                taskManagement.getAllTasks().add(complexTask);
            }

            taskManagement.saveData();
            JOptionPane.showMessageDialog(null, "Complex Task added!");

            new TaskManagerWindow(taskManagement, complexTask).setVisible(true);
        }
    }

    public class TaskManagerWindow extends JFrame {
        private TaskManagement taskManagement;
        private Stack<ComplexTask> taskStack;
        private JTable taskTable;
        private DefaultTableModel tableModel;
        private JButton backButton;

        public TaskManagerWindow(TaskManagement taskManagement, ComplexTask rootTask) {
            this.taskManagement = taskManagement;
            this.taskStack = new Stack<>();
            this.taskStack.push(rootTask);

            setTitle("Manage Task: " + rootTask.getIdTask());
            setSize(600, 400);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            String[] columnNames = {"ID", "Status", "Start Hour", "End Hour"};
            tableModel = new DefaultTableModel(columnNames, 0);
            taskTable = new JTable(tableModel);
            JScrollPane scrollPane = new JScrollPane(taskTable);
            add(scrollPane, BorderLayout.CENTER);

            JPanel buttonPanel = new JPanel();
            JButton addSimpleTaskButton = new JButton("Add Simple Task");
            JButton addComplexTaskButton = new JButton("Add Complex Task");
            backButton = new JButton("Back");

            addSimpleTaskButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    addSimpleTask();
                }
            });

            addComplexTaskButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    addComplexTask();
                }
            });

            backButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    goBack();
                }
            });
            buttonPanel.add(addSimpleTaskButton);
            buttonPanel.add(addComplexTaskButton);
            buttonPanel.add(backButton);

            add(buttonPanel, BorderLayout.SOUTH);
            refreshTaskList();
            setLocationRelativeTo(null);
        }

        private void refreshTaskList() {
            tableModel.setRowCount(0);
            ComplexTask currentTask = taskStack.peek();
            List<Task> subTasks = currentTask.getSubTasks();

            for (Task task : subTasks) {
                if (task instanceof SimpleTask) {
                    SimpleTask simpleTask = (SimpleTask) task;
                    tableModel.addRow(new Object[]{
                            simpleTask.getIdTask(),
                            simpleTask.getStatusTask(),
                            simpleTask.getStartHour(),
                            simpleTask.getEndHour()
                    });
                } else {
                    tableModel.addRow(new Object[]{
                            task.getIdTask(),
                            task.getStatusTask(),
                            "-", "-"
                    });
                }
            }
        }

        private void addSimpleTask() {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Task ID:"));
            String status = JOptionPane.showInputDialog("Task Status:");
            int start = Integer.parseInt(JOptionPane.showInputDialog("Start Hour:"));
            int end = Integer.parseInt(JOptionPane.showInputDialog("End Hour:"));

            SimpleTask newTask = new SimpleTask(id, status, start, end);
            taskStack.peek().addTask(newTask);
            taskManagement.saveData();
            refreshTaskList();
        }

        private void addComplexTask() {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Task ID:"));
            String status = JOptionPane.showInputDialog("Task Status:");

            ComplexTask newTask = new ComplexTask(id, status);
            taskStack.peek().addTask(newTask);
            taskManagement.saveData();
            refreshTaskList();
            openComplexTask(newTask);
        }

        private void openComplexTask(ComplexTask task) {
            taskStack.push(task);
            setTitle("Manage Task: " + task.getIdTask());
            refreshTaskList();
        }

        private void goBack() {
            if (taskStack.size() > 1) {
                taskStack.pop();
                setTitle("Manage Task: " + taskStack.peek().getIdTask());
                refreshTaskList();
            }
        }
    }

    private class ModifyTaskStatusAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int empId = Integer.parseInt(JOptionPane.showInputDialog("Employee ID:"));
                int taskId = Integer.parseInt(JOptionPane.showInputDialog("Task ID:"));
                String status = JOptionPane.showInputDialog("New status:");

                taskManagement.modifyTaskStatus(empId, taskId, status);
                JOptionPane.showMessageDialog(null, "Task status updated!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private class AssignTaskAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int empId = Integer.parseInt(JOptionPane.showInputDialog("Employee ID:"));
            int taskId = Integer.parseInt(JOptionPane.showInputDialog("Task ID:"));
            Task assignedTask = null;
            for (Task task : taskManagement.getAllTasks()) {
                if (task.getIdTask() == taskId) {
                    assignedTask = task;
                    break;
                }
            }
            if (assignedTask != null) {
                taskManagement.assignTaskToEmployee(empId, assignedTask);
                taskManagement.saveData();
                JOptionPane.showMessageDialog(null, "Task assigned!");
            } else {
                JOptionPane.showMessageDialog(null, "Task not found!");
            }
        }
    }


    private class ViewEmployeesAndTasksAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JFrame frame = new JFrame("Employees & Tasks");
            frame.setSize(1600, 700);
            frame.setLayout(new GridLayout(1, 3));
            String[] employeeColumns = {"Employee ID", "Name"};
            String[] taskColumns = {"Task ID", "Status", "Type", "Parent Task ID", "Duration", "Start Hour", "End Hour"};
            String[] assignmentColumns = {"Employee ID", "Employee Name", "Task ID", "Status", "Duration", "Completed Work"};
            Object[][] employeeData = new Object[taskManagement.getEmployees().size()][2];
            List<Object[]> taskData = new ArrayList<>();
            List<Object[]> assignmentData = new ArrayList<>();
            int i = 0;
            for (Employee employee : taskManagement.getEmployees()) {
                employeeData[i++] = new Object[]{employee.getIdEmployee(), employee.getName()};}
            for (Task task : taskManagement.getAllTasks()) {
                addTaskWithSubtasks(task, null, taskData);}
            for (Employee employee : taskManagement.getEmployees()) {
                List<Task> tasks = taskManagement.getTasks(employee.getIdEmployee());
                int totalCompletedDuration = taskManagement.calculateEmployeeWorkDuration(employee.getIdEmployee());
                boolean firstTask = true;
                for (Task task : tasks) {
                    int taskDuration = task.estimateDuration();
                    if (firstTask) {
                        assignmentData.add(new Object[]{employee.getIdEmployee(), employee.getName(), task.getIdTask(), task.getStatusTask(), taskDuration, totalCompletedDuration});
                        firstTask = false;}
                    else {assignmentData.add(new Object[]{"", "", task.getIdTask(), task.getStatusTask(), taskDuration, ""});}
                    addSubtasksToAssignment(task, assignmentData);}}
            JTable employeeTable = new JTable(employeeData, employeeColumns);
            JTable taskTable = new JTable(taskData.toArray(new Object[0][]), taskColumns);
            JTable assignmentTable = new JTable(assignmentData.toArray(new Object[0][]), assignmentColumns);
            frame.add(new JScrollPane(employeeTable));
            frame.add(new JScrollPane(taskTable));
            frame.add(new JScrollPane(assignmentTable));
            frame.setVisible(true);}

        private void addTaskWithSubtasks(Task task, Integer parentTaskID, List<Object[]> taskData) {
            int duration = task.estimateDuration();
            String type = (task instanceof ComplexTask) ? "Complex" : "Simple";
            if (task instanceof SimpleTask) {
                SimpleTask simpleTask = (SimpleTask) task;
                taskData.add(new Object[]{
                        simpleTask.getIdTask(),
                        simpleTask.getStatusTask(),
                        type,
                        (parentTaskID != null ? parentTaskID : ""),
                        duration,
                        simpleTask.getStartHour(),
                        simpleTask.getEndHour()
                });
            } else {
                taskData.add(new Object[]{
                        task.getIdTask(),
                        task.getStatusTask(),
                        type,
                        (parentTaskID != null ? parentTaskID : ""),
                        duration,
                        "-", "-"
                });
            }
            if (task instanceof ComplexTask) {
                for (Task subTask : ((ComplexTask) task).getSubTasks()) {
                    addTaskWithSubtasks(subTask, task.getIdTask(), taskData);
                }
            }
        }

        private void addSubtasksToAssignment(Task task, List<Object[]> assignmentData) {
            if (task instanceof ComplexTask) {
                for (Task subTask : ((ComplexTask) task).getSubTasks()) {
                    assignmentData.add(new Object[]{"", "", subTask.getIdTask(), subTask.getStatusTask(), subTask.estimateDuration(), ""});
                    addSubtasksToAssignment(subTask, assignmentData);
                }
            }
        }
    }


    private class ViewStatisticsAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JFrame frame = new JFrame("Employee Task Statistics");
            frame.setSize(600, 400);
            frame.setLayout(new BorderLayout());

            String[] columns = {"Employee ID", "Employee Name", "Completed Tasks", "Uncompleted Tasks"};
            List<Object[]> statsData = new ArrayList<>();

            for (Employee employee : taskManagement.getEmployees()) {
                int[] taskCounts = {0, 0};

                List<Task> tasks = taskManagement.getTasks(employee.getIdEmployee());
                for (Task task : tasks) {
                    countTaskStatus(task, taskCounts);
                }

                statsData.add(new Object[]{employee.getIdEmployee(), employee.getName(), taskCounts[0], taskCounts[1]});
            }

            JTable statsTable = new JTable(statsData.toArray(new Object[0][]), columns);
            frame.add(new JScrollPane(statsTable), BorderLayout.CENTER);
            frame.setVisible(true);
        }


        private void countTaskStatus(Task task, int[] taskCounts) {
            if (task.getStatusTask().equalsIgnoreCase("Completed")) {
                taskCounts[0]++;
            } else {
                taskCounts[1]++;
            }

            if (task instanceof ComplexTask) {
                for (Task subTask : ((ComplexTask) task).getSubTasks()) {
                    countTaskStatus(subTask, taskCounts);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new View().setVisible(true);
            }
        });
    }
}