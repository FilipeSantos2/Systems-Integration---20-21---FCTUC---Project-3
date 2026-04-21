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
 * Session Bean implementation class RequestBean
 */
@Stateless
@LocalBean
public class PublicationsBean implements PublicationsBeanRemote, PublicationsBeanLocal {

    /**
     * Default constructor. 
     */
    public PublicationsBean() {
        // TODO Auto-generated constructor stub
    }
    
    @PersistenceContext(name = "TestPersistence")
	private EntityManager em;
    public ArrayList<String> readPublications() {
    	String jpql = "SELECT s FROM Publications s ";
    	TypedQuery<Publications> typedQuery = em.createQuery(jpql, Publications.class);
		List<Publications> mylist = typedQuery.getResultList();
		ArrayList<String> ps = new ArrayList<>();
		Set<Researchers> researchers = new HashSet<>();
		for (Publications st : mylist) {
			ps.add(String.valueOf(st.getId()));
		    ps.add(st.getTitle());
		}
		return ps;
    }
    
    public ArrayList<String> readSpecificPublication(String title) {
    	String jpql = "SELECT s FROM Publications s Where s.title = :title2";
    	TypedQuery<Publications> typedQuery = em.createQuery(jpql, Publications.class).setParameter("title2", title);
		List<Publications> mylist = typedQuery.getResultList();
		ArrayList<String> ps = new ArrayList<>();
		Set<Researchers> researchers = new HashSet<>();
		for (Publications st : mylist) {
			ps.add(String.valueOf(st.getId()));
		    ps.add(st.getTitle());
		    ps.add(st.getDatepublication().toString());
		    ps.add(st.getDoi());
		    ps.add(st.getSource());
		    ps.add(st.getProject());
		    ps.add(st.getAbstract2());
		    researchers = st.getResearchers();
		    ps.add(String.valueOf(researchers.size()));
		    for(Researchers rs : researchers) {
		    	ps.add(rs.getName());
		    }
		}
		return ps;
    }
    
    public void newPublication(int id, String abstract2, int day, int month, int year, String doi, String project, String source, String title) {
    	
    	Publications p = new Publications();
    	p.setTitle(title);
    	p.setAbstract2(abstract2);
    	p.setDoi(doi);
    	p.setId(id);
    	p.setProject(project);
    	p.setSource(source);
    	
    	Date datepublication = new Date();
		datepublication = new Date(year-1900, month-1, day);
		p.setDatepublication(datepublication);
		
		em.persist(p);
	}
    
    public void deletePublication(int id) {
    	Publications p = em.find(Publications.class, id);

		em.remove(p);
    }
    
    public void updatePublication(int id, String abstract2, int day, int month, int year, String doi, String project, String source, String title) {
    	Publications p = em.find(Publications.class, id);
    	int currentDay, currentMonth, currentYear; 
    	currentDay = p.getDatepublication().getDay();
    	currentMonth = p.getDatepublication().getMonth() + 1;
    	currentYear = p.getDatepublication().getYear() + 1900;
    	
    	if(!abstract2.equals("")) {
    		p.setAbstract2(abstract2);
    	}
    	if(day >= 0) {
    		currentDay = day;
    	}
    	if(month >= 0) {
    		currentMonth = month;
    	}
    	if(year >= 0) {
    		currentYear = year;
    	}
    	Date datepublication = new Date();
		datepublication = new Date(currentYear-1900, currentMonth-1, currentDay);
		p.setDatepublication(datepublication);
    	
    	if(!doi.equals("")) {
    		p.setDoi(doi);
    	}
    	if(!project.equals("")) {
    		p.setProject(project);
    	}
    	if(!source.equals("")) {
    		p.setSource(source);
    	}
    	if(!title.equals("")) {
    		p.setTitle(title);
    	}
    }

}
