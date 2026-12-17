package com.hebrewstudy.app.data

import com.hebrewstudy.app.R

/**
 * A single vocabulary item.
 *
 * @property emoji icon shown in picture prompts (rendered large as the "picture")
 * @property category grouping used by lessons
 */
data class Word(
    val id: Int,
    val he: String,
    val translit: String,
    val en: String,
    val emoji: String,
    val category: Category,
    val ru: String? = null,
    val extra: String? = null
) {
    /** Translation in the given UI language (falls back to English). */
    fun translation(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> en
        AppLanguage.RU -> ru ?: en
    }
}

enum class Category(val en: String, val ru: String, val he: String, val icon: String) {
    GREETINGS("Greetings", "Приветствия", "ברירות", "👋"),
    PRONOUNS("Pronouns", "Местоимения", "כינויים", "🧍"),
    FOOD("Food", "Еда", "אוכל", "🍎"),
    DRINKS("Drinks", "Напитки", "משקאות", "🥤"),
    ANIMALS("Animals", "Животные", "חיות", "🐶"),
    NATURE("Nature", "Природа", "טבע", "🌳"),
    BODY("Body", "Тело", "גוף", "🫀"),
    CLOTHES("Clothes", "Одежда", "ביגוד", "👕"),
    HOUSE("House", "Дом", "בית", "🏠"),
    CITY("City", "Город", "עיר", "🏙️"),
    TRAVEL("Travel", "Путешествия", "נסיעות", "✈️"),
    VERBS("Verbs", "Глаголы", "פיעלים", "🏃"),
    ADJECTIVES("Adjectives", "Прилагательные", "תארים", "🌈"),
    TIME("Time", "Время", "זמן", "🕐"),
    NATURE_WEATHER("Weather", "Погода", "מזג אוויר", "☀️"),
    EMOTIONS("Emotions", "Эмоции", "רגשות", "😊"),
    PHRASES("Phrases", "Фразы", "ביטויים", "💬"),
    NUMBERS("Numbers", "Числа", "מספרים", "🔢"),
    COLORS("Colors", "Цвета", "צבעים", "🎨"),
    QUESTIONS("Questions", "Вопросы", "שאלות", "❓");

    fun name(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> en
        AppLanguage.RU -> ru
    }
}

object Vocabulary {

    private var idCounter = 0
    private fun w(he: String, translit: String, en: String, emoji: String, cat: Category, extra: String? = null) =
        Word(++idCounter, he, translit, en, emoji, cat, ru = RussianTranslations[en], extra = extra)

