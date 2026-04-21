package beans;

import java.util.ArrayList;

import javax.ejb.Remote;

import entities.User;

@Remote
public interface UsersBeanRemote {
	public void newUser(String userName, String password);
	public ArrayList<String> readUsers();
	public void activateUser(String userName);
	public User readSpecificUser(String userName);
	public boolean checkActiveUser(String userName);
}
