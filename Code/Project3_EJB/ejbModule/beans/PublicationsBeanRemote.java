package beans;

import java.util.ArrayList;

import javax.ejb.Remote;

@Remote
public interface PublicationsBeanRemote {
	public ArrayList<String> readPublications();
    public ArrayList<String> readSpecificPublication(String title);
    public void newPublication(int id, String abstract2, int day, int month, int year, String doi, String project, String source, String title);
    public void deletePublication(int id);
    public void updatePublication(int id, String abstract2, int day, int month, int year, String doi, String project, String source, String title);
    
}
