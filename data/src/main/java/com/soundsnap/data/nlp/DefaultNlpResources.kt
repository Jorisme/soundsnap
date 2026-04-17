package com.soundsnap.data.nlp

/**
 * Compiled-in lexicons used by [HeuristicContextAnalyzer]. Kept as constants
 * so that unit tests can construct the analyzer without needing Android
 * assets. The asset files under `assets/nlp/` carry identical content and
 * are preferred by the production loader; the constants act as a guaranteed
 * fallback.
 */
object DefaultNlpResources {

    /** ~120 common Dutch stopwords. */
    val STOPWORDS_NL: Set<String> = setOf(
        "de", "het", "een", "en", "of", "maar", "dus", "want", "omdat", "als",
        "dan", "ook", "nog", "wel", "niet", "geen", "heel", "erg", "zeer",
        "gewoon", "eigenlijk", "even", "toch", "al", "eens", "zo", "dat",
        "deze", "die", "dit", "hij", "zij", "wij", "jullie", "ze", "we", "ik",
        "jij", "jou", "u", "uw", "mijn", "jouw", "onze", "hun", "haar", "zijn",
        "ben", "bent", "is", "zijn", "was", "waren", "wordt", "word", "worden",
        "werd", "werden", "heb", "hebt", "heeft", "hebben", "had", "hadden",
        "gaan", "ga", "gaat", "ging", "gingen", "kan", "kunt", "kunnen", "kon",
        "konden", "moet", "moeten", "moest", "moesten", "mag", "mogen", "mocht",
        "mochten", "wil", "wilt", "willen", "wilde", "wilden", "zal", "zult",
        "zullen", "zou", "zouden", "in", "op", "aan", "bij", "met", "voor",
        "naar", "van", "tot", "uit", "om", "over", "onder", "tegen", "door",
        "tussen", "achter", "boven", "beneden", "na", "toen", "nu", "hier",
        "daar", "waar", "wat", "hoe", "waarom", "wie", "wanneer", "welke",
        "er", "te", "je", "me", "mij", "se", "zelf", "allemaal", "sommige",
        "andere", "elke", "ieder", "veel", "weinig", "meer", "minder", "paar",
    )

    /** ~130 common English stopwords. */
    val STOPWORDS_EN: Set<String> = setOf(
        "the", "a", "an", "and", "or", "but", "so", "because", "if", "then",
        "also", "still", "well", "not", "no", "very", "really", "just",
        "actually", "even", "though", "like", "too", "any", "all", "some",
        "this", "that", "these", "those", "he", "she", "we", "they", "them",
        "us", "i", "me", "my", "your", "our", "their", "his", "her", "its",
        "am", "is", "are", "was", "were", "be", "been", "being", "have",
        "has", "had", "do", "does", "did", "will", "would", "shall", "should",
        "can", "could", "may", "might", "must", "go", "goes", "went", "gone",
        "get", "got", "getting", "in", "on", "at", "by", "with", "for", "to",
        "of", "from", "up", "down", "out", "over", "under", "between",
        "after", "before", "now", "here", "there", "where", "what", "how",
        "why", "who", "when", "which", "about", "as", "into", "onto",
        "through", "while", "until", "than", "you", "me", "myself", "it",
        "its", "each", "every", "few", "more", "less", "many", "much",
        "other", "another", "such",
    )

    /** Dutch positive-sentiment lexicon (~60 terms). */
    val POS_NL: Set<String> = setOf(
        "goed", "geweldig", "fantastisch", "top", "super", "prachtig", "mooi",
        "leuk", "fijn", "blij", "gelukkig", "tevreden", "perfect", "heerlijk",
        "gezellig", "warm", "liefde", "lekker", "knap", "slim", "briljant",
        "lachen", "lach", "lol", "grappig", "vrolijk", "positief", "relaxed",
        "rustig", "kalm", "vredig", "beste", "winnen", "winnaar", "succes",
        "gelukt", "geslaagd", "awesome", "magisch", "wonder", "indrukwekkend",
        "fenomenaal", "uitstekend", "schitterend", "fris", "cool", "chill",
        "vrienden", "vriendschap", "feest", "party", "dansen", "zingen",
        "vieren", "plezier", "genieten", "geniet", "genoten", "vakantie",
        "zon", "zonnig", "bedankt", "dankjewel",
    )

    /** Dutch negative-sentiment lexicon (~60 terms). */
    val NEG_NL: Set<String> = setOf(
        "slecht", "vreselijk", "verschrikkelijk", "stom", "dom", "zwak",
        "saai", "vervelend", "irritant", "boos", "kwaad", "woedend", "gefrustreerd",
        "teleurgesteld", "bedroefd", "verdrietig", "triest", "depressief",
        "moe", "uitgeput", "ziek", "pijn", "zeer", "haat", "haten", "hekel",
        "walgelijk", "vies", "smerig", "koud", "kou", "donker", "angstig",
        "bang", "eng", "griezelig", "gevaarlijk", "dood", "verloren", "fout",
        "mislukt", "ramp", "klote", "kut", "shit", "kapot", "stuk", "gebroken",
        "rotzooi", "chaos", "huilen", "huil", "sorry", "jammer", "helaas",
        "slecht", "erger", "ergst", "slechter", "slechtste", "nee", "niemand",
        "niks", "verloren", "verlies",
    )

