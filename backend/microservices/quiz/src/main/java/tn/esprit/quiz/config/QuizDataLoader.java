package tn.esprit.quiz.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.esprit.quiz.entities.QuestionType;
import tn.esprit.quiz.entities.QuizOption;
import tn.esprit.quiz.entities.QuizQuestion;
import tn.esprit.quiz.entities.WasteBin;
import tn.esprit.quiz.entities.WasteItem;
import tn.esprit.quiz.repository.QuizQuestionRepository;
import tn.esprit.quiz.repository.WasteItemRepository;
import tn.esprit.quiz.service.QuizQuestionService;

import java.util.ArrayList;
import java.util.List;

// Adds sample data at startup, only when the tables are empty
@Component
public class QuizDataLoader implements CommandLineRunner {

    private final QuizQuestionRepository questionRepository;
    private final WasteItemRepository wasteItemRepository;
    private final QuizQuestionService questionService;

    public QuizDataLoader(QuizQuestionRepository questionRepository,
                          WasteItemRepository wasteItemRepository,
                          QuizQuestionService questionService) {
        this.questionRepository = questionRepository;
        this.wasteItemRepository = wasteItemRepository;
        this.questionService = questionService;
    }

    @Override
    public void run(String... args) {
        if (questionRepository.count() == 0) {
            loadQuestions();
            System.out.println("[QUIZ] Sample questions loaded: " + questionRepository.count());
        }
        if (wasteItemRepository.count() == 0) {
            loadWasteItems();
            System.out.println("[QUIZ] Sample waste items loaded: " + wasteItemRepository.count());
        }
    }

    // choice(topic, question, explanation, correct answer, wrong answers...)
    private void loadQuestions() {
        choice("WATER", "Which action saves water while brushing your teeth?",
                "A running tap wastes several litres of clean water every minute.",
                "Turning off the tap", "Leaving the tap running", "Opening a second tap");
        choice("WATER", "Which watering method usually wastes the least water?",
                "Drip irrigation brings water slowly to the roots, so less of it evaporates.",
                "Drip irrigation", "Flooding the field", "Using a hose at midday");
        choice("WATER", "What should you do when a school tap is leaking?",
                "Even a small drip wastes a lot of water when it continues day and night.",
                "Report it so it can be repaired", "Ignore it", "Open it more");

        choice("WASTE", "Which of these can go into compost?",
                "Vegetable peelings break down and help feed the soil. Plastic and batteries do not.",
                "Vegetable peelings", "Plastic bottles", "Batteries");
        choice("WASTE", "What is the best way to reduce plastic waste at school?",
                "A reusable bottle replaces many single-use plastic bottles.",
                "Using a reusable bottle", "Buying a new plastic bottle every day", "Throwing bottles in the yard");
        choice("WASTE", "Where should used batteries go?",
                "Batteries can contain harmful substances that pollute soil and water.",
                "To a special collection point", "In the compost", "In the sink");

        choice("ENERGY", "Which bulb uses the least electricity for the same light?",
                "LED bulbs turn most of their energy into light instead of heat, and they last longer.",
                "LED bulb", "Incandescent bulb", "Halogen bulb");
        choice("ENERGY", "Which of these is a renewable energy source?",
                "Sunlight does not run out when we use it. Oil and coal are limited.",
                "Solar energy", "Oil", "Coal");
        choice("ENERGY", "What should the last person leaving the classroom do?",
                "Lights left on in an empty room use electricity for nothing.",
                "Turn off the lights", "Leave the lights on", "Turn on the projector");

        trueFalse("WATER", "A short shower usually uses less water than a full bath.", true,
                "True! Filling a bath usually takes much more water than a 5-minute shower.");
        trueFalse("WASTE", "A plastic bottle disappears in nature after a few weeks.", false,
                "False! Plastic can stay in nature for hundreds of years.");
        trueFalse("ENERGY", "A computer in sleep mode uses no electricity at all.", false,
                "False! It uses less, but it still uses a little. Turn it off completely.");

        choice("WATER", "What can you do with the water used to wash vegetables?",
                "If it has no soap in it, this water is good for plants.",
                "Water the plants with it", "Pour it down the sink", "Drink it");
        choice("WATER", "When is the best time to water a garden in summer?",
                "It is cooler in the early morning, so less water evaporates.",
                "Early in the morning", "At noon", "When it is very windy");
        choice("WATER", "Where can a school get free water for its garden?",
                "Rain from the roof can be stored in a tank and used for the plants.",
                "From the rain on the roof", "From the sea", "From bottles of drinking water");
        trueFalse("WATER", "Most of the water on Earth is fresh water that we can drink.", false,
                "False! About 97% of it is salty. Fresh water is precious.");

        choice("WASTE", "What is the best thing to do with good food you did not finish?",
                "Keeping food for later means less waste, and nothing good is lost.",
                "Keep it for later", "Throw it in the bin", "Leave it on the table");
        choice("WASTE", "What is the best way to carry your shopping?",
                "The same strong bag can be used again and again.",
                "In a reusable bag", "In a new plastic bag each time", "In two plastic bags");
        choice("WASTE", "Which snack makes the least waste?",
                "An apple has no packaging, and its core can become compost.",
                "An apple", "Sweets wrapped one by one", "Juice in a small plastic bottle");
        trueFalse("WASTE", "Rubbish left on the beach can hurt sea animals.", true,
                "True! Animals can eat it or get caught in it.");

        choice("ENERGY", "How do you keep a cooled classroom cool with less energy?",
                "Closed doors and windows keep the cool air inside.",
                "Close the doors and windows", "Open all the windows", "Leave the air conditioner on all night");
        choice("ENERGY", "What is the cleanest way to go somewhere near?",
                "Walking and cycling use no fuel, and they are good for your health.",
                "Walking or cycling", "Going by car", "Going by motorbike");
        choice("ENERGY", "What should you do with the charger when the phone is full?",
                "A charger left plugged in can still use a little electricity.",
                "Unplug it", "Leave it plugged in", "Plug in a second one");
        trueFalse("ENERGY", "Daylight can light a classroom without using electricity.", true,
                "True! Open the curtains before you turn on the lights.");

        choice("RECYCLING", "Which bin should you use for empty plastic bottles?",
                "Plastic bottles can be recycled into new objects.",
                "Plastic recycling bin", "Paper bin", "Food waste bin");
        choice("RECYCLING", "Why do we rinse a jar before recycling it?",
                "Food left in a jar can dirty the other things in the bin.",
                "So it does not dirty the rest", "To make it heavier", "To change its colour");
        choice("RECYCLING", "What can be made from recycled paper?",
                "Old paper is mixed with water, cleaned and turned into new paper.",
                "A new notebook", "A glass window", "A metal spoon");
        choice("RECYCLING", "Which one should NOT go in the paper bin?",
                "Dirty or wet paper is very hard to recycle.",
                "A used tissue", "An old notebook", "A clean cardboard box");
        trueFalse("RECYCLING", "Glass can be recycled again and again.", true,
                "True! Old glass is melted to make new glass.");
        trueFalse("RECYCLING", "Making a can from recycled metal uses more energy than making a new one.", false,
                "False! Using recycled metal saves a lot of energy.");
    }

