package main.messages;

import main.server.BrokerServer;

public interface StockAction {

	public default void verifyUser(String username, BrokerServer server) {
		if (!server.knowsClient(username)) {
			throw new RuntimeException("Unknown user \"" + username + "\" sent a message.");
		}
	}

	public default boolean verifyStock(String stockName, String username, BrokerServer server) {
		if (!server.hasStock(stockName)) {
			server.sendMessageToClient(username, "Stock \"" + stockName + "\" does not exist.");
			return false;
		}
		return true;
	}

	public void handleMessage(String username, BrokerServer server);

}
