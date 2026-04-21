package beans;

import java.util.ArrayList;

import javax.ejb.Remote;

import entities.PendingTasks;

@Remote
public interface PendingTasksBeanRemote {
    public void addPendingTask(String type, String info);
    public ArrayList<String> readPendingTasks();
    public void deletePendingTask(int id);
    public PendingTasks readSpecificTask(int id);
}
