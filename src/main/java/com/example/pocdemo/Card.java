package com.example.pocdemo;

public class Card {

    private String cardId;
    private String firstName;
    private String lastName;
    private double balance;
    private double interestRate;

    public Card() {
    }

    public Card(String cardId, String firstName, String lastName, double balance, double interestRate) {
        this.cardId = cardId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.balance = balance;
        this.interestRate = interestRate;
    }

    public String getCardId() {
        return cardId;
    }

    public void setCardId(String cardId) {
        this.cardId = cardId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }

    @Override
    public String toString() {
        return "Card{cardId='" + cardId + "', firstName='" + firstName + "', lastName='" + lastName +
                "', balance=" + balance + ", interestRate=" + interestRate + "}";
    }
}
