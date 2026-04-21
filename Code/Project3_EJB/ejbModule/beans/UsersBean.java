package beans;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

import entities.Publications;
import entities.Researchers;
import entities.User;

/**
 * Session Bean implementation class UsersBean
 */
@Stateless
@LocalBean
public class UsersBean implements UsersBeanRemote, UsersBeanLocal {
	/**
	 * Default constructor.
	 */
	public UsersBean() {
		// TODO Auto-generated constructor stub
	}
	
	@PersistenceContext(name = "TestPersistence")
    private EntityManager em;
	public void newUser(String userName, String password) {
		User user = new User();
		user.setUserName(userName);
		user.setPassword(password);
		user.setActive(true);
		user.setAdmin(false);
		
		em.persist(user);
	}
	
	public ArrayList<String> readUsers() {
    	String jpql = "SELECT u FROM  User u";
    	TypedQuery<User> typedQuery = em.createQuery(jpql, User.class);
		List<User> mylist = typedQuery.getResultList();
		ArrayList<String> ps = new ArrayList<>();
		for (User st : mylist) {
			ps.add(String.valueOf(st.getUserName()));
			if(st.isActive())
				ps.add("true");
			else
				ps.add("false");
		}
		return ps;
    }
	
	public void activateUser(String userName) {
		User u = em.find(User.class, userName);
    	if(u.isActive()) 
    		u.setActive(false);
    	else
    		u.setActive(true);	
    }
	
	public User readSpecificUser(String userName) {
		User u = em.find(User.class, userName);
    	return u;	
    }
	
	public boolean checkActiveUser(String userName) {
		User u = em.find(User.class, userName);
		return u.isActive();
    		
    }
}
