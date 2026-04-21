package beans;

import java.util.ArrayList;

import javax.ejb.Local;

import entities.User;

@Local
public interface UsersBeanLocal {
	public void newUser(String userName, String password);
	public ArrayList<String> readUsers();
	public void activateUser(String userName);
	public User readSpecificUser(String userName);
	public boolean checkActiveUser(String userName);
}
