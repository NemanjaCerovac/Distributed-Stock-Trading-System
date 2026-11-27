package main.messages;

import main.Stock;
import main.server.BrokerServer;
import main.server.ClientState;

public class SellMessage extends BrokerMessage implements StockAction {

	private static final long serialVersionUID = 1793905126264826506L;

	private String stockName;
	private Integer amount;

	public SellMessage(String stockName, Integer amount) {
		super(Type.STOCK_SELL);
		this.stockName = stockName;
		this.amount = amount;
	}

	public String getStockName() {
		return stockName;
	}

	public Integer getAmount() {
		return amount;
	}

	@Override
	public void handleMessage(String username, BrokerServer server) {
		verifyUser(username, server);
		if (!verifyStock(stockName, username, server)) {
			return;
		}
		ClientState client = server.getClient(username);
		if (client.getOwnedStockCount(stockName) < amount) {
			server.sendMessageToClient(username, String.format("You only own %d available of stock \"%s\".", client.getOwnedStockCount(stockName), stockName));
			return;
		}
		Stock stock = server.getStock(stockName);
		double price = stock.getPrice() * amount;
		stock.increaseAvailableAmount(amount);
		client.increaseBalance(price);
		client.removeStock(stockName, amount);
		server.sendMessageToClient(username,
				String.format("You successfully sold %d of the stock %s.\nYour new balance is %.2f.", amount, stockName, client.getBalance()));
		server.sendMessageToTopic(stockName, stockName + ": " + amount + "x were sold!");
	}

}
