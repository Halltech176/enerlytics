package com.enerlytics.userservice;

/** Runs with the test classpath so local development can use in-memory H2. */
public class LocalUserServiceApplication {
	public static void main(String[] args) {
		UserServiceApplication.main(args);
	}
}
