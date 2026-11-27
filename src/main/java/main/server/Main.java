package main.server;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import jakarta.jms.JMSException;
import main.SharedConstants;
import main.Stock;

public class Main {

	public static void main(String[] args) throws JMSException {
		List<Stock> stocks = new ArrayList<>();
		stocks.add(new Stock("TECHNIC", 10, 55.25));
		stocks.add(new Stock("CAR", 12, 25d));
		stocks.add(new Stock("BANK", 5, 300d));
		stocks.add(new Stock("INTERNET", 15, 250d));
		stocks.add(new Stock("HOUSING", 20, 95.25d));
		stocks.add(new Stock("EVENTS", 5, 125d));
		stocks.add(new Stock("MESSAGING", 10, 150d));
		stocks.add(new Stock("TRANSPORT", 14, 200d));
		stocks.add(new Stock("SHOP", 8, 75.5d));
		stocks.add(new Stock("TRAIN", 3, 12.5d));

		BrokerServer server = new BrokerServer(SharedConstants.URL, stocks);
		System.out.println("Server started.");
		new Thread(() -> stopListener(server)).start();
	}

	private static void stopListener(BrokerServer server) {
		@SuppressWarnings("resource")
		Scanner scanner = new Scanner(System.in);
		while (true) {
			String line = scanner.nextLine();
			if (line.equals("quit") || line.equals("exit") || line.equals("stop")) {
				try {
					server.stop();
				} catch (JMSException e) {
					System.err.println("Error when trying to stop the server.");
					e.printStackTrace();
				}
				return;
			}
		}
	}

}
