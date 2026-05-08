package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.AudioManager;

import java.util.ArrayList;
import java.util.List;

/**
 * DialogueScreen - Displays story dialogue before game starts.
 * Features typewriter effect, character portraits, and background.
 */
public class DialogueScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private final SpriteBatch batch;
    private final BitmapFont font;

    // Dialogue data
    private List<DialogueLine> dialogueLines;
    private int currentLineIndex = 0;

    // Typewriter effect
    private String fullText = "";
    private String displayedText = "";
    private float charTimer = 0f;
    private float charDelay = 0.03f; // Time between each character
    private int charIndex = 0;
    private boolean lineComplete = false;

    // UI elements
    private Label nameLabel;
    private Label contentLabel;
    private Table dialogueBox;

    // Textures
    private Texture backgroundTexture;
    private Texture leftPortrait;
    private Texture rightPortrait;

    // 背景图片
    private String[] bgFiles;

    // Next level info
    private String nextMapFile;

    /**
     * Data class for a single dialogue line.
     */
    public static class DialogueLine {
        public String speakerName;
        public String content;
        public String speakerSide; // "left" or "right"

        public DialogueLine(String speakerName, String content, String speakerSide) {
            this.speakerName = speakerName;
            this.content = content;
            this.speakerSide = speakerSide;
        }
    }

    /**
     * Constructor for DialogueScreen.
     *
     * @param game The main game instance
     * @param nextMapFile The map file to load after dialogue ends
     */
    public DialogueScreen(MazeRunnerGame game, String nextMapFile) {
        this.game = game;
        this.nextMapFile = nextMapFile;
        this.batch = game.getSpriteBatch();
        this.font = game.getSkin().getFont("default");
        this.stage = new Stage(new ScreenViewport(), batch);

        // Initialize dialogue lines based on which level we're starting
        initializeDialogue(nextMapFile);

        // Load textures (fixed background per level)
        loadTextures();

        // Build UI
        buildUI();

        // Start first line
        if (!dialogueLines.isEmpty()) {
            startLine(0);
        }
    }

    /**
     * Initialize dialogue content based on the level.
     */
    private void initializeDialogue(String mapFile) {
        dialogueLines = new ArrayList<>();

        if (mapFile.equals("level-1.properties")) {
            // === ACT I: AWAKENING ===
            dialogueLines.add(new DialogueLine("???", "(A gentle voice echoes in the void...)", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Finally, you are awake... my lord Knight.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "(A sudden bout of severe pain) Ugh... My head...", "right"));
            dialogueLines.add(new DialogueLine("Knight", "Who... who are you? Where am I? Why can't I remember anything?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "As I feared... the fall has taken your memories.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "(She gazes at you with sorrowful silver eyes)", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Look up at the sky, Knight. What do you see?", "left"));
            dialogueLines.add(new DialogueLine("Knight", "The moon... it looks strange. Like it's... flickering?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "That is no moon. It is merely an illusion - a cruel mockery.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "I am Damselette, Goddess of the Moon. And that false light... is my stolen power.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Stolen? By whom?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Il Dottore - the King of Akuma, Lord of Nightmares.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "While the gods slumbered, he devoured the true moon and claimed its power.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Without the moon's light, darkness spreads. The world is dying, Knight.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "And you need me to... stop him?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "You are the last of the Lunar Knights - warriors blessed by moonlight.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Twenty mazes lie between you and Dottore's throne. Each more treacherous than the last.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Twenty mazes... That's insane. Why should I trust you?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "(She touches your forehead, and a warm light flows through you)", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Because deep down, you already know the truth. You chose this path.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I... I can feel something. A purpose. A duty.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "The first maze awaits. Find the key, reach the exit. I will guide you.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Then let's begin. I won't let the darkness win.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "(A faint smile crosses her lips) May the true moon's blessing be with you...", "left"));

        } else if (mapFile.equals("level-2.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "You've made it through. I knew you had the strength.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Those creatures... they were relentless. What are they?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Akuma - demons born from stolen moonlight. They serve Dottore blindly.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "They seemed almost... sad. Like they didn't want to fight.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "(Her expression darkens) They were once human, Knight.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Souls corrupted by darkness. When we restore the moon, they may find peace.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Then I'm not just fighting for the moon. I'm fighting for them too.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Your compassion is admirable. But do not hesitate - they will show you none.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Understood. What lies ahead?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "The Winding Corridors. A maze designed to confuse and exhaust.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I'll find my way through. I have to.", "right"));

        } else if (mapFile.equals("level-3.properties")) {
            dialogueLines.add(new DialogueLine("Knight", "Damselette... I've been meaning to ask.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Yes, Knight?", "left"));
            dialogueLines.add(new DialogueLine("Knight", "You said I'm the last Lunar Knight. What happened to the others?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "(A long, painful silence)", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "They fell... one by one. Each tried to challenge Dottore.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Some were consumed by darkness. Others... became Akuma themselves.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "And you watched them all fall?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "For a thousand years, I have watched. Hoped. Prayed.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "You are different, Knight. I can feel it. You carry a light that cannot be extinguished.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I won't let you down. I promise.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "The third maze awaits. I sense powerful dark energy ahead...", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Whatever it is, I'll face it.", "right"));

        } else if (mapFile.equals("level-4.properties")) {
            dialogueLines.add(new DialogueLine("???", "(A cold, mocking voice echoes through the maze)", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "So... another moth drawn to the flame.", "right"));
            dialogueLines.add(new DialogueLine("Knight", "Who's there?! Show yourself!", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "I am everywhere, little knight. I am the darkness between stars.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Dottore! Leave him alone!", "left"));
            dialogueLines.add(new DialogueLine("Il Dottore", "Ah, Damselette... still clinging to hope? How pathetic.", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "Your precious knight will fall, just like all the others.", "right"));
            dialogueLines.add(new DialogueLine("Knight", "I'm not afraid of you!", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "(Laughs) You should be. I've devoured gods, little mortal.", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "But please, continue. Your struggle amuses me.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Don't listen to him, Knight. He feeds on fear.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I heard him. And I'm still going forward.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "That's the spirit. The fourth maze is his outer sanctum. Be vigilant.", "left"));

        } else if (mapFile.equals("level-5.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "Five mazes conquered. You're making remarkable progress.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "It doesn't feel like progress. The enemies keep getting stronger.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "That's because Dottore is paying attention now. You've become a threat.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Good. Let him watch.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Knight... there's something I should tell you.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "What is it?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "As my power fades, so does my ability to guide you. Soon...", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Soon you may have to face the darkness alone.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Then I'll carry your light with me. In my heart.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "(Her form flickers slightly) Thank you, Knight. That means more than you know.", "left"));

        } else if (mapFile.equals("level-6.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Dark Labyrinth... This is where many knights met their end.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "What makes it so dangerous?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "The darkness here is alive. It whispers lies, shows false paths.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Many lost their minds before they lost their lives.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Then I'll trust my instincts, not my eyes.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Wise. Remember - the key is always real. Focus on finding it.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "And the exit?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Will reveal itself when you're worthy. Now go, and don't look back.", "left"));

        } else if (mapFile.equals("level-7.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Spiral Maze. It leads ever inward, toward the heart of darkness.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I feel... dizzy. Like the world is spinning.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "The spiral warps perception. Stay focused on your goal.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Damselette... can I ask you something personal?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Of course.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "What was it like? Being the moon?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "(A wistful smile) Beautiful. I watched over every dream, every wish upon a star.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Lovers would dance under my light. Children would marvel at my glow.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "I was... hope. And now that hope is fading.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "We'll bring it back. I swear it.", "right"));

        } else if (mapFile.equals("level-8.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Gauntlet. Dottore's elite guards patrol these corridors.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Elite guards? What makes them different?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "They were once Lunar Knights, like you. Corrupted, twisted, enslaved.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "My... brothers and sisters?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "In a sense. They retain their combat skills but none of their humanity.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Is there any way to save them?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Only by defeating Dottore. His death will free all corrupted souls.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Then I fight not to destroy them, but to free them.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Your heart is pure, Knight. Never lose that.", "left"));

        } else if (mapFile.equals("level-9.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Crossroads. Every choice here leads to a different fate.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Which path should I take?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "I... I cannot see clearly anymore. My vision fades.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Damselette? Are you alright?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "(Her voice wavers) The stolen moonlight... Dottore is consuming it faster.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "I have less time than I thought. You must hurry, Knight.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Hold on! I'm coming as fast as I can!", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Trust yourself. You've come so far... I believe in you.", "left"));

        } else if (mapFile.equals("level-10.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "Ten mazes... Halfway there. You've exceeded all expectations.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "It doesn't feel like halfway. It feels like I've been fighting forever.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Time moves strangely in Dottore's domain. Days may have passed outside.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I don't even remember what the real world looks like anymore.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Then let me show you.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "(She projects a vision of a moonlit meadow, flowers swaying in silver light)", "left"));
            dialogueLines.add(new DialogueLine("Knight", "It's... beautiful.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "This is what we're fighting for. This is what the world could be again.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "(Renewed determination) Then let's keep going. Ten more to go.", "right"));

        } else if (mapFile.equals("level-11.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Frozen Depths... Even I feel the cold here.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "My armor is freezing. Every step is agony.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "This cold is not natural. It's the absence of hope, made manifest.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Absence of hope?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Dottore feeds on despair. This maze is designed to break your spirit.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Then I'll think of warm things. Sunlight. Laughter. Your smile.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "(Surprised) My... smile?", "left"));
            dialogueLines.add(new DialogueLine("Knight", "It gives me strength. Even when everything else is cold.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "(Her form glows slightly warmer) Then I shall smile for you, Knight.", "left"));

        } else if (mapFile.equals("level-12.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Shadow Realm. Here, light itself is your enemy.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "How can light be an enemy?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "The shadows here are alive. They flee from light, but they also hunt it.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Any light you carry will attract them. You must move in darkness.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Move in darkness... but how will I see?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Close your eyes. Feel the path with your heart, not your eyes.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "That's... terrifying.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Courage is not the absence of fear. It's moving forward despite it.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "(Takes a deep breath) Alright. Into the darkness.", "right"));

        } else if (mapFile.equals("level-13.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Cursed Gardens... Once, this was my sanctuary.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Your sanctuary? You lived here?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Long ago, before Dottore. These gardens bloomed under eternal moonlight.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "Now look at them. Twisted. Corrupted. Hungry.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "The plants... they're moving toward me.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "They sense the moonlight within you. They crave what they've lost.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Can they be saved too?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Perhaps. When the true moon returns, all things may heal.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Then I'll be careful not to destroy them. Just... avoid them.", "right"));

        } else if (mapFile.equals("level-14.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Volcanic Caverns. Fire and fury await.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "The heat... it's unbearable. How can anything survive here?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "This is Dottore's forge. Where he creates his most terrible weapons.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Weapons? What kind of weapons?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Instruments of despair. Blades that cut hope. Chains that bind souls.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "And he's been making them for a thousand years?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Yes. His arsenal is vast. But you carry something he cannot forge.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "What's that?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "A heart that refuses to break. That is your greatest weapon.", "left"));

        } else if (mapFile.equals("level-15.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Crystal Maze. Beautiful but deadly.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Everything is reflecting... I see a hundred versions of myself.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "The crystals show possibilities. Paths not taken. Choices unmade.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I see... myself. But darker. Twisted.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "That is what you could become if you surrender to despair.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "And that one... is that me, victorious?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "That is what you could become if you hold onto hope.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Then I know which reflection to follow.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Focus on the light, Knight. The true path will reveal itself.", "left"));

        } else if (mapFile.equals("level-16.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Nightmare Realm... Knight, this will be your hardest trial yet.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "What makes it so difficult?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Here, your deepest fears become real. Your worst memories manifest.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "But I don't remember my past...", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Your mind may not remember, but your soul does. Be prepared.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I see... flames. A village burning. People screaming.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Knight! Those are echoes! They cannot hurt you!", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I... I couldn't save them. That's why I became a knight.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "And now you fight to save everyone. Your past drives you forward.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "(Steeling himself) The nightmares won't stop me. Nothing will.", "right"));

        } else if (mapFile.equals("level-17.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Clockwork Tower. Dottore's mechanical heart.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Gears, pistons, machines... It's like being inside a giant clock.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Dottore believes in order. Control. Predictability.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "And the moon represents chaos to him?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "The moon represents change. Cycles. Growth. He fears what he cannot control.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "So he tried to control it by consuming it.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Yes. But the moon's power was never meant to be caged.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "It's tearing him apart from within. That's why he grows desperate.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Good. Desperate enemies make mistakes.", "right"));

        } else if (mapFile.equals("level-18.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Void Abyss... The space between worlds.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "There's nothing here. Just... emptiness.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "This is where Dottore banishes those who displease him.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Banishes? You mean...", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "They fall forever. Never dying. Never resting. Just... falling.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "That's... horrifying.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Knight... if you fall here, I cannot save you.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Then I won't fall. Simple as that.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "(Softly) Your confidence gives me strength. Two more mazes, Knight.", "left"));

        } else if (mapFile.equals("level-19.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "The Throne of Shadows. Dottore's seat of power.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I can feel him. He's close. So close.", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "(His voice booms) You've come far, little knight. Farther than any before.", "right"));
            dialogueLines.add(new DialogueLine("Knight", "I'm coming for you, Dottore!", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "Come then. I've prepared a special welcome for you.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Knight... before the final battle, there's something you must know.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "What is it?", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "When you defeat Dottore, the moon's power will be released. All of it.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "The surge may be... overwhelming. You might not survive.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I knew this might be a one-way journey. I accepted that long ago.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "(Tears form in her silver eyes) You truly are the greatest of all knights.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Save your tears for victory. One more maze. Let's finish this.", "right"));

        } else if (mapFile.equals("level-20.properties")) {
            dialogueLines.add(new DialogueLine("Damselette", "This is it. The Final Maze. Dottore's inner sanctum.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I can feel the stolen moonlight. It's calling to me.", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "(Appears as a massive shadow) So, the moth finally reaches the flame.", "right"));
            dialogueLines.add(new DialogueLine("Knight", "I'm no moth, Dottore. I'm the storm that will extinguish your darkness.", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "Bold words. Let's see if your blade matches your tongue.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Knight! Remember everything we've been through. Every maze. Every trial.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "You carry the hopes of a thousand years. The dreams of all who came before.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "I remember. The frozen depths. The nightmare realm. The void.", "right"));
            dialogueLines.add(new DialogueLine("Knight", "I survived them all. And I'll survive this.", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "Survive? You misunderstand. You won't just die here...", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "You will become part of my collection. Another trophy. Another failure.", "right"));
            dialogueLines.add(new DialogueLine("Knight", "The only failure here will be yours, demon king.", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "Knight... whatever happens, know that you have already won.", "left"));
            dialogueLines.add(new DialogueLine("Damselette", "You restored my hope. You reminded me why the moon must shine.", "left"));
            dialogueLines.add(new DialogueLine("Knight", "Damselette... thank you. For believing in me.", "right"));
            dialogueLines.add(new DialogueLine("Knight", "(Draws sword) FOR THE MOON! FOR DAMSELETTE! FOR ALL WHO DREAM!", "right"));
            dialogueLines.add(new DialogueLine("Il Dottore", "THEN COME, KNIGHT! LET US END THIS!", "right"));
            dialogueLines.add(new DialogueLine("Damselette", "May the true moon's light guide your blade... my champion.", "left"));

        } else {
            // Default/Survival mode
            dialogueLines.add(new DialogueLine("System", "Survival Mode: Endless mazes await. How far can you go?", "left"));
            dialogueLines.add(new DialogueLine("System", "Each wave grows more dangerous. Good luck, warrior.", "left"));
        }
    }

    /**
     * Load texture assets.
     * Background: fixed per level (no switching during dialogue).
     */
    private void loadTextures() {
        try {
            if (Gdx.files.internal("character.png").exists()) {
                leftPortrait = new Texture(Gdx.files.internal("knight.png"));
            }
            // Right portrait
            if (Gdx.files.internal("princess.png").exists()) {
                rightPortrait = new Texture(Gdx.files.internal("princess.png"));
            } else if (Gdx.files.internal("character.png").exists()) {
                rightPortrait = new Texture(Gdx.files.internal("character.png"));
            }

            // Background pool (original 6 files)
            bgFiles = new String[] {
                "bg/bg_1.jpg",
                "bg/bg_2.jpg",
                "bg/bg_3.jpg",
                "bg/bg_4.jpg",
                "bg/bg_5.jpg",
                "bg/bg_6.png"
            };

            // Pick ONE background for this level, and keep it forever in this screen
            int level = extractLevelNumber(nextMapFile);
            int idx = (level > 0) ? (level - 1) % bgFiles.length : 0;
            loadBackgroundTexture(idx);

        } catch (Exception e) {
            Gdx.app.log("DialogueScreen", "Could not load textures: " + e.getMessage());
        }
    }

    /**
     * Load background texture by index (no random switching anymore).
     */
    private void loadBackgroundTexture(int index) {
        if (bgFiles == null || bgFiles.length == 0) return;

        // Dispose old
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
            backgroundTexture = null;
        }

        String bgPath = bgFiles[Math.floorMod(index, bgFiles.length)];
        if (Gdx.files.internal(bgPath).exists()) {
            backgroundTexture = new Texture(Gdx.files.internal(bgPath));
        } else {
            Gdx.app.log("DialogueScreen", "Background not found: " + bgPath);
        }
    }

    /**
     * Parse "level-7.properties" -> 7
     */
    private int extractLevelNumber(String mapFile) {
        try {
            int dash = mapFile.indexOf('-');
            int dot = mapFile.indexOf('.');
            if (dash == -1 || dot == -1 || dash + 1 >= dot) return -1;
            return Integer.parseInt(mapFile.substring(dash + 1, dot));
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Build the UI elements.
     */
    private void buildUI() {
        // Main table for dialogue box at bottom
        dialogueBox = new Table();
        dialogueBox.setFillParent(true);
        dialogueBox.bottom();

        // Inner table for content
        Table innerBox = new Table();
        // Create a dark semi-transparent background
        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        bgPixmap.setColor(0, 0, 0, 0.8f);
        bgPixmap.fill();
        Texture bgTexture = new Texture(bgPixmap);
        bgPixmap.dispose();
        innerBox.setBackground(new TextureRegionDrawable(new TextureRegion(bgTexture)));
        innerBox.pad(20);

        // Name label
        Label.LabelStyle nameStyle = new Label.LabelStyle(font, Color.YELLOW);
        nameLabel = new Label("", nameStyle);
        nameLabel.setFontScale(1.5f);

        // Content label
        Label.LabelStyle contentStyle = new Label.LabelStyle(font, Color.WHITE);
        contentLabel = new Label("", contentStyle);
        contentLabel.setWrap(true);
        contentLabel.setFontScale(1.2f);

        innerBox.add(nameLabel).left().padBottom(10).row();
        innerBox.add(contentLabel).width(Gdx.graphics.getWidth() - 100).left();

        dialogueBox.add(innerBox).width(Gdx.graphics.getWidth() - 40).height(150).padBottom(20);
        stage.addActor(dialogueBox);

        // Skip button at top right
        TextButton skipBtn = new TextButton("SKIP >>", game.getSkin());
        skipBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                endDialogue();
            }
        });

        Table topRight = new Table();
        topRight.setFillParent(true);
        topRight.top().right();
        topRight.add(skipBtn).pad(20);
        stage.addActor(topRight);

        // Hint label
        Label.LabelStyle hintStyle = new Label.LabelStyle(font, Color.GRAY);
        Label hintLabel = new Label("Click or press SPACE to continue...", hintStyle);

        Table bottomHint = new Table();
        bottomHint.setFillParent(true);
        bottomHint.bottom().right();
        bottomHint.add(hintLabel).padBottom(180).padRight(50);
        stage.addActor(bottomHint);
    }

    /**
     * Start displaying a dialogue line.
     */
    private void startLine(int index) {
        if (index >= dialogueLines.size()) {
            endDialogue();
            return;
        }

        currentLineIndex = index;
        DialogueLine line = dialogueLines.get(index);

        nameLabel.setText(line.speakerName);
        fullText = line.content;
        displayedText = "";
        charIndex = 0;
        charTimer = 0;
        lineComplete = false;
        contentLabel.setText("");
    }

    /**
     * Complete the current line immediately.
     */
    private void completeLine() {
        displayedText = fullText;
        contentLabel.setText(displayedText);
        lineComplete = true;
    }

    /**
     * Advance to next line or end dialogue.
     */
    private void nextLine() {
        if (currentLineIndex + 1 < dialogueLines.size()) {
            startLine(currentLineIndex + 1);
        } else {
            endDialogue();
        }
    }

    /**
     * End dialogue and proceed to game.
     */
    private void endDialogue() {
        game.goToGame(nextMapFile);
    }

    @Override
    public void render(float delta) {
        // Clear screen with dark background
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Handle input
        if (Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (lineComplete) {
                nextLine();
            } else {
                completeLine();
            }
        }

        // Typewriter effect
        if (!lineComplete) {
            charTimer += delta;
            while (charTimer >= charDelay && charIndex < fullText.length()) {
                charTimer -= charDelay;
                charIndex++;
                displayedText = fullText.substring(0, charIndex);
                contentLabel.setText(displayedText);
            }
            if (charIndex >= fullText.length()) {
                lineComplete = true;
            }
        }

        // Draw background and portraits
        batch.begin();

        // Background (fixed per level)
        if (backgroundTexture != null) {
            batch.draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }

        // Portraits
        if (leftPortrait != null && currentLineIndex < dialogueLines.size()) {
            DialogueLine line = dialogueLines.get(currentLineIndex);
            float portraitSize = 300;

            float alpha = line.speakerSide.equals("left") ? 1f : 0.5f;
            batch.setColor(1, 1, 1, alpha);
            batch.draw(leftPortrait, 50,
                    Gdx.graphics.getHeight() / 2f - portraitSize / 2,
                    portraitSize, portraitSize);

            // 右边公主图片使用加法混合模式去除黑色背景
            if (rightPortrait != null) {
                alpha = line.speakerSide.equals("right") ? 1f : 0.5f;
                batch.setColor(alpha, alpha, alpha, 1f);

                batch.end();
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
                batch.begin();
                batch.draw(rightPortrait,
                        Gdx.graphics.getWidth() - 350,
                        Gdx.graphics.getHeight() / 2f - portraitSize / 2,
                        portraitSize, portraitSize);
                batch.end();

                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
                batch.begin();
            }

            batch.setColor(1, 1, 1, 1);
        }
        batch.end();

        // Draw UI
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void hide() {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void dispose() {
        stage.dispose();
        if (leftPortrait != null) leftPortrait.dispose();
        if (rightPortrait != null && rightPortrait != leftPortrait) rightPortrait.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
    }
}
