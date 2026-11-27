package main.server;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.activemq.ActiveMQConnectionFactory;

import jakarta.jms.Connection;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageConsumer;
import jakarta.jms.MessageProducer;
import jakarta.jms.ObjectMessage;
import jakarta.jms.Queue;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
import main.SharedConstants;
import main.Stock;
import main.messages.BrokerMessage;
import main.messages.RegistrationMessage;
import main.messages.StockAction;
import main.messages.UnregistrationMessage;

public class BrokerServer {

	private List<Stock> stocks;
	private Connection connection;
	private Session session;
	private Queue registrationQueue;

	private Map<String, ClientState> clients;
	private Map<String, MessageProducer> topics;

	public BrokerServer(String url, List<Stock> stocks) throws JMSException {
		this.clients = new HashMap<>();
		this.stocks = new ArrayList<>();
		this.topics = new HashMap<>();

		ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(url);
		factory.setTrustedPackages(List.of("java.lang", "java.util", "main.messages"));
		connection = factory.createConnection();
		connection.start();
		session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
		registrationQueue = session.createQueue(SharedConstants.REGISTRATION);
		session.createConsumer(registrationQueue).setMessageListener(this::onRegistration);

		for (Stock stock : stocks) {
			this.stocks.add(new Stock(stock));
			topics.put(stock.getName(), session.createProducer(session.createTopic(stock.getName())));
		}
	}

	public Stock getStock(String name) {
		return stocks.stream().filter(stock -> stock.getName().equals(name)).findFirst().orElse(null);
	}

	public boolean hasStock(String name) {
		return getStock(name) != null;
	}

	public ClientState getClient(String username) {
		return clients.get(username);
	}

	public boolean knowsClient(String username) {
		return clients.containsKey(username);
	}

	public List<Stock> getStocks() {
		return Collections.unmodifiableList(stocks);
	}

	public synchronized void onRegistration(Message message) {
		try {
			if (message instanceof ObjectMessage objMessage) {
				if (objMessage.getObject() instanceof UnregistrationMessage unregistrationMessage) {
					String username = unregistrationMessage.getUsername();
					if (!clients.containsKey(username)) {
						throw new RuntimeException("Client tried to unregister that was never registered!");
					}
					new Thread(() -> unregisterClient(username)).start(); // run on new thread, so this method does not block
					return;
				} else if (objMessage.getObject() instanceof RegistrationMessage registrationMessage) {
					String username = registrationMessage.getUsername();
					if (clients.containsKey(username)) {
						throw new RuntimeException("Client tried to register twice!");
					}
					new Thread(() -> registerClient(username)).start(); // run on new thread, so this method does not block
					return;
				}
			}
		} catch (JMSException e) {
			System.err.println("Error in registration queue!");
			e.printStackTrace();
		}
		throw new RuntimeException("Error on registration: message was not a of an expected type!");
	}

	private void unregisterClient(String username) {
		try {

			synchronized (clients) {
				clients.get(username).getConsumer().close();
				clients.get(username).getProducer().close();
				clients.remove(username);
			}
			System.out.println("[INFO] Unregistered the client " + username + ".");
		} catch (JMSException e) {
			System.err.println("Error when trying to unregister user \"" + username + "\"!");
			e.printStackTrace();
		}
	}

	private void registerClient(String username) {
		try {
			Queue input = session.createQueue(SharedConstants.INPUT.replace(SharedConstants.USERNAME_PLACEHOLDER, username));
			Queue output = session.createQueue(SharedConstants.OUTPUT.replace(SharedConstants.USERNAME_PLACEHOLDER, username));
			MessageConsumer inputConsumer = session.createConsumer(input);
			synchronized (clients) {
				clients.put(username, new ClientState(input, inputConsumer, output, session.createProducer(output)));
			}
			inputConsumer.setMessageListener(msg -> onInputMessage(username, msg));
			sendMessageToClient(username, String.format("Welcome %s! Your balance is %.2f.", username, clients.get(username).getBalance()));
			System.out.println("[INFO] Registered the client \"" + username + "\".");
		} catch (JMSException e) {
			System.err.println("Error when trying to register user \"" + username + "\"!");
			e.printStackTrace();
		}
	}

	public boolean sendMessageToClient(String username, String message) {
		try {
			TextMessage textmessage = session.createTextMessage(message);
			clients.get(username).getProducer().send(textmessage);
			return true;
		} catch (JMSException e) {
			System.err.println("Error when trying to send message with content \"" + message + "\".");
			e.printStackTrace();
		}
		return false;
	}

	public boolean sendMessageToTopic(String topicname, String message) {
		try {
			TextMessage textmessage = session.createTextMessage(message);
			topics.get(topicname).send(textmessage);
			return true;
		} catch (JMSException e) {
			System.err.println("Error when trying to send message with content \"" + message + "\".");
			e.printStackTrace();
		}
		return false;
	}

	public synchronized void onInputMessage(String username, Message message) {
		try {
			if (message instanceof ObjectMessage objMessage) {
				if (objMessage.getObject() instanceof BrokerMessage brokerMessage) {
					System.out.println("[INFO] Recieved " + brokerMessage.getType() + " message from " + username + ".");
				}
				if (objMessage.getObject() instanceof StockAction action) {
					action.handleMessage(username, this);
					return;
				}
			}
		} catch (JMSException e) {
			System.err.println("Error when recieving a message on input queue!");
			e.printStackTrace();
		}
		throw new RuntimeException("Error when recieving a message on input queue: message was not a of an expected type!");
	}

	public void stop() throws JMSException {
		connection.close();
	}

}
