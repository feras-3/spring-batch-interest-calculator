package com.example.pocdemo;

import org.springframework.batch.infrastructure.item.ItemProcessor;

public class CardItemProcessor implements ItemProcessor<Card, Card> {

    @Override
    public Card process(Card card) {
        double newBalance = card.getBalance() + (card.getBalance() * card.getInterestRate() / 100);
        newBalance = Math.round(newBalance * 100.0) / 100.0;
        card.setBalance(newBalance);
        return card;
    }
}
