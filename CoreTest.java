import cz.phantom.minigames.core.*;
import java.util.*;

public class CoreTest {
    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static Lobby bots(int n) { Lobby l = new Lobby(); l.addBots(n); return l; }

    static Player run(Match m) {
        for (int i = 0; i < 20000 && m.phase() != Match.Phase.FINISHED; i++) {
            m.tick(0.05f);
            for (Player p : m.players()) check(p.x >= 0 && p.x <= 1 && p.y >= 0 && p.y <= 1, "mimo arénu " + m.type);
        }
        check(m.phase() == Match.Phase.FINISHED && m.aliveCount() == 1, "neskončilo " + m.type);
        return m.winner();
    }

    public static void main(String[] args) {
        check(GameType.values().length == 20, "20 her");
        for (GameType g : GameType.values())
            for (int n : new int[]{2, 3, 17, 500}) run(new Match(g, bots(n).players(), new Random(n)));

        Lobby l = new Lobby();
        check(!l.chat("!join Steve"), "zavřené lobby");
        l.open(10);
        check(l.chat("!JOIN Steve_1"), "join");
        check(!l.chat("!join steve_1"), "duplicita");
        check(!l.chat("!join ab") && !l.chat("!join a b") && !l.chat("ahoj"), "neplatné");
        check(!l.tick(9.9f) && l.tick(0.2f) && !l.isOpen(), "časovač");
        l.addBots(600);
        check(l.size() == 500, "limit");
        l.removeBots(1000);
        check(l.size() == 1, "boti pryč, divák zůstal");
        l.addBots(3);
        check(!new Match(GameType.CHAIRS, l.players(), new Random(1)).forceWinner("Bot_600"), "s diváky nelze ovlivnit");

        for (GameType g : GameType.values()) {
            Match m = new Match(g, bots(30).players(), new Random(7));
            String want = null;
            for (Player p : m.players()) if (m.forceWinner(p.name)) { want = p.name; break; }
            check(run(m).name.equals(want), "ukázkový vítěz " + g);
        }

        Map<String, Integer> wins = new HashMap<>();
        Random r = new Random(42);
        for (int i = 0; i < 4000; i++) wins.merge(run(new Match(GameType.values()[i % 20], bots(8).players(), r)).name, 1, Integer::sum);
        check(wins.size() == 8 && wins.values().stream().allMatch(w -> w > 400 && w < 600), "férovost " + wins);
        System.out.println("OK: 20 her, 2-500 hráčů, lobby, férovost " + wins.values());
    }
}
