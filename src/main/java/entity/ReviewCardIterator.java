package entity;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

/** Visits each card once in the order set when a review starts. */
final class ReviewCardIterator implements Iterator<Flashcard> {
    private final Deque<Flashcard> again = new ArrayDeque<>();
    private final Deque<Flashcard> remaining = new ArrayDeque<>();

    ReviewCardIterator(Iterable<Flashcard> cards) {
        for (Flashcard card : cards) {
            if (Flashcard.AGAIN.equals(card.getLastRating())) {
                again.addLast(card);
            }
            else {
                remaining.addLast(card);
            }
        }
    }

    @Override
    public boolean hasNext() {
        return !again.isEmpty() || !remaining.isEmpty();
    }

    @Override
    public Flashcard next() {
        Flashcard nextCard = again.pollFirst();
        if (nextCard == null) {
            nextCard = remaining.removeFirst();
        }
        return nextCard;
    }
}
