package com.nova.command;

import com.nova.ai.AIEngine;
import com.nova.gui.NovaGUI;
import com.nova.logging.NovaLogger;
import com.nova.system.*;

import java.time.*;
import java.time.format.*;
import java.util.*;

/**
 * Command Processor Module
 * Parses natural language commands and routes to appropriate handlers
 */
public class CommandProcessor {

    private final NovaGUI gui;
    private final SystemController systemController;
    private final VolumeController volumeController;
    private final BrowserController browserController;
    private final FileController fileController;
    private final AIEngine aiEngine;

    // Command history for learning
    private final List<String> commandHistory = new ArrayList<>();

    public CommandProcessor(NovaGUI gui) {
        this.gui = gui;
        this.systemController = new SystemController();
        this.volumeController  = new VolumeController();
        this.browserController = new BrowserController();
        this.fileController    = new FileController();
        this.aiEngine          = new AIEngine();
    }

    /**
     * Process a natural language command and return response
     */
    public String process(String rawCommand) {
        if (rawCommand == null || rawCommand.trim().isEmpty()) {
            return "I didn't catch that. Could you repeat?";
        }

        String command = rawCommand.trim().toLowerCase();
        commandHistory.add(rawCommand);
        NovaLogger.log("CMD", "Processing: " + rawCommand);

        try {
            // ── DATE & TIME ────────────────────────────────────────────────
            if (matches(command, "time", "what time", "current time", "tell me the time")) {
                return getTime();
            }
            if (matches(command, "date", "today's date", "what day", "current date", "what is today")) {
                return getDate();
            }
            if (matches(command, "day", "what day is it")) {
                return getDay();
            }

            // ── GREETINGS ─────────────────────────────────────────────────
            if (matches(command, "hello", "hi", "hey", "hey nova", "good morning", "good evening", "good afternoon")) {
                return getGreeting();
            }
            if (matches(command, "how are you", "how are you doing", "are you okay")) {
                return "I'm Nova, and I'm doing great! Ready to help you with anything. What do you need?";
            }
            if (matches(command, "your name", "who are you", "what are you", "introduce yourself")) {
                return "I'm Nova, your personal AI assistant. I can open applications, search the web, control your system, tell you the time and date, and much more. Just ask!";
            }

            // ── SYSTEM: OPEN APPLICATIONS ─────────────────────────────────
            if (contains(command, "open chrome", "launch chrome", "start chrome", "open google chrome")) {
                return systemController.openApplication("chrome");
            }
            if (contains(command, "open firefox", "launch firefox")) {
                return systemController.openApplication("firefox");
            }
            if (contains(command, "open notepad", "launch notepad", "open text editor")) {
                return systemController.openApplication("notepad");
            }
            if (contains(command, "open calculator", "launch calculator", "open calc")) {
                return systemController.openApplication("calculator");
            }
            if (contains(command, "open file explorer", "open explorer", "open my files", "open files")) {
                return systemController.openApplication("explorer");
            }
            if (contains(command, "open task manager", "open taskmanager")) {
                return systemController.openApplication("taskmgr");
            }
            if (contains(command, "open paint", "launch paint", "open ms paint")) {
                return systemController.openApplication("paint");
            }
            if (contains(command, "open word", "open microsoft word", "launch word")) {
                return systemController.openApplication("winword");
            }
            if (contains(command, "open excel", "open microsoft excel", "launch excel")) {
                return systemController.openApplication("excel");
            }
            if (contains(command, "open powerpoint", "open microsoft powerpoint")) {
                return systemController.openApplication("powerpnt");
            }
            if (contains(command, "open cmd", "open command prompt", "open terminal", "open command line")) {
                return systemController.openApplication("cmd");
            }
            if (contains(command, "open vlc", "launch vlc")) {
                return systemController.openApplication("vlc");
            }
            if (contains(command, "open spotify", "launch spotify")) {
                return systemController.openApplication("spotify");
            }
            if (contains(command, "open vs code", "open vscode", "open visual studio code")) {
                return systemController.openApplication("code");
            }
            if (contains(command, "open settings", "open windows settings")) {
                return systemController.runCommand("ms-settings:");
            }

            // ── SYSTEM: POWER ─────────────────────────────────────────────
            if (contains(command, "shutdown", "shut down", "turn off computer", "power off")) {
                return systemController.shutdownSystem(false);
            }
            if (contains(command, "restart", "reboot", "restart computer")) {
                return systemController.shutdownSystem(true);
            }
            if (contains(command, "lock", "lock computer", "lock screen")) {
                return systemController.lockScreen();
            }
            if (contains(command, "sleep", "put to sleep", "hibernate")) {
                return systemController.sleepSystem();
            }
            if (contains(command, "sign out", "log out", "logout")) {
                return systemController.signOut();
            }

            // ── VOLUME CONTROL ────────────────────────────────────────────
            if (contains(command, "increase volume", "volume up", "louder", "turn up volume", "raise volume")) {
                return volumeController.increaseVolume(10);
            }
            if (contains(command, "decrease volume", "volume down", "quieter", "turn down volume", "lower volume")) {
                return volumeController.decreaseVolume(10);
            }
            if (contains(command, "mute", "mute volume", "mute sound", "silence")) {
                return volumeController.muteVolume();
            }
            if (contains(command, "unmute", "unmute volume", "unmute sound")) {
                return volumeController.unmuteVolume();
            }
            if (contains(command, "max volume", "maximum volume", "full volume")) {
                return volumeController.setVolume(100);
            }
            if (contains(command, "half volume", "50% volume", "medium volume")) {
                return volumeController.setVolume(50);
            }

            // ── BROWSER / WEBSITES ────────────────────────────────────────
            if (contains(command, "open google", "go to google", "search google", "google.com")) {
                return browserController.openWebsite("https://www.google.com");
            }
            if (contains(command, "open youtube", "go to youtube", "youtube.com")) {
                return browserController.openWebsite("https://www.youtube.com");
            }
            if (contains(command, "open gmail", "go to gmail")) {
                return browserController.openWebsite("https://mail.google.com");
            }
            if (contains(command, "open facebook", "go to facebook")) {
                return browserController.openWebsite("https://www.facebook.com");
            }
            if (contains(command, "open twitter", "go to twitter", "open x", "go to x.com")) {
                return browserController.openWebsite("https://www.x.com");
            }
            if (contains(command, "open github", "go to github")) {
                return browserController.openWebsite("https://www.github.com");
            }
            if (contains(command, "open whatsapp", "go to whatsapp", "whatsapp web")) {
                return browserController.openWebsite("https://web.whatsapp.com");
            }
            if (contains(command, "open netflix", "go to netflix")) {
                return browserController.openWebsite("https://www.netflix.com");
            }
            if (contains(command, "open amazon", "go to amazon")) {
                return browserController.openWebsite("https://www.amazon.com");
            }
            if (contains(command, "open wikipedia", "go to wikipedia")) {
                return browserController.openWebsite("https://www.wikipedia.org");
            }
            if (contains(command, "open stackoverflow", "go to stackoverflow", "stack overflow")) {
                return browserController.openWebsite("https://www.stackoverflow.com");
            }
            if (contains(command, "open chatgpt", "go to chatgpt")) {
                return browserController.openWebsite("https://chat.openai.com");
            }

            // Search queries
            if (contains(command, "search for", "google search", "search on google")) {
                String query = extractAfter(command, "search for", "google search", "search on google");
                if (!query.isEmpty()) {
                    return browserController.searchGoogle(query);
                }
            }
            if (contains(command, "youtube search", "search on youtube", "search youtube for")) {
                String query = extractAfter(command, "youtube search", "search on youtube", "search youtube for");
                if (!query.isEmpty()) {
                    return browserController.searchYouTube(query);
                }
            }
            if (contains(command, "open website", "go to website", "navigate to")) {
                String url = extractAfter(command, "open website", "go to website", "navigate to");
                if (!url.isEmpty()) {
                    if (!url.startsWith("http")) url = "https://" + url;
                    return browserController.openWebsite(url);
                }
            }

            // ── FILES ─────────────────────────────────────────────────────
            if (contains(command, "open file", "open document")) {
                String filename = extractAfter(command, "open file", "open document");
                if (!filename.isEmpty()) {
                    return fileController.openFile(filename);
                }
            }
            if (contains(command, "search file", "find file", "look for file")) {
                String filename = extractAfter(command, "search file", "find file", "look for file");
                if (!filename.isEmpty()) {
                    return fileController.searchFile(filename);
                }
            }

            // ── SYSTEM INFO ───────────────────────────────────────────────
            if (contains(command, "battery", "battery status", "battery level")) {
                return systemController.getBatteryStatus();
            }
            if (contains(command, "ip address", "my ip", "what is my ip")) {
                return systemController.getIPAddress();
            }
            if (contains(command, "system info", "computer info", "about this computer", "pc info")) {
                return systemController.getSystemInfo();
            }
            if (contains(command, "running processes", "what's running", "active processes")) {
                return systemController.getRunningProcesses();
            }
            if (contains(command, "disk space", "storage space", "free space")) {
                return systemController.getDiskSpace();
            }

            // ── SCREENSHOT ────────────────────────────────────────────────
            if (contains(command, "take screenshot", "capture screen", "screenshot")) {
                return systemController.takeScreenshot();
            }

            // ── CALCULATOR EXPRESSIONS ────────────────────────────────────
            if (command.matches(".*\\d+\\s*[+\\-*/]\\s*\\d+.*")) {
                return calculateExpression(command);
            }
            if (contains(command, "calculate", "compute", "what is", "solve")) {
                if (command.matches(".*[0-9].*")) {
                    return calculateExpression(command);
                }
            }

            // ── WEATHER ───────────────────────────────────────────────────
            if (contains(command, "weather", "temperature", "forecast")) {
                String city = extractAfter(command, "weather in", "temperature in", "forecast for");
                if (city.isEmpty()) city = "your city";
                return browserController.openWebsite("https://www.google.com/search?q=weather+" + city.replace(" ", "+"));
            }

            // ── FUN COMMANDS ──────────────────────────────────────────────
            if (contains(command, "tell me a joke", "joke", "make me laugh", "say something funny")) {
                return getRandomJoke();
            }
            if (contains(command, "flip a coin", "coin flip", "heads or tails")) {
                return Math.random() > 0.5 ? "🪙 Heads!" : "🪙 Tails!";
            }
            if (contains(command, "roll a dice", "roll dice", "random number")) {
                int dice = (int)(Math.random() * 6) + 1;
                return "🎲 You rolled a " + dice + "!";
            }

            // ── HISTORY ───────────────────────────────────────────────────
            if (contains(command, "command history", "what did i say", "last command")) {
                int size = commandHistory.size();
                if (size <= 1) return "No previous commands found.";
                return "Last " + Math.min(5, size - 1) + " commands:\n" +
                    String.join("\n", commandHistory.subList(Math.max(0, size - 6), size - 1));
            }

            // ── HELP ──────────────────────────────────────────────────────
            if (contains(command, "help", "what can you do", "commands", "capabilities")) {
                return getHelpText();
            }

            // ── GOODBYE ───────────────────────────────────────────────────
            if (contains(command, "goodbye", "bye", "exit", "quit", "close nova", "stop")) {
                return "Goodbye! Have a wonderful day! 👋";
            }

            // ── AI FALLBACK ───────────────────────────────────────────────
            return aiEngine.query(rawCommand);

        } catch (Exception e) {
            NovaLogger.log("ERROR", "Command processing error: " + e.getMessage());
            return "I encountered an error processing that command: " + e.getMessage();
        }
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private boolean matches(String command, String... patterns) {
        for (String p : patterns) {
            if (command.equals(p) || command.endsWith(p) || command.startsWith(p)) return true;
        }
        return false;
    }

    private boolean contains(String command, String... patterns) {
        for (String p : patterns) {
            if (command.contains(p)) return true;
        }
        return false;
    }

    private String extractAfter(String command, String... prefixes) {
        for (String prefix : prefixes) {
            int idx = command.indexOf(prefix);
            if (idx != -1) {
                String after = command.substring(idx + prefix.length()).trim();
                if (!after.isEmpty()) return after;
            }
        }
        return "";
    }

    private String getTime() {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm:ss a"));
        return "The current time is " + time + " ⏰";
    }

    private String getDate() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));
        return "Today is " + date + " 📅";
    }

    private String getDay() {
        String day = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE"));
        return "Today is " + day + "! 📆";
    }

    private String getGreeting() {
        int hour = LocalTime.now().getHour();
        String timeOfDay = hour < 12 ? "morning" : hour < 17 ? "afternoon" : "evening";
        String[] greetings = {
            "Good " + timeOfDay + "! I'm Nova, ready to help you!",
            "Hey there! Nova at your service!",
            "Hello! What can I do for you today?",
            "Hi! Good " + timeOfDay + "! How can I assist you?"
        };
        return greetings[(int)(Math.random() * greetings.length)];
    }

    private String calculateExpression(String command) {
        try {
            // Extract math expression
            String expr = command.replaceAll("[^0-9+\\-*/().]", "").trim();
            if (expr.isEmpty()) return "Please provide a math expression to calculate.";

            // Simple evaluator using JavaScript engine
            javax.script.ScriptEngine engine = new javax.script.ScriptEngineManager().getEngineByName("JavaScript");
            Object result = engine.eval(expr);
            return "🧮 " + expr + " = " + result;
        } catch (Exception e) {
            return "I couldn't calculate that. Please use format like: 10 + 5 or 100 / 4";
        }
    }

    private String getRandomJoke() {
        String[] jokes = {
            "Why don't scientists trust atoms?\nBecause they make up everything! 😄",
            "I told my computer I needed a break.\nNow it won't stop sending me Kit-Kat ads! 🍫",
            "Why did the programmer quit his job?\nBecause he didn't get arrays! 😂",
            "What do you call a sleeping dinosaur?\nA dino-snore! 🦕",
            "Why don't eggs tell jokes?\nBecause they'd crack each other up! 🥚",
            "I'm reading a book about anti-gravity.\nIt's impossible to put down! 📚",
            "Why did Java break up with JavaScript?\nToo much drama, different types! ☕"
        };
        return jokes[(int)(Math.random() * jokes.length)];
    }

    private String getHelpText() {
        return """
            🤖 Here's what I can do for you:
            
            ⏰ TIME & DATE
            • "What time is it?" / "What's today's date?"
            
            📱 OPEN APPS
            • "Open Chrome/Firefox/Notepad/Calculator/File Explorer"
            • "Open VS Code/Spotify/VLC/Word/Excel"
            
            🌐 WEBSITES
            • "Open Google/YouTube/Gmail/GitHub"
            • "Search for [topic]" / "Search YouTube for [video]"
            
            🔊 VOLUME
            • "Increase/Decrease volume" / "Mute/Unmute"
            • "Set volume to 50%" / "Max volume"
            
            💻 SYSTEM
            • "Shutdown/Restart/Lock/Sleep"
            • "Battery status" / "System info" / "My IP address"
            • "Take screenshot" / "Disk space"
            
            🔢 CALCULATE
            • "Calculate 25 * 4" / "What is 100 / 5?"
            
            💬 Just ask me anything else — I'll try my best!
            """;
    }
}
