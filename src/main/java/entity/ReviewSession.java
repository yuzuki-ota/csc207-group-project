package entity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ReviewSession {
    private final Iterator<Flashcard> cards;
    private Flashcard currentCard;
    private boolean finished;
    private int gotItCount;
    private int againCount;

    public ReviewSession(List<Flashcard> orderedCards) {
        this(new ArrayList<>(orderedCards).iterator());
    }

    private ReviewSession(Iterator<Flashcard> cards) {
        this.cards = cards;
        moveToNextCard();
    }

    /**
     * Starts a session in the deck's current review order.
     *
     * @param deck the deck to practise
     * @return a session with its own position in the deck
     */
    public static ReviewSession fromDeck(Deck deck) {
        return new ReviewSession(deck.reviewIterator());
    }

    /**
     * Gets the next card waiting for a rating.
     *
     * @return the current card, or null when the session is finished
     */
    public Flashcard currentCard() {
        return currentCard;
    }

    /**
     * Counts the rating and advances to the next card in this session.
     *
     * @param rating Again or Got it
     * @throws IllegalStateException if the session has finished
     * @throws IllegalArgumentException if the rating is not a review choice
     */
    public void advance(String rating) {
        if (isFinished()) {
            throw new IllegalStateException("The review session has finished.");
        }
        if (Flashcard.AGAIN.equals(rating)) {
            againCount++;
        }
        else if (Flashcard.GOT_IT.equals(rating)) {
            gotItCount++;
        }
        else {
            throw new IllegalArgumentException("Choose Again or Got it.");
        }
        moveToNextCard();
    }

    public boolean isFinished() {
        return finished;
    }

    public int getGotItCount() {
        return gotItCount;
    }

    public int getAgainCount() {
        return againCount;
    }

    private void moveToNextCard() {
        finished = !cards.hasNext();
        if (finished) {
            currentCard = null;
        }
        else {
            currentCard = cards.next();
        }
    }
}
