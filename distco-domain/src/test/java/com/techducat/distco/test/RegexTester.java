package com.techducat.distco.test;

public class RegexTester {

	public static void main(String[] args) {
		System.out.println("Matched? = " +  "AB1-0001".matches("[A-Z]{2}[0-9]-[0-9]{4}"));
		
		String[] t = "AB1-0001".split("-");
		
		System.out.println("Tokens=" + t[0] + " " + t[1]);
	}

}
