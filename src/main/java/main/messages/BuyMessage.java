package main.messages;

import main.Stock;
import main.server.BrokerServer;
import main.server.ClientState;

public class BuyMessage extends BrokerMessage implements StockAction {

	private static final long serialVersionUID = 2685641542125725600L;

	private String stockName;
	private Integer amount;

	public BuyMessage(String stockName, Integer amount) {
		super(Type.STOCK_BUY);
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
		Stock stock = server.getStock(stockName);
		if (stock.getAvailableAmount() < amount) {
			server.sendMessageToClient(username, String.format("There are only %d available of stock \"%s\".", stock.getAvailableAmount(), stockName));
			return;
		}
		ClientState client = server.getClient(username);
		double price = stock.getPrice() * amount;
		if (price > client.getBalance()) {
			server.sendMessageToClient(username, String.format("The total price of %.2f is bigger than your balance of %.2f!", price, client.getBalance()));
			return;
		}
		stock.decreaseAvailableAmount(amount);
		client.decreaseBalance(price);
		client.addStock(stockName, amount);
		server.sendMessageToClient(username,
				String.format("You successfully bought %d of the stock %s.\nYour new balance is %.2f.", amount, stockName, client.getBalance()));
		server.sendMessageToTopic(stockName, stockName + ": " + amount + "x were bought!");

	}

}
