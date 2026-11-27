package main.messages;

import main.server.BrokerServer;

public class InfoMessage extends BrokerMessage implements StockAction {

	private static final long serialVersionUID = -4493276023468310844L;

	private String stockName;

	public InfoMessage(String stockName) {
		super(Type.STOCK_INFO);
		this.stockName = stockName;
	}

	@Override
	public void handleMessage(String username, BrokerServer server) {
		verifyUser(username, server);
		if (!verifyStock(stockName, username, server)) {
			return;
		}
		server.sendMessageToClient(username, server.getStock(stockName).toString());
	}

}
