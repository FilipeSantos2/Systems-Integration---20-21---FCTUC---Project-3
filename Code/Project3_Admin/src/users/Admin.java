package users;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Properties;
import java.util.Scanner;

import javax.jms.ConnectionFactory;
import javax.jms.Destination;
import javax.jms.JMSConsumer;
import javax.jms.JMSContext;
import javax.jms.JMSException;
import javax.jms.JMSProducer;
import javax.jms.JMSRuntimeException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.TextMessage;
import javax.jms.Topic;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import beans.PendingTasksBeanRemote;
import beans.PublicationsBeanRemote;
import beans.UsersBeanRemote;
import entities.PendingTasks;
import entities.User;

public class Admin implements MessageListener {
	private ConnectionFactory connectionFactory;
	private Destination destination;
	
	private String userName = "Admin";
	
	JMSContext context;
	
	private Scanner myScanner = new Scanner(System.in);
	
	public static void main(String[] args) throws RemoteException, NamingException, IOException{
		Admin a = new Admin();
		a.launch_and_wait();
	}
	
	public Admin() throws NamingException {
		this.connectionFactory = InitialContext.doLookup("jms/RemoteConnectionFactory");
		this.destination = InitialContext.doLookup("jms/topic/playTopic");
		context = connectionFactory.createContext("john", "!1secret");
	}

	@Override
	public void onMessage(Message msg) {
		TextMessage textMsg = (TextMessage) msg;
		try {
			String string = textMsg.getText();
			String[] parts = string.split("%", -1);
			if(!parts[0].equals("Admin")) {
				return;
			} 
			System.out.println("\nAdmin got new message: " + textMsg.getText() + "\n");
			
			if(parts[1].equals("Register")) {
				this.addPendingTask("Register", parts[2] + "%" + parts[3]);
				System.out.println("Added new pending task - register");
			}
			else if (parts[1].equals("Login")) {
				User u = this.getSpecificUser(parts[2]);
				if(u == null) {//User does not exist
					//UserName%LoginOutcome%Outcome Details
					this.send(parts[2] + "%LoginOutcome%" + "This user does not exist");
				} else {
					if(parts[3].equals(u.getPassword())) {
						this.send(parts[2] + "%LoginOutcome%" + "Success");
					} else {
						this.send(parts[2] + "%LoginOutcome%" + "Wrong password");
					}
				}
			}
			else if(!checkActiveUser(parts[2])) {//User is not active
				//UserName%RejectRequest%StringWithAllInfo
				this.send(parts[2] + "%RejectRequest%Your account is deactivated so all of your requests are rejected");
			}
			else if(parts[1].equals("AddPublication")) {
				this.addPendingTask("AddPublication", parts[2] + "%" + parts[3] + "%" + parts[4] + "%" + parts[5] + "%" + parts[6] + "%" + parts[7] + "%" + parts[8] + "%" + parts[9] + "%" + parts[10] + "%" + parts[11]);
				System.out.println("Added new pending task - add publication");
			}
			else if(parts[1].equals("RemovePublication")) {
				this.addPendingTask("RemovePublication", parts[2] + "%" + parts[3]);
				System.out.println("Added new pending task - remove publication");
			}
			else if(parts[1].equals("UpdatePublication")) {
				this.addPendingTask("UpdatePublication", parts[2] + "%" + parts[3] + "%" + parts[4] + "%" + parts[5] + "%" + parts[6] + "%" + parts[7] + "%" + parts[8] + "%" + parts[9] + "%" + parts[10] + "%" + parts[11]);
				System.out.println("Added new pending task - update publication");
			}
			else if((parts[1].equals("AllPublications"))) {
				//UserName%AllPublicationsOutcome%StringWithAllInfo
				this.send(parts[2] + "%AllPublicationsOutcome%" + this.getPublications());
			}
			else if((parts[1].equals("SpecificPublications"))) {
				this.send(parts[2] + "%SpecificPublicationsOutcome%" + this.getSpecificPublication(parts[3]));
			}
			
			System.out.println("\n\n");
			printOptions();

		} catch (JMSException e) {
			e.printStackTrace();
		}
	}

