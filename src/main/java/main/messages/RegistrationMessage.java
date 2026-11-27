package main.messages;

public class RegistrationMessage extends BrokerMessage {

	private static final long serialVersionUID = -892726475852062290L;

	private String username;

	public RegistrationMessage(String username) {
		super(Type.SYSTEM_REGISTER);
		this.username = username;
	}

	public String getUsername() {
		return username;
	}

}
