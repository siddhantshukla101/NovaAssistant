# 🤖 Nova AI Assistant — Complete Setup Guide

## What is Nova?
Nova is a **voice-controlled AI assistant** for Windows, built in Java.  
It can open apps, search the web, control volume, tell you time/date, execute system commands, and respond to natural language — all through voice or text input.

---

## 📋 Prerequisites

| Requirement | Version | Download Link |
|-------------|---------|---------------|
| Java JDK | 17 or higher | https://adoptium.net/ |
| Maven (optional) | 3.6+ | https://maven.apache.org/ |
| Windows OS | 10 / 11 | — |
| Microphone | Any | For voice input |

---

## 🚀 Quick Start (5 Minutes)

### Step 1: Install Java

1. Go to **https://adoptium.net/**
2. Download **Eclipse Temurin 17 LTS** (Windows x64 .msi)
3. Run the installer — check ✅ "Add to PATH" and ✅ "Set JAVA_HOME"
4. Verify: Open Command Prompt → type `java -version`
   ```
   openjdk version "17.0.x" ...
   ```

### Step 2: Get the Project

If downloaded as ZIP:
```
1. Extract NovaAssistant.zip to C:\NovaAssistant\
2. Navigate into the folder
```

### Step 3: Build & Run

**Option A — Using the batch file (Easiest):**
```bat
Double-click run.bat
```

**Option B — Using Maven:**
```bat
cd C:\NovaAssistant
mvn clean package
java -jar target\NovaAssistant.jar
```

**Option C — Manual compile (no Maven needed):**
```bat
cd C:\NovaAssistant
mkdir bin
dir /s /b src\main\java\*.java > sources.txt
javac -d bin -encoding UTF-8 @sources.txt
jar cfe target\NovaAssistant.jar com.nova.Main -C bin .
java -jar target\NovaAssistant.jar
```

---

## 🎤 Setting Up Voice Input (Google Speech-to-Text)

Nova works **without any API keys** using text input. To enable voice, follow these steps:

### Get Google Speech-to-Text API Key

1. Go to **https://console.cloud.google.com/**
2. Create a new project (e.g., "Nova Assistant")
3. Enable **Cloud Speech-to-Text API**:
   - Go to "APIs & Services" → "Enable APIs"
   - Search "Cloud Speech-to-Text API" → Enable
4. Create credentials:
   - Go to "APIs & Services" → "Credentials"
   - Click "Create Credentials" → "API Key"
   - Copy your API key
5. Open Nova → Click ⚙ Settings → Paste key in "Google Speech API Key" → Save

> **Cost:** Google gives $300 free credits. Speech-to-Text is also free for up to 60 min/month.

---

## 🧠 Setting Up AI Responses (OpenAI — Optional)

Without OpenAI, Nova uses built-in pattern matching + web search suggestions.  
With OpenAI, Nova gives intelligent natural language answers.

1. Go to **https://platform.openai.com/**
2. Sign up / Log in
3. Go to "API Keys" → "Create new secret key"
4. Copy the key (starts with `sk-...`)
5. Open Nova → ⚙ Settings → Paste in "OpenAI API Key" → Save

> **Cost:** GPT-3.5-turbo is very cheap (~$0.002 per 1000 tokens = fraction of a cent per command)

---

## 🗂️ Project Structure

