package main;

public class SharedConstants {

	public static final String URL = "tcp://localhost:61616";

	public static final String USERNAME_PLACEHOLDER = "%username%";

	public static final String REGISTRATION = "registration queue";
	public static final String INPUT = "input queue of " + USERNAME_PLACEHOLDER;
	public static final String OUTPUT = "output queue of " + USERNAME_PLACEHOLDER;

}
