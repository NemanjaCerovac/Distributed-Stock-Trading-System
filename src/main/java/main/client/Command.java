package main.client;

import java.util.Arrays;

import jakarta.jms.JMSException;
import main.Util;

public enum Command {

	QUIT("quit") {
		@Override
		public boolean run(BrokerClient client, String[] args) throws JMSException {
			if (args.length != 0) {
				return false;
			}
			client.quit();
			System.out.println("Exiting...");
			return true;
		}
	},
	BUY("buy [stock] [amount]") {
		@Override
		public boolean run(BrokerClient client, String[] args) throws JMSException {
			if (args.length != 2 || !Util.isInteger(args[1])) {
				return false;
			}
			client.buy(args[0], Integer.parseInt(args[1]));
			return true;
		}
	},
	SELL("sell [stock] [amount]") {
		@Override
		public boolean run(BrokerClient client, String[] args) throws JMSException {
			if (args.length != 2 || !Util.isInteger(args[1])) {
				return false;
			}
			client.sell(args[0], Integer.parseInt(args[1]));
			return true;
		}
	},
	WATCH("watch [stock]") {
		@Override
		public boolean run(BrokerClient client, String[] args) throws JMSException {
			if (args.length != 1) {
				return false;
			}
			if (client.isWatching(args[0])) {
				System.out.println("You are already watching that stock.");
				return true;
			}
			client.watch(args[0]);
			System.out.println("You are now watching \"" + args[0] + "\".");
			return true;
		}
	},
	UNWATCH("unwatch [stock]") {
		@Override
		public boolean run(BrokerClient client, String[] args) throws JMSException {
			if (args.length != 1) {
				return false;
			}
			System.out.println("You are no longer watching \"" + args[0] + "\".");
			client.unwatch(args[0]);
			return true;
		}
	},

	LIST("list") {
		@Override
		public boolean run(BrokerClient client, String[] args) throws JMSException {
			if (args.length != 0) {
				return false;
			}
			client.requestList();
			return true;
		}
	},

	INFO("info [stock]") {
		@Override
		public boolean run(BrokerClient client, String[] args) throws JMSException {
			if (args.length != 1) {
				return false;
			}
			client.info(args[0]);
			return true;
		}
	};

	private String usage;

	private Command(String usage) {
		this.usage = usage;
	}

	public static Command fromString(String command) {
		for (Command cmd : values()) {
			if (command.toUpperCase().equals(cmd.toString())) {
				return cmd;
			}
		}
		return null;
	}

	public static void runCommand(BrokerClient client, String command, String[] args) {
		Command cmd = fromString(command);
		if (cmd == null) {
			System.out.println("Invalid command! Commands: " + Arrays.toString(values()).replace("[", "").replace("]", "").toLowerCase());
			return;
		}
		try {
			if (!cmd.run(client, args)) {
				System.out.println("Correct usage: " + cmd.getUsage());
				return;
			}
		} catch (JMSException e) {
			System.out.println("An error occurred while executing this command!");
		}
	}

	public abstract boolean run(BrokerClient client, String[] args) throws JMSException;

	public String getUsage() {
		return usage;
	}

}
