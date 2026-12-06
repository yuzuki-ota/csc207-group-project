# WordDeck

WordDeck is a Java Swing app for learning English vocabulary. A reader can look up a word, save the meaning that fits the passage, and review it later. Cards and review ratings are stored in one local JSON file so the deck can be reopened and studied offline.

## MVP and user stories

| Lead | User story | Use case |
| --- | --- | --- |
| Yuzuki Ota | As a reader, I want to save the meaning of a word as it is used in my reading so I can recall it later. | Look up and save a word |
| Pranav | As a learner, I want to practise words I struggled with first so I can use my study time on them. | Review saved words |

Both tabs use the same deck file. Each tab has its own controller, interactor, and presenter.

## Use cases

### 1. Look up and save a word

**Primary actor** — Reader. **Precondition** — A deck is open, possibly empty. **Trigger** — The reader requests a lookup. **Success outcome** — The selected meaning is available as a card after the app restarts.

1. The reader enters an English word.
2. The app displays the dictionary's definitions and the part of speech for each one.
3. The reader chooses a definition and saves it.
4. The app adds the card to the deck and shows that it was saved.

**Extensions**

- **2a.** An empty search, an unknown word, or a failed connection produces a message and the reader can try again.
- **3a.** If that word, part of speech, and meaning are already saved, the app shows the existing card. A different meaning can be saved separately.
- **4a.** If storage fails, the app keeps the selection available for retry.

### 2. Review saved words

**Primary actor** — Learner. **Precondition** — The deck contains a card. **Trigger** — The learner starts a review. **Success outcome** — The learner sees the session totals, and their saved ratings determine the next review order.

1. The app shows one word at a time, starting with cards last marked *Again*. Cards in the same group keep their original deck order.
2. The learner recalls the meaning, reveals the definition, and chooses *Got it* or *Again*.
3. The app saves the rating and moves to the next card. Each card appears once per session.
4. After the last card, the app shows how many cards received each rating.

**Extensions**

- **1a.** If the deck is empty, the app prompts the learner to add a word first.
- **3a.** If a rating cannot be saved, the app stays on the card and allows a retry. The total changes only after a successful save.
- **4a.** If the learner ends early, the app shows totals for the cards already rated.

## Entities

| Entity | Instance variables | Methods |
| --- | --- | --- |
| `Flashcard` | `word`, `partOfSpeech`, `definition`, `lastRating` (New, Again, or Got it) | `matchesMeaning(other)` compares the word, part of speech, and definition. `recordRating(rating)` updates the last rating. |
| `Deck` | `cards`, in the order added | `addCard(card)` checks for a duplicate before adding. `reviewIterator()` starts a new traversal in review order. |
| `ReviewCardIterator` | `again`, `remaining` | `hasNext()` checks for another card. `next()` takes the next card from the *Again* group first. Each group keeps its original deck order. |
| `ReviewSession` | `cards` (the iterator), `currentCard`, `finished`, `gotItCount`, `againCount` | `currentCard()` returns the displayed card. After the rating is saved, `advance(rating)` counts it and moves to the next card. |

## API usage

The lookup uses the [Free Dictionary API](https://dictionaryapi.dev/). A GET request for the word returns definitions grouped by part of speech. WordDeck sends the request with OkHttp and reads the definitions with `org.json`. A [lookup for *hello*](https://api.dictionaryapi.dev/api/v2/entries/en/hello) from the Java app returned seven definitions across three parts of speech. Reviewing saved cards works offline.

## Run WordDeck

Open `pom.xml` as a Maven project and run `app.Main`. In **Look up**, enter a word, select one of its definitions, and click **Save selected meaning**. Save a second word, then restart the app from the same folder. In **Review**, reveal each definition, mark the first word **Got it** and the second **Again**, then start another review. The second word should appear first.

Run `mvn test` for the automated tests.

## Deck file

The deck is saved as `deck.json` in the folder the app is run from. Cards are kept in the order they were added, and `lastRating` is `New`, `Again`, or `Got it`.

```json
{
  "cards": [
    {
      "word": "hello",
      "partOfSpeech": "interjection",
      "definition": "A greeting said when meeting someone.",
      "lastRating": "New"
    }
  ]
}
```

## Design

The packages follow the Clean Architecture layers, from `entity` and `use_case` in the centre to `interface_adapter`, and then `view` and `data_access` on the outside. `app.Main` connects them. The [lookup and save diagrams](docs/lookup-design.md) and [review diagrams](docs/review-design.md) show the classes and a walkthrough for each use case.

## Code style

We check the code with the course's Checkstyle configuration, `mystyle.xml`. Run `mvn checkstyle:check` to list the warnings, or select `mystyle.xml` as the configuration in the CheckStyle-IDEA plugin.
