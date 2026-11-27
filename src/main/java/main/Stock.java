package main;

import java.io.Serializable;

public class Stock implements Serializable {

	private static final long serialVersionUID = -9047882098629606985L;

	private String name;
	private Integer amount;
	private Integer availableAmount;
	private Double price;

	public Stock(Stock stock) {
		this(stock.name, stock.amount, stock.price);
	}

	public Stock(String name, Integer amount, Double price) {
		this.name = name;
		this.amount = amount;
		this.availableAmount = amount;
		this.price = price;
	}

	public String getName() {
		return name;
	}

	public Integer getAmount() {
		return amount;
	}

	public Integer getAvailableAmount() {
		return availableAmount;
	}

	public Double getPrice() {
		return price;
	}

	public void decreaseAvailableAmount(int amount) {
		availableAmount -= amount;
	}

	public void increaseAvailableAmount(int amount) {
		availableAmount += amount;
	}

	public boolean isAvailable() {
		return availableAmount < amount;
	}

	@Override
	public String toString() {
		return String.format("%s: %.2f (%d/%d)", name, price, availableAmount, amount);
	}

}
