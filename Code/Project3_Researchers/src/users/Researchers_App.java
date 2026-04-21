package users;

import java.util.Random;
import java.util.Scanner;

//Sends message and over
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
import javax.naming.InitialContext;
import javax.naming.NamingException;

public class Researchers_App implements MessageListener {
	private ConnectionFactory connectionFactory;
	private Destination destination;
	Random r = new Random();
	
	private String userName = "user";
	private int isLogged = 0;
	
	JMSContext context;
	
	private Scanner myScanner = new Scanner(System.in);

	public Researchers_App() throws NamingException {
		this.connectionFactory = InitialContext.doLookup("jms/RemoteConnectionFactory");
		this.destination = InitialContext.doLookup("jms/topic/playTopic");
		context = connectionFactory.createContext("john", "!1secret");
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
	
	@Override
	public void onMessage(Message msg) {
		TextMessage textMsg = (TextMessage) msg;
		try {
			String string = textMsg.getText();
			String[] parts = string.split("%", -1);
			if(parts[0].equals(this.userName) || parts[0].equals("AllUsers")) {
				if (parts[1].equals("RegisterOutcome")) {
					System.out.println("\n");
					if(parts[2].equals("Success")) {
						this.isLogged = 1;
						System.out.println("Your Registration was accepted, you are logged in\n");
					} else {
						this.userName = "user";
						System.out.println("Your Registration was rejected\n");
					}
				} 
				else if (parts[1].equals("LoginOutcome")) {
					System.out.println("\n");
					if(parts[2].equals("Success")) {
						this.isLogged = 1;
						System.out.println("Welcome " + parts[0] + "\n");
					} else {
						this.userName = "user";
						System.out.println(parts[2]);
					}
					
				} else if (parts[1].equals("AddPublicationOutcome")){
					System.out.println("\n");
					System.out.println(parts[2]);
				} 
				else if (parts[1].equals("RemovePublicationOutcome")){
					System.out.println("\n");
					System.out.println(parts[2]);
				} 
				else if (parts[1].equals("UpdatePublicationOutcome")){
					System.out.println("\n");
					System.out.println(parts[2]);
				} 
				else if (parts[1].equals("AllPublicationsOutcome")){
					System.out.println("\n");
					System.out.println(parts[2]);
				} 
				else if (parts[1].equals("SpecificPublicationsOutcome")){
					if(parts[2].equals("")) {
						parts[2] = "No publication Found";
					}
					System.out.println("\n");
					System.out.println(parts[2]);
				} 
				else if (parts[1].equals("RejectRequest")){
					System.out.println("\n");
					System.out.println(parts[2]);
				}
				System.out.println("\n\n");
				printOptions(isLogged);
			} 

		} catch (JMSException e) {
			e.printStackTrace();
		}
	}

	public void launch_and_wait() {
		try  {
			String number = String.valueOf(r.nextInt(2000000000));
			context.setClientID(number);
			JMSConsumer consumer = context.createDurableConsumer((Topic) destination, "mySubscription2");
			consumer.setMessageListener(this);
			options();
		} catch (JMSRuntimeException e) {
			e.printStackTrace();
		}
	}
	
	public void options() {
		int iOption = 0;
		String option;
		String userName; String password;
		String abstract2, doi, project, source, title, dayS, monthS, yearS;
		String id, day, month, year;
		String publicationTitle;
		printOptions(isLogged);
		while (true) {
			iOption = 0;
			iOption = Integer.parseInt(myScanner.nextLine());
			if(isLogged == 0) {
				switch (iOption) {
				case 1:
					System.out.println("");
					System.out.printf("Select Username: ");
					userName = myScanner.nextLine();
					this.userName = userName;
					System.out.printf("Set Password: ");
					password = myScanner.nextLine();
					//Admin%Register%UserName%Password
					send("Admin%Register%" + userName + "%" + password);
					break;
				case 2:
					System.out.println("");
					System.out.printf("Enter Username: ");
					userName = myScanner.nextLine();
					this.userName = userName;
					System.out.printf("Enter Password: ");
					password = myScanner.nextLine();
					//Admin%Login%UserName%Password
					send("Admin%Login%" + userName + "%" + password);
					break;
				case 3:
					break;
				default:
					// code block
				}
			}
			else if (isLogged == 1) {
				
				switch (iOption) {
				case 1:
					System.out.println("");
					System.out.printf("Enter id: ");
					id = myScanner.nextLine();
					System.out.printf("Enter title: ");
					title = myScanner.nextLine();
					System.out.printf("Enter day: ");
					dayS = myScanner.nextLine();
					if(dayS.equals("")){
						dayS = "1";
					} 
					System.out.printf("Enter month: ");
					monthS = myScanner.nextLine();
					if(monthS.equals("")){
						monthS = "0";
					} 
					System.out.printf("Enter year: ");
					yearS = myScanner.nextLine();
					if(yearS.equals("")){
						yearS = "1900";
					} 
					System.out.printf("Enter doi: ");
					doi = myScanner.nextLine();
					System.out.printf("Enter source: ");
					source = myScanner.nextLine();
					System.out.printf("Enter project: ");
					project = myScanner.nextLine();
					System.out.printf("Enter abstract: ");
					abstract2 = myScanner.nextLine();
					//Admin%AddPublication%UserName%Id%Abstract2%Day%Month%Year%Doi%Project%Source%Title
					System.out.println("");
					send("Admin%AddPublication%" + this.userName + "%" + id + "%" + abstract2 + "%" + dayS + "%" + monthS + "%" + yearS + "%" + doi + "%" + project + "%" + source + "%" + title);
					printOptions(isLogged);
					break;
				case 2:
					System.out.println("");
					//this.send("Admin%AllPublications%" + this.userName);
					System.out.printf("Enter id: ");
					id = myScanner.nextLine();
					//Admin%RemovePublication%UserName%Id
					System.out.println("");
					send("Admin%RemovePublication%" + this.userName + "%" + id);
					printOptions(isLogged);
					break;
				case 3:
					System.out.println("");
					System.out.printf("Enter id: ");
					id = myScanner.nextLine();
					System.out.printf("Enter title: ");
					title = myScanner.nextLine();
					System.out.printf("Enter day: ");
					dayS = myScanner.nextLine();
					if(dayS.equals("")){
						dayS = "-1";
					} 
					System.out.printf("Enter month: ");
					monthS = myScanner.nextLine();
					if(monthS.equals("")){
						monthS = "-1";
					} 
					System.out.printf("Enter year: ");
					yearS = myScanner.nextLine();
					if(yearS.equals("")){
						yearS = "-1";
					} 
					System.out.printf("Enter doi: ");
					doi = myScanner.nextLine();
					System.out.printf("Enter source: ");
					source = myScanner.nextLine();
					System.out.printf("Enter project: ");
					project = myScanner.nextLine();
					System.out.printf("Enter abstract: ");
					abstract2 = myScanner.nextLine();
					//Admin%UpdatePublication%UserName%Id%Abstract2%Day%Month%Year%Doi%Project%Source%Title
					System.out.println("");
					send("Admin%UpdatePublication%" + this.userName + "%" + id + "%" + abstract2 + "%" + dayS + "%" + monthS + "%" + yearS + "%" + doi + "%" + project + "%" + source + "%" + title);
					printOptions(isLogged);
					break;
				case 4:
					//All publications
					this.send("Admin%AllPublications%" + this.userName);
					break;
				case 5:
					//Admin%SpecificPublications%UserName%PublicationTitle
					System.out.println("");
					System.out.printf("Publication Title: ");
					publicationTitle = myScanner.nextLine();
					this.send("Admin%SpecificPublications%" + this.userName + "%" + publicationTitle);
					break;
				case 6:
					userName = "user";
					isLogged = 0;
					System.out.println("");
					System.out.println("You have logged out successfully\n\n");
					printOptions(isLogged);
					break;
				case 7:
					return;
				default:
					// code block
				}
			}
		}
	}

	public static void main(String[] args) throws NamingException {
		Researchers_App r_app = new Researchers_App();
		r_app.launch_and_wait();
	}
	
	public void printOptions(int i) {
		if(i == 0) {//User is not logged in
			System.out.println("1. Register");
			System.out.println("2. Login");
			System.out.println("3. Exit");
			System.out.println("");
			System.out.printf("Choose Option: ");
		}
		else if (i == 1){//User is logged in
			//System.out.println("1. Logout");
			System.out.println("1. Add publication");
			System.out.println("2. Remove publication");
			System.out.println("3. Update publication");
			System.out.println("4. Show all publications");
			System.out.println("5. See specific Publication");
			System.out.println("6. Logout");
			System.out.println("7. Exit");
			System.out.println("");
			System.out.printf("Choose Option: ");
		}
		
	}
}
