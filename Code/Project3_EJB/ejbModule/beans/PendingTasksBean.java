package beans;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

import entities.PendingTasks;
import entities.Publications;
import entities.Researchers;

/**
 * Session Bean implementation class PendingTasksBean
 */
@Stateless
@LocalBean
public class PendingTasksBean implements PendingTasksBeanRemote, PendingTasksBeanLocal {

    /**
     * Default constructor. 
     */
    public PendingTasksBean() {
        // TODO Auto-generated constructor stub
    }
    
    @PersistenceContext(name = "TestPersistence")
    private EntityManager em;
    public void addPendingTask(String type, String info) {
    	PendingTasks pt = new PendingTasks(type, info);
    	
    	em.persist(pt);
    }
    
    public ArrayList<String> readPendingTasks() {
    	String jpql = "SELECT s FROM PendingTasks s ";
    	TypedQuery<PendingTasks> typedQuery = em.createQuery(jpql, PendingTasks.class);
		List<PendingTasks> mylist = typedQuery.getResultList();
		ArrayList<String> ps = new ArrayList<>();
		for (PendingTasks st : mylist) {
			ps.add(String.valueOf(st.getId()));
		    ps.add(st.getType());
		    ps.add(st.getInfo());
		}
		return ps;
    }
    
    public void deletePendingTask(int id) {
    	PendingTasks p = em.find(PendingTasks.class, id);

		em.remove(p);
    }
    
    public PendingTasks readSpecificTask(int id) {
    	PendingTasks p = em.find(PendingTasks.class, id);
    	
    	return p;
    }

}
