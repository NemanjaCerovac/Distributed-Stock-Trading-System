package main.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

import jakarta.jms.JMSException;
import main.SharedConstants;

public class Main {

	public static void main(String[] args) throws IOException, JMSException {
		BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
		System.out.println("Enter client name:");
		String clientName = in.readLine();

		BrokerClient client = new BrokerClient(clientName, SharedConstants.URL);
		System.out.println("You can enter commands now...");
		while (client.isActive()) {
			String[] data = in.readLine().toUpperCase().split(" ");
			String command = data[0];
			String[] arguments = Arrays.copyOfRange(data, 1, data.length);
			Command.runCommand(client, command, arguments);
		}
	}

}
