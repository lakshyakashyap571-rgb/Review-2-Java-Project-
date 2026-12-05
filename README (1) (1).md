# नुक्कड़ (Nukkad): Chai pe charcha, dil se dil tak

An Indian, retro-themed **AI chatbot** built in Java. Instead of a formal assistant, you walk into a *mohalla*:
chat with **Pinky Sakhi** on the terrace, **Sharma Aunty** on her balcony, **Chintu Bhaiya** at the chai tapri, and
unlock **Dadi Maa** as your friendship grows. Hinglish slang, gossip, jokes and small games make it easy for
introverts and lonely people to open up, one comfortable step at a time.

## Features
- 4 characters with their own voice, slang and theme colours (Dadi unlocks at Bond 15)
- Hinglish and Devanagari input; mood detection (sad, lonely, anxious, angry, tired, happy, bored, love)
- Emotional depth: reflective replies, gentle follow-up questions, a "Mann ka mausam" mood strip
- **Dosti ka pyaala**: a chai-cup bond meter with 4 levels (Naye Padosi, Chai Dost, Pakke Dost, Dil Ke Kareeb)
- 4 mini games inside the chat: Paheli (riddles), Sach ya Jhooth, Dil ke Sawaal (heart-to-heart cards), Kahani Jodo (story together)
- **Safety first:** crisis phrases get a caring response with Tele-MANAS 14416 / 1-800-891-4416 and emergency 112;
  the bot always says it is an AI and nudges users toward real friends and family
- Works fully offline with the built-in brain; optional LLM mode for deeper conversations
- Responsive: phone and desktop

## Requirements
JDK 17 or newer and a browser. No other libraries.

## Run
```bash
git clone https://github.com/lakshyakashyap571-rgb/java-review-1.git
cd java-review-1/nukkad          # the folder that contains src/ and web/
javac -d out src/com/nukkad/*.java
java -cp out com.nukkad.Server   # open http://localhost:8080
```
Optional port: `java -cp out com.nukkad.Server 9090`.

### Optional: LLM brain
Set `LLM_API_KEY` (and optionally `LLM_MODEL`) before starting. Normal chat is then answered by the Anthropic Messages API
in the character's voice; games and crisis replies still use the built-in brain. Without a key (or on any error) the
built-in brain is used automatically.
```bash
export LLM_API_KEY=your_key        # Windows: set LLM_API_KEY=your_key
```

## Tests
54 automated checks (intents and moods, safety, bond levels, personas, emotional flow, all 4 games, server validation) with no extra libraries:
```bash
javac -d out src/com/nukkad/*.java
java -cp out com.nukkad.BrainTest      # prints PASS/FAIL per check, exit code 0 = all passed
```

## Project structure
```
src/com/nukkad/Brain.java    personas, intent + mood detection, games, safety, bond levels
src/com/nukkad/Server.java   JDK HttpServer, JSON API: /api/start, /api/switch, /api/chat
src/com/nukkad/Llm.java      optional LLM hook (falls back to Brain)
src/com/nukkad/BrainTest.java  automated tests (no JUnit needed)
web/index.html               retro Indian UI (HTML, CSS, JS)
docs/screenshots/            screenshots
```

## How it works
1. The browser sends `{sid, text}` to `/api/chat`; each visitor has an in-memory `Session` (name, bond, moods, game state).
2. `Brain.chat` checks safety first, then an active game, then game/menu commands, then intent and mood.
3. Replies are built from the character's voice (opener, core line, closer or signature line) so every character sounds different.
4. The server returns messages, quick-reply chips, bond level and mood strip; the UI plays them with a typing animation.

## Limitations / future work
Chats are kept in memory only (no database yet); MySQL chat history via JDBC and a Servlet version are planned.
The built-in brain is rule-based; the optional LLM mode gives more natural conversation. Not a substitute for professional help.