    private void loadWasteItems() {
        waste("Empty water bottle", WasteBin.PLASTIC, "Empty it first, then put it with the plastic.");
        waste("Shampoo bottle", WasteBin.PLASTIC, "Shampoo bottles are usually made of plastic.");
        waste("Old newspaper", WasteBin.PAPER, "Clean, dry paper can become new paper.");
        waste("Cardboard box", WasteBin.PAPER, "Flatten it to save space in the bin.");
        waste("Banana peel", WasteBin.FOOD, "Fruit peels can become compost.");
        waste("Apple core", WasteBin.FOOD, "Food scraps can become compost.");
        waste("Glass jar", WasteBin.GLASS, "Glass can be recycled again and again.");
        waste("Glass juice bottle", WasteBin.GLASS, "Glass can be recycled again and again.");
    }

    private void choice(String topic, String text, String explanation, String correctAnswer, String... wrongAnswers) {
        List<QuizOption> options = new ArrayList<>();
        options.add(option(correctAnswer, true));
        for (String wrongAnswer : wrongAnswers) {
            options.add(option(wrongAnswer, false));
        }
        save(QuestionType.MULTIPLE_CHOICE, topic, text, explanation, options);
    }

    private void trueFalse(String topic, String text, boolean answer, String explanation) {
        List<QuizOption> options = new ArrayList<>();
        options.add(option("True", answer));
        options.add(option("False", !answer));
        save(QuestionType.TRUE_FALSE, topic, text, explanation, options);
    }

    private void save(QuestionType type, String topic, String text, String explanation, List<QuizOption> options) {
        QuizQuestion question = new QuizQuestion();
        question.setType(type);
        question.setTopic(topic);
        question.setQuestionText(text);
        question.setExplanation(explanation);
        question.setOptions(options);
        questionService.create(question);
    }

    private QuizOption option(String text, boolean correct) {
        QuizOption option = new QuizOption();
        option.setOptionText(text);
        option.setIsCorrect(correct);
        return option;
    }

    private void waste(String name, WasteBin bin, String explanation) {
        WasteItem item = new WasteItem();
        item.setName(name);
        item.setCorrectBin(bin);
        item.setExplanation(explanation);
        wasteItemRepository.save(item);
    }
}
