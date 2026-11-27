package main.server;

import java.util.ArrayList;
import java.util.List;

import jakarta.jms.MessageConsumer;
import jakarta.jms.MessageProducer;
import jakarta.jms.Queue;

public class ClientState {

	private Queue input;
	private MessageConsumer consumer;
	private Queue output;
	private MessageProducer producer;
	private Double balance;
	private List<String> inventory;

	public ClientState(Queue input, MessageConsumer consumer, Queue output, MessageProducer producer) {
		this.input = input;
		this.consumer = consumer;
		this.output = output;
		this.producer = producer;
		this.balance = 1000d;
		this.inventory = new ArrayList<>();
	}

	public Queue getInput() {
		return input;
	}

	public MessageConsumer getConsumer() {
		return consumer;
	}

	public Queue getOutput() {
		return output;
	}

	public MessageProducer getProducer() {
		return producer;
	}

	public Double getBalance() {
		return balance;
	}

	public void decreaseBalance(double amount) {
		balance -= amount;
	}

	public void increaseBalance(double amount) {
		balance += amount;
	}

	public int getOwnedStockCount(String stockName) {
		return (int) inventory.stream().filter(x -> x.equals(stockName)).count();
	}

	public boolean ownsStock(String stockName) {
		return getOwnedStockCount(stockName) != 0;
	}

	public void addStock(String stockName, int amount) {
		for (int i = 0; i < amount; i++) {
			inventory.add(stockName);
		}
	}

	public void removeStock(String stockName, int amount) {
		for (int i = 0; i < amount; i++) {
			inventory.remove(stockName);
		}
	}

}
