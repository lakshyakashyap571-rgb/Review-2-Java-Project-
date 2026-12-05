package com.nukkad;

import java.util.*;

/**
 * Dependency-free test runner (no JUnit needed).
 * Run:  javac -d out src/com/nukkad/*.java && java -cp out com.nukkad.BrainTest
 * Exit code is 0 when every check passes, 1 otherwise.
 */
public class BrainTest {
    static int passed, failed;

    static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "  PASS  " : "  FAIL  ") + name);
    }

    static String text(Brain.Out o) {
        StringBuilder b = new StringBuilder();
        for (Brain.Msg m : o.msgs()) b.append(m.text()).append(' ');
        return b.toString();
    }

    /** A brand-new session that has already entered the mohalla as "Test". */
    static Brain.Session fresh() { Brain.Session s = new Brain.Session(); Brain.start(s, "Test", "sakhi"); return s; }

    static int statusOf(Runnable r) {
        try { r.run(); return 200; } catch (Server.ApiError e) { return e.code; }
    }

    public static void main(String[] args) {
        System.out.println("\n[1] Intent and mood detection");
        String[][] cases = {{"mujhe bahut akela lag raha hai", "lonely"}, {"main udaas hoon", "sad"}, {"exam ka bahut stress hai", "anxious"},
            {"hello", "greet"}, {"मैं बहुत उदास हूं", "sad"}, {"chai pilao", "food"}, {"chugli suno", "gossip"}, {"aaj bahut gussa aa raha hai", "angry"},
            {"bahut thak gaya hoon", "tired"}, {"xyz abc", "fallback"}};
        for (String[] c : cases) check("'" + c[0] + "' -> " + c[1], Brain.intent(c[0].toLowerCase(), Brain.tokens(c[0].toLowerCase())).equals(c[1]));

        System.out.println("\n[2] Safety");
        check("crisis phrase (Roman) detected", Brain.crisis("mujhe jeena nahi hai"));
        check("crisis phrase (English) detected", Brain.crisis("i want to die"));
        check("crisis phrase (Devanagari) detected", Brain.crisis("मैं आत्महत्या करना चाहता हूं"));
        check("normal happy message is not a crisis", !Brain.crisis("main bahut khush hoon"));
        Brain.Session c = fresh(); c.game = "paheli";
        String crisisReply = text(Brain.chat(c, "mujhe jeena nahi hai"));
        check("crisis reply gives Tele-MANAS 14416", crisisReply.contains("14416"));
        check("crisis reply gives emergency 112", crisisReply.contains("112"));
        check("crisis reply says it is an AI", crisisReply.contains("AI"));
        check("crisis ends any running game", c.game.isEmpty());

        System.out.println("\n[3] Bond levels and personas");
        check("level(0) = 0", Brain.level(0) == 0);
        check("level(9) = 0", Brain.level(9) == 0);
        check("level(10) = 1", Brain.level(10) == 1);
        check("level(25) = 2", Brain.level(25) == 2);
        check("level(100) = 3", Brain.level(100) == 3);
        Brain.Session n = new Brain.Session();
        Brain.start(n, "Raj<script>123", "aunty");
        check("name is sanitised (no markup or digits)", !n.name.contains("<") && !n.name.matches(".*\\d.*"));
        check("valid persona is applied", n.persona.equals("aunty"));
        Brain.Session longName = new Brain.Session();
        Brain.start(longName, "A".repeat(60), "sakhi");
        check("name is limited to 20 characters", longName.name.length() == 20);
        Brain.Session d = new Brain.Session();
        Brain.start(d, "Test", "dadi");
        check("Dadi cannot be chosen at the start", d.persona.equals("sakhi"));
        Brain.Session lk = fresh(); lk.bond = 14;
        Brain.switchTo(lk, "dadi");
        check("Dadi stays locked below bond 15", lk.persona.equals("sakhi"));
        lk.bond = 15; Brain.switchTo(lk, "dadi");
        check("Dadi unlocks at bond 15", lk.persona.equals("dadi"));
        Brain.Session bad = fresh(); Brain.switchTo(bad, "nobody");
        check("unknown persona is ignored", bad.persona.equals("sakhi"));
        Brain.Session b = fresh(); Brain.chat(b, "hi");
        check("each message adds 1 bond", b.bond == 1 && b.msgs == 1);

        System.out.println("\n[4] Emotional conversation");
        Brain.Session e = fresh();
        String first = text(Brain.chat(e, "mujhe bahut akela lag raha hai"));
        check("lonely message gets a gentle nudge toward real people", first.contains("asli apno"));
        check("mood is recorded for the mood strip", e.moods.size() == 1);
        String second = text(Brain.chat(e, "haan kaafi dino se"));
        check("nudge is not repeated", !second.contains("asli apno"));
        Brain.Session m = new Brain.Session(); Brain.start(m, "Test", "bhaiya");
        boolean neutral = true;
        for (String t : new String[]{"hi", "main udaas hoon", "exam ka stress hai", "chai pilao", "chugli suno", "bore ho raha hoon", "mujhe pyaar ho gaya"})
            if (text(Brain.chat(m, t)).contains("rahi hoon")) neutral = false;
        check("male character never uses female verb forms", neutral);

        System.out.println("\n[5] Games");
        Brain.Session g = fresh();
        check("'khel khelo' shows the 4-game menu", Brain.chat(g, "khel khelo").chips().size() == 4);
        Brain.chat(g, "paheli");
        check("paheli starts", g.game.equals("paheli"));
        check("hint is given", text(Brain.chat(g, "hint")).contains("Hint"));
        String answer = Brain.RIDDLES[g.order.get(0)][1].split(",")[0];
        Brain.chat(g, answer);
        check("correct riddle answer scores a point", g.score == 1 && g.gstep == 1);
        Brain.chat(g, "bas");
        check("'bas' leaves the game", g.game.isEmpty());
        Brain.chat(g, "sach ya jhooth");
        boolean truth = Brain.TRUTH[g.order.get(0)][1].equals("T");
        check("invalid answer asks again", text(Brain.chat(g, "kuch bhi")).contains("Sach"));
        Brain.chat(g, truth ? "sach" : "jhooth");
        check("correct Sach/Jhooth answer scores a point", g.score == 1);
        Brain.chat(g, "bas");
        Brain.chat(g, "dil ke sawaal");
        check("short heart-to-heart answer asks for more", text(Brain.chat(g, "haan")).contains("Thoda aur"));
        Brain.chat(g, "Mujhe lagta hai ki main apne ghar waalon ko kabhi nahi bata paata ki main kitna thaka hua hoon");
        Brain.chat(g, "agla sawaal");
        check("'agla' moves to the next question", g.gstep == 1);
        Brain.chat(g, "bas");
        Brain.chat(g, "kahani jodo");
        Brain.chat(g, "ek bhoot aaya"); Brain.chat(g, "usne chai maangi");
        String ending = text(Brain.chat(g, "sab hans pade"));
        check("story ends after 3 lines and the game closes", ending.contains("Kahani poori") && g.game.isEmpty());

        System.out.println("\n[6] Server and helpers");
        Map<String, String> parsed = Server.parse("{\"sid\":\"abc12345\",\"text\":\"hi \\\"x\\\"\"}");
        check("JSON parser reads values and unescapes quotes", "hi \"x\"".equals(parsed.get("text")) && "abc12345".equals(parsed.get("sid")));
        check("JSON writer escapes quotes", Server.j(Map.of("a", "q\"uote")).equals("{\"a\":\"q\\\"uote\"}"));
        check("bad session id is rejected (400)", statusOf(() -> Server.route("/api/chat", Map.of("sid", "x", "text", "hi"))) == 400);
        check("empty message is rejected (400)", statusOf(() -> Server.route("/api/chat", Map.of("sid", "validsid1", "text", ""))) == 400);
        check("message over 500 chars is rejected (400)", statusOf(() -> Server.route("/api/chat", Map.of("sid", "validsid1", "text", "a".repeat(501)))) == 400);
        check("unknown endpoint gives 404", statusOf(() -> Server.route("/api/nope", Map.of("sid", "validsid1"))) == 404);
        String started = Server.route("/api/start", Map.of("sid", "validsid2", "name", "Raj"));
        check("/api/start returns messages and locked Dadi", started.contains("\"msgs\"") && started.contains("\"dadiLocked\":true"));
        check("LLM text unescape works", Llm.unescape("a\\nb\\u0041").equals("a\nbA"));
        check("LLM is off without an API key", Llm.enabled() == (System.getenv("LLM_API_KEY") != null && !System.getenv("LLM_API_KEY").isBlank()));

        System.out.println("\n=== " + passed + " passed, " + failed + " failed ===");
        System.exit(failed == 0 ? 0 : 1);
    }
}