```
NovaAssistant/
│
├── src/main/java/com/nova/
│   ├── Main.java                    ← Entry point
│   │
│   ├── gui/
│   │   ├── NovaGUI.java             ← Main window (Swing)
│   │   ├── AnimatedMicButton.java   ← Mic button with animation
│   │   ├── StatusPanel.java         ← Status indicator
│   │   └── SettingsDialog.java      ← Settings window
│   │
│   ├── voice/
│   │   ├── VoiceInput.java          ← Microphone → Google STT
│   │   └── TextToSpeech.java        ← Text → Windows SAPI voice
│   │
│   ├── command/
│   │   └── CommandProcessor.java    ← NLP parser & command router
│   │
│   ├── system/
│   │   ├── SystemController.java    ← Open apps, shutdown, screenshots
│   │   ├── VolumeController.java    ← Volume control
│   │   ├── BrowserController.java   ← Open websites
│   │   └── FileController.java      ← Search & open files
│   │
│   ├── ai/
│   │   └── AIEngine.java            ← OpenAI integration + fallback
│   │
│   ├── utils/
│   │   └── ConfigManager.java       ← Settings persistence
│   │
│   └── logging/
│       └── NovaLogger.java          ← Log to file + console
│
├── logs/                            ← Auto-created log files
├── nova_config.properties           ← Auto-created config file
├── pom.xml                          ← Maven build file
├── run.bat                          ← Windows launcher script
└── SETUP_GUIDE.md                   ← This file
```

---

## 💬 Sample Commands

### ⏰ Time & Date
```
"What time is it?"
"What's today's date?"
"What day is it?"
```

### 📱 Open Applications
```
"Open Chrome"
"Open Notepad"
"Open File Explorer"
"Open Calculator"
"Open VS Code"
"Open Spotify"
"Open Task Manager"
"Open Command Prompt"
"Open Paint"
"Open Word"
```

### 🌐 Websites
```
"Open Google"
"Open YouTube"
"Open Gmail"
"Open GitHub"
"Open WhatsApp"
"Search for Python tutorials"
"Search YouTube for lo-fi music"
"Open website stackoverflow.com"
```

### 🔊 Volume
```
"Increase volume"
"Decrease volume"
"Mute"
"Unmute"
"Max volume"
"Set volume to 50%"
```

### 💻 System Control
```
"Shutdown" / "Restart"
"Lock screen"
"Sleep"
"Take screenshot"
"Battery status"
"System info"
"My IP address"
"Disk space"
"Running processes"
```

### 🔢 Math
```
"Calculate 25 * 4"
"What is 100 divided by 5?"
"150 + 270"
```

### 🎉 Fun
```
"Tell me a joke"
"Flip a coin"
"Roll a dice"
"Hello" / "Good morning"
"Help" — shows all commands
```

---

## 🛠️ Troubleshooting

### Java not found
```
Set JAVA_HOME: System Properties → Environment Variables → 
New System Variable → JAVA_HOME = C:\Program Files\Java\jdk-17
Add to PATH: %JAVA_HOME%\bin
```

### Microphone not working
- Check Windows Settings → Privacy → Microphone → Allow apps to access microphone
- Make sure microphone is set as default recording device

### Voice not responding (TTS)
- Nova uses Windows built-in speech synthesis (no internet needed)
- Check: Control Panel → Speech Recognition → Text to Speech
- Make sure a voice is installed (David or Zira for English)

### Maven build fails
- Install Maven: https://maven.apache.org/install.html
- OR use Option C (manual compile) from Quick Start

### Application won't open ("Open Chrome" fails)
- Chrome must be installed at standard path
- OR try: "Open website google.com" as alternative
- For non-standard installations, update path in SystemController.java

---

## 🔧 Configuration File

`nova_config.properties` is auto-created on first run:

```properties
google.speech.api.key=YOUR_KEY_HERE
openai.api.key=YOUR_KEY_HERE
tts.enabled=true
wake.word.enabled=false
theme=dark
volume.step=10
voice.language=en-US
```

Edit directly OR use Settings dialog in the app.

---

## 📈 Extending Nova

### Add a new command
In `CommandProcessor.java`, add inside the `process()` method:
```java
if (contains(command, "your trigger phrase")) {
    // Your logic here
    return "Response to user";
}
```

### Add a new application
In `SystemController.java`, add to the `switch` statement in `openApplication()`:
```java
case "myapp" -> "C:\\Path\\To\\MyApp.exe";
```

---

## 📄 License
This project is open-source. Use, modify, and distribute freely.

---

## 🆘 Support
- Check `logs/nova_YYYYMMDD.log` for detailed error information
- Review error messages shown in the Nova Response area

---

*Built with ❤️ using Java Swing + Google Speech API + Windows SAPI*
