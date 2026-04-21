package beans;

import java.util.ArrayList;

import javax.ejb.Local;

import entities.PendingTasks;

@Local
public interface PendingTasksBeanLocal {
    public void addPendingTask(String type, String info);
    public ArrayList<String> readPendingTasks();
    public void deletePendingTask(int id);
    public PendingTasks readSpecificTask(int id);
}