	public void launch_and_wait() {
		try  {
			context.setClientID("adminId");
			JMSConsumer consumer = context.createDurableConsumer((Topic) destination, "mySubscriptionAdmin");
			consumer.setMessageListener(this);
			options();
		} catch (JMSRuntimeException e) {
			e.printStackTrace();
		}
	}
	
	private void send(String text) {
		try (JMSContext context = connectionFactory.createContext("john", "!1secret");) {
			JMSProducer messageProducer = context.createProducer();
			
			TextMessage msg = context.createTextMessage();
			msg.setText(text);
			messageProducer.send(destination, msg);
			
		} catch (Exception re) {
			re.printStackTrace();
		}
	}
	
	public void options() {
		int iOption;
		while (true) {
			printOptions();
			iOption = Integer.parseInt(myScanner.nextLine());
			switch (iOption) {
			case 1:
				System.out.println("");
				getUsers(0);
				break;
			case 2:
				System.out.println("");
				getPendingTasks();
				System.out.println("");
				break;
			case 3:
				System.out.println("");
				getPendingTasks();
				System.out.println("");
				decidePendingTask();
				System.out.println("");
				break;
			case 4:
				System.out.println("\nAll active users");
				getUsers(1);
				System.out.printf("\nSelect userName: ");
				activateUser(myScanner.nextLine());
				System.out.println("");
				break;
			case 5:
				System.out.println("\nAll inactive users");
				getUsers(2);
				System.out.printf("\nSelect userName: ");
				activateUser(myScanner.nextLine());
				System.out.println("");
				break;
			case 6:
				System.out.println("");
				System.out.println(getPublications());
				break;
			case 7:
				System.out.printf("\nEnter title: ");
				System.out.println(getSpecificPublication(myScanner.nextLine()));
				break;
			case 8:
				myScanner.close();
				return;
			default:
				// code block
			}
		}
	}
	
	
	public String getPublications() {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");
		
		String returnString = "";
		try {

			context = new InitialContext(jndiProperties);
			PublicationsBeanRemote myejb = (PublicationsBeanRemote) context.lookup("Project3_EJB/PublicationsBean!beans.PublicationsBeanRemote");
			
			
			ArrayList<String> wordList = myejb.readPublications();
			int i, j;
			int numberResearchers;
			
			for (i = 0; i < wordList.size(); ++i) {
				returnString = returnString + "Publication " + wordList.get(i) + "\n";
				++i;
				returnString = returnString + "\tTitle: " + wordList.get(i) + "\n" + "\n";
			
			}
			returnString = returnString + "\n\n\n";
			return returnString;
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
		return returnString;
		
	}
	
	public String getSpecificPublication(String name) {
		System.out.println("");
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		String returnString = "";
		try {

			context = new InitialContext(jndiProperties);
			PublicationsBeanRemote myejb = (PublicationsBeanRemote) context.lookup("Project3_EJB/PublicationsBean!beans.PublicationsBeanRemote");
			
			
			ArrayList<String> wordList = myejb.readSpecificPublication(name);
			int i, j;
			int numberResearchers;;
			for (i = 0; i < wordList.size(); ++i) {
				returnString = returnString + "Publication " + wordList.get(i) + "\n";
				++i;
				returnString = returnString + "\tTitle: " + wordList.get(i) + "\n";
				++i;
				returnString = returnString + "\tDate: " + wordList.get(i) + "\n";
				++i;
				returnString = returnString + "\tDoi: " + wordList.get(i) + "\n";
				++i;
				returnString = returnString + "\tSource: " + wordList.get(i) + "\n";
				++i;
				returnString = returnString + "\tProject: " + wordList.get(i) + "\n";
				++i;
				returnString = returnString + "\tAbstract: " + wordList.get(i) + "\n";
				++i;
				numberResearchers = Integer.parseInt(wordList.get(i));
				++i;
				returnString = returnString + "\tResearchers: ";
				for(j = 0; j < numberResearchers; ++j, ++i) {
					returnString = returnString + wordList.get(i) + "; ";
				}
				i--;
				returnString = returnString + "\n\n\n\n";
			}

			return returnString;
			
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
		return returnString;
	}
	
	public void addNewPublication(int id, String abstract2, int day, int month, int year, String doi, String project, String source, String title) {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			PublicationsBeanRemote myejb = (PublicationsBeanRemote) context.lookup("Project3_EJB/PublicationsBean!beans.PublicationsBeanRemote");
			
			myejb.newPublication(id, abstract2, day, month, year, doi, project, source, title);
			
			
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
		
	}
	
	public void deletePublication(int id) {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			PublicationsBeanRemote myejb = (PublicationsBeanRemote) context.lookup("Project3_EJB/PublicationsBean!beans.PublicationsBeanRemote");
			
			myejb.deletePublication(id);
			
			
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
	}
	
	public void updatePublication(int id, String abstract2, int day, int month, int year, String doi, String project, String source, String title) {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			PublicationsBeanRemote myejb = (PublicationsBeanRemote) context.lookup("Project3_EJB/PublicationsBean!beans.PublicationsBeanRemote");
			
			myejb.updatePublication(id, abstract2, day, month, year, doi, project, source, title);
			
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
		
	}
	
	public void addNewUser(String userName, String password) {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			UsersBeanRemote myejb = (UsersBeanRemote) context.lookup("Project3_EJB/UsersBean!beans.UsersBeanRemote");
			
			myejb.newUser(userName, password);
			
			
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
	}
	
	public void activateUser(String userName) {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			UsersBeanRemote myejb = (UsersBeanRemote) context.lookup("Project3_EJB/UsersBean!beans.UsersBeanRemote");
			
			myejb.activateUser(userName);
			
			
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
	}
	
	public void getUsers(int showActive) {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			UsersBeanRemote myejb = (UsersBeanRemote) context.lookup("Project3_EJB/UsersBean!beans.UsersBeanRemote");
			
			ArrayList<String> wordList = myejb.readUsers();
			
			int i, j;
			System.out.println("==============================================================================");
			for (i = 0; i < wordList.size(); ++i) {
				if(showActive == 0) {
					System.out.println("User " + wordList.get(i));
					++i;
					System.out.println("\tActive: " + wordList.get(i));
					System.out.println("==============================================================================");
				}
				else if (showActive == 1 && wordList.get(i+1).equals("true")) {
					System.out.println("User " + wordList.get(i));
					++i;
					System.out.println("==============================================================================");
				}
				else if (showActive == 2 && wordList.get(i+1).equals("false")) {
					System.out.println("User " + wordList.get(i));
					++i;
					System.out.println("==============================================================================");
				} else {
					++i;
				}
			}
			System.out.println("");
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
	}
	
	private User getSpecificUser (String username) {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			UsersBeanRemote myejb = (UsersBeanRemote) context.lookup("Project3_EJB/UsersBean!beans.UsersBeanRemote");
			
			User u = myejb.readSpecificUser(username);
			
			return u;
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	private boolean checkActiveUser (String username) {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			UsersBeanRemote myejb = (UsersBeanRemote) context.lookup("Project3_EJB/UsersBean!beans.UsersBeanRemote");
			
			boolean b = myejb.checkActiveUser(username);
			
			return b;
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
		return false;
	}
	
	public void addPendingTask(String type, String info) {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			PendingTasksBeanRemote myejb = (PendingTasksBeanRemote) context.lookup("Project3_EJB/PendingTasksBean!beans.PendingTasksBeanRemote");
			
			myejb.addPendingTask(type, info);
			
			
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
	}
	
	public void deletePendingTask(int id) {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			PendingTasksBeanRemote myejb = (PendingTasksBeanRemote) context.lookup("Project3_EJB/PendingTasksBean!beans.PendingTasksBeanRemote");
			
			myejb.deletePendingTask(id);
			
			
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
	}
	
	public void getPendingTasks() {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			PendingTasksBeanRemote myejb = (PendingTasksBeanRemote) context.lookup("Project3_EJB/PendingTasksBean!beans.PendingTasksBeanRemote");
			
			ArrayList<String> wordList = myejb.readPendingTasks();
			
			int i, j;
			for (i = 0; i < wordList.size(); ++i) {
				System.out.println("Tasks " + wordList.get(i));
				++i;
				System.out.println("\tType: " + wordList.get(i));
				++i;
				System.out.println("\tInfo: " + wordList.get(i));
				System.out.println("==============================================================================");
		
			}
			
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
	}
	
	private PendingTasks getSpecificPendingTask (int id) {
		Context context;

		Properties jndiProperties = new Properties();

		jndiProperties.setProperty("java.naming.factory.initial", "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.setProperty("java.naming.provider.url","http-remoting://localhost:8080");
		jndiProperties.setProperty("jboss.naming.client.ejb.context","true");

		try {

			context = new InitialContext(jndiProperties);
			PendingTasksBeanRemote myejb = (PendingTasksBeanRemote) context.lookup("Project3_EJB/PendingTasksBean!beans.PendingTasksBeanRemote");
			
			PendingTasks p = myejb.readSpecificTask(id);
			
			return p;
			
		} catch (NamingException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public void decidePendingTask(){
		System.out.printf("Choose Pending Task (id): ");
		int chosenTask = Integer.parseInt(myScanner.nextLine());

		System.out.printf("Approve (a) or Reject (r): ");
		String decision;
		PendingTasks p;
		while(true){
			decision = myScanner.nextLine();
			if(decision.equals("a")){
				//System.out.println("APPROVE");
				p = getSpecificPendingTask(chosenTask);
				//0 - UserName //1 - Password
				String[] parts = p.getInfo().split("%", -1);
				if(p.getType().equals("Register")) {
					this.addNewUser(parts[0], parts[1]);
					//UserName%RegisterOutcome%Outcome Details
					this.send(parts[0] + "%RegisterOutcome%" + "Success");
				} else if(p.getType().equals("AddPublication")) {
					this.addNewPublication(Integer.parseInt(parts[1]), parts[2], Integer.parseInt(parts[3]), Integer.parseInt(parts[4]), Integer.parseInt(parts[5]), parts[6], parts[7], parts[8], parts[9]);
					//UserName%AddPublicationOutcome%Outcome Details
					System.out.println("Added a new publication [" + parts[9] + "] to the database");
					this.send("AllUsers%AddPublicationOutcome%A new publication was added - " + parts[9]);
				} else if(p.getType().equals("RemovePublication")) {
					this.deletePublication(Integer.parseInt(parts[1]));
					System.out.println("Removed a publication from the database");
					this.send("AllUsers%RemovePublicationOutcome%A publication was removed");
				} else if(p.getType().equals("UpdatePublication")) {
					this.updatePublication(Integer.parseInt(parts[1]), parts[2], Integer.parseInt(parts[3]), Integer.parseInt(parts[4]), Integer.parseInt(parts[5]), parts[6], parts[7], parts[8], parts[9]);
					//UserName%AddPublicationOutcome%Outcome Details
					System.out.println("Updated publication [" + parts[9] + "]");
					this.send("AllUsers%UpdatePublicationOutcome%A publication was updated - " + parts[9]);
				}
				deletePendingTask(chosenTask);
				break;
			} 
			else if (decision.equals("r")){
				//System.out.println("REJECT");
				p = getSpecificPendingTask(chosenTask);
				//0 - UserName //1 - Password
				String[] parts = p.getInfo().split("%", -1);
				if(p.getType().equals("Register")) {
					this.send(parts[0] + "%RegisterOutcome%" + "Fail");
				} else if(p.getType().equals("AddPublication")) {
					//this.addNewPublication(Integer.parseInt(parts[1]), parts[2], Integer.parseInt(parts[3]), Integer.parseInt(parts[4]), Integer.parseInt(parts[5]), parts[6], parts[7], parts[8], parts[9]);
					//UserName%AddPublicationOutcome%Outcome Details
					this.send(parts[0] +  "%AddPublicationOutcome%Request to add new pubication rejected");
				} else if(p.getType().equals("RemovePublication")) {
					this.send(parts[0] + "%RemovePublicationOutcome%Request to remove a pubication rejected");
				} else if(p.getType().equals("UpdatePublication")) {
					this.send(parts[0] +  "%UpdatePublicationOutcome%Request to update a pubication rejected");
				}
				deletePendingTask(chosenTask);
				break;
			}
			else {
				System.out.println("Invalid answer. Choose [a] or [r]");
			}
		}
	}

	public void printOptions() {
		System.out.println("1. See all Users");
		System.out.println("2. See all pending Tasks");
		System.out.println("3. Aprove/Reject a pending task");
		System.out.println("4. Deactivate a User");
		System.out.println("5. Activate a User");
		System.out.println("6. See all Publications");
		System.out.println("7. See specific Publication");
		System.out.println("8. Exit");
		System.out.printf("\nChoose Option: ");
	}
}
