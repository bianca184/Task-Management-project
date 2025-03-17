package model;

import java.util.Stack;

public final class ComplexTask extends Task {
    private Stack<Task> subTasks = new Stack<>();
    private ComplexTask parentTask;

    public ComplexTask(int idTask, String statusTask) {

        super(idTask, statusTask);
    }

    public void addTask(Task task) {
        if (task instanceof ComplexTask) {
            ((ComplexTask) task).setParentTask(this);
        }
        subTasks.push(task);
    }


    @Override
    public int estimateDuration() {
        int totalDuration = 0;
        for (Task subTask : subTasks) {
            totalDuration += subTask.estimateDuration();
        }
        return totalDuration;
    }

    public Stack<Task> getSubTasks() {

        return subTasks;
    }


    public void setParentTask(ComplexTask parentTask) {

        this.parentTask = parentTask;
    }
}