    /** English positive-sentiment lexicon (~60 terms). */
    val POS_EN: Set<String> = setOf(
        "good", "great", "awesome", "amazing", "beautiful", "nice", "fine",
        "happy", "glad", "joy", "joyful", "cheerful", "positive", "love",
        "loved", "lovely", "cool", "chill", "fantastic", "wonderful",
        "brilliant", "excellent", "outstanding", "superb", "perfect",
        "magical", "epic", "fresh", "bright", "sunny", "warm", "cozy",
        "fun", "funny", "laugh", "lol", "hilarious", "smile", "smiling",
        "friends", "friendship", "party", "celebrate", "celebrating",
        "dance", "dancing", "sing", "singing", "enjoy", "enjoyed", "enjoying",
        "vacation", "holiday", "win", "winner", "success", "successful",
        "best", "better", "thanks", "thank", "yes",
    )

    /** English negative-sentiment lexicon (~60 terms). */
    val NEG_EN: Set<String> = setOf(
        "bad", "terrible", "awful", "horrible", "worst", "worse",
        "boring", "disappointing", "disappointed", "sad", "unhappy",
        "depressed", "depressing", "angry", "mad", "furious", "frustrated",
        "annoyed", "annoying", "irritating", "stupid", "dumb", "weak",
        "hate", "hated", "hating", "dislike", "disgusting", "dirty", "nasty",
        "cold", "dark", "scared", "scary", "afraid", "dangerous", "dead",
        "lost", "wrong", "failed", "failure", "disaster", "broken", "damn",
        "shit", "fuck", "ugly", "sick", "ill", "pain", "painful", "hurt",
        "hurting", "crying", "cry", "sorry", "regret", "tragic", "tragedy",
        "nothing", "nobody", "never", "no",
    )

    /**
     * Compact topic keyword map (lowercase). A document gets a topic if any
     * of its non-stopword tokens matches one of the topic's keywords.
     */
    val TOPIC_KEYWORDS: Map<String, Set<String>> = mapOf(
        "food" to setOf(
            "pizza", "burger", "sandwich", "pasta", "sushi", "taco",
            "food", "eten", "ontbijt", "lunch", "dinner", "diner",
            "breakfast", "meal", "restaurant", "cook", "cooking", "koken",
            "gekookt", "proeven", "smaak", "honger", "hungry",
        ),
        "drinks" to setOf(
            "beer", "bier", "wine", "wijn", "cocktail", "whisky", "whiskey",
            "vodka", "rum", "drink", "drinks", "drinken", "pint", "glass",
            "champagne", "prosecco", "coffee", "koffie", "tea", "thee",
            "water", "soda",
        ),
        "sports" to setOf(
            "football", "voetbal", "soccer", "basketball", "tennis",
            "running", "run", "gym", "workout", "training", "match",
            "wedstrijd", "team", "coach", "score", "goal", "hockey",
            "cycling", "fietsen", "zwemmen", "swim", "swimming",
        ),
        "party" to setOf(
            "party", "feest", "club", "dance", "dancing", "dansen",
            "music", "muziek", "dj", "festival", "concert", "bar",
            "celebrating", "vieren", "drunk", "dronken",
        ),
        "relationships" to setOf(
            "love", "liefde", "boyfriend", "girlfriend", "vriendje",
            "vriendinnetje", "relationship", "relatie", "date", "dating",
            "marry", "married", "trouwen", "getrouwd", "wedding", "bruiloft",
            "crush", "kiss", "kus", "hug", "knuffel",
        ),
        "work" to setOf(
            "work", "werk", "werken", "job", "baan", "office", "kantoor",
            "meeting", "vergadering", "boss", "baas", "colleague", "collega",
            "project", "deadline", "email", "client", "klant",
        ),
        "travel" to setOf(
            "travel", "reizen", "trip", "reis", "vacation", "vakantie",
            "flight", "vlucht", "airport", "vliegveld", "hotel", "beach",
            "strand", "mountain", "berg", "city", "stad", "tourist",
            "toerist",
        ),
        "weather" to setOf(
            "sun", "zon", "sunny", "zonnig", "rain", "regen", "cloudy",
            "bewolkt", "snow", "sneeuw", "hot", "heet", "cold", "koud",
            "wind", "storm", "weather", "weer",
        ),
    )

    /** Small Dutch place list for crude PLACE entity detection. */
    val PLACES_NL: Set<String> = setOf(
        "Amsterdam", "Rotterdam", "Den Haag", "Utrecht", "Eindhoven",
        "Groningen", "Tilburg", "Almere", "Breda", "Nijmegen", "Enschede",
        "Haarlem", "Arnhem", "Zaanstad", "Amersfoort", "Apeldoorn",
        "Maastricht", "Leiden", "Dordrecht", "Zoetermeer", "Zwolle",
        "Nederland", "Holland", "België", "Duitsland", "Frankrijk",
    )

    /** Small English place list for crude PLACE entity detection. */
    val PLACES_EN: Set<String> = setOf(
        "London", "Paris", "Berlin", "Madrid", "Rome", "Barcelona",
        "Lisbon", "Vienna", "Prague", "Dublin", "Edinburgh", "Manchester",
        "NewYork", "LosAngeles", "Chicago", "Boston", "Miami",
        "SanFrancisco", "Seattle", "Tokyo", "Beijing", "Shanghai",
        "USA", "UK", "Europe", "Asia", "Africa",
    )
}
