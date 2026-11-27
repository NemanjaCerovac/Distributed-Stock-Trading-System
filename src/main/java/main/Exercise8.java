package main;

import java.util.concurrent.TimeUnit;

import jakarta.jms.JMSException;
import main.client.BrokerClient;

public class Exercise8 {

	private static final Integer NUM_OF_CLIENTS = 3;

	public static void main(String[] args) throws JMSException {
		long targetTime = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(5);
		for (int i = 0; i < NUM_OF_CLIENTS; i++) {
			final int id = i;
			new Thread(() -> buyStock(targetTime, id, "CAR", 12)).start();
		}
	}

	public static void buyStock(long targetTime, int clientID, String name, int amount) {
		try {
			BrokerClient client = new BrokerClient("client" + clientID, SharedConstants.URL);
			while (true) {
				if (System.currentTimeMillis() >= targetTime) {
					System.out.println("Client " + clientID + " trying to buy the stock.");
					client.buy(name, amount);
					break;
				}
			}
			client.quit();
		} catch (JMSException e) {
			e.printStackTrace();
		}
	}

}