    val all: List<Word> = buildList {
        // ---------- GREETINGS ----------
        val g = Category.GREETINGS
        add(w("שָׁלוֹם", "shalom", "hello / peace", "🕊️", g))
        add(w("בבוקר טוב", "boker tov", "good morning", "🌅", g))
        add(w("צהריים טובים", "tzhoraim tovim", "good afternoon", "🌞", g))
        add(w("ערב טוב", "erev tov", "good evening", "🌆", g))
        add(w("לילה טוב", "laila tov", "good night", "🌙", g))
        add(w("תודה", "toda", "thank you", "🙏", g))
        add(w("בבקשה", "bevakasha", "please / you're welcome", "🎩", g))
        add(w("סליחה", "slicha", "sorry / excuse me", "😅", g))
        add(w("להתראות", "lehitraot", "goodbye", "👋", g, "גם לילה טוב"))
        add(w("נעים מאוד", "naim me'od", "nice to meet you", "🤝", g))
        add(w("מה נשמע?", "ma nishma?", "how are you?", "🤔", g))
        add(w("טוב, תודה", "tov, toda", "good, thanks", "😄", g))
        add(w("בּוֹא", "bo", "come (m)", "🫵", g, "בואי BOI (f)"))
        add(w("צא", "tze", "go out (m)", "🚪", g))
        add(w("בְּרִיאוּת", "briut", "bless you / cheers", "🥂", g))
        add(w("לחיים", "l'chaim", "to life! (cheers)", "🍷", g))
        add(w("יום הולדת שמח", "yom huledet same'ach", "happy birthday", "🎂", g))
        add(w("חג שמח", "chag same'ach", "happy holiday", "🎉", g))
        add(w("מזל טוב", "mazal tov", "congratulations", "🎊", g))

        // ---------- PRONOUNS ----------
        val p = Category.PRONOUNS
        add(w("אֲנִי", "ani", "I", "🙋", p))
        add(w("אַתָּה", "ata", "you (m)", "👨", p))
        add(w("אַתְּ", "at", "you (f)", "👩", p))
        add(w("הוּא", "hu", "he", "👦", p))
        add(w("הִיא", "hi", "she", "👧", p))
        add(w("אֲנַחְנוּ", "anachnu", "we", "👨‍👩‍👧‍👦", p))
        add(w("אַתֶּם", "atem", "you (pl m)", "👬", p))
        add(w("אַתֶּן", "aten", "you (pl f)", "👭", p))
        add(w("הֵם", "hem", "they (m)", "👥", p))
        add(w("הֵן", "hen", "they (f)", "👯‍♀️", p))
        add(w("זֶה", "ze", "this", "👉", p))
        add(w("הוּא זה", "hu ze", "that is", "☝️", p))
        add(w("מי", "mi", "who?", "🙍", p))
        add(w("כֵּן", "ken", "yes", "✅", p))
        add(w("לא", "lo'", "no", "❌", p))
        add(w("אין", "ein", "there is no", "🚫", p))
        add(w("יש", "yesh", "there is", "📍", p))

        // ---------- FOOD ----------
        val f = Category.FOOD
        add(w("לֶחֶם", "lechem", "bread", "🍞", f))
        add(w("חָלוָה", "chalav", "milk", "🥛", f))
        add(w("ביצה", "beiza", "egg", "🥚", f))
        add(w("גבינה", "gvina", "cheese", "🧀", f))
        add(w("בָּשָׂר", "basar", "meat", "🥩", f))
        add(w("דג", "dag", "fish", "🐟", f))
        add(w("עוף", "oof", "chicken", "🍗", f))
        add(w("אורז", "orez", "rice", "🍚", f))
        add(w("פסטה", "pasta", "pasta", "🍝", f))
        add(w("פִּיצָה", "pizza", "pizza", "🍕", f))
        add(w("סלט", "salat", "salad", "🥗", f))
        add(w("סוּבּוֹס", "souvlaki", "souvlaki / skewer", "🍢", f, "שווארמה shavarma"))
        add(w("שווארמה", "shavarma", "shawarma", "🌯", f))
        add(w("המבורגר", "hamburger", "hamburger", "🍔", f))
        add(w("תפוח אדמה", "tapuach adama", "potato", "🥔", f))
        add(w("עגבנייה", "agavania", "tomato", "🍅", f))
        add(w("מלפון", "melafefon", "cucumber", "🥒", f))
        add(w("בצל", "betzel", "onion", "🧅", f))
        add(w("גזר", "gezer", "carrot", "🥕", f))
        add(w("אבטיח", "avatiach", "watermelon", "🍉", f))
        add(w("תפוח", "tapuach", "apple", "🍎", f))
        add(w("בננה", "banana", "banana", "🍌", f))
        add(w("תפוז", "tapoz", "orange", "🍊", f))
        add(w("ענבים", "anavim", "grapes", "🍇", f))
        add(w("לימון", "limon", "lemon", "🍋", f))
        add(w("אגס", "egis", "pear", "🍐", f))
        add(w("אבוקדו", "avocado", "avocado", "🥑", f))
        add(w("שום", "shum", "garlic", "🧄", f))
        add(w("חמאה", "chem'a", "butter", "🧈", f))
        add(w("שוקולד", "shokolad", "chocolate", "🍫", f))
        add(w("עוגה", "uga", "cake", "🍰", f))
        add(w("גלידה", "glida", "ice cream", "🍦", f))
        add(w("דבש", "dvash", "honey", "🍯", f))
        add(w("ריבה", "riva", "jam", "🫙", f))
        add(w("קמח", "kame'ach", "flour", "🌾", f))
        add(w("מלח", "melach", "salt", "🧂", f))
        add(w("סוכר", "sukar", "sugar", "🍬", f))
        add(w("אפונה", "apuna", "peas", "🫛", f))
        add(w("בוטנים", "botanim", "peanuts", "🥜", f))
        add(w("אגוזים", "aguzim", "nuts", "🥜", f))
        add(w("שקדים", "shkedim", "almonds", "🌰", f))
        add(w("תמרים", "temarim", "dates", "🌴", f))
        add(w("זיתים", "zeitim", "olives", "🫒", f))
        add(w("שמן זית", "shemen zait", "olive oil", "🫒", f))
        add(w("קורנפלקס", "kornflaks", "corn flakes", "🥣", f))
        add(w("סלמון", "salmon", "salmon", "🐟", f))
        add(w("טונה", "tuna", "tuna", "🐠", f))

        // ---------- DRINKS ----------
        val d = Category.DRINKS
        add(w("מַיִם", "mayim", "water", "💧", d))
        add(w("קפה", "kafa", "coffee", "☕", d))
        add(w("תה", "tea", "tea", "🍵", d, "תי/תה"))
        add(w("מיץ", "mi'utz", "juice", "🧃", d))
        add(w("מיץ תפוזים", "mi'utz tapuzim", "orange juice", "🍊", d))
        add(w("קולה", "cola", "cola", "🥤", d))
        add(w("חלב", "chalav", "milk", "🥛", d))
        add(w("משקה אנרגיה", "misheka energia", "energy drink", "⚡", d))
        add(w("קוקטייל", "koktail", "cocktail", "🍹", d))
        add(w("יין", "yayin", "wine", "🍷", d))
        add(w("בירה", "bira", "beer", "🍺", d))
        add(w("משקה חם", "misheach cham", "hot drink", "🍵", d))
        add(w("קרח", "are'ach", "ice", "🧊", d))

        // ---------- ANIMALS ----------
        val a = Category.ANIMALS
        add(w("כלב", "kelev", "dog", "🐶", a))
        add(w("חתול", "chatul", "cat", "🐱", a))
        add(w("ציפור", "tzipor", "bird", "🐦", a))
        add(w("סוס", "sus", "horse", "🐴", a))
        add(w("פרה", "para", "cow", "🐄", a))
        add(w("שור", "shor", "ox / bull", "🐂", a))
        add(w("כבשה", "kevsa", "sheep", "🐑", a))
        add(w("עז", "ez", "goat", "🐐", a))
        add(w("חזיר", "chazir", "pig", "🐷", a))
        add(w("ארנב", "arnev", "rabbit", "🐰", a))
        add(w("עכבר", "achbar", "mouse", "🐭", a))
        add(w("אריה", "arya", "lion", "🦁", a))
        add(w("פיל", "pil", "elephant", "🐘", a))
        add(w("קוף", "kof", "monkey", "🐵", a))
        add(w("דב", "dav", "bear", "🐻", a))
        add(w("זאב", "zee'ev", "wolf", "🐺", a))
        add(w("שועל", "so'el", "fox", "🦊", a))
        add(w("אנפה", "anafa", "bee", "🐝", a, "דבורה devora"))
        add(w("דבורה", "devora", "bee (f)", "🐝", a))
        add(w("פרפר", "parpar", "butterfly", "🦋", a))
        add(w("תנין", "tanin", "crocodile", "🐊", a))
        add(w("צב", "tzav", "turtle", "🐢", a))
        add(w("צפרדע", "tzfrdea", "frog", "🐸", a))
        add(w("נחש", "nachash", "snake", "🐍", a))
        add(w("דג זהב", "dag zahav", "goldfish", "🐠", a))
        add(w("כריש", "karsh", "shark", "🦈", a))
        add(w("דולפין", "dolfin", "dolphin", "🐬", a))
        add(w("לווייתן", "lviatan", "whale", "🐋", a))
        add(w("גמל", "gamal", "camel", "🐫", a))
        add(w("פינגווין", "pingvin", "penguin", "🐧", a))

        // ---------- NATURE ----------
        val n = Category.NATURE
        add(w("שֶׁמֶשׁ", "shemesh", "sun", "☀️", n))
        add(w("ירח", "yare'ach", "moon", "🌙", n))
        add(w("כוכב", "kochev", "star", "⭐", n))
        add(w("עץ", "eitz", "tree", "🌳", n))
        add(w("פרח", "perach", "flower", "🌸", n))
        add(w("ורד", "vared", "rose", "🌹", n))
        add(w("הר", "har", "mountain", "⛰️", n))
        add(w("הר געש", "har ga'esh", "volcano", "🌋", n))
        add(w("ים", "yam", "sea", "🌊", n))
        add(w("נהר", "nahar", "river", "🏞️", n))
        add(w("אגם", "agam", "lake", "🏞️", n))
        add(w("מדבר", "midbar", "desert", "🏜️", n))
        add(w("יער", "ya'ar", "forest", "🌲", n))
        add(w("אדמה", "adama", "earth / soil", "🌍", n))
        add(w("סלע", "selev", "rock", "🪨", n))
        add(w("חול", "chol", "sand", "🏖️", n))
        add(w("גשם", "geshem", "rain", "🌧️", n))
        add(w("שלג", "sheleg", "snow", "❄️", n))
        add(w("רוח", "ru'ach", "wind", "💨", n))
        add(w("ענן", "anan", "cloud", "☁️", n))
        add(w("ברק", "barek", "lightning", "⚡", n))
        add(w("קשת בענן", "keset ba'anán", "rainbow", "🌈", n))
        add(w("בוקר", "boker", "morning", "🌅", n))
        add(w("ערב", "erev", "evening", "🌆", n))
        add(w("לילה", "laila", "night", "🌃", n))

        // ---------- BODY ----------
        val b = Category.BODY
        add(w("ראש", "rosh", "head", "🗣️", b))
        add(w("עין", "ayin", "eye", "👁️", b, "עיניים einayim = eyes"))
        add(w("אוזן", "ozen", "ear", "👂", b))
        add(w("אף", "af", "nose", "👃", b))
        add(w("פה", "pe", "mouth", "👄", b))
        add(w("שן", "shen", "tooth", "🦷", b))
        add(w("לשון", "lashon", "tongue / language", "👅", b))
        add(w("צוואר", "tzavar", "neck", "🦒", b))
        add(w("יד", "yad", "hand / arm", "✋", b))
        add(w("אצבע", "etzeva", "finger", "☝️", b))
        add(w("רגל", "regel", "leg / foot", "🦶", b))
        add(w("ברך", "vorech", "knee", "🦵", b))
        add(w("לב", "lev", "heart", "❤️", b))
        add(w("בטן", "beten", "belly", "🫃", b))
        add(w("גב", "gav", "back", "🔙", b))
        add(w("שיער", "seear", "hair", "💇", b))
        add(w("פנים", "panim", "face", "🙂", b))
        add(w("עור", "or", "skin", "🧴", b))
        add(w("אצבע רגל", "etzevregel", "toe", "🦶", b))

        // ---------- CLOTHES ----------
        val cl = Category.CLOTHES
        add(w("חולצה", "choltza", "shirt", "👕", cl))
        add(w("מכנסיים", "michnasaim", "pants", "👖", cl))
        add(w("שמלה", "simla", "dress", "👗", cl))
        add(w("מעיל", "ma'il", "coat", "🧥", cl))
        add(w("נעליים", "na'alayim", "shoes", "👟", cl))
        add(w("גרביים", "grbayim", "socks", "🧦", cl))
        add(w("כובע", "kova", "hat", "🎩", cl))
        add(w("צעיף", "tza'if", "scarf", "🧣", cl))
        add(w("כפפות", "tofafot", "gloves", "🧤", cl))
        add(w("משקפיים", "mishcafaim", "glasses", "👓", cl))
        add(w("שעון", "sha'on", "watch / clock", "⌚", cl))
        add(w("תכשיט", "tachshit", "jewelry", "💍", cl))
        add(w("תיק", "tik", "bag", "👜", cl))
        add(w("מגפיים", "magfaim", "boots", "👢", cl))
        add(w("בגד ים", "beged yam", "swimsuit", "🩱", cl))
        add(w("מטרייה", "matria", "umbrella", "☂️", cl))

        // ---------- HOUSE ----------
        val h = Category.HOUSE
        add(w("בַּיִת", "bayit", "house", "🏠", h))
        add(w("חדר", "chader", "room", "🛏️", h))
        add(w("מטבח", "matbe'ach", "kitchen", "🍳", h))
        add(w("חדר אמבטיה", "chader ambatia", "bathroom", "🛁", h))
        add(w("דלת", "delet", "door", "🚪", h))
        add(w("חלון", "chalon", "window", "🪟", h))
        add(w("שולחן", "shulchan", "table", "🪑", h, "כיסא kisá = chair"))
        add(w("כיסא", "kisa", "chair", "🪑", h))
        add(w("מיטה", "mita", "bed", "🛏️", h))
        add(w("ארון", "aron", "cupboard / wardrobe", "🗄️", h))
        add(w("מקרר", "makurar", "fridge", "🧊", h, "מקרר makarer"))
        add(w("טלוויזיה", "televizia", "TV", "📺", h))
        add(w("מנורה", "menora", "lamp", "💡", h))
        add(w("מפתח", "mafte'ach", "key", "🔑", h))
        add(w("טלפון", "telefon", "phone", "📱", h))
        add(w("מחשב", "machashev", "computer", "💻", h))
        add(w("ספר", "sefer", "book", "📖", h))
        add(w("עט", "et", "pen", "🖊️", h))
        add(w("ארגז", "argez", "box", "📦", h))
        add(w("מראה", "miraea", "mirror", "🪞", h))
        add(w("שטיח", "satch", "carpet", "🧶", h))
        add(w("כורסה", "chorse", "armchair", "🛋️", h))

        // ---------- CITY ----------
        val ci = Category.CITY
        add(w("עיר", "ir", "city", "🏙️", ci))
        add(w("רחוב", "rachov", "street", "🛣️", ci))
        add(w("חנות", "chanuta", "store", "🏪", ci))
        add(w("שוק", "shuk", "market", "🧺", ci, "שוק חיפה Carmel market"))
        add(w("בנק", "bank", "bank", "🏦", ci))
        add(w("בית ספר", "beut sefer", "school", "🏫", ci))
        add(w("מסעדה", "mis'eda", "restaurant", "🍽️", ci))
        add(w("בית חולים", "beach cholim", "hospital", "🏥", ci))
        add(w("משטרה", "mishtara", "police", "👮", ci))
        add(w("כיבוי אש", "chibui esh", "fire station", "🚒", ci, "שריפה = fire"))
        add(w("דואר", "do'ar", "post office", "📮", ci))
        add(w("ספרייה", "sifria", "library", "📚", ci))
        add(w("גן ילדים", "gan yeladim", "kindergarten", "🧸", ci))
        add(w("אוניברסיטה", "universita", "university", "🎓", ci))
        add(w("כנסייה", "knisia", "church", "⛪", ci))
        add(w("מסגד", "masgid", "mosque", "🕌", ci))
        add(w("בית כנסת", "beut kneset", "synagogue", "🕍", ci))
        add(w("פארק", "park", "park", "🌳", ci))
        add(w("תחנה", "tachana", "station", "🚉", ci))
        add(w("מעון", "ma'an", "bus stop", "🚏", ci))
        add(w("מלון", "malon", "hotel", "🏨", ci))
        add(w("שדה תעופה", "sade te'ufa", "airport", "🛫", ci))

        // ---------- TRAVEL ----------
        val tr = Category.TRAVEL
        add(w("מטוס", "matos", "plane", "✈️", tr))
        add(w("רכבת", "rakevet", "train", "🚆", tr))
        add(w("אוטובוס", "otobus", "bus", "🚌", tr))
        add(w("מכונית", "machonit", "car", "🚗", tr))
        add(w("אופניים", "ofanaim", "bicycle", "🚲", tr))
        add(w("מונית", "monit", "taxi", "🚕", tr))
        add(w("מסילה", "masila", "track / railway", "🛤️", tr))
        add(w("כרטיס", "kartis", "ticket", "🎫", tr))
        add(w("מזוודה", "mezuda", "suitcase", "🧳", tr))
        add(w("דרכון", "darkon", "passport", "🛂", tr))
        add(w("מפה", "mapa", "map", "🗺️", tr))
        add(w("מצלמה", "matzlema", "camera", "📷", tr))
        add(w("חוף", "chof", "beach", "🏖️", tr))
        add(w("ים המלח", "yam hamelach", "Dead Sea", "🧂", tr))

        // ---------- VERBS ----------
        val v = Category.VERBS
        add(w("לאכול", "le'echol", "to eat", "🍽️", v))
        add(w("לשתות", "lishtot", "to drink", "🥤", v))
        add(w("ללכת", "le'elech", "to go", "🚶", v))
        add(w("לבוא", "le'bo", "to come", "🚪", v))
        add(w("לראות", "lir'ot", "to see", "👀", v))
        add(w("לשמוע", "lishmo'a", "to hear", "👂", v))
        add(w("לדבר", "ledaber", "to speak", "🗣️", v))
        add(w("לשאול", "lish'ol", "to ask", "❓", v))
        add(w("לענות", "la'not", "to answer", "💬", v))
        add(w("ללמוד", "lilmod", "to study", "📚", v))
        add(w("לכתוב", "lichtov", "to write", "✍️", v))
        add(w("לקרוא", "likrot", "to read", "📖", v))
        add(w("לשחק", "lesachek", "to play", "🧩", v))
        add(w("לרוץ", "larutz", "to run", "🏃", v))
        add(w("לעמוד", "la'amod", "to stand", "🧍", v))
        add(w("לשבת", "lashvet", "to sit", "🪑", v))
        add(w("לישון", "layshon", "to sleep", "😴", v))
        add(w("לפקוח עיניים", "lifkot einaim", "to wake up", "⏰", v))
        add(w("לשחות", "lacho'et", "to swim", "🏊", v))
        add(w("לעוף", "la'of", "to fly", "🕊️", v))
        add(w("לרקוד", "larkod", "to dance", "💃", v))
        add(w("לשיר", "lashir", "to sing", "🎤", v))
        add(w("לצחוק", "latzchok", "to laugh", "😂", v))
        add(w("לבכות", "livkot", "to cry", "😢", v))
        add(w("לחשוב", "lachshov", "to think", "🤔", v))
        add(w("להבין", "livin", "to understand", "💡", v))
        add(w("לדעת", "lada'at", "to know", "🧠", v))
        add(w("לאהוב", "le'ehov", "to love", "❤️", v))
        add(w("לשנוא", "lisno'o", "to hate", "😠", v))
        add(w("לעבוד", "la'avod", "to work", "💼", v))
        add(w("לרכוש", "lirchosh", "to buy", "🛒", v))
        add(w("למכור", "limkor", "to sell", "💰", v))
        add(w("לפתוח", "liftoch", "to open", "🔓", v))
        add(w("לסגור", "lisgor", "to close", "🔒", v))
        add(w("לנעול", "lin'ol", "to lock", "🔐", v))
        add(w("לשתף", "lshatef", "to share", "🤝", v))
        add(w("לעזור", "la'azor", "to help", "🆘", v))
        add(w("למצוא", "limtzot", "to find", "🔍", v))
        add(w("לחכות", "lachkot", "to wait", "⏳", v))
        add(w("להתחיל", "le'atchil", "to start", "▶️", v))
        add(w("לסיים", "lisayem", "to finish", "🏁", v))
        add(w("לברוח", "livro'ach", "to run away", "🏃‍♂️", v))
        add(w("לטוס", "latos", "to fly (travel)", "🛫", v))
        add(w("לנסוע", "linsnoa", "to travel / drive", "🚗", v))

        // ---------- ADJECTIVES ----------
        val adj = Category.ADJECTIVES
        add(w("טוב", "tov", "good", "👍", adj))
        add(w("רע", "ra", "bad", "👎", adj))
        add(w("גדול", "gadol", "big", "🐘", adj))
        add(w("קטן", "katan", "small", "🐜", adj))
        add(w("יפה", "yafa", "beautiful (m)", "✨", adj))
        add(w("מכוער", "me'uer", "ugly", "👹", adj))
        add(w("חדש", "chadash", "new", "🆕", adj))
        add(w("ישן", "yashan", "old", "👴", adj))
        add(w("מהיר", "mehir", "fast", "🚀", adj))
        add(w("איטי", "iti", "slow", "🐌", adj))
        add(w("חם", "cham", "hot", "🔥", adj))
        add(w("קר", "kar", "cold", "🥶", adj))
        add(w("קל", "kal", "easy", "🪶", adj))
        add(w("קשה", "kasha", "hard / difficult", "🏋️", adj))
        add(w("שמח", "same'ach", "happy", "😄", adj))
        add(w("עצוב", "atzuv", "sad", "😢", adj))
        add(w("יפה", "yafa", "beautiful", "✨", adj, "also used for feminine"))
        add(w("חולה", "chole", "sick", "🤒", adj))
        add(w("בריא", "bari", "healthy", "💪", adj))
        add(w("עשיר", "ashir", "rich", "💰", adj))
        add(w("עני", "ani", "poor", "🪙", adj))
        add(w("צעיר", "tzair", "young", "🧒", adj))
        add(w("בוגר", "bo'ger", "adult", "🧑", adj))
        add(w("גבוה", "gavo'ach", "tall / high", "🦒", adj))
        add(w("נמוך", "namach", "low / short", "🐁", adj))
        add(w("נקי", "naki", "clean", "🧼", adj))
        add(w("מלוכלך", "meluchlach", "dirty", "🙈", adj))
        add(w("חזק", "chazak", "strong", "💪", adj))
        add(w("חלש", "chalash", "weak", "🥀", adj))
        add(w("רעב", "ra'ev", "hungry", "🍔", adj, "רעבה for feminine"))
        add(w("צמאן", "tzama'an", "thirsty (m)", "🥵", adj, "צמאה for feminine"))
        add(w("עייף", "ayef", "tired", "😫", adj))
        add(w("מוכן", "muchen", "ready", "🫡", adj))
        add(w("אמיתי", "emiti", "true", "💯", adj))
        add(w("שגוי", "shagui", "wrong", "🚫", adj))

        // ---------- TIME ----------
        val t = Category.TIME
        add(w("עַכשָׁיו", "achshav", "now", "⏰", t))
        add(w("יום", "yom", "day", "📅", t))
        add(w("יום ראשון", "yom rishon", "Sunday", "1️⃣", t))
        add(w("יום שני", "yom sheni", "Monday", "2️⃣", t))
        add(w("יום שלישי", "yom shlishi", "Tuesday", "3️⃣", t))
        add(w("יום רביעי", "yom revii", "Wednesday", "4️⃣", t))
        add(w("יום חמישי", "yom chamishi", "Thursday", "5️⃣", t))
        add(w("יום שישי", "yom shishi", "Friday", "6️⃣", t))
        add(w("שבת", "shabbat", "Saturday / Sabbath", "🕯️", t))
        add(w("שבוע", "shavua", "week", "🗓️", t))
        add(w("חודש", "chodesh", "month", "🌔", t))
        add(w("שנה", "shana", "year", "🎆", t))
        add(w("שעה", "sha'a", "hour", "🕐", t))
        add(w("דקה", "deka", "minute", "⏱️", t))
        add(w("שנייה", "snia", "second", "⏲️", t))
        add(w("פעם", "fa'am", "time (occasion)", "🔁", t, "כמה פעמים? how many times?"))
        add(w("מחר", "machar", "tomorrow", "➡️", t))
        add(w("אתמול", "etmol", "yesterday", "⬅️", t))
        add(w("מתי", "matai", "when?", "📆", t))
        add(w("בוקר", "boker", "morning", "🌄", t))
        add(w("צהרים", "tzhoraim", "noon", "🌞", t))
        add(w("ערב", "erev", "evening", "🌇", t))
        add(w("חצות", "chatzot", "midnight", "🌚", t))

        // ---------- WEATHER ----------
        val we = Category.NATURE_WEATHER
        add(w("מזג אוויר", "mezeg avir", "weather", "🌦️", we))
        add(w("שמשי", "shemshi", "sunny", "☀️", we))
        add(w("גשום", "gashum", "rainy", "🌧️", we))
        add(w("מעונן", "ma'unan", "cloudy", "☁️", we))
        add(w("שלגי", "shelgi", "snowy", "🌨️", we))
        add(w("רוח", "ruach", "windy", "💨", we))

        // ---------- EMOTIONS ----------
        val em = Category.EMOTIONS
        add(w("שמח", "same'ach", "happy", "😄", em))
        add(w("עצוב", "atzuv", "sad", "😢", em))
        add(w("כועס", "ko'as", "angry", "😠", em))
        add(w("מפוחד", "mfached", "scared", "😨", em))
        add(w("מופתע", "muftaa", "surprised", "😲", em))
        add(w("מבולבל", "mevulbal", "confused", "😵‍💫", em))
        add(w("גאה", "ge'eh", "proud", "😌", em))
        add(w("ביישן", "bayan", "shy", "😳", em))
        add(w("רגיל", "ragil", "normal / fine", "🙂", em))
        add(w("מעולה", "me'ule", "great", "🤩", em))

        // ---------- PHRASES ----------
        val ph = Category.PHRASES
        add(w("מה שלומך?", "ma shlomcha?", "how are you? (m)", "🤗", ph))
        add(w("מה שלומך?", "ma shlomech?", "how are you? (f)", "🤗", ph))
        add(w("אני בסדר", "ani beseder", "I'm fine", "👌", ph))
        add(w("מה קורה?", "ma kore?", "what's up?", "😎", ph))
        add(w("אין בעיה", "ein be'ia", "no problem", "👍", ph))
        add(w("כמה זה עולה?", "kama ze ole?", "how much does it cost?", "💸", ph))
        add(w("איפה השירותים?", "eifa hashirutaim?", "where is the bathroom?", "🚻", ph))
        add(w("אני לא מבין", "ani lo mevin", "I don't understand", "🤷", ph))
        add(w("דיבר איטית", "daber itit", "speak slowly", "🐢", ph))
        add(w("תגיד לי", "tagid li", "tell me", "🗣️", ph))
        add(w("אני צריך עזרה", "ani tzarich ezra", "I need help", "🆘", ph))
        add(w("אני אוהב אותך", "ani ohev otach", "I love you (m)", "❤️", ph))
        add(w("להתראות מחר", "lehitraot machar", "see you tomorrow", "👋", ph))
        add(w("בהצלחה", "beatzlacha", "good luck", "🍀", ph))
        add(w("תאבון", "ta'avon", "enjoy your meal!", "😋", ph))
        add(w("חזק ובריא!", "chazak u'veri!", "cheers! / to your health!", "🎉", ph))
        add(w("אמן", "amen", "amen", "🙏", ph))
        add(w("מה שם שלך?", "ma shemlech?", "what's your name? (f)", "📛", ph))
        add(w("שמי...", "shemi...", "my name is...", "🪪", ph))
        add(w("אני מדבר מעט עברית", "ani daber me'at ivrit", "I speak a little Hebrew", "🗣️", ph))
        add(w("מאיפה אתה?", "me'efa ata?", "where are you from? (m)", "🌍", ph))
        add(w("אני מארץ אחרת", "ani me'eret acheret", "I'm from another country", "🗺️", ph))
        add(w("יאללה", "yalla", "let's go!", "🚀", ph))
        add(w("בסדר גמור", "beseder gamur", "perfect / absolutely fine", "💯", ph))
        add(w("מה זה?", "ma ze?", "what is this?", "🤨", ph))
        add(w("אף פעם לא", "af pa'am lo", "never", "🚫", ph))
        add(w("לפעמים", "lif'amim", "sometimes", "🔀", ph))
        add(w("תמיד", "tamid", "always", "♾️", ph))
        add(w("מעולם לא", "me'olam lo", "never (in one's life)", "🕰️", ph))

        // ---------- NUMBERS ----------
        val num = Category.NUMBERS
        add(w("אפס", "efes", "zero", "0️⃣", num))
        add(w("אֶחָד", "echad", "one", "1️⃣", num))
        add(w("שתיים", "shtaim", "two (f)", "2️⃣", num))
        add(w("שְׁלוֹשָׁה", "shlosha", "three", "3️⃣", num))
        add(w("ארבעה", "arb'a", "four", "4️⃣", num))
        add(w("חמישה", "chamisha", "five", "5️⃣", num))
        add(w("ששה", "shesha", "six", "6️⃣", num))
        add(w("שבעה", "sheva", "seven", "7️⃣", num))
        add(w("שמונה", "shmona", "eight", "8️⃣", num))
        add(w("תשעה", "tishea", "nine", "9️⃣", num))
        add(w("עֶשֶׂר", "eser", "ten", "🔟", num))
        add(w("אחד עשר", "achad asar", "eleven", "1️⃣1️⃣", num))
        add(w("שתים עשרה", "shtem esre", "twelve", "1️⃣2️⃣", num))
        add(w("עשרים", "esrim", "twenty", "2️⃣0️⃣", num))
        add(w("שלושים", "shloshim", "thirty", "3️⃣0️⃣", num))
        add(w("ארבעים", "arbaim", "forty", "4️⃣0️⃣", num))
        add(w("חמישים", "chamshim", "fifty", "5️⃣0️⃣", num))
        add(w("ששים", "shishim", "sixty", "6️⃣0️⃣", num))
        add(w("שבעים", "shvim", "seventy", "7️⃣0️⃣", num))
        add(w("שמונים", "shmonim", "eighty", "8️⃣0️⃣", num))
        add(w("תשעים", "tshim", "ninety", "9️⃣0️⃣", num))
        add(w("מאה", "me'a", "hundred", "💯", num))
        add(w("אלף", "elef", "thousand", "🔢", num))
        add(w("רבע", "reva", "quarter", "🌓", num))
        add(w("חצי", "chatzi", "half", "🌗", num))

        // ---------- COLORS ----------
        val co = Category.COLORS
        add(w("אדום", "adom", "red", "🔴", co))
        add(w("כחול", "kachol", "blue", "🔵", co))
        add(w("ירוק", "yarok", "green", "🟢", co))
        add(w("צהוב", "tzhahov", "yellow", "🟡", co))
        add(w("כתום", "ktom", "orange", "🟠", co))
        add(w("סגול", "segol", "purple", "🟣", co))
        add(w("וורוד", "voro'd", "pink", "🩷", co))
        add(w("חום", "chum", "brown", "🟤", co))
        add(w("שחור", "shachor", "black", "⚫", co))
        add(w("לבן", "lavan", "white", "⚪", co))
        add(w("אפור", "afur", "gray", "🩶", co))
        add(w("זהב", "zahav", "gold", "🥇", co))
        add(w("כסף", "kesef", "silver", "🥈", co))
        add(w("תכלת", "tchelet", "light blue", "🩵", co))

        // ---------- QUESTIONS ----------
        val q = Category.QUESTIONS
        add(w("מה?", "ma?", "what?", "❓", q))
        add(w("מי?", "mi?", "who?", "🙋", q))
        add(w("איפה?", "eifa?", "where?", "📍", q))
        add(w("מתי?", "matai?", "when?", "🕐", q))
        add(w("כמה?", "kama?", "how much / many?", "💰", q))
        add(w("למה?", "lama?", "why?", "🤷", q))
        add(w("איך?", "eich?", "how?", "🚀", q))
        add(w("איזה?", "eize?", "which / what kind?", "👉", q))
        add(w("של מי?", "shel mi?", "whose?", "👤", q))
        add(w("לאן?", "le'an?", "where to?", "➡️", q))
        add(w("מאיפה?", "me'eifa?", "where from?", "⬅️", q))
        add(w("מי זה?", "mi ze?", "who is this?", "🫤", q))
    }.filter { it.he.isNotBlank() && it.en.isNotBlank() }

    fun byCategory(cat: Category): List<Word> = all.filter { it.category == cat }
}