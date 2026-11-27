package main.messages;

public class UnregistrationMessage extends BrokerMessage {

	private static final long serialVersionUID = 9133702115545718394L;

	private String username;

	public UnregistrationMessage(String username) {
		super(Type.SYSTEM_UNREGISTER);
		this.username = username;

	}

	public String getUsername() {
		return username;
	}

}
