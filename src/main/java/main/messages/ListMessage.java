package main.messages;

import main.server.BrokerServer;

public class ListMessage extends BrokerMessage implements StockAction {

	private static final long serialVersionUID = -7114452453863144857L;

	public ListMessage() {
		super(Type.STOCK_LIST);
	}

	@Override
	public void handleMessage(String username, BrokerServer server) {
		StringBuilder message = new StringBuilder();
		message.append("Stocks:\n");
		server.getStocks().forEach(stock -> message.append("   - Name: " + stock.getName() + " Price: " + stock.getPrice() + " available: " + stock.getAvailableAmount() + "\n"));
		message.setLength(message.length() - 1);
		server.sendMessageToClient(username, message.toString());
	}

}
