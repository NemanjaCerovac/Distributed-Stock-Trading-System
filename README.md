# Distributed Stock Trading System

A university project developed at TU Berlin, simulating a distributed stock trading system using Java, Jakarta JMS, and Apache ActiveMQ.

Clients communicate asynchronously with the server through message queues to register, view stocks, and buy or sell shares. Stock updates are distributed to subscribed clients using publish/subscribe topics.


## How to Run

1. Start an Apache ActiveMQ Classic broker on `tcp://localhost:61616`
2. Open the project in IntelliJ IDEA as a Maven project and use JDK 17+
3. Run `main.server.Main` to start the stock-trading server
4. Run `main.client.Main` in one or more additional processes, enter a unique client name when prompted
5. Try commands such as `list`, `info CAR`, `watch CAR`, `buy CAR 1`, `sell CAR 1`, and `quit`

Optional: `main.Exercise8` demonstrates multiple clients attempting to buy a stock at a similar time.

Originally developed on TU Berlin's GitLab.
