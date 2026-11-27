package main.messages;

import java.io.Serializable;

public class BrokerMessage implements Serializable {

	private static final long serialVersionUID = -1990656308445140737L;

	public enum Type {
		SYSTEM_REGISTER, SYSTEM_UNREGISTER, STOCK_INFO, STOCK_LIST, STOCK_BUY, STOCK_SELL;
	}

	protected Type type;

	public BrokerMessage(Type type) {
		this.type = type;
	}

	public Type getType() {
		return type;
	}

}
