package main.client;

import java.util.HashMap;
import java.util.Map;

import org.apache.activemq.ActiveMQConnectionFactory;

import jakarta.jms.Connection;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageConsumer;
import jakarta.jms.MessageProducer;
import jakarta.jms.Queue;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
import main.SharedConstants;
import main.messages.BuyMessage;
import main.messages.InfoMessage;
import main.messages.ListMessage;
import main.messages.RegistrationMessage;
import main.messages.SellMessage;
import main.messages.UnregistrationMessage;

public class BrokerClient {

	private String name;
	private Boolean active;

	private Connection connection;
	private Session session;
	private Queue registrationQueue;
	private MessageProducer registrationProducer;
	private Queue input;
	private Queue output;
	private MessageConsumer outputConsumer;
	private MessageProducer inputProducer;

	private Map<String, MessageConsumer> watchedTopics;

	public BrokerClient(String name, String url) throws JMSException {
		this.name = name;
		this.active = true;
		this.watchedTopics = new HashMap<>();
		
		ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(url);
		connection = factory.createConnection();
		connection.start();
		session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
		registrationQueue = session.createQueue(SharedConstants.REGISTRATION);
		registrationProducer = session.createProducer(registrationQueue);
		input = session.createQueue(SharedConstants.INPUT.replace(SharedConstants.USERNAME_PLACEHOLDER, name));
		inputProducer = session.createProducer(input);
		output = session.createQueue(SharedConstants.OUTPUT.replace(SharedConstants.USERNAME_PLACEHOLDER, name));
		outputConsumer = session.createConsumer(output);

		registrationProducer.send(session.createObjectMessage(new RegistrationMessage(name)));
		outputConsumer.setMessageListener(this::printMessage);
	}

	public String getName() {
		return name;
	}

	public void requestList() throws JMSException {
		inputProducer.send(session.createObjectMessage(new ListMessage()));
	}

	public void info(String stockName) throws JMSException {
		inputProducer.send(session.createObjectMessage(new InfoMessage(stockName)));
	}

	public void buy(String stockName, int amount) throws JMSException {
		inputProducer.send(session.createObjectMessage(new BuyMessage(stockName, amount)));
	}

	public void sell(String stockName, int amount) throws JMSException {
		inputProducer.send(session.createObjectMessage(new SellMessage(stockName, amount)));
	}

	public void watch(String stockName) throws JMSException {
		watchedTopics.put(stockName, session.createConsumer(session.createTopic(stockName)));
		watchedTopics.get(stockName).setMessageListener(this::printMessage);
	}

	public void unwatch(String stockName) throws JMSException {
		watchedTopics.get(stockName).close();
		watchedTopics.remove(stockName);
	}

	public boolean isWatching(String stockName) {
		return watchedTopics.containsKey(stockName);
	}

	public void printMessage(Message message) {
		if (message instanceof TextMessage textmessage) {
			try {
				System.out.println(textmessage.getText());
			} catch (JMSException e) {
				e.printStackTrace();
			}
			return;
		}
		throw new RuntimeException("Recieved a message of an invalid type!");
	}

	public void quit() throws JMSException {
		this.active = false;
		registrationProducer.send(session.createObjectMessage(new UnregistrationMessage(name)));
		connection.close();

	}

	public Boolean isActive() {
		return active;
	}

}
